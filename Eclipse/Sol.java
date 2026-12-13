package sol;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.scores.*;
import net.minecraft.world.entity.ai.attributes.*;
import java.util.*;
import java.nio.file.*;

@Mod("solrpg")
public class Sol {
 record Sync(String data) implements CustomPacketPayload {
  static final Type<Sync> ID=new Type<>(ResourceLocation.parse("solrpg:state"));
  public Type<Sync> type(){return ID;}
 }
 static final String[] keys={"td","race","rolls","pending","rank","points","stars","vit","power","shell","swift","worn","epoch","step","heart","mend","endure","breath","mind","mana","combat","essence","lineage1","lineage2","lineage3","lineage4","lineage5","lineage6","counter","castcd","dodgecd","rewardcd"};
 
 static final int[] caps={50,40,40,50};
 
 final Map<ServerPlayer,String> last=new WeakHashMap<>(); int step=5;
 public Sol(IEventBus bus){
  try{if(Files.readString(Path.of("config/sol-step.txt")).trim().equals("3"))step=3;}catch(java.io.IOException ignored){}
  bus.addListener((RegisterPayloadHandlersEvent e)->e.registrar("1").playToClient(Sync.ID,ByteBufCodecs.STRING_UTF8.map(Sync::new,Sync::data),(msg,ctx)->Panel.accept(msg.data())));
  NeoForge.EVENT_BUS.addListener(this::tick);
  NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.EntityMobGriefingEvent ev)->{if(ev.getEntity()!=null&&protectedAt(ev.getEntity().level(),ev.getEntity().blockPosition()))ev.setCanGrief(false);});
  NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.level.BlockEvent.FluidPlaceBlockEvent ev)->{if(protectedAt(ev.getLevel(),ev.getPos()))ev.setCanceled(true);});
  NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.level.BlockEvent.BreakEvent ev)->{
   if(!ev.getPlayer().isCreative()&&protectedAt(ev.getLevel(),ev.getPos()))ev.setCanceled(true);
  });
  NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.level.BlockEvent.EntityPlaceEvent ev)->{
   if(!(ev.getEntity() instanceof net.minecraft.world.entity.player.Player pl&&pl.isCreative())&&protectedAt(ev.getLevel(),ev.getPos()))ev.setCanceled(true);
  });
  NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.level.ExplosionEvent.Detonate ev)->ev.getAffectedBlocks().removeIf(pos->protectedAt(ev.getLevel(),pos)));
  NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.level.PistonEvent.Pre ev)->{if(protectedAt(ev.getLevel(),ev.getPos()))ev.setCanceled(true);});
  NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock ev)->{
   if(!ev.getEntity().isCreative()&&protectedAt(ev.getLevel(),ev.getPos())&&!ev.getItemStack().isEmpty()&&(ev.getItemStack().getItem() instanceof net.minecraft.world.item.BucketItem||ev.getItemStack().getItem() instanceof net.minecraft.world.item.FlintAndSteelItem||ev.getItemStack().getItem() instanceof net.minecraft.world.item.FireChargeItem))ev.setCanceled(true);
  });
  yesman.epicfight.api.event.EpicFightEventHooks.Entity.ON_DODGE.registerEvent(ev->reward(ev.getEntityPatch(),false));
  yesman.epicfight.api.event.EpicFightEventHooks.Entity.TAKE_DAMAGE_INCOME.registerContextAwareEvent((ev,c)->{if(ev.isParried())reward(ev.getEntityPatch(),true);},-1);
  NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.living.LivingDamageEvent.Post ev)->{
   if(ev.getNewDamage()<=0)return;
   if(ev.getEntity() instanceof ServerPlayer p && ready(p))score(p,"combat").set(32);
   if(ev.getSource().getEntity() instanceof ServerPlayer p && ready(p))score(p,"combat").set(32);
  });
  NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.living.LivingDamageEvent.Pre ev)->{
   if(ev.getSource().getDirectEntity() instanceof ServerPlayer p && ready(p) && ev.getNewDamage()>0 && score(p,"counter").get()>0){
    ev.setNewDamage(ev.getNewDamage()+2*score(p,"mend").get());score(p,"counter").set(0);
   }
  });
  if(FMLEnvironment.dist==Dist.CLIENT)Panel.install(bus);
 }
 static boolean protectedAt(net.minecraft.world.level.LevelAccessor a,net.minecraft.core.BlockPos pos){
  if(!(a instanceof net.minecraft.world.level.Level l))return false;
  int x=pos.getX(),z=pos.getZ();
  if(l.dimension().location().getNamespace().equals("sol"))return Math.abs(x)<=98&&z>=-180&&z<=120;
  if(!l.dimension().equals(net.minecraft.world.level.Level.OVERWORLD))return false;
  if(Math.abs(x)<=66&&Math.abs(z)<=71||Math.abs(x-1600)<=98&&z>=-180&&z<=116)return true;
  for(int[] xy:new int[][]{{384,128},{-480,256},{192,-640},{720,430},{-820,-320},{-210,920},{970,-610},{-1100,620}})
   if(Math.abs(x-xy[0])<=16&&Math.abs(z-xy[1])<=16)return true;
  return false;
 }
 static boolean ready(ServerPlayer p){return p.getScoreboard().getObjective("dodgecd")!=null;}
 static void reward(yesman.epicfight.world.capabilities.entitypatch.LivingEntityPatch<?> patch,boolean parry){
  if(!(patch.getOriginal() instanceof ServerPlayer p)||!ready(p))return;
  score(p,"combat").set(32);
  var cd=score(p,parry?"rewardcd":"dodgecd");if(cd.get()>0)return;
  int n=score(p,parry?"mend":"breath").get(), mode=score(p,parry?"swift":"heart").get();
  if(n==0||mode==0)return;
  String title;
  if(parry&&mode==1){p.heal(n*.6f);title="Hồi Mạch";}
  else if(parry){score(p,"counter").set(20);title="Phản Kích • 5s";}
  else if(mode==1 && patch instanceof yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch<?> pp){
   pp.setStamina(Math.min(pp.getMaxStamina(),pp.getStamina()+n));title="Điều Tức";
  }else{cmd(p,"effect give @s speed "+(1+n)+" 0 true");title="Lướt Gió";}
  cd.set(12);p.displayClientMessage(net.minecraft.network.chat.Component.literal(title),true);
 }
 static ScoreAccess score(ServerPlayer p,String k){var b=p.getScoreboard();return b.getOrCreatePlayerScore(p,b.getObjective(k));}
 static void cmd(ServerPlayer p,String command){p.server.getCommands().performPrefixedCommand(p.createCommandSourceStack().withPermission(2).withSuppressedOutput(),command);}
 static void mod(ServerPlayer p,net.minecraft.core.Holder<Attribute> attr,double n){
  var id=ResourceLocation.parse("solrpg:build");
  var a=p.getAttribute(attr);
  if(a==null)return;
  var old=a.getModifier(id);
  if(old!=null&&old.amount()==n)return;
  if(old!=null)a.removeModifier(id);
  if(n!=0)a.addTransientModifier(new AttributeModifier(id,n,AttributeModifier.Operation.ADD_VALUE));
 }
 static void apply(ServerPlayer p,int[] v){
  int r=v[1], bonus=v[21+r]-1;
  mod(p,Attributes.MAX_HEALTH,v[7]+(r==1?bonus*2:0)-(r==2?4:0));
  mod(p,Attributes.ATTACK_DAMAGE,v[8]*0.25+(r==3?bonus*.5:0));
  mod(p,Attributes.ARMOR,v[9]*.5+(r==5?3:r==4?bonus:0));
  mod(p,Attributes.BLOCK_INTERACTION_RANGE,r==3?-1:0);
  mod(p,Attributes.MOVEMENT_SPEED,(r==2?.002*bonus:r==6&&p.isInWater()?.01*bonus:0)+(r==5?-.009:r==6&&!p.isInWater()?-.005:r==2?.005:0));
  mod(p,Attributes.KNOCKBACK_RESISTANCE,(r==5?bonus*.05:0)+(r==5?.3:0));
  mod(p,Attributes.ARMOR_TOUGHNESS,0);if(r==4)p.setTicksFrozen(0);if(p.getHealth()>p.getMaxHealth())p.setHealth(p.getMaxHealth());
 }
 void tick(PlayerTickEvent.Post e){
  if(!(e.getEntity() instanceof ServerPlayer p)||p.getScoreboard().getObjective("choice")==null||!ready(p))return;
  var action=score(p,"choice");
  int a=action.get();
  if(a==0&&p.tickCount%5!=0)return;
  action.set(0);
  int[] v=Arrays.stream(keys).mapToInt(k->score(p,k).get()).toArray();
  if(p.getScoreboard().getOrCreatePlayerScore(ScoreHolder.forNameOnly("#ready"),p.getScoreboard().getObjective("td")).get()!=1)return;
  var lock=score(p,"delay");
  boolean dirty=false;
  if(lock.get()>0&&p.tickCount%5==0)lock.set(lock.get()-1);
  if(p.tickCount%5==0){
   for(int i:new int[]{20,28,29,30,31})if(v[i]>0)v[i]--;
   if(p.tickCount%20==0)v[19]=Math.min(50+v[18]*4,v[19]+(v[20]>0?1:4));
  }
  if(a>0&&a/100==v[12]+1&&lock.get()==0&&p.isAlive()){
   int k=a%100;
   if(v[1]==0){
    if(k==1&&v[2]<3){
     v[3]=p.getRandom().nextInt(6)+1;
     if(++v[2]==3)v[1]=v[3];
     lock.set(5);dirty=true;
    }else if(k==2&&v[3]>0){v[1]=v[3];dirty=true;}
    if(v[1]>0){cmd(p,"advancement grant @s only sol:pledge");v[19]=50;}
   }else if(k>=10&&k<=13&&v[5]>0){
    int idx=k==13?18:k-3;
    if(v[idx]<caps[k-10]){v[idx]++;v[5]--;dirty=true;}
   }else if(k==50&&v[19]>=20&&v[29]==0&&p.getHealth()<p.getMaxHealth()){
    v[19]-=20;v[29]=40;p.heal(5);dirty=true;
   }else if(v[20]==0){
    if(k==40&&v[2]<3){
     v[3]=v[1]=p.getRandom().nextInt(6)+1;v[2]++;lock.set(5);dirty=true;
    }else if(k==41&&v[21+v[1]]<5&&v[21]>=2){
     v[21]-=2;v[21+v[1]]++;dirty=true;
    }else if(k==20||k==21){
     int i=k==20?15:17;
     if(v[6]>0&&v[i]<5){v[i]++;v[6]--;dirty=true;}
    }else if(k>=30&&k<=33){
     int i=k<32?10:14;
     if(v[i==10?15:17]>0){v[i]=1+k%2;dirty=true;}
    }
   }
   if(dirty)v[12]++;
  }
  v[13]=step;
  if(v[1]!=0){
   v[21+v[1]]=Math.max(1,v[21+v[1]]);
   v[4]=Math.max(1,v[4]);
   int extras=0;
   for(int i=0;i<8;i++){
    var adv=p.server.getAdvancements().get(ResourceLocation.parse("sol:side"+i));
    if(adv!=null&&p.getAdvancements().getOrStartProgress(adv).isDone())extras++;
   }
   int target=Math.min(50,1+v[0]/2+extras+(v[0]>=81?1:0));
   while(v[4]<target){v[5]+=3;if(++v[4]%step==0)v[6]++;dirty=true;}
   apply(p,v);
  }
  for(int i=0;i<v.length;i++)if(score(p,keys[i]).get()!=v[i])score(p,keys[i]).set(v[i]);
  String data=Arrays.toString(v);
  if(dirty||p.tickCount%40==0||!data.equals(last.get(p))){
   last.put(p,data);
   PacketDistributor.sendToPlayer(p,new Sync(data));
  }
 }
}


