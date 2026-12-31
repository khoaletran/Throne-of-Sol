package sol;
import java.util.*;
import java.nio.file.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.commands.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.scores.*;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.*;
import net.neoforged.neoforge.event.entity.*;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.tick.*;
import net.neoforged.neoforge.network.PacketDistributor;
import com.mojang.brigadier.arguments.IntegerArgumentType;

final class WorldRules {
 static final String[] names={"Chờ chọn","Khám phá","Tiêu chuẩn","Khắc nghiệt","Ác mộng"};
 static final double[] hp={1,.8,1,1.3,1.65}, dmg={1,.78,1,1.22,1.42};
 static final ResourceLocation ID=ResourceLocation.parse("solrpg:world_hp");
 static MinecraftServer server;
 static int mode,players=-1;
 static double health=1,damage=1;
 static double coopHp=1,coopDmg=1,overHp=1,overDmg=1;
 static final Map<ServerPlayer,String> sent=new WeakHashMap<>();
 static final Map<Mob,Double> applied=new WeakHashMap<>();
 static final ArrayDeque<java.lang.ref.WeakReference<Mob>> pending=new ArrayDeque<>();
 static ScoreAccess score(String key){
  var s=server.getScoreboard();
  if(s.getObjective("td")==null)Sol.ensureStandaloneScoreboard(s);
  return s.getOrCreatePlayerScore(ScoreHolder.forNameOnly(key),s.getObjective("td"));
 }
 static boolean admin(ServerPlayer p){
  return server.isDedicatedServer()?p.hasPermissions(2):server.isSingleplayerOwner(p.getGameProfile());
 }
 static void sync(ServerPlayer p,boolean force){
  String status="!"+mode+";"+admin(p)+";"+players+";"+Arrays.toString(hp)+";"+Arrays.toString(dmg);
  if(force||!status.equals(sent.get(p))){
   sent.put(p,status);
   PacketDistributor.sendToPlayer(p,new Sol.Sync(status));
  }
 }
 static void refresh(){
  int count=0;
  for(var p:server.getPlayerList().getPlayers())
   if(!(p instanceof FakePlayer)&&p.isAlive()&&!p.isCreative()&&!p.isSpectator())count++;
  if(count!=players){
   players=count;
   int n=Math.clamp(count-1,0,5);
   score("#astra_n").set(n);
   health=hp[mode];
   damage=dmg[mode];
   pending.clear();
   for(Mob m:applied.keySet())pending.add(new java.lang.ref.WeakReference<>(m));
  }
  for(var p:server.getPlayerList().getPlayers())if(!sent.containsKey(p)||server.getTickCount()%20==0||!sent.get(p).startsWith("!"+mode+";"))sync(p,false);
 }
 static int choose(CommandSourceStack src,int id){
  if(server==null||src.getServer()!=server)return 0;
  var p=src.getEntity() instanceof ServerPlayer sp?sp:null;
  if(id==0&&p!=null)sync(p,true);
  if(id>0){
   if(p!=null?!admin(p):!server.isDedicatedServer()||src.getEntity()!=null||!src.hasPermission(4)){
    src.sendFailure(Component.translatable("solrpg.chat.diff_owner_only"));return 0;
   }
   if(mode!=0||score("#astra_mode").get()!=0){
    src.sendFailure(Component.translatable("solrpg.chat.diff_locked"));return 0;
   }
   score("#astra_mode").set(id);mode=id;players=-1;refresh();
  }
  String s=String.format(Locale.ROOT,"%s • %d người • HP ×%.2f • DMG ×%.2f",names[mode],players,health,damage);
  src.sendSuccess(()->Component.literal(s),false);return 1;
 }
 static boolean eligible(Mob m){
  return !(m instanceof OwnableEntity own && own.getOwnerUUID()!=null)
   && !(m instanceof net.minecraft.world.entity.animal.horse.AbstractHorse h&&h.isTamed())
   && !m.getTags().contains("astra_npc")&&!m.getTags().contains("guide");
 }
 static void scale(Mob m){
  if(!m.isAlive()||m.isRemoved()||mode==0)return;
  var a=m.getAttribute(Attributes.MAX_HEALTH);if(a==null)return;
  double factor=eligible(m)?(BossCombat.custom(m)?hp[mode]:health):1;
  applied.put(m,factor);
  var old=a.getModifier(ID);
  if(old==null&&factor==1||old!=null&&old.amount()==factor-1)return;
  float pct=m.getHealth()/m.getMaxHealth();
  a.removeModifier(ID);
  if(factor!=1)a.addPermanentModifier(new AttributeModifier(ID,factor-1,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
  m.setHealth(Math.max(.001f,pct*m.getMaxHealth()));
 }
 static void install(){
  var bus=NeoForge.EVENT_BUS;
  bus.addListener((RegisterCommandsEvent ev)->ev.getDispatcher().register(Commands.literal("astra")
    .executes(c->choose(c.getSource(),0))
    .then(Commands.argument("mode",IntegerArgumentType.integer(1,4)).executes(c->choose(c.getSource(),IntegerArgumentType.getInteger(c,"mode"))))));
  bus.addListener((net.neoforged.neoforge.event.server.ServerStoppedEvent e)->{
   server=null;mode=0;players=-1;sent.clear();applied.clear();pending.clear();health=damage=1;coopHp=coopDmg=overHp=overDmg=1;
  });
  bus.addListener((ServerTickEvent.Pre e)->{
   if(e.getServer().getScoreboard().getObjective("td")==null)return;
   if(server!=e.getServer()){
    server=e.getServer();mode=score("#astra_mode").get();
    Properties cfg=new Properties();
    try(var r=Files.newBufferedReader(Path.of("config/astra.properties"))){cfg.load(r);}
    catch(java.io.IOException ex){System.err.println(ex);}
    for(int i=1;i<=4;i++){
     hp[i]=read(cfg,"hp."+i,new double[]{0,.8,1,1.3,1.65}[i]);
     dmg[i]=read(cfg,"damage."+i,new double[]{0,.78,1,1.22,1.42}[i]);
    }
    coopHp=Math.clamp(read(cfg,"coop.hp",1.0),0.25,4.0);
    coopDmg=Math.clamp(read(cfg,"coop.damage",1.0),0.25,4.0);
    overHp=Math.clamp(read(cfg,"overlevel.hp",1.0),0.25,4.0);
    overDmg=Math.clamp(read(cfg,"overlevel.damage",1.0),0.25,4.0);
   }
   refresh();
   for(int i=0;i<96&&!pending.isEmpty();i++){var m=pending.remove().get();if(m!=null)scale(m);}
  });
  bus.addListener((EntityJoinLevelEvent e)->{
   if(!e.getLevel().isClientSide()&&e.getEntity() instanceof Mob m){
    applied.put(m,0d);scale(m);
   }
  });
  bus.addListener((EntityLeaveLevelEvent e)->{if(!e.getLevel().isClientSide()&&e.getEntity() instanceof Mob m)applied.remove(m);});
  bus.addListener((AnimalTameEvent e)->{if(e.getEntity() instanceof Mob m&&!m.level().isClientSide())pending.add(new java.lang.ref.WeakReference<>(m));});
  bus.addListener(Threat::partyHit);
  bus.addListener((LivingIncomingDamageEvent e)->{
   if(mode==0||e.getEntity().level().isClientSide())return;
   var owner=e.getSource().getEntity();
   if(owner==null&&e.getSource().getDirectEntity() instanceof net.minecraft.world.entity.projectile.Projectile projectile)owner=projectile.getOwner();
   if(owner instanceof Mob m&&eligible(m)){
    if(BossCombat.custom(m)&&BossCombat.activeBossEldenDamage()>0f)return;
    // Use the encounter peak instead of the server multiplier, including for projectiles.
    double factor;
    if(BossCombat.custom(m)){
     var bd=Conquest.persistent(m);
     String art=bd.getString("art");
     int partyLv=bd.contains("partyLv19")?bd.getInt("partyLv19"):BossBalance.baseLevel(art);
     factor=BossBalance.outgoing(dmg[mode],bd.getInt("party19"),art,partyLv,coopDmg,overDmg);
    }else{
     factor=damage;
    }
    e.setAmount((float)(e.getAmount()*factor));
   }
  });
 }
 static double read(Properties p,String k,double d){
  try{double v=Double.parseDouble(p.getProperty(k,""));if(v>0&&Double.isFinite(v))return v;}catch(NumberFormatException ignored){}
  return d;
 }
}

