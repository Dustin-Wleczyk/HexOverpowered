package io.yukkuric.hexop.actions.mind_env

import at.petrak.hexcasting.api.casting.castables.ConstMediaAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.mishaps.MishapBadCaster
import at.petrak.hexcasting.api.casting.mishaps.MishapDisallowedSpell
import at.petrak.hexcasting.api.casting.mishaps.MishapNotEnoughArgs
import at.petrak.hexcasting.api.HexAPI
import io.yukkuric.hexop.HexOPConfig
import java.util.function.BiFunction

enum class OpMindStackEdit(override val argc: Int, val stackOp: BiFunction<List<Iota>, MutableList<Iota>, List<Iota>>) :
    ConstMediaAction {
    PUSH(1, { args, stack ->
        stack.add(args[0])
        listOf()
    }),
    POP(0, { _, stack ->
        if (stack.isEmpty()) throw MishapNotEnoughArgs(1, 0)
        listOf(stack.removeAt(stack.size - 1))
    });

    override fun execute(args: List<Iota>, env: CastingEnvironment): List<Iota> {
        commonCheckMindEnv(env)
        val image = HexAPI.instance().getStaffcastVM((env.castingEntity as net.minecraft.server.level.ServerPlayer), env.castingHand).image
        val stack = image.stack.toMutableList()
        val ret = stackOp.apply(args, stack as MutableList<Iota>)
        HexAPI.instance().setStaffcastImage((env.castingEntity as? net.minecraft.server.level.ServerPlayer), image.copy(stack=at.petrak.hexcasting.api.utils.TreeList.from(stack)))
        return ret
    }

    companion object {
        fun commonCheckMindEnv(env: CastingEnvironment) {
            if (!HexOPConfig.EnablesMindEnvActions()) throw MishapDisallowedSpell("disallowed",null)
            if ((env.castingEntity as? net.minecraft.server.level.ServerPlayer) == null) throw MishapBadCaster()
        }
    }
}