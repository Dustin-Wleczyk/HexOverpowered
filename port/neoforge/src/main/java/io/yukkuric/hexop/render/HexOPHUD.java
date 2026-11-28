package io.yukkuric.hexop.render;
public final class HexOPHUD {
 public static final net.minecraft.resources.Identifier imgMediaBar=io.yukkuric.hexop.HexOverpowered.opModLoc("textures/gui/media_bar.png");
 public static void onDrawMediaBar(net.minecraft.client.gui.GuiGraphicsExtractor gui,float partialTicks){var client=net.minecraft.client.Minecraft.getInstance();if(client.player==null)return;var holder=io.yukkuric.hexop.personal_mana.PersonalManaHolder.get(client.player);long value=holder.getMedia(),max=holder.getMaxMedia();if(value<=0||max<=0)return;int width=(int)(182.0*value/max);int x=client.getWindow().getGuiScaledWidth()/2-91,y=client.getWindow().getGuiScaledHeight()-29;float alpha=(float)Math.sin(net.minecraft.util.Util.getMillis()/300d)*.5f+.5f;int tint=((int)(alpha*255)<<24)|0xff99cc;gui.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED,imgMediaBar,x,y,0,0,width,5,182,5,tint);}
}
