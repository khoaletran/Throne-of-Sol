package sol;

import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.damagesource.DamageTypes;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.entity.player.*;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import sol.magic.SolPlayerMagic;
import static sol.BossReviveRules.*;
import static sol.Conquest.persistent;

/** Virtual deaths keep the player entity, inventory, cooldowns and encounter credit intact. */
public final class BossRevive {
    private static final String KEY="solRevive1";
    private static final int DOWNED=1, WATCH=2;
    private static CompoundTag state(ServerPlayer p){
        var root=persistent(p);
        if(!root.contains(KEY))root.put(KEY,new CompoundTag());
        return root.getCompound(KEY);
    }
    public static boolean busy(ServerPlayer p){
        var root=persistent(p);
        return root.contains(KEY)&&root.getCompound(KEY).getInt("phase")!=0;
    }
    public static boolean rescuing(ServerPlayer p){
        var h=hold(p);
        return h.target!=null&&h.progress>0;
    }
    public static boolean shielded(ServerPlayer p){
        var root=persistent(p);
        return root.contains(KEY)&&root.getCompound(KEY).getInt("shield")>0;
    }
    private static final class Hold {
        int last=-100, progress, turn=-100;
        UUID target;
        boolean sent;
        int assisted;
    }
    private static final Map<ServerPlayer,Hold> inputs=new WeakHashMap<>();
    static void clearState(){inputs.clear();}
    private static Hold hold(ServerPlayer p){return inputs.computeIfAbsent(p,k->new Hold());}
    private static boolean blocked(PlayerInteractEvent e){
        return e.getEntity() instanceof ServerPlayer p&&busy(p);
    }
    static void install(){
        var bus=NeoForge.EVENT_BUS;
        bus.addListener(EventPriority.LOW,(LivingDeathEvent e)->{
            if(!e.isCanceled()&&e.getEntity() instanceof ServerPlayer p&&!e.getSource().is(DamageTypes.GENERIC_KILL)
                &&down(p,e.getSource().is(DamageTypes.FELL_OUT_OF_WORLD)))e.setCanceled(true);
        });
        bus.addListener(EventPriority.HIGHEST,(LivingIncomingDamageEvent e)->{
            if(e.getSource().is(DamageTypes.GENERIC_KILL))return;
            if(e.getSource().getEntity() instanceof ServerPlayer a&&busy(a)
                ||e.getEntity() instanceof ServerPlayer p&&(busy(p)||state(p).getInt("shield")>0&&!e.getSource().is(DamageTypes.FELL_OUT_OF_WORLD)))e.setCanceled(true);
        });
        bus.addListener((LivingDamageEvent.Post e)->{
            if(e.getNewDamage()<=0)return;
            if(e.getEntity() instanceof ServerPlayer p){
                stop(p);
                if(e.getSource().getEntity() instanceof Mob m)recordFight(m,p);
            }else if(e.getEntity() instanceof Mob m&&e.getSource().getEntity() instanceof ServerPlayer p)recordFight(m,p);
        });
        bus.addListener((LivingChangeTargetEvent e)->{
            if(e.getNewAboutToBeSetTarget() instanceof ServerPlayer p&&busy(p))e.setNewAboutToBeSetTarget(null);
        });
        bus.addListener((ItemEntityPickupEvent.Pre e)->{
            if(e.getPlayer() instanceof ServerPlayer p&&busy(p))e.setCanPickup(net.neoforged.neoforge.common.util.TriState.FALSE);
        });
        bus.addListener((PlayerTickEvent.Post e)->{if(e.getEntity() instanceof ServerPlayer p&&p.isAlive())tick(p);});
        bus.addListener((PlayerEvent.PlayerLoggedOutEvent e)->{if(e.getEntity() instanceof ServerPlayer p){stop(p);inputs.remove(p);}});
        bus.addListener(EventPriority.HIGHEST,(AttackEntityEvent e)->{if(e.getEntity() instanceof ServerPlayer p&&busy(p))e.setCanceled(true);});
        bus.addListener(EventPriority.HIGHEST,(PlayerInteractEvent.RightClickBlock e)->{if(blocked(e))e.setCanceled(true);});
        bus.addListener(EventPriority.HIGHEST,(PlayerInteractEvent.LeftClickBlock e)->{if(blocked(e))e.setCanceled(true);});
        bus.addListener(EventPriority.HIGHEST,(PlayerInteractEvent.RightClickItem e)->{if(blocked(e))e.setCanceled(true);});
        bus.addListener(EventPriority.HIGHEST,(PlayerInteractEvent.EntityInteract e)->{if(blocked(e)||e.getTarget() instanceof ServerPlayer q&&busy(q))e.setCanceled(true);});
        bus.addListener(EventPriority.HIGHEST,(PlayerInteractEvent.EntityInteractSpecific e)->{if(blocked(e)||e.getTarget() instanceof ServerPlayer q&&busy(q))e.setCanceled(true);});
    }

    private static boolean external(Mob m){
        return !persistent(m).contains("ritualStep")&&!m.getTags().contains("sol_free_boss")
            &&(m.getTags().contains("sol_chief")||sol.magic.MagicDamage.nativeBoss(m));
    }
    private static void recordFight(Mob m,ServerPlayer p){
        if(external(m))persistent(m).putLong("reviveHit_"+p.getUUID(),m.level().getGameTime()+6000);
    }
    private static Mob encounter(ServerPlayer p){
        return p.serverLevel().getEntitiesOfClass(Mob.class,p.getBoundingBox().inflate(128),
            m->m.isAlive()&&(persistent(m).contains("ritualStep")||m.getTags().contains("sol_free_boss"))
            &&persistent(m).getBoolean("in"+p.getUUID())&&Courts.inside(m,p.position()))
            .stream().min(Comparator.comparingDouble(m->m.distanceToSqr(p))).orElse(null);
    }
    private static Mob fight(ServerPlayer p){
        var d=state(p);
        return d.hasUUID("boss")&&p.serverLevel().getEntity(d.getUUID("boss")) instanceof Mob m?m:null;
    }
    private static boolean matches(ServerPlayer p,ServerPlayer q){
        if(q==null||q==p||p.level()!=q.level()||!SolParty.sameParty(p,q))return false;
        var d=state(p);
        var party=SolParty.partyOf(p.server,p.getUUID());
        if(d.hasUUID("party")&&!party.id.equals(d.getUUID("party")))return false;
        var m=fight(p);
        if(d.hasUUID("boss"))return m!=null&&persistent(m).getBoolean("in"+q.getUUID())&&Courts.inside(m,q.position());
        int i=d.getInt("court")-1;
        if(i>=0)return Courts.inCourt(q,i)&&Courts.enrolled(q,i);
        int j=Ritual.stage(q)/10;
        return !(j>=0&&j<=8&&Courts.inCourt(q,j)&&Courts.enrolled(q,j));
    }
    private static List<ServerPlayer> targets(ServerPlayer p){
        return p.serverLevel().players().stream().filter(q->matches(p,q)&&Threat.active(q)&&!q.hasDisconnected())
            .sorted(Comparator.comparing(ServerPlayer::getUUID)).toList();
    }
    private static void clearScope(CompoundTag d){
        for(String key:List.of("return","party","boss","court","view","phase","left","duration","mode","dim"))d.remove(key);
    }
    private static boolean down(ServerPlayer p,boolean abyss){
        if(busy(p)){p.setHealth(1);return true;}
        if(!Sol.ready(p)||p.isCreative()||p.isSpectator()||p.server.isHardcore()
            ||TrainingGround.sessions.containsKey(p.getUUID())||SolParty.membersOf(p).size()<2)return false;
        var d=state(p);
        var m=encounter(p);
        int i=Ritual.stage(p)/10;
        if(m!=null)d.putUUID("boss",m.getUUID());
        if(i>=0&&i<=8&&Courts.enrolled(p,i)&&Courts.inCourt(p,i))d.putInt("court",i+1);
        var list=targets(p);
        if(list.isEmpty()&&p.serverLevel().players().stream().noneMatch(q->busy(q)&&matches(p,q))){
            clearScope(d);return false;
        }
        Mob healBoss=m;
        if(healBoss==null){
            long nowTick=p.level().getGameTime();
            healBoss=p.serverLevel().getEntitiesOfClass(Mob.class,p.getBoundingBox().inflate(64),
                cand->cand.isAlive()&&external(cand)&&persistent(cand).getLong("reviveHit_"+p.getUUID())>nowTick)
                .stream().min(Comparator.comparingDouble(cand->cand.distanceToSqr(p))).orElse(null);
        }
        if(healBoss!=null&&healBoss.isAlive()&&!list.isEmpty()){
            int partySize=BossCombat.custom(healBoss)
                ?Math.max(list.size()+1,persistent(healBoss).getInt("party19"))
                :Math.max(list.size()+1,SolParty.membersOf(p).size());
            float pct=bossHealFraction(partySize);
            if(pct>0f){
                healBoss.heal(healBoss.getMaxHealth()*pct);
                p.serverLevel().sendParticles(ParticleTypes.SOUL_FIRE_FLAME,
                    healBoss.getX(),healBoss.getY()+healBoss.getBbHeight()*0.5,healBoss.getZ(),22,0.8,0.8,0.8,0.06);
                p.serverLevel().playSound(null,healBoss.blockPosition(),SoundEvents.WITHER_AMBIENT,SoundSource.HOSTILE,0.55f,1.15f);
                var msg=net.minecraft.network.chat.Component.literal("§c☠ "+p.getScoreboardName()+" gục ngã • "+healBoss.getName().getString()+" hồi "+Math.round(pct*100f)+"% máu!");
                p.displayClientMessage(msg,true);
                p.sendSystemMessage(msg);
                for(var q:list)q.sendSystemMessage(msg);
            }
        }
        d.putUUID("party",SolParty.partyOf(p.server,p.getUUID()).id);
        d.putString("dim",p.level().dimension().location().toString());
        d.putInt("mode",p.gameMode.getGameModeForPlayer().getId());
        d.putInt("phase",DOWNED);
        d.putInt("left",DOWN);
        d.remove("shield");
        stop(p);
        sol.magic.BeastPowersServer.ejectPassengersSafe(p, false);
        p.stopRiding();p.stopUsingItem();p.stopFallFlying();p.closeContainer();
        sol.magic.SolMagicNet.interrupt(p);
        p.setHealth(1);p.clearFire();p.fallDistance=0;
        for(var mob:p.serverLevel().getEntitiesOfClass(Mob.class,p.getBoundingBox().inflate(96),mob->mob.getTarget()==p))mob.setTarget(null);
        if(!list.isEmpty()&&abyss)watch(p,list.getFirst());
        else if(!list.isEmpty()){
            p.setPose(Pose.SWIMMING);
            for(var q:list)q.displayClientMessage(net.minecraft.network.chat.Component.translatable("solrpg.revive.alert",p.getScoreboardName()),true);
        }
        return true;
    }
    private static void watch(ServerPlayer p,ServerPlayer q){
        var d=state(p);
        int n=d.getInt("count"),duration=waitTicks(n);
        d.putInt("alive",0);d.putInt("count",count(n));d.putInt("duration",duration);d.putInt("left",duration);
        d.putInt("phase",WATCH);d.putUUID("view",q.getUUID());
        stop(p);p.setPose(Pose.STANDING);
        p.setGameMode(GameType.SPECTATOR);p.setCamera(q);
    }
    private static void stop(ServerPlayer p){
        var h=hold(p);h.target=null;h.progress=0;h.last=-100;
    }
    private static boolean canSave(ServerPlayer p,ServerPlayer q){
        return q!=null&&Threat.active(p)&&state(q).getInt("phase")==DOWNED&&matches(q,p)
            &&p.distanceToSqr(q)<=9&&p.hasLineOfSight(q);
    }
    static void input(ServerPlayer p,String action){
        var d=state(p);var h=hold(p);
        switch(action){
            case "stop" -> stop(p);
            case "give" -> {if(d.getInt("phase")==DOWNED)h.last=p.tickCount;}
            case "prev","next" -> {
                if(d.getInt("phase")!=WATCH||p.tickCount-h.turn<3)return;
                h.turn=p.tickCount;
                var list=targets(p);
                if(list.isEmpty())return;
                int current=list.indexOf(p.getCamera());
                d.putUUID("view",list.get(next(Math.max(0,current),action.equals("next")?1:-1,list.size())).getUUID());
            }
            default -> {
                if(!action.startsWith("save:")||busy(p))return;
                int id;
                try{id=Integer.parseInt(action.substring(5));}catch(NumberFormatException ex){return;}
                if(p.serverLevel().getEntity(id) instanceof ServerPlayer q&&canSave(p,q)){
                    if(!q.getUUID().equals(h.target))stop(p);
                    h.target=q.getUUID();h.last=p.tickCount;
                }
            }
        }
    }

    private static void tick(ServerPlayer p){
        var d=state(p);var h=hold(p);
        int phase=d.getInt("phase");
        if(h.last>=0&&p.tickCount-h.last>6)stop(p);
        if(phase==0){
            if(!h.sent&&h.target==null&&d.isEmpty()&&p.tickCount%4!=0)return;
            if(d.getInt("count")>0){
                int alive=d.getInt("alive")+1;
                if(reset(alive,false))resetCounter(p);
                else d.putInt("alive",alive);
            }
            if(h.target!=null){
                var q=p.server.getPlayerList().getPlayer(h.target);
                if(!canSave(p,q))stop(p);
                else{
                    hold(q).assisted=Math.max(hold(q).assisted,++h.progress);
                    if(h.progress>=SAVE){stand(q,true,false);stop(p);}
                }
            }
            int shield=d.getInt("shield");
            if(shield>0){
                d.putInt("shield",shield-1);
                if(shield%3==0)ring(p,shield);
            }
        }else{
            hold(p).assisted=p.serverLevel().players().stream()
                .filter(q->p.getUUID().equals(hold(q).target)).mapToInt(q->hold(q).progress).max().orElse(0);
            var list=targets(p);
            if(d.getBoolean("return")||list.isEmpty()||!d.getString("dim").equals(p.level().dimension().location().toString())){
                // Decide the wipe for the whole group before the first return makes someone active again.
                if(list.isEmpty()&&d.hasUUID("party")){
                    for(var q:p.serverLevel().players())if(q!=p&&busy(q)&&matches(p,q)&&targets(q).isEmpty())
                        state(q).putBoolean("return",true);
                }
                fallback(p);return;
            }
            p.fallDistance=0;
            p.setHealth(1);p.clearFire();
            int left=d.getInt("left")-1;
            d.putInt("left",left);
            if(phase==DOWNED){
                p.setPose(Pose.SWIMMING);
                p.setSprinting(false);
                if(left<=0||p.getY()<p.level().getMinBuildHeight()-1||(h.last>=0&&++h.progress>=GIVE_UP))
                    watch(p,list.getFirst());
            }else{
                ServerPlayer q=list.stream().filter(a->d.hasUUID("view")&&a.getUUID().equals(d.getUUID("view"))).findFirst().orElse(list.getFirst());
                d.putUUID("view",q.getUUID());
                if(!p.isSpectator())p.setGameMode(GameType.SPECTATOR);
                if(p.getCamera()!=q)p.setCamera(q);
                else if(p.tickCount%10==0)p.connection.send(new net.minecraft.network.protocol.game.ClientboundSetCameraPacket(q));
                if(left<=0){
                    if(!spawnNear(p,q,true))fallback(p);
                    return;
                }
            }
        }
        if(p.tickCount%4==0||phase!=d.getInt("phase"))sync(p);
    }
    private static void ring(ServerPlayer p,int remaining){
        var l=p.serverLevel();
        for(int a=0;a<12;a++){
            double angle=Math.PI*a/6+remaining*.09;
            l.sendParticles(ParticleTypes.WAX_ON,p.getX()+.8*Math.cos(angle),p.getY()+.12,p.getZ()+.8*Math.sin(angle),1,0,.04,0,0);
        }
        if(remaining>43)l.sendParticles(ParticleTypes.END_ROD,p.getX(),p.getY()+1,p.getZ(),12,.18,1.2,.18,.02);
    }
    private static boolean safe(ServerPlayer p,ServerLevel l,BlockPos b){
        if(!l.getWorldBorder().isWithinBounds(b)||!Courts.walkable(l,b)||l.getBlockState(b.below()).is(Blocks.CACTUS))return false;
        return l.noCollision(p,p.getDimensions(Pose.STANDING).makeBoundingBox(Vec3.atBottomCenterOf(b)));
    }
    private static boolean spawnNear(ServerPlayer p,ServerPlayer q,boolean applyDebuff){
        var m=fight(p);var l=q.serverLevel();
        for(int r=1;r<=7;r++)for(int y:new int[]{0,1,-1,2,-2})for(int x=-r;x<=r;x++)for(int z=-r;z<=r;z++){
            if(Math.max(Math.abs(x),Math.abs(z))!=r)continue;
            var b=q.blockPosition().offset(x,y,z);
            if(!safe(p,l,b)||m!=null&&!Courts.inside(m,b.getCenter()))continue;
            restoreMode(p);
            p.teleportTo(l,b.getX()+.5,b.getY(),b.getZ()+.5,Set.of(),q.getYRot(),0);
            stand(p,false,applyDebuff);return true;
        }
        return false;
    }
    private static void restoreMode(ServerPlayer p){
        var d=state(p);
        if(p.getCamera()!=p)p.setCamera(p);
        if(p.isSpectator()&&d.contains("mode"))
            p.setGameMode(d.getInt("mode")==GameType.ADVENTURE.getId()?GameType.ADVENTURE:GameType.SURVIVAL);
        p.setPose(Pose.STANDING);
    }
    private static void stand(ServerPlayer p,boolean rescued,boolean applyDebuff){
        restoreMode(p);
        var d=state(p);
        clearScope(d);stop(p);hold(p).assisted=0;
        d.putInt("shield",SHIELD);
        p.fallDistance=0;p.clearFire();p.setAirSupply(p.getMaxAirSupply());
        p.setHealth(Math.max(1,p.getMaxHealth()*(rescued?.35f:.5f)));
        if(!rescued){
            SolPlayerMagic.addMana(p,SolPlayerMagic.maxMana(p)*.3f-SolPlayerMagic.getMana(p));
            if(Sol.trainingEnabled()){
                var patch=yesman.epicfight.world.capabilities.EpicFightCapabilities.getEntityPatch(p,yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch.class);
                if(patch!=null)patch.setStamina(patch.getMaxStamina()*.5f);
            }
        }
        if(applyDebuff){
            p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,REVIVE_DEBUFF_TICKS,0));
            p.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,REVIVE_DEBUFF_TICKS,0));
        }
        p.serverLevel().playSound(null,p.blockPosition(),SoundEvents.AMETHYST_BLOCK_CHIME,SoundSource.PLAYERS,1.2f,.85f);
        sync(p);
    }
    private static void fallback(ServerPlayer p){
        var d=state(p);
        var m=fight(p);
        boolean arena=d.getInt("court")>0||d.hasUUID("boss");
        restoreMode(p);
        Courts.remember(p);
        if(arena){
            Trial5.death(p);
            if(m!=null&&!m.getTags().contains("sol_free_boss")&&m.isAlive()&&p.serverLevel().players().stream()
                .noneMatch(q->Threat.active(q)&&persistent(m).getBoolean("in"+q.getUUID())&&Courts.inside(m,q.position())))m.discard();
            resetCounter(p);
        }
        if(persistent(p).contains("returnDim6"))Courts.respawn(p);
        else{
            var dest=p.findRespawnPositionAndUseSpawnBlock(true,net.minecraft.world.level.portal.DimensionTransition.DO_NOTHING);
            var at=dest.pos();
            p.teleportTo(dest.newLevel(),at.x,at.y,at.z,Set.of(),dest.yRot(),dest.xRot());
        }
        stand(p,false,false);
    }
    private static void resetCounter(ServerPlayer p){
        var d=state(p);d.remove("count");d.remove("alive");
    }
    static void won(Mob m,ServerLevel l){
        var data=persistent(m);
        if(!data.contains("ritualStep")&&!m.getTags().contains("sol_free_boss")){
            if(!external(m))return;
            for(var p:List.copyOf(l.players())){
                if(data.getLong("reviveHit_"+p.getUUID())<=l.getGameTime())continue;
                resetCounter(p);
                if(busy(p)&&!state(p).hasUUID("boss")){
                    var list=targets(p);
                    if(!list.isEmpty()&&!spawnNear(p,list.getFirst(),false))fallback(p);
                }
            }
            return;
        }
        var participants=l.players().stream().filter(q->data.getBoolean("in"+q.getUUID())).toList();
        for(var p:participants){
            resetCounter(p);
            if(!busy(p)||!state(p).hasUUID("boss")||!m.getUUID().equals(state(p).getUUID("boss")))continue;
            var q=participants.stream().filter(a->Threat.active(a)&&matches(p,a)).findFirst().orElse(null);
            if(q!=null&&spawnNear(p,q,false))continue;
            if(safe(p,l,p.blockPosition()))stand(p,false,false);
            else fallback(p);
        }
    }
    private static void sync(ServerPlayer p){
        var h=hold(p);var d=state(p);
        var members=SolParty.membersOf(p);
        boolean show=busy(p)||members.size()>1;
        if(!show&&!h.sent)return;
        h.sent=show;
        var out=new StringBuilder("@revive|").append(d.getInt("phase")).append('|').append(d.getInt("left"))
            .append('|').append(d.getInt("duration")).append('|').append(h.progress).append('|').append(p.getCamera().getId()).append('|').append(h.assisted);
        for(UUID id:members){
            var q=p.server.getPlayerList().getPlayer(id);
            if(q==p)continue;
            if(q==null){
                out.append("|-1,").append(p.server.getProfileCache().get(id).map(com.mojang.authlib.GameProfile::getName).orElse("...")).append(",-1,0,0,1,0,0");
                continue;
            }
            if(q.level()!=p.level())continue;
            var t=state(q);
            out.append('|').append(q.getId()).append(',').append(q.getGameProfile().getName()).append(',')
                .append(t.getInt("phase")).append(',').append(t.getInt("left")).append(',')
                .append((int)Math.ceil(q.getHealth())).append(',').append((int)Math.ceil(q.getMaxHealth())).append(',')
                .append(t.getInt("shield")).append(',').append((int)p.distanceTo(q)).append(',').append(t.getInt("duration")).append(',').append(hold(q).assisted);
        }
        PacketDistributor.sendToPlayer(p,new Sol.Sync(out.toString()));
    }
}
