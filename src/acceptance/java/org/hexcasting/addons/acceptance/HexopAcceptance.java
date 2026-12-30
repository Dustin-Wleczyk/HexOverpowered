package org.hexcasting.addons.acceptance;
import at.petrak.hexcasting.api.HexRegistries;
import at.petrak.hexcasting.api.casting.*;
import at.petrak.hexcasting.api.casting.arithmetic.Arithmetic;
import at.petrak.hexcasting.api.casting.eval.*;
import at.petrak.hexcasting.api.casting.eval.env.StaffCastEnv;
import at.petrak.hexcasting.api.casting.eval.vm.*;
import at.petrak.hexcasting.api.casting.iota.*;
import at.petrak.hexcasting.api.casting.math.*;
import at.petrak.hexcasting.api.utils.TreeList;
import at.petrak.hexcasting.common.lib.hex.HexActions;
import at.petrak.hexcasting.common.msgs.MsgNewSpellPatternS2C;
import io.yukkuric.hexop.*;
import io.yukkuric.hexop.personal_mana.*;
import io.yukkuric.hexop.actions.mind_env.*;
import at.petrak.hexcasting.api.utils.MediaHelper;
import at.petrak.hexcasting.api.misc.MediaConstants;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.level.storage.*;
import net.minecraft.util.ProblemReporter;



import io.netty.buffer.Unpooled;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.*;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.*;
import net.minecraft.server.level.*;
import net.minecraft.world.InteractionHand;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import java.nio.file.*;
import java.util.*;

@Mod("hexoverpowered_acceptance")
public final class HexopAcceptance {
 static ServerPlayer pending;
 public HexopAcceptance(){NeoForge.EVENT_BUS.addListener((ServerStartedEvent e)->{e.getServer().overworld().setChunkForced(0,0,true);e.getServer().overworld().getChunk(0,0);});NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.tick.ServerTickEvent.Post e)->{if(e.getServer().getTickCount()==10)started(new ServerStartedEvent(e.getServer()));else if(e.getServer().getTickCount()==11&&pending!=null)delayed(e.getServer());});}
 static void check(boolean b,String m){if(!b)throw new IllegalStateException(m);}
 @SuppressWarnings("unchecked") static Registry<ActionRegistryEntry> actions(){return (Registry<ActionRegistryEntry>)BuiltInRegistries.REGISTRY.getValue(HexRegistries.ACTION.identifier());}
 static HexPattern pattern(String id){var e=actions().getValue(Identifier.fromNamespaceAndPath("hexoverpowered",id));check(e!=null,"registered "+id);return e.prototype();}
 static CastingImage image(List<Iota> stack){return new CastingImage(TreeList.from(stack),0,TreeList.empty(),false,false,0,Map.of());}
 static CastingVM run(ServerPlayer p,CastingImage image,List<Iota> program,boolean success){var vm=new CastingVM(image,new StaffCastEnv(p,InteractionHand.MAIN_HAND));var result=vm.queueExecuteAndWrapIotas(program,p.level());check(result.getResolutionType().getSuccess()==success,"VM resolution "+result.getResolutionType()+" program="+program);return vm;}
 static CastingVM cast(ServerPlayer p,List<Iota> stack,HexPattern pattern,boolean success){return run(p,image(stack),List.of(new PatternIota(pattern)),success);}
 static Iota top(CastingVM vm){return vm.getImage().getStack().getLast();}
 static ListIota list(double... values){return new ListIota(Arrays.stream(values).mapToObj(v->(Iota)new DoubleIota(v)).toList());}
 static void numbers(Iota actual,double... expected){check(actual instanceof ListIota,"list result");var a=((ListIota)actual).getList();check(a.size()==expected.length,"list size "+a);for(int i=0;i<expected.length;i++)check(a.get(i).equals(new DoubleIota(expected[i])),"ordered list element "+i);}

 static HexPattern great(ServerLevel l,String id){var key=ResourceKey.create(HexRegistries.ACTION,Identifier.fromNamespaceAndPath("hexoverpowered",id));var pair=at.petrak.hexcasting.server.ScrungledPatternsSave.open(l).lookupReverse(key);check(pair!=null,"native per-world "+id);return new HexPattern(pair.getSecond().canonicalStartDir(),pair.getFirst());}
 void first(ServerPlayer p,ServerLevel l,Path dir)throws Exception {
  var holder=PersonalManaHolder.get(p);check(holder!=null&&holder.getMedia()==0,"mana initializes zero");check(holder.getMaxMedia()==HexOPConfig.PersonalMediaMax(),"native configured capacity");check(!PersonalManaHolder.enablesManaForPlayer(p)&&!MediaHelper.scanPlayerForMediaStuff(p).contains(holder),"enlightenment gate on media provider");
  cast(p,List.of(),great(l,"yjsp_media"),false);var adv=l.getServer().getAdvancements().get(Identifier.fromNamespaceAndPath("hexcasting","enlightenment"));for(var c:adv.value().criteria().keySet())p.getAdvancements().award(adv,c);
  check(PersonalManaHolder.enablesManaForPlayer(p)&&MediaHelper.scanPlayerForMediaStuff(p).getFirst()==holder,"real native media scan includes personal mana");
  cast(p,List.of(),great(l,"yjsp_media"),true);check(holder.getMedia()==holder.getMaxMedia(),"actual charge fills configured pool");check(top(cast(p,List.of(),pattern("get_personal_media"),true)).equals(new DoubleIota(holder.getMedia())),"registered mana query");
  long initial=holder.getMedia();var env=new StaffCastEnv(p,InteractionHand.MAIN_HAND);check(env.extractMedia(1234,true)<=0&&holder.getMedia()==initial,"native payment simulation unchanged");check(env.extractMedia(1234,false)<=0&&holder.getMedia()==initial-1234,"native media extraction consumes personal mana");holder.setMedia(0);check(env.extractMedia(Long.MAX_VALUE/2,true)>0,"insufficient native mana rejected");
  var attr=p.getAttribute(HexOPAttributes.getPERSONAL_MEDIA_MAX());var modifier=new AttributeModifier(Identifier.fromNamespaceAndPath("hexoverpowered","fixture_capacity"),5000,AttributeModifier.Operation.ADD_VALUE);attr.addPermanentModifier(modifier);check(holder.getMaxMedia()==HexOPConfig.PersonalMediaMax()+5000,"native capacity modifier");holder.setMedia(holder.getMaxMedia()-10);holder.insertMedia(100,false);check(holder.getMedia()==holder.getMaxMedia(),"insert capacity clamp");
  var inserts=new java.util.concurrent.atomic.AtomicInteger();var extracts=new java.util.concurrent.atomic.AtomicInteger();PersonalManaEvents.AddOnInsert(e->inserts.incrementAndGet());PersonalManaEvents.AddOnExtract(e->extracts.incrementAndGet());holder.setMedia(100);holder.insertMedia(1,true);holder.withdrawMedia(1,true);check(inserts.get()==0&&extracts.get()==0,"simulation does not fire events");holder.insertMedia(1,false);holder.withdrawMedia(1,false);check(inserts.get()==1&&extracts.get()==1,"production mana events");PersonalManaEvents.resetAll();
  int step=Math.max(1,HexOPConfig.PersonalMediaRegenInterval());p.tickCount=step-1;holder.setMedia(100);p.tick();check(holder.getMedia()==100,"regen off-boundary");p.tickCount=step;holder.setMedia(holder.getMaxMedia()-1);p.tick();check(holder.getMedia()==holder.getMaxMedia(),"regen boundary clamps at capacity");
  var api=at.petrak.hexcasting.api.HexAPI.instance();api.setStaffcastImage(p,image(List.of(new DoubleIota(7))));cast(p,List.of(new DoubleIota(9)),pattern("mind_stack/push"),true);check(top(cast(p,List.of(),pattern("mind_stack/size"),true)).equals(new DoubleIota(2)),"mind stack push and size");check(top(cast(p,List.of(),pattern("mind_stack/pop"),true)).equals(new DoubleIota(9)),"mind pop");
  var scheduled=new ListIota(List.of(new PatternIota(HexActions.READ$LOCAL.value().prototype()),new PatternIota(pattern("mind_stack/push"))));run(p,image(List.of(scheduled,new DoubleIota(1))).withComponent(at.petrak.hexcasting.common.lib.hex.HexImageComponents.RAVENMIND.get(),new DoubleIota(77)),List.of(new PatternIota(pattern("mind_env/schedule"))),true);check(top(cast(p,List.of(),pattern("mind_env/running_code"),true)) instanceof ListIota,"query pending native scheduled code");OpScheduleCall.ProcessQueue(l.getServer());check(api.getStaffcastVM(p,InteractionHand.MAIN_HAND).getImage().getStack().size()==1,"delay does not execute early");
  // Queue execution is checked at the next actual tick in a follow-up fixture phase.
  holder.setMedia(76543);var output=TagValueOutput.createWithContext(ProblemReporter.DISCARDING,l.registryAccess());p.saveWithoutId(output);NbtIo.writeCompressed(output.buildResult(),dir.resolve("mana-player.dat"));Files.writeString(dir.resolve("saved-mana.txt"),"76543");
 }
 void restart(ServerPlayer p,ServerLevel l,Path dir)throws Exception {check(PersonalManaHolder.get(p).getMedia()==76543,"personal mana survives separate JVM via native player attributes");check(PersonalManaHolder.get(p).getMaxMedia()==HexOPConfig.PersonalMediaMax()+5000,"permanent capacity modifier survives restart");check(OpScheduleCall.INSTANCE.QueryScheduledCode(new StaffCastEnv(p,InteractionHand.MAIN_HAND))==null,"server lifecycle clears nonpersistent scheduled queue");}
 void delayed(net.minecraft.server.MinecraftServer server){var dir=FMLPaths.GAMEDIR.get();try{var p=pending;check(at.petrak.hexcasting.api.HexAPI.instance().getStaffcastVM(p,InteractionHand.MAIN_HAND).getImage().getStack().getLast().equals(new DoubleIota(77)),"real next-tick scheduled VM carries ravenmind image component");check(OpScheduleCall.INSTANCE.QueryScheduledCode(new StaffCastEnv(p,InteractionHand.MAIN_HAND))==null,"executed scheduled code leaves queue");var output=TagValueOutput.createWithContext(ProblemReporter.DISCARDING,p.registryAccess());p.saveWithoutId(output);NbtIo.writeCompressed(output.buildResult(),dir.resolve("mana-player.dat"));Files.writeString(dir.resolve("acceptance-result.txt"),"PASS "+Files.readString(dir.resolve("expected-token.txt")));org.slf4j.LoggerFactory.getLogger("HexopAcceptance").info("HEXOP ACCEPTANCE PASS");}catch(Throwable t){org.slf4j.LoggerFactory.getLogger("HexopAcceptance").error("HEXOP ACCEPTANCE FAIL",t);try{Files.writeString(dir.resolve("acceptance-result.txt"),"FAIL "+t);}catch(Exception ignored){}}finally{server.halt(false);}}
 void features(ServerPlayer p,ServerLevel l,Path dir)throws Exception {
  var adv=l.getServer().getAdvancements().get(Identifier.fromNamespaceAndPath("hexcasting","enlightenment"));for(var c:adv.value().criteria().keySet())p.getAdvancements().award(adv,c);p.getInventory().clearContent();PersonalManaHolder.get(p).setMedia(PersonalManaHolder.get(p).getMaxMedia());
  check(top(cast(p,List.of(),pattern("get_personal_media_max"),true)).equals(new DoubleIota(PersonalManaHolder.get(p).getMaxMedia())),"registered capacity query");var shown=pattern("mind_stack/size");at.petrak.hexcasting.api.HexAPI.instance().setPatterns(p,List.of(new ResolvedPattern(shown,0,0,ResolvedPatternType.EVALUATED)));var displayed=(ListIota)top(cast(p,List.of(),pattern("mind_patterns"),true));check(displayed.getList().size()==1&&((PatternIota)displayed.getList().getFirst()).getPattern().equals(shown),"mind patterns reads actual saved UI patterns");
  var zombie=net.minecraft.world.entity.EntityTypes.ZOMBIE.create(l,net.minecraft.world.entity.EntitySpawnReason.COMMAND);zombie.setNoAi(true);zombie.setPos(6,81,5);l.addFreshEntity(zombie);check(top(cast(p,List.of(new EntityIota(zombie)),great(l,"factor_cut"),true)).equals(new DoubleIota(20)),"real factor-cut health query");long mana=PersonalManaHolder.get(p).getMedia();check(top(cast(p,List.of(new EntityIota(zombie),new DoubleIota(2)),great(l,"factor_cut"),true)).equals(new DoubleIota(10))&&zombie.getHealth()==10,"actual prime factor health cut");check(PersonalManaHolder.get(p).getMedia()==mana-HexOPConfig.FactorCutPrimeCost(),"factor-cut actual personal media payment");
  var datum=new miyucomics.hexcellular.PropertyIota("hexop_exec",false);var code=new ListIota(List.of(new PatternIota(HexActions.ESCAPE.value().prototype()),new DoubleIota(31)));miyucomics.hexcellular.StateStorage.Companion.setProperty(l,"hexop_exec",code);check(datum.executable(),"optional Hexcellular mixin makes actual property executable");var vm=run(p,image(List.of()),List.of(datum),true);check(top(vm).equals(new DoubleIota(31)),"native property executes real stored code through continuation frames");
  var ops=RegistryOps.create(NbtOps.INSTANCE,l.registryAccess());var buffer=new RegistryFriendlyByteBuf(Unpooled.buffer(),l.registryAccess());try{IotaType.TYPED_STREAM_CODEC.encode(buffer,datum);var decoded=IotaType.TYPED_STREAM_CODEC.decode(buffer);check(top(run(p,image(List.of()),List.of(decoded),true)).equals(new DoubleIota(31)),"wire-decoded native property remains executable");}finally{buffer.release();}
  var over=l.getServer().getAdvancements().get(Identifier.fromNamespaceAndPath("hexcasting","y_u_no_cast_angy"));if(over!=null)for(var c:over.value().criteria().keySet())p.getAdvancements().revoke(over,c);PersonalManaHolder.get(p).setMedia(0);p.getInventory().clearContent();cast(p,List.of(new Vec3Iota(new net.minecraft.world.phys.Vec3(6,81,6))),HexActions.CONJURE_LIGHT.value().prototype(),false);check(l.getBlockState(new net.minecraft.core.BlockPos(6,81,6)).isAir(),"real spell insufficient media rejects without placement");
  var configFile=dir.resolve("config/hexoverpowered-synced.toml");check(Files.readString(configFile).contains("PersonalMediaMax")&&HexOPConfig.loaded(),"synced config file and bound original values");
 }
 void started(ServerStartedEvent event){var dir=FMLPaths.GAMEDIR.get();boolean stop=true;try{var l=event.getServer().overworld();var p=new ServerPlayer(event.getServer(),l,new com.mojang.authlib.GameProfile(UUID.fromString("2722cf71-0d26-46bb-a486-3e2a4327fc23"),"HexopFixture"),ClientInformation.createDefault());p.connection=FakePlayerFactory.getMinecraft(l).connection;p.connection.markClientLoaded();p.setPos(5,81,5);if(Files.exists(dir.resolve("mana-player.dat")))p.load(TagValueInput.create(ProblemReporter.DISCARDING,l.registryAccess(),NbtIo.readCompressed(dir.resolve("mana-player.dat"),NbtAccounter.unlimitedHeap())));l.addNewPlayer(p);
 if(dir.getFileName().toString().contains("features"))features(p,l,dir);else if(Files.exists(dir.resolve("saved-mana.txt")))restart(p,l,dir);else {first(p,l,dir);pending=p;stop=false;return;}Files.writeString(dir.resolve("acceptance-result.txt"),"PASS "+Files.readString(dir.resolve("expected-token.txt")));org.slf4j.LoggerFactory.getLogger("HexopAcceptance").info("HEXOP ACCEPTANCE PASS");
 }catch(Throwable t){org.slf4j.LoggerFactory.getLogger("HexopAcceptance").error("HEXOP ACCEPTANCE FAIL",t);try{Files.writeString(dir.resolve("acceptance-result.txt"),"FAIL "+t);}catch(Exception ignored){}}finally{if(stop)event.getServer().halt(false);}}
}
