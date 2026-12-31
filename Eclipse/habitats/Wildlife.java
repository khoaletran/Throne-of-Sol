package solhab;

import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.animal.Fox;
import net.minecraft.world.entity.monster.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import static solhab.Habitats.*;

final class Wildlife {
    // One draw per encounter. Rare entries replace a common draw of the same temperament.
    static final String[][] quiet={
        {"armadillo","rabbit","mowziesmobs:grottol"},
        {"mowziesmobs:lantern","rabbit","aether:aerbunny"},
        {"armadillo","rabbit","mowziesmobs:grottol"},
        {"aether:sheepuff","goat","iceandfire:hippogryph"},
        {"aether:moa","aether:aerbunny","aether:aerwhale"},
        {"goat","fox","aether:sheepuff"},
        {"turtle","frog","mowziesmobs:lantern"},
        {"bee","rabbit","iceandfire:pixie"},{"rabbit","rabbit","rabbit"}
    };
    static final String[][] defensive={
        {"armadillo","goat"},{"pig","frog"},{"armadillo","rabbit"},{"goat","sheep"},
        {"sheep","rabbit"},{"fox","goat"},{"turtle","frog"},{"pig","sheep"},{"goat","sheep"}
    };
    static final String[][] enemies={
        {"magma_cube","cataclysm:ignited_berserker"},{"cave_spider","silverfish"},
        {"husk","cataclysm:koboleton"},{"breeze","aether:zephyr"},
        {"cataclysm:the_watcher","endermite"},{"stray","skeleton"},
        {"drowned","cataclysm:deepling"},{"zombie","mowziesmobs:foliaath"},{"wither_skeleton","blaze"}
    };
    static final String[] regional={"Bọ giáp quặng","Hộ vệ đồng","Thú đá đỏ","Thú sừng sét","Thú vành kính","Thú lông tuyết","Thú giáp triều","Thú rễ","Thú nhật thực"};
    static boolean player(ServerPlayer p){return p.isAlive()&&!p.isSpectator()&&!p.isCreative();}
    static boolean inside(BlockPos b,int x,int z,int r){return Math.abs(b.getX()-x)<=r&&Math.abs(b.getZ()-z)<=r;}
    static boolean refuge(ServerLevel l,int i,BlockPos b,boolean guard){
        if(i<0)return true;
        if(gallery(l)>=0)return false;
        if(inside(b,ox(i),-107,guard?30:80)||inside(b,ox(i),7,guard?13:45))return true;
        String k="#tr"+i;
        if(score(l,k+"built")==1&&inside(b,score(l,k+"x"),score(l,k+"z"),40))return true;
        if(i==7&&inside(b,0,0,130))return true;
        var board=l.getServer().getScoreboard();
        var xo=board.getObjective("landX"+i);var zo=board.getObjective("landZ"+i);
        for(var p:l.players())if(xo!=null&&zo!=null&&p.getTags().contains("trLand"+i)){
            var x=board.getPlayerScoreInfo(p,xo);var z=board.getPlayerScoreInfo(p,zo);
            if(x!=null&&z!=null&&inside(b,x.value(),z.value(),32))return true;
        }
        return false;
    }
    static void install(){
        var bus=NeoForge.EVENT_BUS;
        bus.addListener(Wildlife::hurt);
        bus.addListener(Wildlife::tickMob);
        bus.addListener((LivingChangeTargetEvent e)->{
            if(!(e.getEntity() instanceof Mob m)||!m.getTags().contains("solhab")||!(m.level() instanceof ServerLevel l))return;
            var t=e.getNewAboutToBeSetTarget();
            if(t==null)return;
            if(!(t instanceof ServerPlayer p)||!player(p)||!m.getTags().contains("solhab_enemy")||
                refuge(l,planet(l),p.blockPosition(),m.getTags().contains("solhab_guard")))
                e.setNewAboutToBeSetTarget(null);
        });
    }
    static void hurt(LivingDamageEvent.Post e){
        if(!(e.getEntity() instanceof Mob m)||!m.getTags().contains("solhab_defensive")||
            !(e.getSource().getEntity() instanceof ServerPlayer p)||!player(p)||e.getNewDamage()<=0)return;
        Entity direct=e.getSource().getDirectEntity();
        if(direct!=p&&!(direct instanceof net.minecraft.world.entity.projectile.Projectile))return;
        var d=data(m);d.putUUID("attacker",p.getUUID());d.putLong("until",m.level().getGameTime()+200);
    }
    static void tickMob(EntityTickEvent.Post e){
        if(!(e.getEntity() instanceof Mob m)||!m.getTags().contains("solhab")||
            !(m.level() instanceof ServerLevel l)||m.tickCount%10!=0)return;
        if(m instanceof OwnableEntity o&&o.getOwnerUUID()!=null||m.isLeashed()||m.isVehicle()){
            m.removeTag("solhab");m.removeTag("solhab_defensive");return;
        }
        int i=planet(l);if(i<0)return;
        boolean guard=m.getTags().contains("solhab_guard");
        var d=data(m);BlockPos home=BlockPos.of(d.getLong("home"));
        long now=l.getGameTime();
        if(guard&&gallery(l)>=0&&d.getInt("run5")!=score(l,"#run5_"+i)){m.discard();return;}
        if(!guard&&!m.isPersistenceRequired()&&now>d.getLong("expires")&&l.getNearestPlayer(m,48)==null){m.discard();return;}
        if(m.getTags().contains("solhab_defensive")){
            if(!d.hasUUID("attacker"))return;
            var target=l.getPlayerByUUID(d.getUUID("attacker"));
            if(!(target instanceof ServerPlayer p)||!player(p)||now>=d.getLong("until")||
                m.distanceToSqr(p)>576||refuge(l,i,p.blockPosition(),false)||l.getDifficulty()==Difficulty.PEACEFUL){
                d.remove("attacker");m.getNavigation().moveTo(home.getX()+.5,home.getY(),home.getZ()+.5,1.05);return;
            }
            m.getNavigation().moveTo(p,1.3);
            if(m.distanceToSqr(p)<4&&now>=d.getLong("strike")&&m.hasLineOfSight(p)){
                d.putLong("strike",now+30);p.hurt(m.damageSources().mobAttack(m),2f+i*.35f);
            }
        }else if(m.getTags().contains("solhab_enemy")){
            int limit=guard?30:28;
            if(!m.blockPosition().closerThan(home,limit)||refuge(l,i,m.blockPosition(),guard)||
               m.getTarget() instanceof ServerPlayer t&&(refuge(l,i,t.blockPosition(),guard)||!t.blockPosition().closerThan(home,limit))){
                m.setTarget(null);m.getNavigation().moveTo(home.getX()+.5,home.getY(),home.getZ()+.5,1.1);
            }else if(m.getTarget()==null&&l.getNearestPlayer(m,guard?12:15) instanceof ServerPlayer p&&player(p)&&m.hasLineOfSight(p)){
                m.setTarget(p);
            }
        }
    }
    static boolean spawn(ServerLevel l,int i,BlockPos p,String id,int kind,boolean guard){
        return spawn(l,i,p,id,kind,guard,0);
    }
    static boolean spawn(ServerLevel l,int i,BlockPos p,String id,int kind,boolean guard,int rank){
        var type=BuiltInRegistries.ENTITY_TYPE.getOptional(ResourceLocation.parse(id)).orElse(null);
        if(type==null||!(type.create(l) instanceof Mob m))return false;
        m.moveTo(p.getX()+.5,p.getY(),p.getZ()+.5,l.random.nextFloat()*360,0);
        if(!l.noCollision(m)||!l.getEntities(m,m.getBoundingBox(),Entity::isAlive).isEmpty())return false;
        m.finalizeSpawn(l,l.getCurrentDifficultyAt(p),MobSpawnType.EVENT,null);
        if(m instanceof Slime s)s.setSize(2,true);
        if(m instanceof Fox f&&i==5)f.setVariant(Fox.Type.SNOW);
        if(!l.noCollision(m))return false;
        m.addTag("solhab");m.addTag("solhab_"+new String[]{"quiet","defensive","enemy"}[kind]);
        var d=data(m);d.putLong("home",p.asLong());d.putLong("expires",l.getGameTime()+3600);
        if(guard){d.putInt("run5",score(l,"#run5_"+i));m.addTag("solhab_guard");m.setPersistenceRequired();m.restrictTo(p,30);}
        if(kind==1){
            m.setCustomName(net.minecraft.network.chat.Component.literal(regional[i]));
            m.setCustomNameVisible(false);
        }
        if(kind==2&&(m instanceof AbstractSkeleton||m instanceof Zombie)){
            m.setItemSlot(EquipmentSlot.HEAD,new ItemStack(Items.LEATHER_HELMET));
            m.setDropChance(EquipmentSlot.HEAD,0);
        }
        if(rank>0){
            var hp=m.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH);
            if(hp!=null){hp.setBaseValue(Math.max(rank==2?85:36,hp.getBaseValue()*(rank==2?4:2)));m.setHealth(m.getMaxHealth());}
            m.addTag(rank==2?"solhab_chief":"solhab_elite");
            m.setCustomName(net.minecraft.network.chat.Component.literal((rank==2?"§6Thủ lĩnh • ":"§cTinh anh • ")+m.getName().getString()));
            m.setCustomNameVisible(true);
        }
        return l.addFreshEntity(m);
    }
    static boolean conflict(Entity e){
        var t=e.getTags();
        return t.contains("sol_sealed")||t.contains("sol_trial")||t.contains("sol_keeper")||t.contains("sol_force")||
            t.contains("sol_raider")||t.contains("sol_trainer")||t.contains("tr_citizen");
    }
    static void resident(ServerLevel l,BlockPos center,int i,int type){
        String[] species={"armadillo","rabbit","rabbit","sheep","rabbit","fox","frog","rabbit"};
        for(int z:new int[]{2,-2,1,-1,0}){
            var at=center.offset(0,0,z);
            if(Treasure.stand(l,at)&&spawn(l,i,at,species[i],0,false)){
                for(var m:l.getEntitiesOfClass(Mob.class,new AABB(at),e->e.getTags().contains("solhab_quiet")&&data(e).getLong("home")==at.asLong())){
                    m.setPersistenceRequired();m.restrictTo(center,5);m.addTag("solhab_resident");
                }
                return;
            }
        }
    }
    static void watch(ServerLevel l,int i,ServerPlayer p){
        for(Marker a:l.getEntitiesOfClass(Marker.class,p.getBoundingBox().inflate(16),m->m.getTags().contains("solhab_watch")||m.getTags().contains("solhab_v4"))){
            boolean guard=a.getTags().contains("solhab_watch");
            if(guard&&l.getDifficulty()==Difficulty.PEACEFUL)continue;
            BlockPos b=a.blockPosition();
            var block=l.getBlockState(b);
            if(!block.is(Blocks.CHEST)&&!BuiltInRegistries.BLOCK.getKey(block.getBlock()).toString().equals("lootr:lootr_chest")){a.discard();continue;}
            if(refuge(l,i,p.blockPosition(),true)||p.distanceToSqr(a)>256||
               !l.getEntities(a,a.getBoundingBox().inflate(24),Wildlife::conflict).isEmpty())continue;
            int kind=guard?2:a.getTags().contains("solhab_defensive")?1:0;
            String species=(guard?enemies:kind==1?defensive:quiet)[i][0];
            boolean repeat=guard&&gallery(l)>=0;
            var state=data(a);
            if(repeat){
                int epoch=score(l,"#run5_"+i);
                if(!state.contains("initial5"))state.putInt("initial5",state.getInt("count"));
                if(epoch!=state.getInt("run5")){
                    state.putInt("count",state.getInt("initial5"));
                    state.putInt("run5",epoch);
                }
                if(state.getInt("count")==0)continue;
                if(l.getEntitiesOfClass(Mob.class,new AABB(b).inflate(16),u->u.getTags().contains("solhab_guard")).size()>=10)continue;
            }
            int count=data(a).contains("count")?data(a).getInt("count"):guard?4:1;
            for(int n=0;n<40&&count>0;n++){
                var q=b.offset(l.random.nextInt(9)-4,0,l.random.nextInt(9)-4);
                if(Treasure.stand(l,q)&&q.distSqr(p.blockPosition())>=9&&!refuge(l,i,q,true)&&
                   spawn(l,i,q,species,kind,guard,data(a).getInt("rank")))count--;
            }
            data(a).putInt("count",count);if(count==0&&!repeat)a.discard();
        }
    }
    static boolean spawnWithFallback(ServerLevel l,int i,BlockPos p,String id,String fallbackId,int kind,boolean guard,int rank){
        if(spawn(l,i,p,id,kind,guard,rank))return true;
        if(fallbackId!=null&&!fallbackId.equals(id))return spawn(l,i,p,fallbackId,kind,guard,rank);
        return false;
    }
    static void tick(MinecraftServer s){
        if(s.getTickCount()%20!=0)return;
        for(ServerPlayer p:s.getPlayerList().getPlayers()){
            if(!player(p)||!p.getTags().contains("sol_started"))continue;
            var l=p.serverLevel();int i=planet(l);if(i<0)continue;
            watch(l,i,p);
            if(i==8||gallery(l)>=0||s.getTickCount()%WildlifeRules.TICK_INTERVAL!=0)continue;
            var mobs=l.getEntitiesOfClass(Mob.class,p.getBoundingBox().inflate(WildlifeRules.ENEMY_RADIUS),m->m.getTags().contains("solhab"));
            int enemyCount=0,passiveCount=0;
            for(var m:mobs){
                if(m.getTags().contains("solhab_enemy"))enemyCount++;
                else passiveCount++;
            }
            boolean night=l.isNight();
            int nearbyPlayers=(int)l.players().stream().filter(q->player(q)&&q.distanceToSqr(p)<=64*64).count();
            int enemyCap=WildlifeRules.enemyCap(night,nearbyPlayers);
            boolean canEnemy=l.getDifficulty()!=Difficulty.PEACEFUL&&enemyCount<enemyCap;
            boolean canPassive=passiveCount<WildlifeRules.PASSIVE_CAP;
            if(!canEnemy&&!canPassive)continue;
            int kind;
            if(canEnemy&&canPassive){
                int roll=l.random.nextInt(100);
                kind=roll<WildlifeRules.enemyRollPct(night)?2:(l.random.nextInt(10)<6?0:1);
            }else{
                kind=canEnemy?2:(l.random.nextInt(10)<6?0:1);
            }
            for(int a=0;a<10;a++){
                double t=l.random.nextDouble()*Math.PI*2;
                int r=WildlifeRules.MIN_DIST+l.random.nextInt(WildlifeRules.MAX_DIST-WildlifeRules.MIN_DIST+1);
                var q=p.blockPosition().offset((int)(r*Math.cos(t)),0,(int)(r*Math.sin(t)));
                if(!l.hasChunkAt(q)||refuge(l,i,q,false))continue;
                q=l.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,q);
                if(Math.abs(q.getY()-p.getY())>35||q.getY()<l.getMinBuildHeight()+3||l.getNearestPlayer(q.getX(),q.getY(),q.getZ(),18,false)!=null||
                    !l.getEntities(p,new AABB(q).inflate(28),Wildlife::conflict).isEmpty())continue;
                String id;
                String fallback=null;
                if(i<=1&&l.getFluidState(q.below()).is(FluidTags.LAVA)&&l.getFluidState(q.below(3)).is(FluidTags.LAVA)){
                    if(kind!=0)continue;
                    id=l.random.nextBoolean()?"netherdepthsupgrade:obsidianfish":"netherdepthsupgrade:magmacubefish";q=q.below(2);
                }else if(l.getFluidState(q.below()).is(FluidTags.WATER)&&l.getFluidState(q.below(3)).is(FluidTags.WATER)){
                    if(i!=6&&i!=5||kind==1)continue;
                    id=kind==2?"drowned":i==5?"salmon":l.random.nextBoolean()?"glow_squid":"iceandfire:hippocampus";q=q.below(2);
                }else{
                    if(!Treasure.stand(l,q)||!l.canSeeSky(q)||l.getBlockEntity(q.below())!=null)continue;
                    if(kind==2){
                        int support=0;for(Direction d:Direction.Plane.HORIZONTAL)if(Treasure.stand(l,q.relative(d)))support++;
                        if(support<WildlifeRules.MIN_SUPPORT_BLOCKS)continue;
                        String biomeId=l.getBiome(q).unwrapKey().map(k->k.location().toString()).orElse("");
                        String[] pool=WildlifeRules.planetEnemies(i,biomeId);
                        fallback=pool[0];
                        id=pool[l.random.nextInt(pool.length)];
                    }else{
                        id=kind==0?quiet[i][l.random.nextInt(8)==0?2:l.random.nextInt(2)]:defensive[i][l.random.nextInt(2)];
                        fallback=kind==0?quiet[i][0]:defensive[i][0];
                    }
                    int lift=WildlifeRules.aerialLift(id);
                    if(lift>0)q=q.above(lift);
                }
                if(kind==2){
                    int pack=WildlifeRules.packSize(l.random.nextInt(100),enemyCap-enemyCount);
                    int spawned=0;
                    boolean eliteRolled=l.random.nextInt(100)<WildlifeRules.ELITE_CHANCE_PCT;
                    for(int k=0;k<pack;k++){
                        BlockPos spot=k==0?q:q.offset(l.random.nextInt(7)-3,0,l.random.nextInt(7)-3);
                        if(k>0){
                            spot=l.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,spot);
                            if(!Treasure.stand(l,spot)||refuge(l,i,spot,false))continue;
                        }
                        int rank=(k==0&&eliteRolled)?1:0;
                        if(spawnWithFallback(l,i,spot,id,fallback,2,false,rank))spawned++;
                    }
                    if(spawned>0)break;
                }else if(spawnWithFallback(l,i,q,id,fallback,kind,false,0)){
                    break;
                }
            }
        }
    }
}
