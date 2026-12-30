package io.yukkuric.hexop.mixin;
@org.spongepowered.asm.mixin.Mixin(at.petrak.hexcasting.common.items.magic.ItemPackagedHex.class)
public abstract class VisiblePackagedHex extends at.petrak.hexcasting.common.items.magic.ItemMediaHolder {
 protected VisiblePackagedHex(net.minecraft.world.item.Item.Properties properties){super(properties);}
 @Override public void appendHoverText(net.minecraft.world.item.ItemStack stack,net.minecraft.world.item.Item.TooltipContext context,net.minecraft.world.item.component.TooltipDisplay display,java.util.function.Consumer<net.minecraft.network.chat.Component> tooltip,net.minecraft.world.item.TooltipFlag flag){super.appendHoverText(stack,context,display,tooltip,flag);if(!io.yukkuric.hexop.HexOPConfig.RevealsHexInsideCastingItems()||getClass().getName().equals("at.petrak.hexcasting.common.items.magic.ItemAncientCypher"))return;var code=stack.get(at.petrak.hexcasting.common.lib.HexDataComponents.HEX_HOLDER_PATTERNS.get());if(code!=null)tooltip.accept(net.minecraft.network.chat.Component.translatable("hexcasting.spelldata.onitem",new at.petrak.hexcasting.api.casting.iota.ListIota(code).display()));}
}
