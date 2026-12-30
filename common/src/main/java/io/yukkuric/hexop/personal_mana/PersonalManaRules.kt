package io.yukkuric.hexop.personal_mana

import at.petrak.hexcasting.api.misc.MediaConstants

object PersonalManaRules {
    const val CHARGE_TARGET = 114514 * MediaConstants.DUST_UNIT

    fun storedAmount(value: Long): Double = value.coerceAtLeast(0).toDouble()

    fun rechargeAmount(capacity: Long): Long = CHARGE_TARGET.coerceAtMost(capacity)

    @JvmStatic
    fun hasRegenTick(tick: Int, configuredInterval: Int): Boolean =
        tick % configuredInterval.coerceAtLeast(1) <= 0
}
