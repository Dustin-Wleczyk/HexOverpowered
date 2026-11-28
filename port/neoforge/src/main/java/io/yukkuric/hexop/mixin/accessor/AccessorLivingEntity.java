package io.yukkuric.hexop.mixin.accessor;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(LivingEntity.class)
public interface AccessorLivingEntity {
    @Invoker
    void callDropAllDeathLoot(net.minecraft.server.level.ServerLevel level,DamageSource src);
    @Invoker
    void callReadAdditionalSaveData(net.minecraft.world.level.storage.ValueInput input);
    @Accessor
    boolean getDead();
}
