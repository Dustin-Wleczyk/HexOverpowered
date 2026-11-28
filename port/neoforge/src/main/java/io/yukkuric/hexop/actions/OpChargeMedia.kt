package io.yukkuric.hexop.actions

import at.petrak.hexcasting.api.casting.castables.ConstMediaAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.eval.env.CircleCastEnv
import at.petrak.hexcasting.api.casting.eval.env.PackagedItemCastEnv
import at.petrak.hexcasting.api.casting.eval.env.PlayerBasedCastEnv
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.mishaps.MishapDisallowedSpell
import at.petrak.hexcasting.api.item.MediaHolderItem
import io.yukkuric.hexop.HexOPConfig
import io.yukkuric.hexop.personal_mana.PersonalManaHolder
import io.yukkuric.hexop.personal_mana.PersonalManaRules

import net.minecraft.server.level.ServerPlayer


object OpChargeMedia : BaseSelectAction(
    { _, _, _ -> HexOPConfig.EnablesChargeMediaAction() },
    OpChargeForReal,
    OpChargeFake,
) {
    private val hasHexal = lazy { net.neoforged.fml.ModList.get().isLoaded("hexal") }

    object OpChargeForReal : ConstMediaAction {
        override val argc = 0

        private fun rechargePersonalMedia(caster: ServerPlayer?) {
            val holder = PersonalManaHolder.get(caster) ?: return
            holder.media = PersonalManaRules.rechargeAmount(holder.maxMedia)
        }

        override fun execute(args: List<Iota>, env: CastingEnvironment): List<Iota> {
            if (env is PlayerBasedCastEnv) rechargePersonalMedia((env.castingEntity as? net.minecraft.server.level.ServerPlayer))

            if (env is PackagedItemCastEnv) {
                val stack = (env.castingEntity as? net.minecraft.server.level.ServerPlayer)?.getItemInHand(env.castingHand)
                val item = stack?.item
                if (item is MediaHolderItem) {
                    item.setMedia(stack, PersonalManaRules.CHARGE_TARGET)
                }
            } else if (env is CircleCastEnv) {
                env.impetus?.media = PersonalManaRules.CHARGE_TARGET
            } else if (hasHexal.value && env.javaClass.name == "ram.talia.hexal.api.casting.eval.env.WispCastEnv") {
                throw IllegalStateException("Hexal Wisp adapter is not qualified for26.3")
            }
            return listOf()
        }
    }

    object OpChargeFake : ConstMediaAction {
        override val argc = 0

        override fun execute(args: List<Iota>, env: CastingEnvironment): List<Iota> {
            // TODO: play sound
            // return listOf()
            throw MishapDisallowedSpell("disallowed",null)
        }
    }
}