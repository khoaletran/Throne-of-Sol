package sol;
import java.util.*;
import net.minecraft.server.level.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.core.*;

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
 // Original inward-facing socket above each gold step in hall.py.
 static final BlockPos[] sockets={
  new BlockPos(-16,124,-20),new BlockPos(16,124,-20),new BlockPos(25,124,-6),new BlockPos(21,124,17),
  new BlockPos(11,124,28),new BlockPos(-13,124,28),new BlockPos(-24,124,14),new BlockPos(-25,124,-7)
 };
 static void useSocket(net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock e){
  if(e.getHand()!=net.minecraft.world.InteractionHand.MAIN_HAND ||
     !e.getLevel().dimension().location().toString().equals("sol:tuvien"))return;
  for(int i=0;i<sockets.length;i++){
   var pos=sockets[i];
   if(!pos.equals(e.getPos())||!e.getLevel().getBlockState(pos).is(Blocks.LODESTONE))continue;
   e.setCanceled(true);
   e.setCancellationResult(net.minecraft.world.InteractionResult.sidedSuccess(e.getLevel().isClientSide()));
   if(e.getEntity() instanceof ServerPlayer p && p.isAlive() && !p.isSpectator() && Sol.ready(p)
      && p.distanceToSqr(pos.getCenter())<=49){
    if(val(p,"combat")>0||val(p,"transit")>0||val(p,"voyage")>0){
     p.displayClientMessage(Component.literal("Đợi hết giao tranh hoặc hoàn tất chuyến đi hiện tại."),true);return;
    }
    Sol.cmd(p,"function sol:touch/gate"+i);
   }
   return;
  }
 }
 static void restoreSockets(ServerPlayer p,ServerLevel l){
  // Existing abbeys lost the original plaques. Only restore above their original gold step.
  for(int i=0;i<sockets.length;i++){
   var b=sockets[i];
   if(!l.hasChunkAt(b)||!l.getBlockState(b.below()).is(Blocks.GOLD_BLOCK))continue;
   var state=l.getBlockState(b);
   if(state.isAir()||state.is(Blocks.GRAY_STAINED_GLASS)||state.is(Blocks.CYAN_STAINED_GLASS)){
    Sol.cmd(p,"function sol:conquest/socket"+i);
   }
  }
 }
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
  if(!l.getBlockState(b).canBeReplaced()||!l.getBlockState(b.above()).canBeReplaced())return false;
  if(!l.getBlockState(b).isAir())l.setBlockAndUpdate(b,Blocks.AIR.defaultBlockState());
  if(!l.getBlockState(b.above()).isAir())l.setBlockAndUpdate(b.above(),Blocks.AIR.defaultBlockState());
  if(!l.getBlockState(b.below()).isFaceSturdy(l,b.below(),Direction.UP))l.setBlockAndUpdate(b.below(),Blocks.CHISELED_STONE_BRICKS.defaultBlockState());
  var placed=WaystonesAPI.placeWaystone(l,b,new WaystoneStyle(ResourceLocation.parse("waystones:waystone")));
  placed.ifPresent(s->{if(s instanceof MutableWaystone m){m.setName(Component.literal(name));m.setVisibility(WaystoneVisibility.ACTIVATION);}});
  return placed.isPresent();
 }
 record Gate(int chapter,BlockPos floor,int side){}
 static final Map<String,Gate> gates=new HashMap<>();
 static {
  try(var in=Routes.class.getResourceAsStream("/sol/gates.txt")){
   for(String line:new String(Objects.requireNonNull(in).readAllBytes(),java.nio.charset.StandardCharsets.UTF_8).lines().skip(1).toList()){
    int[] a=Arrays.stream(line.split(" ")).mapToInt(Integer::parseInt).toArray();
    gates.put("sol:arc"+a[0],new Gate(a[0],new BlockPos(a[1],a[2],a[3]),a[4]));
   }
  }catch(java.io.IOException ex){throw new ExceptionInInitializerError(ex);}
 }
 // b is the lower half of the Waystone. Place the hollow pavilion before registering it.
 static boolean pavilion(ServerLevel l,BlockPos b,String name){
  if(WaystonesAPI.getWaystoneAt(l,b).isPresent())return true;
  var start=b.offset(-2,-1,-2);
  for(var q:BlockPos.betweenClosed(start,start.offset(4,5,4))){
   if(l.getBlockEntity(q)!=null||!l.getFluidState(q).isEmpty()||
      q.getY()>=b.getY()&&!l.getBlockState(q).canBeReplaced())return false;
  }
  var lamp=l.getStructureManager().get(ResourceLocation.parse("sol:den_waystone_5x5"));
  if(lamp.isEmpty()||!lamp.get().placeInWorld(l,start,start,new StructurePlaceSettings().setIgnoreEntities(true),l.random,2))return false;
  return stone(l,b,name);
 }
 static void entrance(ServerLevel l,ServerPlayer p,Gate g){
  var base=g.floor();
  if(!base.closerThan(p.blockPosition(),32)||!l.getBlockState(base).isFaceSturdy(l,base,Direction.UP))return;
  var b=base.offset(g.side(),1,0);
  if(!l.hasChunksAt(b.offset(-2,0,-2),b.offset(2,0,2))||WaystonesAPI.getWaystoneAt(l,b).isPresent())return;
  if(!pavilion(l,b,"Cổng • "+(g.chapter()==8?"Đài Thiêu Nhật":worlds[g.chapter()])))return;
  for(int d=1;d<Math.abs(g.side())-2;d++)for(int z=-1;z<=1;z++){
   var q=base.offset(d*Integer.signum(g.side()),0,z);
   if(l.isEmptyBlock(q))l.setBlockAndUpdate(q,Blocks.DEEPSLATE_TILES.defaultBlockState());
  }
 }
 static final Queue<net.minecraft.world.level.ChunkPos> villages=new ArrayDeque<>();
 static final Set<Long> checked=new HashSet<>();
 static boolean village(ServerLevel l,net.minecraft.world.level.levelgen.structure.Structure structure){
  return l.registryAccess().registryOrThrow(Registries.STRUCTURE).wrapAsHolder(structure).is(net.minecraft.tags.StructureTags.VILLAGE);
 }
 static BlockPos villageStone(ServerLevel l,net.minecraft.world.level.chunk.ChunkAccess chunk){
  for(var start:chunk.getAllStarts().values()){
   if(!start.isValid()||!village(l,start.getStructure()))continue;
   var bounds=start.getBoundingBox();
   var old=WaystonesAPI.getAllWaystones(l.getServer()).filter(w->w.getDimension().equals(l.dimension())&&
      w.getPos().getX()>=bounds.minX()&&w.getPos().getX()<=bounds.maxX()&&
      w.getPos().getZ()>=bounds.minZ()&&w.getPos().getZ()<=bounds.maxZ()).findFirst();
   if(old.isPresent())return old.get().getPos().below();
   var center=start.getPieces().getFirst().getBoundingBox().getCenter();
   for(int radius=2;radius<=26;radius++)for(int dx=-radius;dx<=radius;dx++)for(int dz=-radius;dz<=radius;dz++){
    if(Math.max(Math.abs(dx),Math.abs(dz))!=radius)continue;
    var pos=l.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,center.offset(dx,0,dz));
    if(!l.getWorldBorder().isWithinBounds(pos)||Math.abs(pos.getY()-center.getY())>12)continue;
    var ground=l.getBlockState(pos.below());
    if(!(ground.is(Blocks.GRASS_BLOCK)||ground.is(Blocks.SAND)||ground.is(Blocks.DIRT)||ground.is(Blocks.SNOW_BLOCK)||ground.is(Blocks.STONE)||ground.is(Blocks.TERRACOTTA)||ground.is(Blocks.COARSE_DIRT)))continue;
    if(!safe(l,pos))continue;
    if(stone(l,pos,"Làng Hạ giới • "+pos.getX()+", "+pos.getZ()))return pos;
   }
  }
  return null;
 }
 static BlockPos destination;
 static final Map<ServerPlayer,Boolean> pendingKael=new WeakHashMap<>();
 static boolean preparing(ServerPlayer p){
  return Sites.enabled(p.server)&&val(p,"td")<=1&&TrainingGround.arenaPos()==null;
 }
 static String kaelStatus(){
  var plan=ArenaPlan.plan;
  if(destination==null)return "Đang tìm Làng Hạ Giới";
  if(plan==null||plan.steps.isEmpty())return "Đang tìm đất dựng Võ Đài Tro Tàn";
  return "Đang dựng Võ Đài Tro Tàn • "+Math.min(99,100L*WorldRules.score("#arenaStep").get()/plan.steps.size())+"%";
 }
 static boolean waitForKael(ServerPlayer p,boolean drop){
  if(!preparing(p))return false;
  if(drop){
   p.teleportTo(p.serverLevel(),0.5,121,7.5,Set.of(),180f,0f);
   p.fallDistance=0;
  }
  if(p.level().dimension().location().toString().equals("sol:tuvien"))pendingKael.put(p,drop);
  p.displayClientMessage(Component.literal("§e"+kaelStatus()),true);
  return true;
 }
 static long retry;
 static void villageExit(ServerPlayer p){
  var l=p.server.overworld();
  if(destination==null){
   var existing=WaystonesAPI.getAllWaystones(l.getServer()).filter(w->w.getDimension().equals(l.dimension())&&w.getName().getString().startsWith("Làng Hạ giới")).findFirst();
   if(existing.isPresent())destination=existing.get().getPos();
  }
  if(destination==null){
   if(l.getGameTime()<retry)return;
   retry=l.getGameTime()+40;
   BlockPos pos=l.findNearestMapStructure(net.minecraft.tags.StructureTags.VILLAGE,BlockPos.ZERO,100,false);
   if(pos!=null)destination=villageStone(l,l.getChunkAt(pos));
   if(destination==null){
    BlockPos base=pos!=null?pos:BlockPos.ZERO;
    BlockPos fb=l.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,base);
    l.setBlockAndUpdate(fb.below(),Blocks.CHISELED_STONE_BRICKS.defaultBlockState());
    l.setBlockAndUpdate(fb,Blocks.AIR.defaultBlockState());
    l.setBlockAndUpdate(fb.above(),Blocks.AIR.defaultBlockState());
    if(stone(l,fb,"Làng Hạ giới • "+fb.getX()+", "+fb.getZ()))destination=fb;
   }
   if(destination==null)return;
  }
  var pos=destination;
  var entry=WaystonesAPI.getWaystoneAt(l,pos);
  if(entry.isEmpty())entry=WaystonesAPI.getWaystoneAt(l,pos.above());
  if(entry.isEmpty()){destination=null;return;}
  var w=entry.get();
  if(!WaystonesAPI.isWaystoneActivated(p,w))WaystonesAPI.activateWaystone(p,w);
 }
 static void install(){
  NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.server.ServerStoppedEvent e)->{
   pendingKael.clear();destination=null;retry=0;checked.clear();villages.clear();
  });
  NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.level.ChunkEvent.Load e)->{
   if(e.getLevel() instanceof ServerLevel l&&l.dimension()==Level.OVERWORLD){
    var chunk=e.getChunk();
    if(!chunk.getAllStarts().isEmpty()&&chunk.getAllStarts().keySet().stream().anyMatch(k->village(l,k)))villages.add(chunk.getPos());
   }
  });
  NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.tick.ServerTickEvent.Post e)->{
   if(villages.isEmpty())return;
   var l=e.getServer().overworld();var c=villages.poll();
   var chunk=l.getChunkSource().getChunkNow(c.x,c.z);
   if(chunk!=null&&!checked.contains(c.toLong())&&villageStone(l,chunk)!=null)checked.add(c.toLong());
  });
  NeoForge.EVENT_BUS.addListener(Routes::tick);
  NeoForge.EVENT_BUS.addListener(Routes::useSocket);
  NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.level.BlockEvent.BreakEvent e)->{
   if(!e.getPlayer().isCreative()&&e.getLevel() instanceof ServerLevel l&&!Builds.canBreak(l,e.getPos(),e.getState())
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
   if(ok&&dim.equals("minecraft:overworld")&&p.level().dimension().location().toString().equals("sol:tuvien")&&preparing(p)){
    e.setCanceled(true);
    p.displayClientMessage(Component.literal("§e"+kaelStatus()),true);
    return;
   }
   if(gates.containsKey(dim))ok=false;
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
   if(!ground.isFaceSturdy(l,q.below(),Direction.UP)||!ground.getFluidState().isEmpty()||ground.is(Blocks.MAGMA_BLOCK)||ground.is(Blocks.CAMPFIRE)||ground.is(Blocks.CACTUS)||ground.is(net.minecraft.tags.BlockTags.LEAVES)||ground.is(Blocks.POWDER_SNOW)||!l.getFluidState(q).isEmpty()||!l.getFluidState(q.above()).isEmpty()||!l.getBlockState(q).canBeReplaced()||!l.getBlockState(q.above()).canBeReplaced())return false;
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
 static void prepare(ServerPlayer p,int i,ServerLevel l,boolean travel){
  if(travel&&world(i,"spot").get()==1){landing(p,i,l,true);return;}
  if(world(i,"built").get()!=1){
   double a=new Random(l.getSeed()+i+world(i,"seek").get()*7919L).nextDouble()*Math.PI*2;
   int vx=((x(i)+(int)(1050*Math.cos(a)))&~15)+8,vz=(((int)(1050*Math.sin(a)))&~15)+8;
   if(!Sites.load(l,vx,vz,8))return; world(i,"seek").set(world(i,"seek").get()+1);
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
  if(!Sites.load(l,v.getX(),v.getZ(),9))return;
  if(world(i,"steps").get()==0)access(l,v,i);
  if(!pavilion(l,v,towns[i]+" • "+worlds[i])&&!stone(l,v,towns[i]+" • "+worlds[i]))return;
  if(world(i,"temple").get()==0){
   var t=temple(i);if(!Sites.load(l,t.getX(),7,5))return;
   for(int k=0;k<5;k++)if(pavilion(l,t.above(k),"Đền • "+worlds[i])||stone(l,t.above(k),"Đền • "+worlds[i])){world(i,"temple").set(k+1);break;}
   if(world(i,"temple").get()==0)return;
  }
  landing(p,i,l,travel);
 }
 static void landing(ServerPlayer p,int i,ServerLevel l,boolean travel){
  var v=town(i);
  var sx=Sol.score(p,"landX"+i);var sz=Sol.score(p,"landZ"+i);
  boolean saved=travel&&p.getTags().contains("trLand"+i);
  int tries=world(i,"tries").get();
  if(world(i,"spot").get()==0){
   var random=new Random(l.getSeed()+tries*7919L+i);
   double theta=Math.atan2(v.getZ()-7,v.getX()-x(i))+(random.nextDouble()-.5)*.5;
   int r=1510+random.nextInt(1470);
   world(i,"bx").set(x(i)+(int)Math.round(Math.cos(theta)*r));
   world(i,"bz").set(7+(int)Math.round(Math.sin(theta)*r));
  }
  int xx=saved?sx.get():world(i,"bx").get(),zz=saved?sz.get():world(i,"bz").get();
  if(!l.getWorldBorder().isWithinBounds(new BlockPos(xx,0,zz))||Math.hypot(xx-x(i),zz-7)>3000){
   if(saved)p.removeTag("trLand"+i);
   else {world(i,"tries").set(tries+1);world(i,"spot").set(0);}
   return;
  }
  if(!Sites.load(l,xx,zz,16))return;
  var b=l.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,new BlockPos(xx,0,zz));
  double dist=Math.hypot(xx-x(i),zz-7);
  if(!safe(l,b)||dist<1500||dist>3000){
   if(saved)p.removeTag("trLand"+i);
   world(i,"spot").set(0);world(i,"tries").set(tries+1);Sites.clearTickets();return;
  }
  if(!saved){world(i,"spot").set(1);world(i,"by").set(b.getY());}
  if(!travel){
   var c=new net.minecraft.world.level.ChunkPos(b);
   l.getChunkSource().addRegionTicket(Sites.LANDING,c,3,c);return;
  }
  if(!waiting(p,i)||val(p,"combat")>0)return;
  Sol.cmd(p,"function sol:arrive"+i);
   if(!p.teleportTo(l,xx+.5,b.getY(),zz+.5,Set.of(),(float)Math.toDegrees(Math.atan2(xx-x(i),7-zz)),0))return;
   sx.set(xx);sz.set(zz);p.addTag("trLand"+i);Sol.score(p,"voyage").set(0);
   if(p.getTags().contains("trTown"+i))Sol.score(p,"direct").set(1);Sol.score(p,"trail").set(i+1);Sol.score(p,"attempt").set(0);p.fallDistance=0;
   Sol.cmd(p,"function sol:travel/land"+i);
   System.out.println("ASTRA landing "+i+" "+b+" radius="+dist);
   Sites.clearTickets();
 }
 static boolean waiting(ServerPlayer p,int i){
  return p.isAlive()&&!p.isSpectator()&&val(p,"td")>=10*i+5&&p.level().dimension().location().toString().equals("sol:tuvien")
   &&p.distanceToSqr(sockets[i].getCenter())<=49&&p.serverLevel().getBlockState(sockets[i]).is(Blocks.LODESTONE);
 }
 // Old saves contain paired interaction and text entities. Only retire intact generated pairs.
 static void retirePlaques(ServerPlayer p,ServerLevel level){
  for(var old:level.getEntitiesOfClass(net.minecraft.world.entity.Interaction.class,p.getBoundingBox().inflate(48))){
   String tag=old.getTags().stream().filter(k->k.matches("guide|train|archive|enter97|leave97|back|last|gate[0-7]")).findFirst().orElse(null);
   if(tag==null||!old.isInvulnerable())continue;
   var labels=level.getEntitiesOfClass(net.minecraft.world.entity.Display.TextDisplay.class,old.getBoundingBox().inflate(2),
       display->display.distanceToSqr(old.getX(),old.getY()+1.6,old.getZ())<.02);
   if(labels.isEmpty())continue;
   var pos=old.blockPosition();
   var block=switch(tag){
    case "guide"->Blocks.AIR;case "archive"->Blocks.LECTERN;case "train"->Blocks.SMITHING_TABLE;
    case "last"->Blocks.CHISELED_TUFF;case "back","leave97","enter97"->Blocks.LODESTONE;
    default->Blocks.GRAY_STAINED_GLASS;
   };
   if(block!=Blocks.AIR&&level.getBlockState(pos).is(block)&&!level.getBlockState(pos).hasProperty(net.minecraft.world.level.block.LecternBlock.HAS_BOOK))
      level.removeBlock(pos,false);
   if(block==Blocks.LECTERN&&level.getBlockState(pos).is(block)&&!level.getBlockState(pos).getValue(net.minecraft.world.level.block.LecternBlock.HAS_BOOK))level.removeBlock(pos,false);
   labels.forEach(net.minecraft.world.entity.Entity::discard);old.discard();
  }
 }
 static void activate(ServerPlayer p,ServerLevel l,BlockPos pos){
  WaystonesAPI.getWaystoneAt(l,pos).ifPresent(w->{
   if(!WaystonesAPI.isWaystoneActivated(p,w))WaystonesAPI.activateWaystone(p,w);
  });
 }
 static BlockPos marked(ServerPlayer p,String tag,BlockPos fallback){
  var actors=p.serverLevel().getEntities(p,p.getBoundingBox().inflate(116),e->e.getTags().contains(tag));
  return actors.isEmpty()?fallback:actors.getFirst().blockPosition();
 }
 static void warpToOverworldKael(ServerPlayer p){
  if(waitForKael(p,false))return;
  villageExit(p);
  var l=p.server.overworld();
  if(destination==null){
   p.sendSystemMessage(Component.literal("Đang dò tìm Làng Hạ giới, thử lại sau vài giây hoặc dùng Waystone ở phía nam Tu Viện."));
   return;
  }
  p.teleportTo(l,destination.getX()+0.5,destination.getY(),destination.getZ()+2.5,Set.of(),180f,0f);
  p.fallDistance=0;
  if(TrainingGround.arenaPos()!=null)TrainingGround.ensureArena(p,l,destination);
  if(TrainingGround.arenaPos()==null)p.sendSystemMessage(Component.literal("§eĐã đến Làng Hạ giới. Chỉ đường tới Kael sẽ hiện khi võ đài sẵn sàng."));
  else p.sendSystemMessage(Component.literal("§6Đã xuống Làng Hạ giới! Hãy đi theo chỉ đường tới Võ Đài Tro Tàn gặp Thầy Kael."));
 }
 static void dropFromAbbeyToOverworld(ServerPlayer p){
  if(waitForKael(p,true))return;
  villageExit(p);
  var l=p.server.overworld();
  if(destination==null){
   p.teleportTo(p.serverLevel(),0.5,121.0,7.5,Set.of(),180f,0f);
   p.fallDistance=0;
   return;
  }
  p.teleportTo(l,destination.getX()+0.5,destination.getY()+18.0,destination.getZ()+2.5,Set.of(),180f,0f);
  p.fallDistance=0;
  p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.SLOW_FALLING,160,0,false,false));
  p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE,120,4,false,false));
  if(TrainingGround.arenaPos()!=null)TrainingGround.ensureArena(p,l,destination);
  p.sendSystemMessage(Component.literal("§6Bạn rơi xuyên qua tầng mây Tu Viện và đáp xuống Làng Hạ giới..."));
 }
 static BlockPos objective(ServerPlayer p,int td){
  var l=p.serverLevel();
  String dim=l.dimension().location().toString();
  if(td<0||td>=81)return null;
  int i=td/10,s=td%10;
  if(dim.equals("sol:tuvien")){
   if(td==0||td==80)return new BlockPos(0,121,-4);
   if(td==1)return new BlockPos(3,121,7);
   if(s<=1)return new BlockPos(0,121,-4);
   if(s>=4)return sockets[i];
   return new BlockPos(3,121,7);
  }
  if(td==1&&same(l,7)){
   var ka=TrainingGround.arenaPos();
   return ka==null?null:marked(p,"kael",ka);
  }
  if(td==80&&dim.equals("sol:nhat")){
   for(int k=0;k<4;k++)if((Conquest.persistent(p).getInt(Trial5.key(8))&(1<<k))==0)return marked(p,"s8_"+k,null);
   if(!Conquest.persistent(p).getBoolean("solar5"))return new BlockPos(0,81,58);
   return marked(p,"solar",null);
  }
  if(td>=2&&td<80&&same(l,7)&&(s==2||s==3)){
   // Seeded shrines are built in the background. Never pin a legacy fallback while waiting.
   if(WorldRules.score("#landscape").get()==1 && WorldRules.score("#r"+i).get()!=1)return null;
   int[] xy=Sol.RUINS[i];
   var b=marked(p,"call"+i,new BlockPos(xy[0],p.getBlockY(),xy[1]));
   return s==3?marked(p,"warden"+i,b):b;
  }
  if(s==4&&same(l,7))return null;
  if(td<80&&s>=5&&same(l,i)){
   var b=temple(i);
   if(s==5&&val(p,"trail")==i+1&&val(p,"direct")==0&&world(i,"built").get()==1)return town(i);
   if(s==5&&!p.getTags().contains("trTemple"+i))return b;
   if(s==8){
    for(int j=0;j<3;j++)if(!p.getTags().contains(Ritual.lock(i,true,j)))return marked(p,"ans"+i+"_"+j,b);
    if(i==2&&l.getBlockState(new BlockPos(-37,171,-43)).is(Blocks.PACKED_ICE))return marked(p,"drill",new BlockPos(-37,172,-43));
   }
   String tag=s<8?"s"+i+"_"+(s-5):s==8?"ans"+i+"_1":"retry"+i;
   return marked(p,tag,b);
  }
  return WaystonesAPI.getAllWaystones(p.server).filter(w->w.getDimension().equals(l.dimension())&&WaystonesAPI.isWaystoneActivated(p,w))
    .map(w->w.getPos().below()).min(Comparator.comparingDouble(b->b.distSqr(p.blockPosition()))).orElse(null);
 }
 static final Map<ServerPlayer,String> pins=new WeakHashMap<>();
 static void point(ServerPlayer p){
  int td=val(p,"td");
  var b=objective(p,td);
  String msg="@pin|"+p.level().dimension().location()+"|"+td+"|"+val(p,"direct")+"|"+val(p,"trail")+(b==null?"":"|"+b.getX()+"|"+b.getY()+"|"+b.getZ());
  if(!msg.equals(pins.put(p,msg))||p.tickCount%60==0)
    net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(p,new Sol.Sync(msg));
 }
 static void tick(PlayerTickEvent.Post e){
  if(!(e.getEntity() instanceof ServerPlayer p)||WorldRules.mode==0||!p.isAlive()||p.getScoreboard().getObjective("voyage")==null)return;
  var l=p.serverLevel();
  if(l.dimension().location().toString().equals("sol:tuvien")&&p.getY()<75.0&&!p.isSpectator()&&!p.getAbilities().flying){
   dropFromAbbeyToOverworld(p);return;
  }
  if(p.tickCount%10!=0)return;
  var gate=gates.get(l.dimension().location().toString());
  if(gate!=null){Courts.exitGallery(p,gate.chapter());return;}
  if(p.tickCount%40==0)Sites.shrineGate(p);
  if(p.tickCount%20==0)point(p);
  if(p.tickCount%40==0)retirePlaques(p,l);
  if(l.dimension().location().toString().equals("sol:tuvien")&&p.tickCount%20==0&&WorldRules.score("#ready").get()==1){
   if(p.tickCount%40==0)restoreSockets(p,l);
   BlockPos abbey=new BlockPos(3,121,7);
   if(pavilion(l,abbey,"Tu Viện Quang Miện")||stone(l,abbey,"Tu Viện Quang Miện")){
    activate(p,l,abbey);
    villageExit(p);
   }
  }
  boolean abbey=l.dimension().location().toString().equals("sol:tuvien");
  if(!abbey||val(p,"td")>1||p.isSpectator())pendingKael.remove(p);
  if(abbey&&preparing(p)&&!p.isSpectator()){
   if(destination==null&&p.tickCount%40==0)villageExit(p);
   if(p.tickCount%60==0)p.displayClientMessage(Component.literal("§e"+kaelStatus()),true);
  }
  if(abbey&&pendingKael.containsKey(p)&&!preparing(p)&&val(p,"combat")==0){
   boolean drop=pendingKael.remove(p);
   if(drop)dropFromAbbeyToOverworld(p);else warpToOverworldKael(p);
   return;
  }
  if(!abbey)p.removeTag("solAbbeyArrival");
  if(abbey&&WorldRules.score("#ready").get()==1&&p.addTag("solAbbeyArrival")){
   int stage=val(p,"td"),planet=stage/10;
   if(stage>=2&&stage<80){
    if(stage%10==2||stage%10==3)Sol.cmd(p,"function sol:seal"+planet);
    if(stage%10==4)Sol.cmd(p,"function sol:key"+planet);
   }
  }
  if(same(l,7)){
   if(destination==null)villageExit(p);
   if(destination!=null && TrainingGround.arenaPos()!=null)TrainingGround.ensureArena(p,l,destination);
   else if(Sites.enabled(p.server)&&val(p,"td")==1&&p.tickCount%100==0){
    p.displayClientMessage(Component.literal("§e"+kaelStatus()),true);
   }
  }
  int i=val(p,"trail")-1;
  if(i<0||i>7||!same(l,i)||world(i,"built").get()!=1||p.isSpectator())return;
  if(p.getTags().contains("trTemple"+i)&&p.blockPosition().closerThan(temple(i),5)){
   Sol.score(p,"trail").set(0);return;
  }
 }
}
