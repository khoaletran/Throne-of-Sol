package sol;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.world.BossEvent;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.network.PacketDistributor;
import static sol.Conquest.persistent;
import static sol.BossArt.*;

/** New encounters own their entire attack clock. Existing third-party encounters finish unchanged. */
final class BossCombat {
    static final String[] guards="mercury_door_keeper venus_breath_counter mars_war_boar jupiter_cyclops saturn_ember_guard uranus_dawnless_stag neptune_black_tide_guard earth_root_guard".split(" ");
    static final String[] kings="mercurios vespera ares_varkhan jovian kronar ourion nereion gaia sol_aureon".split(" ");
    static final String[] titles={"Mercurios","Vespera","Ares Varkhan","Jovian","Kronar","Ourion","Nereion","Gaia","Sol-Aureon"};
    static String minor(int i){return switch(i){case 4->"anulus";case 7->"typhon";case 8->"aethon";default->null;};}
    static String model(ServerPlayer p,int i,boolean guard){
        return guard?guards[i]:minor(i)!=null&&!p.getTags().contains("seal"+i)?minor(i):kings[i];
    }
    static boolean custom(Entity m){return m.getTags().contains("sol_ritual_v2");}
    static BlockPos center(ServerPlayer p,int i,boolean guard){
        if(guard)return Sites.anchor(i);
        var l=p.serverLevel();
        var box=new AABB(Courts.x(i)-10,l.getMinBuildHeight(),-155,Courts.x(i)+11,l.getMaxBuildHeight(),-65);
        var marks=l.getEntitiesOfClass(Marker.class,box,a->a.getTags().contains("court"+i));
        return marks.isEmpty()?null:marks.getFirst().blockPosition();
    }
    static boolean occupied(ServerLevel l,BlockPos c,int i,boolean guard){
        return !l.getEntitiesOfClass(Mob.class,new AABB(c).inflate(100),m->m.isAlive()&&
                (guard?Conquest.index(m)==i:Threat.chapter(m)==i)).isEmpty();
    }
    static void summon(ServerPlayer p,int i,boolean guard){
        summon(p,i,guard,false,null);
    }
    static void summon(ServerPlayer p,int i,boolean guard,boolean rematch){
        summon(p,i,guard,rematch,null);
    }
    static void summon(ServerPlayer p,int i,boolean guard,boolean rematch,BlockPos circleCenter){
        var l=p.serverLevel();var c=center(p,i,guard);
        if(c==null || !c.closerThan(p.blockPosition(),guard?64:68))return;
        if(occupied(l,c,i,guard)){Ritual.say(p,"Trận đấu đang diễn ra.");return;}
        String id=rematch&&!guard?kings[i]:model(p,i,guard);
        boolean mini=!rematch&&id.equals(minor(i));
        String title=guard?Conquest.titles[i]:mini?Character.toUpperCase(id.charAt(0))+id.substring(1):titles[i];
        // Dedicated boss entity so Husk/Zombie models and sounds never leak.
        var m=SolBossEntity.named(id).create(l);
        if(m==null)return;
        m.setModel(id);m.setYawLock(0f);m.setNoAi(true);m.setPersistenceRequired();m.setCustomName(Component.literal(title));
        double base=guard?1.85:mini?2.5:3.2;
        int count=0;
        for(var q:l.players()){
            if(!guard&&i==7&&EarthTree.active()&&!EarthTree.heart(q.getX(),q.getY(),q.getZ()))continue;
            if(!Threat.active(q))continue;
            if(rematch&&circleCenter!=null){
                if(q==p||Ritual.inWhiteCircle(q,circleCenter))count++;
                continue;
            }
            if(!q.blockPosition().closerThan(c,64))continue;
            if(!rematch&&Ritual.stage(q)!=Ritual.stage(p))continue;
            if(rematch? (guard||Courts.inCourt(q,i)) : (guard?q.getTags().contains("sol_clear"+i):
                Courts.inCourt(q,i)&&BossRites.unlocked(q,i)&&model(q,i,false).equals(id)))count++;
        }
        count=Math.max(1,count);
        double desired=BossPattern.body(base,count);
        boolean placed=false;
        // Try alternate floor positions before reducing size in a low or crowded room.
        placement: for(double fit:new double[]{1,.88,.75,.6,.45,0}){
            m.getAttribute(Attributes.SCALE).setBaseValue(Math.max(base,desired*fit));
            m.refreshDimensions();
            for(int r=0;r<=9;r++)for(int a=0;a<(r==0?1:8);a++)for(int dy:new int[]{0,1,-1,2}){
                var b=c.offset((int)Math.round(r*Math.sin(a*Math.PI/4)),dy,(int)Math.round(r*Math.cos(a*Math.PI/4)));
                if(l.getBlockState(b.below()).getCollisionShape(l,b.below()).isEmpty())continue;
                m.moveTo(b.getX()+.5,b.getY(),b.getZ()+.5,0,0);
                if(l.noCollision(m)){placed=true;break placement;}
            }
        }
        if(!placed){
            // Fallback so summon never silently fails in tight/crowded shrine interiors.
            m.getAttribute(Attributes.SCALE).setBaseValue(base);
            m.refreshDimensions();
            BlockPos fallback=c.above();
            if(l.getBlockState(fallback).isSuffocating(l,fallback))fallback=p.blockPosition();
            m.moveTo(fallback.getX()+.5,fallback.getY(),fallback.getZ()+.5,0,0);
        }
        m.addTag("sol_ritual_v2");m.addTag((guard?"warden":mini?"keyboss":"keeper")+i);
        if(guard)m.addTag("sol_keeper");
        vitality(m,id,1);
        m.setHealth(m.getMaxHealth());
        var d=persistent(m);
        d.putBoolean("rematch",rematch);
        if(rematch&&circleCenter!=null){
            d.putLong("rematchCircle",circleCenter.asLong());
            d.putUUID("rematchSummoner",p.getUUID());
        }
        double rawBase=BossPattern.reachScale(m.getScale(),base);
        d.putDouble("baseRange",rawBase);
        d.putDouble("rangeV11",BossPattern.combatReach(m.getScale(),base,kingIndex(id)>=0));
        d.putString("art",id);d.putDouble("cx",c.getX()+.5);d.putDouble("cy",c.getY());d.putDouble("cz",c.getZ()+.5);
        d.putLong("next",l.getGameTime()+42);
        if(!rematch&&!mini&&!guard&&minor(i)==null)for(var q:l.players())
            if(Ritual.stage(q)==Ritual.stage(p)&&Courts.inCourt(q,i)&&BossRites.unlocked(q,i))q.addTag("seal"+i);
        l.addFreshEntity(m);
        BossSounds.playOpen(l,m,id);
        if(!guard){
            String bossKey=mini?"guard"+i:"lord"+i;
            sayBoss(l,m,"solrpg.boss.say."+bossKey+".open",net.minecraft.ChatFormatting.GOLD);
        }
    }
    static void sayBoss(ServerLevel l,Mob m,String key,net.minecraft.ChatFormatting color){
        var line=Component.translatable(key).withStyle(color);
        for(var q:l.players())if(q.distanceToSqr(m)<=4096)BossRites.bannerTr(q,Component.empty(),line);
    }
    static boolean isMinor(String id){
        return "anulus".equals(id)||"typhon".equals(id)||"aethon".equals(id);
    }
    static int kingIndex(String id){
        for(int k=0;k<kings.length;k++)if(kings[k].equals(id))return k;
        return -1;
    }
    // Preserve the literal display name for clients without the campaign HUD.
    static Component caption(Mob m,String id,String skill){
        return m.getName().copy().withStyle(style->style.withInsertion("solboss|"+id+"|"+SoulFight.hud(m,skill)));
    }
    static final Map<UUID,ServerBossEvent> bars=new HashMap<>();
    static final Map<UUID,Cast> casts=new HashMap<>();
    static final Map<UUID,BossMind> minds=new HashMap<>();
    static void reset(){
        bars.values().forEach(ServerBossEvent::removeAllPlayers);
        bars.clear();
        casts.clear();
        minds.clear();
    }
    private static final ThreadLocal<Float> ACTIVE_BOSS_ELDEN_DMG=new ThreadLocal<>();
    static float activeBossEldenDamage(){
        Float v=ACTIVE_BOSS_ELDEN_DMG.get();
        return v==null?0f:v;
    }
    static boolean hurtWithEldenDamage(ServerPlayer p,net.minecraft.world.damagesource.DamageSource src,float eldenDmg){
        ACTIVE_BOSS_ELDEN_DMG.set(eldenDmg);
        try{
            return p.hurt(src,eldenDmg);
        }finally{
            ACTIVE_BOSS_ELDEN_DMG.remove();
        }
    }
    static void forget(Entity e){
        var old=minds.remove(e.getUUID());
        if(old!=null)old.soul.targets.clear();
        var bar=bars.remove(e.getUUID());
        if(bar!=null)bar.removeAllPlayers();
        casts.remove(e.getUUID());
    }
    static void send(ServerPlayer p,String channel,Object state){
        PacketDistributor.sendToPlayer(p,new Sol.Sync(channel+JSON.toJson(state)));
    }
    private static void stepMove(Mob m,double dx,double dz){
        m.move(MoverType.SELF,new Vec3(dx,0,dz));
        if(m.horizontalCollision&&m.onGround()){
            double ox=m.getX(),oy=m.getY(),oz=m.getZ();
            m.move(MoverType.SELF,new Vec3(0,1.05,0));
            m.move(MoverType.SELF,new Vec3(dx,0,dz));
            if(Math.hypot(m.getX()-ox,m.getZ()-oz)<.02)m.setPos(ox,oy,oz);
        }
        if(!m.onGround())m.move(MoverType.SELF,new Vec3(0,-.5,0));
    }
    private static boolean walk(Mob m,double angle,double speed){
        double dx=Math.sin(angle)*speed,dz=Math.cos(angle)*speed;
        var next=m.position().add(dx,0,dz);
        if(!Courts.inside(m,next)||m.level().noCollision(m,m.getBoundingBox().move(dx,-1.1,dz)))return false;
        stepMove(m,dx,dz);
        return next.distanceToSqr(m.position())<speed*speed*.8;
    }
    private static void advance(Mob m,BossMind mind,double dir,double speed){
        if(walk(m,dir,speed)){mind.blocked=0;return;}
        if(++mind.blocked%10==0)mind.wallSide*=-1;
        if(!walk(m,dir+mind.wallSide*1.22,speed))walk(m,dir-mind.wallSide*1.35,speed);
    }
    private static boolean incoming(Mob m,ServerLevel level){
        for(var q:level.getEntitiesOfClass(net.minecraft.world.entity.projectile.Projectile.class,
                m.getBoundingBox().inflate(7),p->p.getOwner() instanceof ServerPlayer)){
            var v=q.getDeltaMovement();
            var delta=m.getBoundingBox().getCenter().subtract(q.position());
            double time=delta.dot(v)/Math.max(.001,v.lengthSqr());
            if(time>2&&time<12&&delta.subtract(v.scale(time)).lengthSqr()<Math.pow(1+m.getBbWidth()*.5,2))return true;
        }
        return false;
    }
    // Named types enter the campaign only when the ritual assigned chapter tags before insertion.
    static void freeSpawn(SolBossEntity m){
        String id=m.typeModel;
        var d=persistent(m);
        m.addTag("sol_free_boss");
        m.addTag("sol_ritual_v2");
        m.addTag("sol_managed");
        if(Arrays.asList(guards).contains(id))m.addTag("sol_keeper");
        m.setModel(id);
        m.setPersistenceRequired();
        d.putString("art",id);
        d.putBoolean("rematch",true);
        vitality(m,id,1);
        resize(m,1);
    }
    static boolean eligible(Mob m,ServerPlayer p){
        return m.getTags().contains("sol_free_boss")
            ?p.isAlive()&&!BossRevive.busy(p)&&!p.isCreative()&&!p.isSpectator()&&!(p instanceof net.neoforged.neoforge.common.util.FakePlayer)
            :Threat.active(p);
    }
    static void vitality(Mob m,String id,int count){
        vitality(m,id,count,BossBalance.baseLevel(id));
    }
    static void vitality(Mob m,String id,int count,int effectiveLevel){
        var d=persistent(m);
        int peak=BossBalance.peak(d.getInt("party19"),count);
        int baseLv=BossBalance.baseLevel(id);
        int peakLv=Math.max(Math.max(baseLv,d.getInt("partyLv19")),Math.clamp(effectiveLevel,1,50));
        if(peak==d.getInt("party19")&&peakLv==d.getInt("partyLv19")&&d.getBoolean("v2Pool"))return;
        d.putBoolean("v2Pool",true);
        float fraction=m.getHealth()/m.getMaxHealth();
        double pool=BossBalance.health(id,peak,peakLv,WorldRules.coopHp,WorldRules.overHp);
        d.putDouble("pool19",pool);
        d.putInt("party19",peak);
        d.putInt("partyLv19",peakLv);
        m.getAttribute(Attributes.MAX_HEALTH).setBaseValue(Math.min(1024,pool));
        m.setHealth(fraction*m.getMaxHealth());
    }
    // Change the hitbox only between casts. Retry a blocked expansion in open space.
    static void resize(Mob m,int count){
        var d=persistent(m);
        String id=d.getString("art");
        double base=m.getTags().contains("sol_keeper")?1.85:
            (id.equals("anulus")||id.equals("typhon")||id.equals("aethon"))?2.5:3.2;
        double desired=BossPattern.body(base,count);
        double extra=desired/m.getScale()-1;
        if(extra>0.00001){
            double side=m.getBbWidth()*extra*.5;
            var box=m.getBoundingBox().inflate(side,0,side).expandTowards(0,m.getBbHeight()*extra,0);
            if(!m.level().noCollision(m,box))return;
        }
        if(Math.abs(extra)>0.00001){
            m.getAttribute(Attributes.SCALE).setBaseValue(desired);
            m.refreshDimensions();
        }
        d.putDouble("baseRange",BossPattern.reachScale(m.getScale(),base));
        d.putDouble("rangeV11",BossPattern.combatReach(m.getScale(),base,kingIndex(id)>=0));
        d.putInt("size19",count);
    }
    static void tick(Mob m,ServerLevel l){
        if(!m.isAlive()){forget(m);return;}
        var d=persistent(m);
        long now=l.getGameTime();
        String id=d.getString("art");
        double range=Math.max(1,d.getDouble("rangeV11"));
        boolean free=m.getTags().contains("sol_free_boss");
        if(free){
            for(var q:l.players())if(eligible(m,q)&&q.distanceToSqr(m)<=32*32&&m.hasLineOfSight(q))
                d.putBoolean("in"+q.getUUID(),true);
        }
        var players=l.players().stream().filter(p->eligible(m,p)&&d.getBoolean("in"+p.getUUID())
            &&(d.getBoolean("rematch")||Ritual.stage(p)==d.getInt("ritualStep"))&&Courts.inside(m,p.position())&&p.distanceToSqr(m)<96*96).toList();
        if(players.isEmpty()){
            if(casts.containsKey(m.getUUID()))
                sync(m,l,new Cast(m.getUUID(),id,now,-1,m.getX(),m.getY(),m.getZ(),0,0,0,1,range));
            forget(m);
            if(free){
                d.remove("freeEngaged");
                return;
            }
            if(!d.contains("emptyAt"))d.putLong("emptyAt",now);
            if(now-d.getLong("emptyAt")>200){BossMinions.cleanup(l,m.getUUID());m.discard();}
            return;
        }
        if(free&&!d.getBoolean("freeEngaged")){
            d.putBoolean("freeEngaged",true);
            d.putLong("next",now+42);
            d.putLong("solPeace",now+40);
            BossSounds.playOpen(l,m,id);
        }
        d.remove("emptyAt");
        int maxLv=1,sumLv=0;
        for(var q:players){
            int qLv=Math.clamp(sol.magic.SolPlayerMagic.getLevel(q),1,50);
            if(qLv>maxLv)maxLv=qLv;
            sumLv+=qLv;
        }
        int effLv=BossBalance.effectivePartyLevel(maxLv,(double)sumLv/players.size());
        vitality(m,id,players.size(),effLv);
        int party=d.getInt("party19");
        int partyLv=Math.max(BossBalance.baseLevel(id),d.getInt("partyLv19"));
        if(d.getInt("size19")!=party&&!casts.containsKey(m.getUUID())&&
                (!d.contains("retry19")||now>=d.getLong("retry19"))){
            resize(m,party);
            d.putLong("retry19",now+20);
            range=Math.max(1,d.getDouble("rangeV11"));
        }
        if(!m.onGround())m.move(MoverType.SELF,new Vec3(0,-.5,0));
        var bar=bars.computeIfAbsent(m.getUUID(),k->new ServerBossEvent(caption(m,id,""),BossEvent.BossBarColor.YELLOW,BossEvent.BossBarOverlay.PROGRESS));
        for(var q:List.copyOf(bar.getPlayers()))if(!players.contains(q))bar.removePlayer(q);
        players.forEach(bar::addPlayer);
        float hp=m.getHealth()/m.getMaxHealth();
        bar.setProgress(Math.clamp(hp,0,1));
        var mind=minds.computeIfAbsent(m.getUUID(),k->new BossMind(id));
        int phase=BossTactics.phase(hp,d.getInt("solPhase"));
        if(phase>d.getInt("solPhase")){
            d.putInt("solPhase",phase);
            if(phase>1){
                d.putLong("phaseArmorUntil",now+BossBalance.PHASE_ARMOR_TICKS);
                d.putLong("phaseWaveAt",now+BossBalance.PHASE_WAVE_TICKS);
                if(!mind.soul.meter.broken(now))mind.soul.meter.value*=0.50f;
                Component warn=Component.literal("§6✦ Chuyển Pha "+phase+" • Lùi khỏi sóng chấn động!");
                for(var q:players)q.displayClientMessage(warn,true);
                l.sendParticles(net.minecraft.core.particles.ParticleTypes.TOTEM_OF_UNDYING,m.getX(),m.getY()+2,m.getZ(),48,1,1,1,.18);
                BossSounds.playPhase(l,m,id,phase);
                if(!m.getTags().contains("sol_keeper")&&(phase==2||phase==3)){
                    int kIdx=kingIndex(id);
                    if(kIdx>=0)sayBoss(l,m,"solrpg.boss.say.lord"+kIdx+".p"+phase,
                        phase==3?net.minecraft.ChatFormatting.RED:net.minecraft.ChatFormatting.GOLD);
                }
                if(!d.getBoolean("v2Disarmed"))BossMinions.onPhaseChange(l,m,id,phase,players);
            }
        }
        long phaseWaveAt=d.getLong("phaseWaveAt");
        if(phaseWaveAt>0L){
            if(now<phaseWaveAt){
                if((phaseWaveAt-now)%3==0){
                    double r=2.0+5.0*(1.0-(phaseWaveAt-now)/(double)BossBalance.PHASE_WAVE_TICKS);
                    for(int k=0;k<24;k++){
                        double ang=k*Math.PI/12.0;
                        l.sendParticles(net.minecraft.core.particles.ParticleTypes.CRIT,
                            m.getX()+Math.cos(ang)*r,m.getY()+0.25,m.getZ()+Math.sin(ang)*r,1,0,0.02,0,0);
                    }
                }
            }else{
                d.remove("phaseWaveAt");
                l.playSound(null,m.blockPosition(),net.minecraft.sounds.SoundEvents.GENERIC_EXPLODE.value(),
                    net.minecraft.sounds.SoundSource.HOSTILE,0.75f,1.0f);
                l.sendParticles(net.minecraft.core.particles.ParticleTypes.EXPLOSION_EMITTER,m.getX(),m.getY()+0.8,m.getZ(),1,0,0,0,0);
                double worldDiff=WorldRules.dmg[Math.clamp(WorldRules.mode,0,WorldRules.dmg.length-1)];
                double waveAtk=BossBalance.bossAttackRating(id,kingIndex(id)>=0,isMinor(id),28,phase,d.getBoolean("rage21"),false,false,party,worldDiff,partyLv,WorldRules.coopDmg,WorldRules.overDmg)*0.65;
                for(var q:players){
                    double hDist=Math.hypot(q.getX()-m.getX(),q.getZ()-m.getZ());
                    if(hDist<=7.0&&Math.abs(q.getY()-m.getY())<=3.5){
                        int rpgLv=Math.max(1,sol.magic.SolPlayerMagic.getLevel(q));
                        int shell=Math.max(0,Sol.score(q,"shell").get());
                        var pd=persistent(q);
                        double flatDef=BossBalance.playerFlatDef(rpgLv,shell,now<pd.getLong("solBossSunderUntil"));
                        var resEff=q.getEffect(MobEffects.DAMAGE_RESISTANCE);
                        double neg=BossBalance.negation(q.getArmorValue(),q.getAttributeValue(Attributes.ARMOR_TOUGHNESS),resEff!=null?resEff.getAmplifier():-1);
                        float waveDmg=BossBalance.computeEldenBossDamage(waveAtk,flatDef,neg,now<pd.getLong("solBossFreezeUntil"));
                        hurtWithEldenDamage(q,m.damageSources().mobAttack(m),waveDmg);
                        var away=q.position().subtract(m.position()).multiply(1,0,1);
                        if(away.lengthSqr()<1e-4)away=new Vec3(1,0,0);
                        away=away.normalize().scale(1.25);
                        q.push(away.x,0.38,away.z);q.hurtMarked=true;
                    }
                }
            }
        }
        if(now%10==0&&!d.getBoolean("v2Disarmed"))BossMinions.onTick(l,m,id,phase,hp,players);
        var cast=casts.get(m.getUUID());
        UUID focus=d.hasUUID("solFocus")?d.getUUID("solFocus"):null;
        boolean casting=cast!=null;
        for(var p:players){SoulFight.engaged.put(p,p.tickCount);SoulProgress.enroll(m,p);}
        boolean stalled=mind.soul.tick(l,m,mind,phase,party,partyLv,now);
        if(stalled||cast==null)bar.setName(caption(m,id,""));
        if(mind.soul.breached&&id.equals("ares_varkhan"))d.putBoolean("v2Disarmed",true);
        SoulProgress.start(m,now);
        mind.soul.raid.tick(l,m,mind.soul,players,now,stalled);
        if(stalled)return;
        var tier=mind.plan.tier();
        if(hp<=.15&&!d.getBoolean("rage21")){
            d.putBoolean("rage21",true);
            l.sendParticles(net.minecraft.core.particles.ParticleTypes.FLAME,m.getX(),m.getY()+1,m.getZ(),35,.8,.4,.8,.06);
            l.playSound(null,m.blockPosition(),net.minecraft.sounds.SoundEvents.RAVAGER_ROAR,
                net.minecraft.sounds.SoundSource.HOSTILE,.65f,1.15f);
        }
        mind.enraged=d.getBoolean("rage21");
        var target=players.stream().min(Comparator.comparingDouble(p->{
            if(casting&&p.getUUID().equals(focus))return -1000.;
            if(!casting&&now<d.getLong("solSwitchUntil")&&d.hasUUID("solSwitchFocus")&&p.getUUID().equals(d.getUUID("solSwitchFocus")))return -500.;
            double threat=now-d.getLong("dealtAt"+p.getUUID())<80?d.getFloat("dealt"+p.getUUID()):0;
            return p.distanceTo(m)-mind.priority(p.getUUID(),now)-Math.min(10,threat*.6)+(p.getUUID().equals(focus)?2:0);
        })).orElseThrow();
        var moves=rigs.get(id).moves();
        mind.focus(target.getUUID(),now);
        var observed=mind.target;
        boolean sight=m.hasLineOfSight(target);
        if(sight&&now-observed.last>=5){
            var use=target.getUseItem().getUseAnimation();
            observed.sample(now,target.getX(),target.getZ(),target.getX()-m.getX(),target.getZ()-m.getZ(),
                cast==null?-Math.toRadians(m.getYRot()):cast.angle(),range,target.isBlocking(),
                target.isUsingItem()&&(use==net.minecraft.world.item.UseAnim.DRINK||use==net.minecraft.world.item.UseAnim.EAT));
        }
        long gankWarnAt=d.getLong("gankWarnAt");
        if(gankWarnAt==0L&&cast==null&&players.size()>=2&&now>=d.getLong("gankReady")){
            int closeCnt=0,activeAtk=0;
            for(var q:players){
                if(q.distanceToSqr(m)<=30.25)closeCnt++;
                if(now-d.getLong("dealtAt"+q.getUUID())<=50)activeAtk++;
            }
            if(closeCnt>=2&&activeAtk>=2){
                gankWarnAt=now+BossBalance.GANK_WARN_TICKS;
                d.putLong("gankWarnAt",gankWarnAt);
                d.putLong("gankReady",now+BossBalance.GANK_COOLDOWN_TICKS);
                l.playSound(null,m.blockPosition(),net.minecraft.sounds.SoundEvents.RAVAGER_ROAR,
                    net.minecraft.sounds.SoundSource.HOSTILE,0.85f,1.25f);
                Component gWarn=Component.literal("§c⚠ Sóng Phá Vây • Lùi ra hoặc nhảy né!");
                for(var q:players)q.displayClientMessage(gWarn,true);
            }
        }
        if(gankWarnAt>0L){
            if(now<gankWarnAt){
                if((gankWarnAt-now)%3==0){
                    double r=6.2;
                    for(int k=0;k<24;k++){
                        double ang=k*Math.PI/12.0;
                        l.sendParticles(net.minecraft.core.particles.ParticleTypes.FLAME,
                            m.getX()+Math.cos(ang)*r,m.getY()+0.2,m.getZ()+Math.sin(ang)*r,1,0,0.02,0,0);
                    }
                }
            }else{
                d.remove("gankWarnAt");
                l.playSound(null,m.blockPosition(),net.minecraft.sounds.SoundEvents.GENERIC_EXPLODE.value(),
                    net.minecraft.sounds.SoundSource.HOSTILE,0.7f,1.15f);
                l.sendParticles(net.minecraft.core.particles.ParticleTypes.CLOUD,m.getX(),m.getY()+0.4,m.getZ(),32,2.2,0.3,2.2,0.08);
                double worldDiff=WorldRules.dmg[Math.clamp(WorldRules.mode,0,WorldRules.dmg.length-1)];
                double gankAtk=BossBalance.bossAttackRating(id,kingIndex(id)>=0,isMinor(id),28,phase,mind.enraged,false,false,party,worldDiff,partyLv,WorldRules.coopDmg,WorldRules.overDmg)*0.72;
                for(var q:players){
                    double hDist=Math.hypot(q.getX()-m.getX(),q.getZ()-m.getZ());
                    if(hDist<=6.2&&Math.abs(q.getY()-m.getY())<=3.5&&!(!q.onGround()&&q.getY()-m.getY()>1.1)){
                        int rpgLv=Math.max(1,sol.magic.SolPlayerMagic.getLevel(q));
                        int shell=Math.max(0,Sol.score(q,"shell").get());
                        var pd=persistent(q);
                        double flatDef=BossBalance.playerFlatDef(rpgLv,shell,now<pd.getLong("solBossSunderUntil"));
                        var resEff=q.getEffect(MobEffects.DAMAGE_RESISTANCE);
                        double neg=BossBalance.negation(q.getArmorValue(),q.getAttributeValue(Attributes.ARMOR_TOUGHNESS),resEff!=null?resEff.getAmplifier():-1);
                        float gankDmg=BossBalance.computeEldenBossDamage(gankAtk,flatDef,neg,now<pd.getLong("solBossFreezeUntil"));
                        hurtWithEldenDamage(q,m.damageSources().mobAttack(m),gankDmg);
                        var away=q.position().subtract(m.position()).multiply(1,0,1);
                        if(away.lengthSqr()<1e-4)away=new Vec3(1,0,0);
                        away=away.normalize().scale(1.05);
                        q.push(away.x,0.34,away.z);q.hurtMarked=true;
                    }
                }
            }
        }
        if(cast==null){
            if(observed.noticedDrink(now)&&d.contains("restStart")&&d.getLong("next")>now+4){
                d.putLong("next",now+4);
            }
            mind.elevated=target.getY()-m.getY()>3;
            mind.surrounded=players.size()>1&&players.stream().filter(q->q.distanceToSqr(m)<36).limit(2).count()==2;
            double dx=target.getX()-m.getX(),dz=target.getZ()-m.getZ();
            double angle=Math.atan2(dx,dz),dist=Math.hypot(dx,dz)/range;
            int turn=d.getInt("turn");
            boolean isKing=kingIndex(id)>=0;
            boolean rooted=id.equals("gaia");
            boolean rangedOrBurst=now<d.getLong("burstPressUntil")||observed.spamUntil>now||observed.shotUntil>now;
            boolean pressure=!d.getBoolean("counter")&&BossTactics.brace(now,d.getLong("pressUntil"),d.getLong("braceReady"),dist,isKing,rangedOrBurst);
            boolean ready=now>=Math.max(d.getLong("next"),d.getLong("solPeace"));
            if(ready&&!rooted&&!pressure){
                if(!sight){
                    advance(m,mind,angle+mind.wallSide*.78,mind.plan.pace()*range);
                    if(now%30==0)mind.wallSide*=-1;
                    return;
                }
                if(now>=mind.evadeReady&&now<d.getLong("reflexEvadeUntil")){
                    d.remove("reflexEvadeUntil");
                    mind.evadeReady=now+tier.evadeCooldown(isKing);
                    if(m.getRandom().nextFloat()<tier.dodge){
                        mind.evadeUntil=now+(isKing?9:8);
                        mind.stepAngle=angle+(turn%2==0?1:-1)*Math.toRadians(95);
                        l.sendParticles(net.minecraft.core.particles.ParticleTypes.CLOUD,m.getX(),m.getY()+1,m.getZ(),8,.4,.4,.4,.06);
                        l.playSound(null,m.blockPosition(),net.minecraft.sounds.SoundEvents.PLAYER_ATTACK_SWEEP,
                            net.minecraft.sounds.SoundSource.HOSTILE,.55f,1.25f);
                    }
                }else if(now%2==0&&now>=mind.evadeReady&&incoming(m,l)){
                    observed.shotUntil=now+100;
                    mind.evadeReady=now+tier.evadeCooldown(isKing);
                    if(m.getRandom().nextFloat()<tier.dodge){
                        mind.evadeUntil=now+(isKing?9:8);
                        mind.stepAngle=angle+(turn%2==0?1:-1)*Math.PI*.5;
                    }
                }
                if(now<mind.evadeUntil||now<mind.stepUntil){
                    advance(m,mind,mind.stepAngle,(now<mind.evadeUntil?(isKing?.50:.44):mind.plan.pace())*range);
                    return;
                }
            }
            var choice=ready?BossTactics.choose(moves,phase,turn,d.getInt("lastMove")-1,dist,pressure,
                now>=d.getLong("healReady")&&turn>0,mind):null;
            if(choice!=null&&hp>.92&&(moves[choice.index()].id().equals("life_protection")||
                    "mend".equals(moves[choice.index()].effect())))
                choice=BossTactics.choose(moves,phase,turn,d.getInt("lastMove")-1,dist,pressure,false,mind);
            // If the only viable attack is a repeat, spend up to 8 ticks closing the gap.
            if(!rooted&&choice!=null&&dist>5&&choice.index()+1==d.getInt("lastMove")
                    &&now-d.getLong("next")<8)choice=null;
            if(choice==null||pressure){
                if(ready&&pressure){
                    int braceDur=BossBalance.braceDuration(isKing);
                    int braceCd=isKing?tier.kingBraceCooldown(party,rooted):tier.braceCooldown(party);
                    d.putLong("braceReady",now+braceCd);
                    d.remove("pressUntil");
                    d.remove("burstPressUntil");
                    d.putLong("braceUntil",now+braceDur);
                    d.putDouble("braceYaw",angle);
                    d.putLong("next",now+braceDur);
                    d.putBoolean("counter",true);
                    l.playSound(null,m.blockPosition(),net.minecraft.sounds.SoundEvents.SHIELD_BLOCK,
                        net.minecraft.sounds.SoundSource.HOSTILE,.85f,.82f);
                }
                boolean brace=now<d.getLong("braceUntil");
                if(brace){
                    angle=d.getDouble("braceYaw");
                    l.sendParticles(net.minecraft.core.particles.ParticleTypes.WAX_ON,
                        m.getX()+Math.sin(angle)*m.getBbWidth()*.55,m.getY()+m.getBbHeight()*.45,
                        m.getZ()+Math.cos(angle)*m.getBbWidth()*.55,5,.32,.45,.32,.02);
                }
                if(!rooted&&(ready||brace)&&now>=d.getLong("solPeace")){
                    double dir=angle;
                    if(brace)dir+=(Math.abs(observed.turn)>.07?Math.signum(observed.turn):(turn%2==0?1:-1))*2.15;
                    else if(dist<4)dir+=Math.PI;
                    else dir+=Math.clamp(observed.turn*1.5,-.38,.38);
                    double speed=(brace?(d.getLong("braceUntil")-now>7?.40:.16):mind.plan.pace()*(dist>10?1.2:1))*range;
                    advance(m,mind,dir,speed);
                }
                m.setYRot((float)-Math.toDegrees(angle));m.yBodyRot=m.getYRot();m.setYHeadRot(m.getYRot());
                if(m instanceof SolBossEntity sb)sb.setYawLock((float)angle);
                if(brace||m.tickCount==1||m.tickCount%5==0){
                    long left=d.getLong("next")-now;
                    int anim=brace?-2:left>0&&d.contains("restStart")?-3:-1;
                    long start=brace?d.getLong("braceUntil")-BossBalance.braceDuration(isKing):anim==-3?d.getLong("restStart"):now;
                    sync(m,l,new Cast(m.getUUID(),id,start,anim,m.getX(),m.getY(),m.getZ(),angle,
                        Math.max(1,d.getLong("next")-start),0,phase,range));
                }
                return;
            }
            if(d.getBoolean("counter")){
                var response=BossTactics.choose(moves,phase,turn,-1,dist,true,false,mind);
                if(response!=null)choice=response;
                d.remove("counter");
                d.putBoolean("counterStrike",true);
            }else{
                d.remove("counterStrike");
            }
            int index=choice.index();
            mind.begin(moves[index],m.getRandom().nextDouble());
            double leadX=mind.lead(observed.vx),leadZ=mind.lead(observed.vz);
            angle=Math.atan2(dx+leadX,dz+leadZ);
            d.putUUID("solFocus",target.getUUID());
            d.putDouble("aimOffset",choice.offset());
            d.putDouble("aimShift",choice.shift()*range);
            d.putInt("turn",turn+1);
            d.putInt("lastMove",index+1);
            d.remove("restStart");
            if(moves[index].support())d.putLong("healReady",now+(moves[index].id().equals("life_protection")?320:105));
            else if(moves[index].hit()>=40)mind.heavyReady=now+(isKing?90L:110L);
            double baseR=d.contains("baseRange")?d.getDouble("baseRange"):Math.max(1.0,range/(isKing?1.45:1.32));
            double moveRange=moves[index].support()?baseR:BossPattern.moveReachScale(baseR,moves[index].hit(),isKing);
            angle+=choice.offset();
            double shift=choice.shift()*moveRange;
            cast=new Cast(m.getUUID(),id,now,index,m.getX(),m.getY(),m.getZ(),angle,
                target.getX()+leadX-Math.sin(angle)*shift,target.getZ()+leadZ-Math.cos(angle)*shift,phase,moveRange,SoulRules.hold(moves[index],phase,turn,observed.familiar(now)));
            casts.put(m.getUUID(),cast);
        }
        var a=cast.move();long t=(long)cast.age(now-cast.start());
        if(sight&&t>0&&t<=a.lock()&&(t%3==0||t==a.lock())){
            double aimX=target.getX()+mind.lead(observed.vx),aimZ=target.getZ()+mind.lead(observed.vz);
            double desired=Math.atan2(aimX-cast.x(),aimZ-cast.z())+d.getDouble("aimOffset");
            double delta=Math.atan2(Math.sin(desired-cast.angle()),Math.cos(desired-cast.angle()));
            double aim=cast.angle()+Math.clamp(delta,-.42,.42),shift=d.getDouble("aimShift");
            cast=new Cast(cast.uuid(),id,cast.start(),cast.index(),cast.x(),cast.y(),cast.z(),
                aim,aimX-Math.sin(aim)*shift,aimZ-Math.cos(aim)*shift,cast.phase(),cast.range(),cast.hold());
            casts.put(m.getUUID(),cast);
            sync(m,l,cast);
        }else if(t%10==0)sync(m,l,cast);
        mind.soul.targets.cast(l,m,mind.soul,cast,t,now);
        bar.setName(caption(m,id,a.label()));
        if(t==a.hit()&&a.support()&&!(mind.soul.breached&&
            ("ward".equals(a.effect())||"mend".equals(a.effect())||"charge".equals(a.effect())))){
            switch(a.effect()==null?"mend":a.effect()){
                case "mend" -> m.heal(m.getMaxHealth()*.035f);
                case "ward" -> m.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE,65,0));
                case "charge" -> d.putLong("chargedUntil",now+140);
                case "haste" -> d.putLong("hasteUntil",now+160);
                case "parry" -> {d.putDouble("braceYaw",cast.angle());d.putLong("braceUntil",now+15);}
                case "pull","slow" -> {
                    for(var p:players)if(cast.zones().getFirst().contains(p.getX(),p.getZ())&&Math.abs(p.getY()-cast.y())<=6){
                        if(a.effect().equals("slow"))p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,35,0));
                        else{
                            var v=m.position().subtract(p.position()).multiply(1,0,1).normalize().scale(.48);
                            p.push(v.x,.08,v.z);p.hurtMarked=true;
                        }
                    }
                }
            }
        }
        if(a.support()&&t>=a.hit()&&t<a.hit()+10&&t<a.end()){
            if("advance".equals(a.effect()))walk(m,cast.angle(),.29*range);
            if("flank".equals(a.effect()))walk(m,cast.angle()+1.25,.32*range);
        }
        boolean rushing=a.rush();
        if(t==a.hit()-5&&!a.support()&&SoulRules.cue(a)==SoulRules.Cue.GUARD){
            l.sendParticles(net.minecraft.core.particles.ParticleTypes.CRIT,m.getX()+Math.sin(cast.angle())*m.getBbWidth()*.6,
                m.getEyeY(),m.getZ()+Math.cos(cast.angle())*m.getBbWidth()*.6,12,.18,.18,.18,.02);
        }
        if(t>=a.hit()&&!a.support()&&!mind.crashed){
            for(var region:cast.zones()){
                int age=(int)t-a.hit()-region.delay();
                if(age<0||(!rushing&&age>=Math.max(1,a.active())&&a.volumes()==null))continue;
                if(rushing&&t>=a.hit()+8)continue;
                for(var p:players){
                    String hit="touch_"+p.getUUID();
                    double maxY=rushing?6:12;
                    if(SoulRules.ground(a)&&!p.onGround()&&p.getY()-cast.y()>.55)continue;
                    if(d.getLong(hit)==cast.start()||Math.abs(p.getY()-cast.y())>maxY)continue;
                    if(rushing){
                        boolean sweep=t>a.hit()&&Math.abs(p.yo-cast.y())<=maxY&&p.distanceToSqr(p.xo,p.yo,p.zo)<144;
                        if(!BossTactics.crosses(region,3.2*range,sweep?d.getDouble("rushX"):m.getX(),
                            sweep?d.getDouble("rushZ"):m.getZ(),m.getX(),m.getZ(),
                            sweep?p.xo:p.getX(),sweep?p.zo:p.getZ(),p.getX(),p.getZ()))continue;
                    }else if(a.projectile()||age>=Math.max(1,a.active())){
                        boolean sweep=age>0&&p.distanceToSqr(p.xo,p.yo,p.zo)<144;
                        if(!BossContact.late(a,region,age,cast.angle(),cast.x(),cast.z(),m.getBbHeight(),range,
                            p.getX(),p.getY()-cast.y(),p.getZ(),sweep?p.xo:p.getX(),(sweep?p.yo:p.getY())-cast.y(),
                            sweep?p.zo:p.getZ(),p.getBbWidth()/2,p.getBbHeight()))continue;
                    }else if(!region.contains(p.getX(),p.getZ()))continue;
                    if(SoulRules.cue(a)==SoulRules.Cue.HEAVY&&p.isBlocking()&&p.getTicksUsingItem()>8&&mind.memory(p.getUUID()).count(BossMind.History.BLOCK)>=3){
                        // The shield absorbs this contact. A prolonged guard leaves the next attack open.
                        p.getCooldowns().addCooldown(p.getUseItem().getItem(),40);
                        p.stopUsingItem();
                        p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,24,1));
                        persistent(p).putLong("solGuardBreakUntil",now+60);
                        p.displayClientMessage(Component.literal("§c⚔ Vỡ Thế! (+25% sát thương đòn kế)"),true);
                        d.putLong(hit,cast.start());
                        sol.magic.SolMagicNet.emitGuardFx(p,m,GuardFxRules.BREAK,true);
                        continue;
                    }
                    boolean isKingHit=kingIndex(id)>=0;
                    boolean isMinorHit=isMinor(id);
                    double worldDiff=WorldRules.dmg[Math.clamp(WorldRules.mode,0,WorldRules.dmg.length-1)];
                    double bossAtk=BossBalance.bossAttackRating(id,isKingHit,isMinorHit,a.hit(),cast.phase(),mind.enraged,d.getBoolean("counterStrike"),now<d.getLong("chargedUntil"),party,worldDiff,partyLv,WorldRules.coopDmg,WorldRules.overDmg);
                    int rpgLv=Math.max(1,sol.magic.SolPlayerMagic.getLevel(p));
                    int shell=Math.max(0,Sol.score(p,"shell").get());
                    var pd=persistent(p);
                    if(mind.soul.breached&&a.row()==mind.soul.weak.row())bossAtk*=.75;
                    double flatDef=BossBalance.playerFlatDef(rpgLv,shell,now<pd.getLong("solBossSunderUntil"));
                    var resEff=p.getEffect(MobEffects.DAMAGE_RESISTANCE);
                    double neg=BossBalance.negation(p.getArmorValue(),p.getAttributeValue(Attributes.ARMOR_TOUGHNESS),resEff!=null?resEff.getAmplifier():-1);
                    float eldenDmg=BossBalance.computeEldenBossDamage(bossAtk,flatDef,neg,now<pd.getLong("solBossFreezeUntil"));
                    if(now<pd.getLong("solGuardBreakUntil")){
                        eldenDmg*=1.25f;
                        pd.remove("solGuardBreakUntil");
                    }
                    boolean hitOk=hurtWithEldenDamage(p,SoulFight.source(m,a),eldenDmg);
                    if(!hitOk||d.getLong(hit)==cast.start())continue;
                    BossSpecialEffects.applyOnHit(l,m,id,a,cast.phase(),p);
                    mind.struck=true;
                    d.putLong(hit,cast.start());
                    switch(a.id()){
                        case "incense","spores" -> p.addEffect(new MobEffectInstance(MobEffects.POISON,60,0));
                        case "root_bind","root_squeeze","orbit_time","frost","ice_hoof_stomp","break_chain" ->
                            p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,38,2));
                        case "fire_stomp","fire_ring","brand","fire_dive","quills" -> p.igniteForSeconds(2);
                        default -> {
                            double push=Set.of("pull","vortex","nhap_hon").contains(a.id())?-.6:.32;
                            var v=p.position().subtract(m.position()).multiply(1,0,1).normalize().scale(push);
                            p.push(v.x,.17,v.z);p.hurtMarked=true;
                        }
                    }
                }
            }
            if(t<a.hit()+8&&rushing){
                d.putDouble("rushX",m.getX());d.putDouble("rushZ",m.getZ());
                double stride=cast.zones().getFirst().reach()/8;
                var before=m.position();
                stepMove(m,Math.sin(cast.angle())*stride,Math.cos(cast.angle())*stride);
                if(m.position().subtract(before).horizontalDistance()<stride*.4)mind.crashed=true;
            }
        }
        if(t>=a.finish()){
            casts.remove(m.getUUID());
            int rest=mind.recover(a,phase);
            if(now<d.getLong("hasteUntil")&&mind.chain>0)rest=Math.max(2,rest/2);
            if(mind.chain>0&&players.size()>=2){
                float curDealt=now-d.getLong("dealtAt"+target.getUUID())<80?d.getFloat("dealt"+target.getUUID()):0f;
                ServerPlayer switchTo=null;
                float bestScore=0f;
                for(var other:players){
                    if(other==target)continue;
                    var oh=mind.history.get(other.getUUID());
                    float od=now-d.getLong("dealtAt"+other.getUUID())<80?d.getFloat("dealt"+other.getUUID()):0f;
                    boolean drinking=oh!=null&&oh.noticedDrink(now);
                    boolean ranged=oh!=null&&oh.shotUntil>now;
                    if(drinking||ranged||od>curDealt*1.15f){
                        float sc=od+(drinking?40f:0f)+(ranged?15f:0f);
                        if(sc>bestScore){bestScore=sc;switchTo=other;}
                    }
                }
                if(switchTo!=null&&m.getRandom().nextFloat()<0.55f){
                    d.putUUID("solSwitchFocus",switchTo.getUUID());
                    d.putLong("solSwitchUntil",now+40);
                }
            }
            if(mind.chain>0&&!id.equals("gaia")&&!a.support()){
                double distance=m.distanceTo(target)/range;
                double side=observed.turn>=0?1:-1;
                double cut=switch(mind.plan.style()){
                    case HUNTER -> distance<4?2.1:.44;
                    case ARTILLERY -> distance<6?2.55:1.18;
                    case DUELIST,SOVEREIGN -> 1.25;
                    case CONTROL -> distance<4?2.25:.75;
                    case SENTINEL -> .58;
                    case TITAN -> .25;
                };
                mind.stepAngle=Math.atan2(target.getX()-m.getX(),target.getZ()-m.getZ())+side*cut;
                mind.stepUntil=now+rest+(distance>8?6:3);
                if(tier==BossMind.Tier.DEMON&&mind.chain%3==2){
                    // A brief reverse step before the next warning, never after target lock.
                    mind.stepAngle-=2*side*cut;
                    mind.stepUntil+=4;
                }
            }
            if(!a.support())d.remove("chargedUntil");
            if("sol_aureon".equals(id)&&d.getInt("minionAlive")>0)rest=Math.max(4,(int)Math.round(rest*0.80));
            rest=SoulRules.rest(a,rest,mind.chain>0,!mind.struck);
            rest=SoulScale.rest(rest,party);
            if(phase>=3)rest=Math.max(3,(int)Math.round(rest*0.88));
            rest=mind.soul.finish(m,mind,cast,now,rest);
            d.putLong("next",now+rest);
            d.putLong("restStart",now);
            bar.setName(caption(m,id,""));
            sync(m,l,new Cast(m.getUUID(),id,now,-3,m.getX(),m.getY(),m.getZ(),cast.angle(),rest,0,phase,range));
        }
    }
    static void sync(Mob m,ServerLevel l,Cast c){
        for(var p:l.players())if(p.distanceToSqr(m)<128*128)send(p,"@boss|",c);
    }
}
