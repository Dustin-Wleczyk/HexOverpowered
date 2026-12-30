package io.yukkuric.hexop.actions.mind_env

import at.petrak.hexcasting.api.casting.CastingRegistries
import at.petrak.hexcasting.api.casting.castables.ConstMediaAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.eval.OperationResult
import at.petrak.hexcasting.api.casting.eval.env.CircleCastEnv
import at.petrak.hexcasting.api.casting.eval.env.StaffCastEnv
import at.petrak.hexcasting.api.casting.eval.vm.CastingImage
import at.petrak.hexcasting.api.casting.eval.vm.CastingVM
import at.petrak.hexcasting.api.casting.eval.vm.SpellContinuation
import at.petrak.hexcasting.api.casting.getInt
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.iota.IotaType
import at.petrak.hexcasting.api.casting.iota.ListIota
import at.petrak.hexcasting.api.casting.mishaps.Mishap
import at.petrak.hexcasting.api.casting.mishaps.MishapDisallowedSpell
import at.petrak.hexcasting.api.casting.mishaps.MishapEvalTooMuch
import at.petrak.hexcasting.api.casting.mishaps.MishapInternalException
import at.petrak.hexcasting.api.casting.mishaps.MishapInvalidIota
import at.petrak.hexcasting.api.casting.mishaps.MishapNotEnoughArgs
import at.petrak.hexcasting.api.utils.TreeList
import at.petrak.hexcasting.common.lib.hex.HexImageComponents
import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import io.yukkuric.hexop.HexOPConfig
import io.yukkuric.hexop.HexOverpowered
import io.yukkuric.hexop.ext.SilencedCastingEnv
import net.minecraft.server.MinecraftServer
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.InteractionHand
import net.neoforged.bus.api.IEventBus
import net.neoforged.neoforge.attachment.AttachmentType
import net.neoforged.neoforge.common.util.FakePlayer
import net.neoforged.neoforge.registries.DeferredRegister
import net.neoforged.neoforge.registries.NeoForgeRegistries
import java.util.Optional
import java.util.WeakHashMap
import java.util.function.Supplier

const val USELESS_CALL_THRESHOLD = 10
const val MAX_CALL_THRESHOLD = 100000

object OpScheduleCall : ConstMediaAction {
    private data class Program(
        val deadline: Long,
        val code: TreeList<Iota>,
        val ravenmind: Optional<Iota>,
    )

    private data class StaffTask(val program: Program, val offhand: Boolean)
    private data class EnvironmentTask(val program: Program, val env: CastingEnvironment)

    private val programCodec = RecordCodecBuilder.create { instance ->
        instance.group(
            Codec.LONG.fieldOf("deadline").forGetter(Program::deadline),
            TreeList.codecOf(IotaType.TYPED_CODEC).fieldOf("code").forGetter(Program::code),
            IotaType.TYPED_CODEC.optionalFieldOf("ravenmind").forGetter(Program::ravenmind),
        ).apply(instance, ::Program)
    }
    private val staffTaskCodec = RecordCodecBuilder.create { instance ->
        instance.group(
            programCodec.fieldOf("program").forGetter(StaffTask::program),
            Codec.BOOL.fieldOf("offhand").forGetter(StaffTask::offhand),
        ).apply(instance, ::StaffTask)
    }
    private val attachments = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, HexOverpowered.MOD_ID)
    private val staffTask = attachments.register("scheduled_staff_cast") { ->
        AttachmentType.builder(Supplier { Optional.empty<StaffTask>() })
            .serialize(staffTaskCodec.optionalFieldOf("task")) { it.isPresent }
            .build()
    }

    @JvmStatic
    fun register(bus: IEventBus) {
        attachments.register(bus)
    }

    private class SameTickCallCounter(private val limit: Int) {
        private var lastTick = -1
        private var count = 0

        fun update(tick: Int) {
            count = if (tick == lastTick) count + 1 else 1
            lastTick = tick
            if (count >= limit) {
                count = 0
                throw MishapEvalTooMuch()
            }
        }
    }

    private class TaskPool {
        var task: EnvironmentTask? = null
        val executions = SameTickCallCounter(MAX_CALL_THRESHOLD)
        val replacements = SameTickCallCounter(USELESS_CALL_THRESHOLD)
    }

    private val pools = WeakHashMap<Any, TaskPool>()

    override val argc = 2

    override fun operate(env: CastingEnvironment, image: CastingImage, continuation: SpellContinuation): OperationResult {
        if (image.stack.size < argc) throw MishapNotEnoughArgs(argc, image.stack.size)
        schedule(image.stack.takeRight(argc), env, image.getComponent(HexImageComponents.RAVENMIND.get()), image.simulateNext)
        val next = image.copy(stack = image.stack.dropRight(argc), opsConsumed = image.opsConsumed + 1)
        return OperationResult(next, emptyList(), continuation, CastingRegistries.active().sound("operator"))
    }

    override fun execute(args: List<Iota>, env: CastingEnvironment): List<Iota> {
        schedule(args, env, null, false)
        return emptyList()
    }

    private fun schedule(args: List<Iota>, env: CastingEnvironment, ravenmind: Iota?, simulate: Boolean) {
        if (!HexOPConfig.EnablesMindEnvActions()) throw MishapDisallowedSpell("disallowed", null)
        val code = when (val source = args[0]) {
            is ListIota -> source.list
            else -> if (source.executable()) TreeList.from(listOf(source))
                else throw MishapInvalidIota.of(source, 0, "evaluatable")
        }
        val delay = args.getInt(1)
        val key = key(env) ?: throw MishapDisallowedSpell("disallowed", null)
        val staff = nativeStaff(env)
        if (delay > 0 && staff != null && (IotaType.isTooLargeToSerialize(code) ||
                ravenmind != null && IotaType.isTooLargeToSerialize(listOf(ravenmind)))) {
            throw MishapEvalTooMuch()
        }
        if (simulate) return

        val server = env.world.server
        val pool = pools.getOrPut(key, ::TaskPool)
        val replacedEnvironment = pool.task != null
        pool.task = null
        val replacedStaff = (key as? ServerPlayer)?.removeData(staffTask)?.isPresent == true
        if (replacedEnvironment || replacedStaff) pool.replacements.update(server.tickCount)

        val program = Program(server.overworld().gameTime + delay, code, Optional.ofNullable(ravenmind))
        if (delay <= 0) {
            try {
                run(program, env, pool, server.tickCount)
            } catch (_: StackOverflowError) {
                throw MishapEvalTooMuch()
            }
        } else if (staff != null) {
            (staff.castingEntity as ServerPlayer).setData(staffTask,
                Optional.of(StaffTask(program, staff.castingHand == InteractionHand.OFF_HAND)))
        } else {
            pool.task = EnvironmentTask(program, env)
        }
    }

    private fun nativeStaff(env: CastingEnvironment): StaffCastEnv? {
        val base = if (env is SilencedCastingEnv) env.master else env
        return (base as? StaffCastEnv)?.takeIf {
            it.javaClass == StaffCastEnv::class.java && it.castingEntity !is FakePlayer
        }
    }

    private fun key(env: CastingEnvironment): Any? =
        if (env is CircleCastEnv) env.impetus else env.castingEntity as? ServerPlayer

    private fun run(program: Program, env: CastingEnvironment, pool: TaskPool, tick: Int) {
        pool.executions.update(tick)
        val vm = CastingVM.empty(SilencedCastingEnv.from(env))
        program.ravenmind.ifPresent { vm.image = vm.image.withComponent(HexImageComponents.RAVENMIND.get(), it) }
        vm.queueExecuteAndWrapIotas(program.code.toList(), env.world)
    }

    private fun runDue(program: Program, env: CastingEnvironment, pool: TaskPool, tick: Int) {
        try {
            run(program, env, pool, tick)
        } catch (error: Exception) {
            val message = MishapInternalException(error).errorMessageWithName(env, Mishap.Context(null, null))
            if (env is CircleCastEnv) env.impetus?.postPrint(message)
            else if (message != null) (env.castingEntity as? ServerPlayer)?.sendSystemMessage(message)
        }
    }

    @JvmStatic
    @JvmOverloads
    fun ProcessQueue(server: MinecraftServer, enteringTick: Boolean = false) {
        val now = server.overworld().gameTime + if (enteringTick) 1 else 0
        for (level in server.allLevels) {
            for (player in level.players().toList()) {
                val task = player.getExistingDataOrNull(staffTask)?.orElse(null) ?: continue
                if (task.program.deadline > now || !player.isAlive) continue
                player.removeData(staffTask)
                val hand = if (task.offhand) InteractionHand.OFF_HAND else InteractionHand.MAIN_HAND
                runDue(task.program, StaffCastEnv(player, hand), pools.getOrPut(player, ::TaskPool), server.tickCount)
            }
        }

        // Processing can schedule a new task for an environment, including a new pool.
        for (pool in pools.values.toList()) {
            val task = pool.task ?: continue
            if (task.program.deadline > now) continue
            pool.task = null
            runDue(task.program, task.env, pool, server.tickCount)
        }
    }

    @JvmStatic
    fun ResetQueue(server: MinecraftServer) {
        pools.clear()
    }

    fun QueryScheduledCode(env: CastingEnvironment): TreeList<Iota>? {
        val key = key(env)
        val saved = (key as? ServerPlayer)?.getExistingDataOrNull(staffTask)?.orElse(null)
        return saved?.program?.code ?: pools[key]?.task?.program?.code
    }
}
