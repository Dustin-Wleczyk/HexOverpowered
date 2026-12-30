package io.yukkuric.hexop.mixin.personal_mana;

import com.mojang.authlib.GameProfile;
import io.yukkuric.hexop.HexOPConfig;
import io.yukkuric.hexop.HexOverpowered;
import io.yukkuric.hexop.personal_mana.PersonalManaHolder;
import io.yukkuric.hexop.personal_mana.PersonalManaRules;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
public abstract class MixinManaRegen extends Player {

    private final boolean isSelfFake = HexOverpowered.IsFakePlayer(this);

    public MixinManaRegen(Level level, BlockPos blockPos, float f, GameProfile gameProfile) {
        super(level, gameProfile);
    }

    @Inject(method = "tick", at = @At("HEAD"))
    void regenTick(CallbackInfo ci) {
        if (!PersonalManaHolder.enablesManaForPlayer(this)) return;
        if (isSelfFake && HexOPConfig.FakePlayerDontRegenMedia()) return;
        var interval = HexOPConfig.PersonalMediaRegenInterval();
        if (!HexOPConfig.EnablesPersonalMediaPool() || !PersonalManaRules.hasRegenTick(tickCount, interval)) return;

        var holder = PersonalManaHolder.get(this);
        holder.insertMedia(holder.getMediaRegenStep(), false);
    }
}
