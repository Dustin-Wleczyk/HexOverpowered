package io.yukkuric.hexop.mixin;
@org.spongepowered.asm.mixin.Mixin(at.petrak.hexcasting.api.casting.iota.EntityIota.class)
public abstract class SuperPlayerIota {
 @org.spongepowered.asm.mixin.Shadow public abstract java.util.UUID getEntityId();
 @org.spongepowered.asm.mixin.injection.Inject(method="getEntity",at=@org.spongepowered.asm.mixin.injection.At("RETURN"),cancellable=true)
 private void crossDimension(net.minecraft.server.level.ServerLevel level,org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<net.minecraft.world.entity.Entity> cir){if(cir.getReturnValue()==null&&io.yukkuric.hexop.HexOPConfig.TrueNameCrossDimension()){var p=level.getServer().getPlayerList().getPlayer(getEntityId());if(p!=null)cir.setReturnValue(p);}}
}
