package io.yukkuric.hexop;
@net.neoforged.fml.common.Mod(HexOverpowered.MOD_ID)
public final class HexOverpoweredNeoForge extends HexOverpowered {
 public HexOverpoweredNeoForge(net.neoforged.bus.api.IEventBus bus,net.neoforged.fml.ModContainer container){
  HexOPConfigNeoForge.register(container);HexOPXPlatNeoForge.init();HexOPAttributes.REGISTER.register(bus);
  io.yukkuric.hexop.actions.mind_env.OpScheduleCall.register(bus);
  if (net.neoforged.fml.ModList.get().isLoaded("hexal")) {
   bus.addListener(io.yukkuric.hexop.interop.hexal.NexusIntegration::register);
  }
  var actions=net.neoforged.neoforge.registries.DeferredRegister.create(at.petrak.hexcasting.api.HexRegistries.ACTION,MOD_ID);io.yukkuric.hexop.actions.HexOPActions.registerActions((id,entry)->actions.register(id.getPath(),()->entry));actions.register(bus);
  bus.addListener((net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent e)->{for(var attr:HexOPAttributes.getAll())e.add(net.minecraft.world.entity.EntityTypes.PLAYER,attr);});
  var events=net.neoforged.neoforge.common.NeoForge.EVENT_BUS;
  events.addListener((net.neoforged.neoforge.event.tick.ServerTickEvent.Pre e)->io.yukkuric.hexop.actions.mind_env.OpScheduleCall.ProcessQueue(e.getServer(),true));
  events.addListener((net.neoforged.neoforge.event.server.ServerStartingEvent e)->{io.yukkuric.hexop.actions.mind_env.OpScheduleCall.ResetQueue(e.getServer());io.yukkuric.hexop.personal_mana.PersonalManaHolder.resetCaches();});
  events.addListener((net.neoforged.neoforge.event.server.ServerStoppedEvent e)->{io.yukkuric.hexop.actions.mind_env.OpScheduleCall.ResetQueue(e.getServer());io.yukkuric.hexop.personal_mana.PersonalManaHolder.resetCaches();});
  events.addListener((net.neoforged.neoforge.event.entity.EntityJoinLevelEvent e)->HexOPAttributes.applyDefaultValues(e.getEntity(),e.getLevel()));
 }
}
