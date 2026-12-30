package io.yukkuric.hexop;
@net.neoforged.fml.common.EventBusSubscriber(modid=HexOverpowered.MOD_ID,value=net.neoforged.api.distmarker.Dist.CLIENT)
public final class HexOPClient {
 @net.neoforged.bus.api.SubscribeEvent public static void layers(net.neoforged.neoforge.client.event.RegisterGuiLayersEvent e){e.registerAboveAll(HexOverpowered.opModLoc("hexop_media_bar"),(gui,ticks)->io.yukkuric.hexop.render.HexOPHUD.onDrawMediaBar(gui,ticks.getGameTimeDeltaPartialTick(false)));}
}
