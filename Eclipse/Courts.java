package sol;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import static sol.Conquest.persistent;
import static sol.Ritual.*;

final class Courts {
    static final int[] widths={93,73,82,93,84,92,73,88,87};
    static final int[] north={164,163,150,164,163,158,163,172,178};
    static final int[] heights={138,137,91,123,124,136,137,157,176};
    static boolean realm(ServerLevel l,int i){
        return i==8?l.dimension().location().toString().equals("sol:nhat"):Routes.same(l,i);
    }
    static int ground(int i){return i==8?81:Routes.y[i];}
    static int x(int i){return i==7?1600:0;}
    static int inCourtArea(ServerLevel l,double px,double py,double pz){
        if(realm(l,7)&&EarthTree.active()&&Math.abs(px-1600)<=135&&pz>=-194&&pz<=112&&py>=70&&py<=248)return 7;
        for(int i=0;i<=8;i++){
            if(!realm(l,i)||Math.abs(px-x(i))>99||pz<-185||pz>(i==8?86:32))continue;
            int bottom=ground(i)-(i==1||i==6?105:20);
            int top=ground(i)+heights[i]+20;
            if(py>=bottom&&py<=top)return i;
        }
        return -1;
    }
    static boolean isNaturalSpawnType(MobSpawnType t){
        return t==MobSpawnType.NATURAL||t==MobSpawnType.CHUNK_GENERATION
            ||t==MobSpawnType.PATROL||t==MobSpawnType.REINFORCEMENT;
    }
    static boolean isNaturalCourtSpam(Mob m){
        if(!(m instanceof net.minecraft.world.entity.monster.Enemy))return false;
        if(m instanceof SolBossEntity)return false;
        if(m.getTags().contains("sol_trial_guard")||m.getTags().contains("sol_boss_minion")||m.getTags().contains("sol_raider"))return false;
        if(m.isPersistenceRequired()||m.hasCustomName())return false;
        if(m instanceof OwnableEntity own&&own.getOwnerUUID()!=null)return false;
        if(Conquest.index(m)>=0||Threat.chapter(m)>=0)return false;
        if(m.getType().is(net.neoforged.neoforge.common.Tags.EntityTypes.BOSSES))return false;
        if(persistent(m).getInt("solXpSource")<0)return false;
        for(String tag:m.getTags()){
            if(tag.equals("astra_npc")||tag.equals("guide")
                ||tag.startsWith("sol_")||tag.startsWith("cohort")
                ||tag.startsWith("warden")||tag.startsWith("keeper")
                ||tag.startsWith("keyboss"))return false;
        }
        return true;
    }
    static boolean inCourt(ServerPlayer p,int i){
        if(i==7&&realm(p.serverLevel(),7)&&EarthTree.active())
            return Math.abs(p.getX()-1600)<=135&&p.getZ()>=-194&&p.getZ()<=112&&p.getY()>=70&&p.getY()<=248;
        return realm(p.serverLevel(),i)&&Math.abs(p.getX()-x(i))<=99&&p.getZ()>=-185&&p.getZ()<=(i==8?86:32);
    }
    static boolean inside(Mob m,Vec3 v){
        int w=Conquest.index(m);
        var d=persistent(m);
        if(w>=0){
            var c=Sites.anchor(w);
            double a=c!=null?c.getX():d.getDouble("cx"),b=c!=null?c.getZ():d.getDouble("cz");
            double y=c!=null?c.getY():d.getDouble("cy");
            return Math.abs(v.x-a)<=Sites.halfX[w]&&Math.abs(v.z-b)<=Sites.halfZ[w]&&v.y>=y-10&&v.y<=y+Sites.maxH[w]+3;
        }
        int i=Threat.chapter(m);
        if(i<0)return true;
        if(i==7&&BossCombat.custom(m)&&d.getDouble("cy")>=EarthTree.FLOOR)
            return EarthTree.heart(v.x,v.y,v.z);
        int bottom=ground(i)-(i==1||i==6?100:14);
        return Math.abs(v.x-x(i))<=widths[i]&&v.z>=-north[i]&&v.z<=(i==8?76:17)&&v.y>=bottom&&v.y<=bottom+heights[i]+14;
    }
    static void confine(Mob m,ServerLevel l){
        if(!m.isAlive())return;
        var d=persistent(m);
        if(Conquest.index(m)>=0&&!d.contains("cx"))Conquest.keeper(l,m);
        if(Threat.chapter(m)>=0&&m.getTarget()!=null&&m.getTarget() instanceof ServerPlayer target&&!d.getBoolean("in"+target.getUUID()))m.setTarget(null);
        if(!d.contains("home6"))d.putLong("home6",m.blockPosition().asLong());
        if(m.getTarget()!=null&&!inside(m,m.getTarget().position())){
            m.setTarget(null);m.getNavigation().stop();
        }
        if(inside(m,m.position())){
            if(m.onGround()&&m.tickCount%5==0&&l.noCollision(m,m.getBoundingBox()))d.putLong("safe6",m.blockPosition().asLong());
            return;
        }
        var b=BlockPos.of(d.getLong(d.contains("safe6")?"safe6":"home6"));
        if(!inside(m,Vec3.atBottomCenterOf(b))||!l.noCollision(m,m.getDimensions(m.getPose()).makeBoundingBox(Vec3.atBottomCenterOf(b))))
            b=BlockPos.of(d.getLong("home6"));
        m.getNavigation().stop();m.setDeltaMovement(Vec3.ZERO);m.fallDistance=0;
        m.teleportTo(b.getX()+.5,b.getY(),b.getZ()+.5);
    }
    static boolean reserved(ServerLevel l,BlockPos q){
        if(Mechanisms.reserved(l,q))return true;
        for(int i=0;i<=8;i++)if(realm(l,i)){
            int dx=Math.abs(q.getX()-x(i)),z=q.getZ(),dy=q.getY()-ground(i);
            if(dx<4&&Math.abs(z+(i==8?90:107))<=3&&dy>=(i==1||i==6?-91:0)&&dy<=(i==1||i==6?-85:5))return true;
            if(i==8)return dx<=6&&z>=54&&z<=59&&dy>=0&&dy<5;
            return dx<=13&&z>=-64&&z<=-58&&dy>=0&&dy<5;
        }
        return false;
    }
    static boolean enrolled(ServerPlayer p,int i){
        int s=stage(p);
        return p.getTags().contains("court6_"+i)&&(i==8?s==80:s==i*10+8||s==i*10+9);
    }
    static boolean survivor(ServerPlayer p,int i){
        return p.serverLevel().players().stream().anyMatch(q->q!=p&&Threat.active(q)&&inCourt(q,i)&&!q.getTags().contains("return6"));
    }
    private static boolean installed;
    static void install(){
        if(installed)return;
        installed=true;
        var bus=NeoForge.EVENT_BUS;
        bus.addListener((PlayerEvent.Clone e)->{
            if(!e.isWasDeath()||!(e.getOriginal() instanceof ServerPlayer old)||!(e.getEntity() instanceof ServerPlayer p))return;
            var data=persistent(old);
            for(String key:data.getAllKeys())if(key.startsWith("solArchive2_")||key.startsWith("solPuzzle")||key.startsWith("solRaider")||key.equals("mould")||key.startsWith("newDepth")||key.startsWith("vaultProof")||key.equals("solar5")||key.equals(Trial5.key(8)))
                persistent(p).put(key,data.get(key).copy());
            for(String tag:old.getTags())if(tag.startsWith("sol_clear")||tag.matches("seal[0-8]"))p.addTag(tag);
            if(!data.contains("returnDim6"))return;
            for(String tag:old.getTags())if(tag.startsWith("court6_")||tag.startsWith("rite_p")||tag.matches("seal[0-8]"))p.addTag(tag);
            for(String k:List.of("returnDim6","returnPos6","solar5","sunIndex",Trial5.key(8),Trial5.key(8)+"seed"))
                if(data.contains(k))persistent(p).put(k,data.get(k).copy());
            p.addTag("return6");
        });
        bus.addListener((PlayerEvent.PlayerRespawnEvent e)->{
            if(e.getEntity() instanceof ServerPlayer p&&p.getTags().contains("return6"))
                p.server.execute(()->respawn(p));
        });
        bus.addListener((net.neoforged.neoforge.event.entity.living.MobSpawnEvent.PositionCheck e)->{
            if(e.getLevel() instanceof ServerLevel sl&&isNaturalSpawnType(e.getSpawnType())
                &&e.getEntity() instanceof net.minecraft.world.entity.monster.Enemy
                &&inCourtArea(sl,e.getX(),e.getY(),e.getZ())>=0)
                e.setResult(net.neoforged.neoforge.event.entity.living.MobSpawnEvent.PositionCheck.Result.FAIL);
        });
        bus.addListener((net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent e)->{
            if(e.getLevel() instanceof ServerLevel sl&&isNaturalSpawnType(e.getSpawnType())
                &&isNaturalCourtSpam(e.getEntity())
                &&inCourtArea(sl,e.getX(),e.getY(),e.getZ())>=0)
                e.setSpawnCancelled(true);
        });
    }
    static void remember(ServerPlayer p){
        if(p.isCreative()||p.isSpectator()||p.server.isHardcore())return;
        int s=stage(p),i=s/10;
        if(i<0||i>8)return;
        var l=p.serverLevel();
        boolean main=(s==80||s%10>=5)&&inCourt(p,i);
        var shrine=i<8?Sites.anchor(i):null;
        if(!main&&!(s%10==3&&l.dimension()==Level.OVERWORLD&&shrine!=null&&shrine.closerThan(p.blockPosition(),90)))return;
        BlockPos origin=main?(i==8?new BlockPos(8,81,66):Routes.temple(i)):shrine;
        BlockPos b=WaystonesCompat.nearest(p.server,l,origin,main?18:86);
        persistent(p).putString("returnDim6",l.dimension().location().toString());
        persistent(p).putLong("returnPos6",b.asLong());
    }
    static void respawn(ServerPlayer p){
        var d=persistent(p);
        p.removeTag("return6");
        String key=d.getString("returnDim6");
        var b=BlockPos.of(d.getLong("returnPos6"));
        d.remove("returnDim6");d.remove("returnPos6");
        for(var l:p.server.getAllLevels())if(l.dimension().location().toString().equals(key)){
            for(int r=1;r<=6;r++)for(int dy:new int[]{0,1,-1,2,-2})for(int a=-r;a<=r;a++)for(int z=-r;z<=r;z++){
                if(Math.max(Math.abs(a),Math.abs(z))!=r)continue;
                var q=b.offset(a,dy,z);
                if(!l.getWorldBorder().isWithinBounds(q)||!l.getBlockState(q.below()).isFaceSturdy(l,q.below(),Direction.UP)
                    ||!l.isEmptyBlock(q)||!l.isEmptyBlock(q.above()))continue;
                var floor=l.getBlockState(q.below());
                if(floor.is(Blocks.MAGMA_BLOCK)||floor.is(Blocks.CAMPFIRE)||floor.is(Blocks.SOUL_CAMPFIRE)||floor.is(Blocks.CACTUS))continue;
                if(!l.noCollision(p,p.getDimensions(p.getPose()).makeBoundingBox(Vec3.atBottomCenterOf(q))))continue;
                p.teleportTo(l,q.getX()+.5,q.getY(),q.getZ()+.5,Set.of(),180f,0f);p.fallDistance=0;return;
            }
        }
    }
    static boolean walkable(ServerLevel l,BlockPos b){
        if(!l.hasChunkAt(b)||!l.isEmptyBlock(b)||!l.isEmptyBlock(b.above()))return false;
        var floor=l.getBlockState(b.below());
        return floor.getFluidState().isEmpty()&&floor.isFaceSturdy(l,b.below(),Direction.UP)
            &&!floor.is(Blocks.MAGMA_BLOCK)&&!floor.is(Blocks.CAMPFIRE)&&!floor.is(Blocks.SOUL_CAMPFIRE);
    }
    static void tick(ServerPlayer p,int i,int s){
        if(!inCourt(p,i))return;
        if(p.tickCount%40==0){
            var sl=p.serverLevel();
            var box=p.getBoundingBox().inflate(64,32,64);
            for(Mob m:sl.getEntitiesOfClass(Mob.class,box,
                    mob->mob.isAlive()&&isNaturalCourtSpam(mob)
                        &&inCourtArea(sl,mob.getX(),mob.getY(),mob.getZ())>=0)){
                m.discard();
            }
        }
        if(i==8&&p.tickCount%100==0&&p.getZ()>28&&WaystonesCompat.loaded())Routes.pavilion(p.serverLevel(),new BlockPos(8,81,66),"Cổng • Mặt Trời");
        if(i!=8&&s%10<8)return;
        p.addTag("court6_"+i);
    }
}
