package sol;
import java.util.*;
import net.minecraft.server.level.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.block.*;
import net.minecraft.core.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.scores.ScoreAccess;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.waystones.api.*;
import net.blay09.mods.waystones.api.event.*;

final class Routes {
 static final String[] dims="sol:thuy sol:kim sol:hoa sol:moc sol:tho sol:bang sol:hai minecraft:overworld".split(" ");
 static final String[] worlds="Sao Thủy|Sao Kim|Sao Hỏa|Sao Mộc|Sao Thổ|Sao Thiên Vương|Sao Hải Vương|Trái Đất".split("\\|");
 static final String[] towns="Lò Chuông|Bến Hổ Phách|Cồn Đỏ|Đỉnh Sét|Vành Cát|Trạm Sương|Bến Triều|Vườn Rễ".split("\\|");
 static final int[] y={81,97,172,87,163,93,97,89};
 static int x(int i){return i==7?1600:0;}
 static ScoreAccess world(int i,String key){return WorldRules.score("#tr"+i+key);}
 static int val(ServerPlayer p,String key){return Sol.score(p,key).get();}
 static ServerLevel level(ServerPlayer p,int i){return p.server.getLevel(ResourceKey.create(Registries.DIMENSION,ResourceLocation.parse(dims[i])));}
 static boolean same(Level l,int i){return l.dimension().location().toString().equals(dims[i]);}
 static BlockPos temple(int i){return new BlockPos(x(i)+3,y[i]+Math.max(0,world(i,"temple").get()-1),7);}
 static BlockPos town(int i){return new BlockPos(world(i,"x").get(),world(i,"y").get(),world(i,"z").get());}
 static boolean stone(ServerLevel l,BlockPos b,String name){
  if(WaystonesAPI.getWaystoneAt(l,b).isPresent())return true;
  if(!l.getBlockState(b).isAir()||!l.getBlockState(b.above()).isAir())return false;
  if(l.getBlockState(b.below()).isAir())l.setBlockAndUpdate(b.below(),Blocks.CHISELED_STONE_BRICKS.defaultBlockState());
  var placed=WaystonesAPI.placeWaystone(l,b,new WaystoneStyle(ResourceLocation.parse("waystones:waystone")));
  placed.ifPresent(s->{if(s instanceof MutableWaystone m){m.setName(Component.literal(name));m.setVisibility(WaystoneVisibility.ACTIVATION);}});
  return placed.isPresent();
 }
 static void install(){
  NeoForge.EVENT_BUS.addListener(Routes::tick);
  NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.level.BlockEvent.BreakEvent e)->{
   if(!e.getPlayer().isCreative()&&e.getLevel() instanceof ServerLevel l
    &&net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(e.getState().getBlock()).getNamespace().equals("waystones")){
    if(l.dimension().location().getNamespace().equals("sol")||WorldRules.mode!=0&&same(l,7)&&world(7,"built").get()==1&&e.getPos().closerThan(town(7),3))e.setCanceled(true);
   }
  });
  Balm.getEvents().onEvent(WaystoneActivatedEvent.class,e->{
   if(!(e.getPlayer() instanceof ServerPlayer p)||WorldRules.mode==0)return;
   var w=e.getWaystone();
   for(int i=0;i<8;i++)if(w.getDimension().equals(level(p,i).dimension())&&val(p,"td")>=10*i+5){
    if(w.getPos().closerThan(temple(i),2)){
     p.addTag("trTemple"+i);Sol.score(p,"trail").set(0);
     p.sendSystemMessage(Component.literal("Đã ghi dấu đền • "+worlds[i]));
    }else if(w.getPos().closerThan(town(i),2)){p.addTag("trTown"+i);Sol.score(p,"direct").set(1);}
   }
  });
  Balm.getEvents().onEvent(WaystoneTeleportEvent.Pre.class,e->{
   var c=e.getContext();if(!(c.getEntity() instanceof ServerPlayer p)||WorldRules.mode==0)return;
   var w=c.getTargetWaystone();String dim=w.getDimension().location().toString();
   boolean ok=val(p,"combat")==0&&WaystonesAPI.isWaystoneActivated(p,w);
   if(dim.equals("sol:nhat"))ok&=val(p,"td")>=80;
   for(int i=0;i<8;i++)if(dim.equals(dims[i])){
    boolean near=w.getPos().closerThan(temple(i),120);
    if(i<7||near||w.getPos().closerThan(town(i),20)&&world(i,"built").get()==1)ok&=val(p,"td")>=i*10+5;
    if(near)ok&=p.getTags().contains("trTemple"+i);
   }
   if(!ok){e.setCanceled(true);p.sendSystemMessage(Component.literal("Cần mở tuyến, chạm trụ và rời giao tranh trước khi dịch chuyển."));}
  });
 }
 static boolean safe(ServerLevel l,BlockPos b){
  if(!l.getWorldBorder().isWithinBounds(b)||l.isOutsideBuildHeight(b.above(2)))return false;
  for(int dx=-1;dx<=1;dx++)for(int dz=-1;dz<=1;dz++){
   var q=b.offset(dx,0,dz);var ground=l.getBlockState(q.below());
   if(!ground.isFaceSturdy(l,q.below(),Direction.UP)||!ground.getFluidState().isEmpty()||ground.is(Blocks.MAGMA_BLOCK)||ground.is(Blocks.CAMPFIRE)||ground.is(Blocks.CACTUS)||ground.is(net.minecraft.tags.BlockTags.LEAVES)||ground.is(Blocks.POWDER_SNOW)||!l.getBlockState(q).isAir()||!l.getBlockState(q.above()).isAir())return false;
  }
  return true;
 }
 static void access(ServerLevel l,BlockPos center,int i){
  for(Direction face:Direction.Plane.HORIZONTAL){
   var pillar=center.relative(face,6);
   var climb=pillar.relative(face);
   for(int h=1;h<=16;h++){
    var b=climb.below(h);
    if(h>1&&!l.getBlockState(b).isAir())break;
    var back=pillar.below(h);
    if(l.getBlockState(back).isAir())l.setBlockAndUpdate(back,Blocks.STONE_BRICKS.defaultBlockState());
    if(h>1)l.setBlockAndUpdate(b,Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING,face));
   }
   var entry=climb.below();
   if(l.getBlockState(entry.below()).is(Blocks.LADDER))l.setBlockAndUpdate(entry,Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING,face));
  }
  world(i,"steps").set(1);
 }
 static void prepare(ServerPlayer p,int i,ServerLevel l){
  var rng=p.getRandom();
  if(world(i,"built").get()!=1){
   double a=rng.nextDouble()*Math.PI*2;
   int vx=((x(i)+(int)(1050*Math.cos(a)))&~15)+8,vz=(((int)(1050*Math.sin(a)))&~15)+8;
   l.getChunk(vx>>4,vz>>4);
   int top=-999,low=999;
   for(int dx=-7;dx<=7;dx++)for(int dz=-7;dz<=7;dz++){
    int h=l.getHeight(Heightmap.Types.WORLD_SURFACE,vx+dx,vz+dz);
    top=Math.max(top,h);low=Math.min(low,h);
   }
   if(low<=l.getMinBuildHeight()||top+9>=l.getMaxBuildHeight()||top-low>14||!l.getWorldBorder().isWithinBounds(new BlockPos(vx,top,vz)))return;
   int dry=0;
   for(Direction face:Direction.Plane.HORIZONTAL){
    var q=l.getHeightmapPos(Heightmap.Types.WORLD_SURFACE,new BlockPos(vx,top,vz).relative(face,7)).below();
    if(l.getFluidState(q).isEmpty()&&l.getBlockState(q).isFaceSturdy(l,q,Direction.UP))dry++;
   }
   if(dry<2)return;
   BlockPos b=new BlockPos(vx,top+1,vz);
   if(l.getChunkAt(b).getInhabitedTime()>100||!l.getChunkAt(b).getBlockEntities().isEmpty())return;
   world(i,"x").set(vx);world(i,"y").set(top+1);world(i,"z").set(vz);
   Sol.cmd(p,"execute in "+dims[i]+" positioned "+vx+" "+(top+1)+" "+vz+" run function sol:travel/town"+i);
   world(i,"built").set(1);
   System.out.println("ASTRA town "+i+" "+b);
  }
  var v=town(i);
  l.getChunkAt(v);
  if(world(i,"steps").get()==0)access(l,v,i);
  if(!stone(l,v,towns[i]+" • "+worlds[i]))return;
  if(world(i,"temple").get()==0){
   var t=temple(i);
   for(int k=0;k<5;k++)if(stone(l,t.above(k),"Đền • "+worlds[i])){world(i,"temple").set(k+1);break;}
   if(world(i,"temple").get()==0)return;
  }
  var sx=Sol.score(p,"landX"+i);var sz=Sol.score(p,"landZ"+i);
  boolean saved=p.getTags().contains("trLand"+i);
  double theta=Math.atan2(v.getZ()-7,v.getX()-x(i))+(rng.nextDouble()-.5)*.50;
  int r=1502+rng.nextInt(1497);
  int bx=saved?sx.get():x(i)+(int)Math.round(Math.cos(theta)*r);
  int bz=saved?sz.get():7+(int)Math.round(Math.sin(theta)*r);
  for(int d=0;d<25;d++){
   int xx=bx+(d==0?0:rng.nextInt(13)-6),zz=bz+(d==0?0:rng.nextInt(13)-6);
   double dist=Math.hypot(xx-x(i),zz-7);
   if(dist<1500||dist>3000)continue;
   l.getChunk(xx>>4,zz>>4);
   BlockPos b=l.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,new BlockPos(xx,0,zz));
   if(!safe(l,b))continue;
   if(!p.teleportTo(l,xx+.5,b.getY(),zz+.5,Set.of(),(float)Math.toDegrees(Math.atan2(xx-x(i),7-zz)),0))return;
   sx.set(xx);sz.set(zz);p.addTag("trLand"+i);Sol.score(p,"voyage").set(0);
   if(p.getTags().contains("trTown"+i))Sol.score(p,"direct").set(1);Sol.score(p,"trail").set(i+1);Sol.score(p,"attempt").set(0);p.fallDistance=0;
   Sol.cmd(p,"function sol:travel/land"+i);
   System.out.println("ASTRA landing "+i+" "+b+" radius="+dist);
   return;
  }
  if(saved&&val(p,"attempt")>=4)p.removeTag("trLand"+i);
 }
 static void tick(PlayerTickEvent.Post e){
  if(!(e.getEntity() instanceof ServerPlayer p)||WorldRules.mode==0||p.tickCount%10!=0||!p.isAlive()||p.getScoreboard().getObjective("voyage")==null)return;
  var l=p.serverLevel();
  if(l.dimension().location().toString().equals("sol:tuvien")&&p.distanceToSqr(0,121,7)<1600&&world(9,"built").get()==0){
   if(stone(l,new BlockPos(3,121,7),"Tu viện Thái Dương"))world(9,"built").set(1);
  }
  int i=val(p,"voyage")-1;
  if(i>=0&&i<8){
   var n=Sol.score(p,"attempt");
   if(val(p,"td")<10*i+5||n.get()>=24){
    Sol.score(p,"voyage").set(0);n.set(0);
    p.sendSystemMessage(Component.literal("Chưa tìm được điểm đáp an toàn. Chạm lại cổng tại Tu viện."));return;
   }
   n.set(n.get()+1);prepare(p,i,level(p,i));return;
  }
  i=val(p,"trail")-1;
  if(i<0||i>7||!same(l,i)||world(i,"built").get()!=1||p.isSpectator())return;
  if(p.getTags().contains("trTemple"+i)&&p.blockPosition().closerThan(temple(i),5)){
   Sol.score(p,"trail").set(0);return;
  }
  boolean via=val(p,"direct")==0;
  var b=via?town(i):temple(i);
  double dx=b.getX()+.5-p.getX(),dz=b.getZ()+.5-p.getZ(),d=Math.hypot(dx,dz);
  p.displayClientMessage(Component.literal((via?towns[i]:"Đền "+worlds[i])+" • "+Math.round(d)+" m  "+(dz<0?"Bắc":"Nam")+(dx<0?" Tây":" Đông")+"  X "+b.getX()+" Z "+b.getZ()),true);
  if(d>1)for(int k=1;k<=5;k++)l.sendParticles(p,ParticleTypes.END_ROD,true,p.getX()+dx*k/d,p.getY()+1,p.getZ()+dz*k/d,1,0,0,0,0);
  if(d<85)for(int k=2;k<25;k++)l.sendParticles(p,ParticleTypes.END_ROD,true,b.getX()+.5,b.getY()+k,b.getZ()+.5,1,.03,.1,.03,0);
 }
}

