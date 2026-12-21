package sol.magic;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.nbt.*;
import net.minecraft.server.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.effect.*;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.*;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;

final class TempTerrainManager extends SavedData {
    record Tile(BlockState before,BlockState placed,long expires,UUID owner){}
    final Map<BlockPos,Tile> tiles=new HashMap<>();
    static TempTerrainManager get(ServerLevel l){
        return l.getDataStorage().computeIfAbsent(new Factory<>(TempTerrainManager::new,TempTerrainManager::load,null),"sol_temp_terrain");
    }
    static TempTerrainManager load(CompoundTag n,HolderLookup.Provider reg){
        var m=new TempTerrainManager();
        var blocks=reg.lookupOrThrow(net.minecraft.core.registries.Registries.BLOCK);
        for(var tag:n.getList("tiles",10)){
            var t=(CompoundTag)tag;
            m.tiles.put(BlockPos.of(t.getLong("p")),new Tile(NbtUtils.readBlockState(blocks,t.getCompound("a")),
                NbtUtils.readBlockState(blocks,t.getCompound("b")),0,t.getUUID("owner")));
        }
        return m;
    }
    public CompoundTag save(CompoundTag n,HolderLookup.Provider reg){
        var list=new ListTag();
        tiles.forEach((p,v)->{
            var t=new CompoundTag();t.putLong("p",p.asLong());t.putUUID("owner",v.owner);
            t.put("a",NbtUtils.writeBlockState(v.before));t.put("b",NbtUtils.writeBlockState(v.placed));list.add(t);
        });
        n.put("tiles",list);return n;
    }
    static void install(){
        var bus=NeoForge.EVENT_BUS;
        bus.addListener((LevelTickEvent.Post e)->{if(e.getLevel() instanceof ServerLevel l)get(l).restore(l,l.getGameTime(),null);});
        bus.addListener((ServerStoppingEvent e)->{for(var l:e.getServer().getAllLevels())get(l).restore(l,Long.MAX_VALUE,null);});
        bus.addListener((ChunkEvent.Unload e)->{if(e.getLevel() instanceof ServerLevel l)get(l).restore(l,Long.MAX_VALUE,e.getChunk());});
        bus.addListener((BlockEvent.EntityPlaceEvent e)->{if(e.getLevel() instanceof ServerLevel l&&get(l).tiles.containsKey(e.getPos()))e.setCanceled(true);});
        bus.addListener((BlockEvent.BreakEvent e)->{if(e.getLevel() instanceof ServerLevel l&&get(l).tiles.containsKey(e.getPos()))e.setCanceled(true);});
        bus.addListener((ExplosionEvent.Detonate e)->{if(e.getLevel() instanceof ServerLevel l)e.getAffectedBlocks().removeIf(get(l).tiles::containsKey);});
        bus.addListener((PistonEvent.Pre e)->{if(e.getLevel() instanceof ServerLevel l){
            for(int i=1;i<=13;i++)if(get(l).tiles.containsKey(e.getPos().relative(e.getDirection(),i))){e.setCanceled(true);break;}
        }});
    }
    void restore(ServerLevel l,long now,net.minecraft.world.level.chunk.ChunkAccess chunk){
        boolean sounded=false;
        var it=tiles.entrySet().iterator();
        while(it.hasNext()){
            var entry=it.next();var pos=entry.getKey();var tile=entry.getValue();
            if(tile.expires>now)continue;
            if(chunk!=null){
                if(!chunk.getPos().equals(new net.minecraft.world.level.ChunkPos(pos)))continue;
                if(chunk.getBlockState(pos).equals(tile.placed)){
                    chunk.setBlockState(pos,tile.before,false);
                    if(!chunk.getBlockState(pos).equals(tile.before))continue;
                }
                chunk.setUnsaved(true);
            }else{
                if(!l.hasChunkAt(pos))continue;
                if(l.getBlockState(pos).equals(tile.placed)){
                    if(tile.placed.isAir()&&now!=Long.MAX_VALUE){
                        for(var e:l.getEntitiesOfClass(LivingEntity.class,new AABB(pos))){
                            double lift=pos.getY()+1-e.getY();
                            if(lift>0&&l.noCollision(e,e.getBoundingBox().move(0,lift,0)))e.teleportTo(e.getX(),e.getY()+lift,e.getZ());
                        }
                        if(!sounded){sound(l,pos,"crater_restore");sounded=true;}
                        if(l.random.nextInt(12)==0)l.sendParticles(new net.minecraft.core.particles.BlockParticleOption(
                            net.minecraft.core.particles.ParticleTypes.BLOCK,tile.before),pos.getX()+.5,pos.getY()+1,pos.getZ()+.5,2,.15,.12,.15,.04);
                    }
                    l.setBlock(pos,tile.before,2|16|32);
                    if(!l.getBlockState(pos).equals(tile.before))continue;
                }
            }
            it.remove();setDirty();
        }
    }
    static boolean water(BlockState s){
        return s.is(Blocks.WATER)||s.getFluidState().is(net.minecraft.world.level.material.Fluids.WATER);
    }
    static boolean ground(BlockState s){
        return s.is(Blocks.GRASS_BLOCK)||s.is(Blocks.STONE)||s.is(Blocks.DIRT)||s.is(Blocks.DEEPSLATE)||s.is(Blocks.SAND)||s.is(Blocks.GRAVEL);
    }
    boolean put(ServerPlayer player,BlockPos pos,Block block,int duration){
        ServerLevel l=player.serverLevel();
        if(tiles.size()>=4096||tiles.containsKey(pos)||!l.hasChunkAt(pos)||!l.mayInteract(player,pos)||!player.mayBuild()||!l.getWorldBorder().isWithinBounds(pos))return false;
        BlockState old=l.getBlockState(pos);
        if(l.isOutsideBuildHeight(pos)||old.hasBlockEntity()||old.getDestroySpeed(l,pos)<0||!old.isAir()&&!ground(old)&&!water(old)&&!old.is(Blocks.FIRE))return false;
        if(old.isAir()&&block!=Blocks.COBWEB&&!l.getEntitiesOfClass(LivingEntity.class,new AABB(pos)).isEmpty())return false;
        if(NeoForge.EVENT_BUS.post(new BlockEvent.BreakEvent(l,pos,old,player)).isCanceled())return false;
        BlockState replacement=block.defaultBlockState();
        if(block==Blocks.OAK_LEAVES)replacement=replacement.setValue(LeavesBlock.PERSISTENT,true);
        if(!l.setBlock(pos,replacement,2|16|32))return false;
        tiles.put(pos.immutable(),new Tile(old,replacement,l.getGameTime()+duration,player.getUUID()));setDirty();return true;
    }
    public enum CraterStyle { SCORCHED, STONE, METEOR, ICE }
    static void crater(ServerPlayer p,Vec3 center,double r,int depth,int ticks,CraterStyle style){
        carveCrater(p.serverLevel(),BlockPos.containing(center),r,depth,ticks,p.getUUID(),style);
    }
    public static void carveCrater(ServerLevel level,BlockPos center,double radius,int maxDepth,int restoreTicks,UUID caster,CraterStyle style){
        if(!(level.getPlayerByUUID(caster) instanceof ServerPlayer p)||radius<=0||radius>14||maxDepth<1||maxDepth>5)return;
        var m=get(level);
        int limit=(int)Math.ceil(radius*1.15),before=m.tiles.size();
        boolean ring=style==CraterStyle.STONE&&radius>=6;
        for(int x=-limit;x<=limit;x++)for(int z=-limit;z<=limit;z++){
            double d=Math.hypot(x,z)/radius;
            if(d>1.15||ring&&(d<.35||d*radius<=2.5||d>.95))continue;
            var pos=center.offset(x,2,z);
            if(!level.hasChunkAt(pos))continue;
            for(int j=0;j<6&&level.getBlockState(pos).isAir();j++)pos=pos.below();
            if(!level.getBlockState(pos.above()).isAir())continue;
            int hold=Math.max(1,restoreTicks-(int)(24*d/1.15));
            if(!ring&&d>=.85){
                boolean dark=level.random.nextBoolean();
                Block edge=switch(style){
                    case SCORCHED->dark?Blocks.COARSE_DIRT:Blocks.BASALT;
                    case STONE->dark?Blocks.COBBLESTONE:Blocks.DEEPSLATE;
                    case METEOR->dark?Blocks.BLACKSTONE:Blocks.BASALT;
                    case ICE->dark?Blocks.PACKED_ICE:Blocks.BLUE_ICE;
                };
                if(ground(level.getBlockState(pos)))m.put(p,pos,edge,hold);
                continue;
            }
            int depth=Math.clamp(Math.round(maxDepth*(1-d*d)+level.random.nextDouble()*.5-.25),1,maxDepth);
            for(int j=0;j<depth;j++,pos=pos.below()){
                if(!ground(level.getBlockState(pos))||!ground(level.getBlockState(pos.below())))break;
                boolean dry=true;
                for(var face:Direction.Plane.HORIZONTAL){
                    var neighbor=pos.relative(face);
                    if(!level.hasChunkAt(neighbor)||!level.getFluidState(neighbor).isEmpty()){dry=false;break;}
                }
                if(!dry||!m.put(p,pos,Blocks.AIR,Math.max(1,hold-j)))break;
            }
        }
        if(radius>1&&m.tiles.size()>before)sound(level,center,"crater_blast");
    }
    static void sound(ServerLevel l,BlockPos pos,String id){
        l.playSound(null,pos,net.minecraft.sounds.SoundEvent.createVariableRangeEvent(
            net.minecraft.resources.ResourceLocation.parse("solrpg:magic."+id)),net.minecraft.sounds.SoundSource.PLAYERS,.7f,1);
    }
    static void raiseStonePillar(ServerPlayer p,Vec3 center,int height,int duration){
        ServerLevel l=p.serverLevel();var m=get(l);
        BlockPos base=BlockPos.containing(center);
        for(int y=0;y<height;y++)for(int dx=-1;dx<=1;dx++)for(int dz=-1;dz<=1;dz++){
            if(Math.abs(dx)==1&&Math.abs(dz)==1&&y>height-2)continue;
            BlockPos pos=base.offset(dx,y,dz);
            BlockState old=l.getBlockState(pos);
            if(old.isAir()||ground(old))m.put(p,pos,y==height-1?Blocks.DEEPSLATE:Blocks.BASALT,duration);
        }
        double topY=base.getY()+height;
        p.teleportTo(base.getX()+0.5,topY,base.getZ()+0.5);
        p.hurtMarked=true;
        l.playSound(null,base,net.minecraft.sounds.SoundEvents.STONE_PLACE,net.minecraft.sounds.SoundSource.PLAYERS,1.2f,0.55f);
    }
    static void fissures(ServerPlayer p,Vec3 c){
        for(int i=0;i<8;i++)for(int j=2;j<=8;j++)
            crater(p,c.add(Math.sin(i*Math.PI/4)*j,0,Math.cos(i*Math.PI/4)*j),.55,1,160,CraterStyle.STONE);
    }
    static void breachWall(ServerPlayer p,Vec3 center,double radius,int restoreTicks){
        ServerLevel l=p.serverLevel();
        var m=get(l);
        int lim=(int)Math.ceil(radius);
        double r2=radius*radius;
        BlockPos base=BlockPos.containing(center);
        for(int dx=-lim;dx<=lim;dx++)for(int dy=-1;dy<=lim;dy++)for(int dz=-lim;dz<=lim;dz++){
            if(dx*dx+dy*dy+dz*dz>r2)continue;
            if(m.tiles.size()>=4096)return;
            BlockPos pos=base.offset(dx,dy,dz);
            if(m.tiles.containsKey(pos)||!l.hasChunkAt(pos)||l.isOutsideBuildHeight(pos)||!l.mayInteract(p,pos)||!p.mayBuild()||!l.getWorldBorder().isWithinBounds(pos))continue;
            BlockState st=l.getBlockState(pos);
            float spd=st.getDestroySpeed(l,pos);
            if(st.isAir()||st.hasBlockEntity()||spd<0||spd>10.0f)continue;
            if(NeoForge.EVENT_BUS.post(new BlockEvent.BreakEvent(l,pos,st,p)).isCanceled())continue;
            if(l.setBlock(pos,Blocks.AIR.defaultBlockState(),2|16|32)){
                m.tiles.put(pos.immutable(),new Tile(st,Blocks.AIR.defaultBlockState(),l.getGameTime()+restoreTicks,p.getUUID()));
                m.setDirty();
            }
        }
    }
    static void wave(ServerPlayer p,Vec3 center,Vec3 direction){
        var l=p.serverLevel();var manager=get(l);
        var side=direction.cross(new Vec3(0,1,0)).normalize();
        for(int i=-8;i<=8;i++)for(int j=-1;j<=1;j++){
            var pos=BlockPos.containing(center.add(side.scale(i)).add(direction.scale(j))).above(2);
            if(!l.hasChunkAt(pos))continue;
            for(int k=0;k<6&&l.getBlockState(pos).isAir();k++)pos=pos.below();
            if(l.getBlockState(pos).is(Blocks.FIRE)&&l.mayInteract(p,pos)&&p.mayBuild()&&
                !NeoForge.EVENT_BUS.post(new BlockEvent.BreakEvent(l,pos,l.getBlockState(pos),p)).isCanceled()){
                l.removeBlock(pos,false);pos=pos.below();
            }
            if(l.dimensionType().ultraWarm()||Math.floorMod(pos.getX()+pos.getZ()*2,5)!=0||
                !ground(l.getBlockState(pos))||!l.getBlockState(pos.above()).isAir())continue;
            boolean basin=true;
            for(Direction d:Direction.values())if(d!=Direction.UP){
                var n=pos.relative(d);
                if(!l.hasChunkAt(n)||!l.getBlockState(n).isFaceSturdy(l,n,d.getOpposite())){basin=false;break;}
            }
            if(basin)manager.put(p,pos,Blocks.WATER,100);
        }
    }
    static void cast(ServerPlayer p,String key,Vec3 center){
        int baseR=switch(key){case "dem_trang"->18;case "nhat_thuc"->18;case "thien_la"->16;case "rung_thuc"->15;case "dia_thanh"->14;
            case "luoi_to","re_neo"->5;case "tru_bazan"->1;default->0;};
        if(baseR==0)return;
        final int r=baseR>1?Math.min(24,(int)Math.round(baseR*SolPlayerMagic.reach(p))):baseR;
        ServerLevel l=p.serverLevel();var m=get(l);
        BlockPos origin=BlockPos.containing(center);
        for(int x=-r;x<=r;x++)for(int z=-r;z<=r;z++){
            int d=x*x+z*z;if(d>r*r)continue;
            BlockPos pos=origin.offset(x,2,z);
            if(!l.hasChunkAt(pos))continue;
            for(int k=0;k<6&&l.getBlockState(pos).isAir();k++)pos=pos.below();
            BlockState atState=l.getBlockState(pos);
            boolean isWater=key.equals("dem_trang")&&water(atState);
            if((!ground(atState)&&!isWater)||(!l.getBlockState(pos.above()).isAir()))continue;
            int seed=Math.floorMod(31*x+17*z+x*z,37);
            switch(key){
                case "dem_trang"->{
                    if(m.put(p,pos,seed<8?Blocks.BLUE_ICE:Blocks.PACKED_ICE,180)&&seed==3&&d>8&&!isWater)
                        for(int j=1;j<=2+d%4&&l.getBlockState(pos.above(j)).isAir();j++)if(!m.put(p,pos.above(j),Blocks.BLUE_ICE,180))break;
                }
                case "nhat_thuc"->m.put(p,pos,Blocks.SCULK,140);
                case "rung_thuc","re_neo"->{
                    if(!m.put(p,pos,Blocks.MOSS_BLOCK,160))continue;
                    if(seed==1&&d>25){
                        for(int j=1;j<=4&&l.getBlockState(pos.above(j)).isAir();j++)if(!m.put(p,pos.above(j),Blocks.OAK_LOG,160))break;
                        for(int i=-1;i<=1;i++)for(int h=-1;h<=1;h++){
                            var leaf=pos.offset(i,5,h);if(l.getBlockState(leaf).isAir())m.put(p,leaf,Blocks.OAK_LEAVES,160);
                        }
                    }else if(seed==6)m.put(p,pos.above(),Blocks.FLOWERING_AZALEA,160);
                }
                case "dia_thanh","tru_bazan"->{
                    if(r==1||d>75&&seed%5!=0){
                        // Vanilla random ticks turn grass under a solid pillar into dirt.
                        if(l.getBlockState(pos).is(Blocks.GRASS_BLOCK)&&!m.put(p,pos,Blocks.BASALT,140))continue;
                        for(int i=1;i<=3&&l.getBlockState(pos.above(i)).isAir();i++)
                            if(!m.put(p,pos.above(i),i==3?Blocks.DEEPSLATE:Blocks.BASALT,140))break;
                    }
                }
                default->{
                    var web=pos.above(1+seed%3);
                    if(seed%4==0&&d>2&&(!key.equals("thien_la")||d>=215)&&l.getBlockState(web).isAir())m.put(p,web,Blocks.COBWEB,100);
                }
            }
        }
        int encased=0;
        for(var e:l.getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().move(center.subtract(p.position())).inflate(r),e->e!=p&&e.distanceToSqr(center)<=r*r)){
            if(key.equals("dem_trang")&&NaturalPowersServer.validTarget(p,e)){
                e.setTicksFrozen(e.getTicksRequiredToFreeze());
                if(e instanceof net.minecraft.world.entity.Mob&&encased++<12)
                    SupernaturalPowersServer.iceCage(p,e.position());
                e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,160,e.getMaxHealth()>120?2:6));
            }
            if((key.equals("rung_thuc")||key.equals("re_neo"))&&p.isAlliedTo(e))e.addEffect(new MobEffectInstance(MobEffects.REGENERATION,160,0));
        }
    }
}