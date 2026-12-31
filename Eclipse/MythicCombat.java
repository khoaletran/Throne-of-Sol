package sol;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.network.PacketDistributor;
import sol.magic.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.*;
import static sol.MythicRules.*;
import static java.lang.Math.*;

/** State is scoped to the casting player and dimension. No client authority. */
final class MythicCombat {
    record Mark(int count,long expiry,long icd){}
    record Echo(long when,UUID id,Vec3 at,int damage,float pressure){}
    record Tree(Vec3 center,long born){}
    static final class State {
        final ServerLevel level;
        State(ServerLevel l){level=l;}
        final Map<UUID,Mark> scent=new HashMap<>(),frost=new HashMap<>();
        final Map<UUID,Long> weak=new HashMap<>();
        final List<Echo> echoes=new ArrayList<>();
        long lock,venus,war,anchor,comboReady,boltReady,clockReady,drainReady,growthReady,speed;
        // The shared lock outlasts every damage window, including the final Venus hit.
        final Map<UUID,Float> spent=new HashMap<>();
        int castKey,previous=-1;
        float multiplier;
        long blinkAt=-1000,castAt=-1000,finish=-1000,immune;
        int outcome;
        int combo,swords,latest=-1;
        Echo retry;long slashAt;boolean enhanced;List<UUID> sliced=List.of();
        Vec3 warDir,point;
        float hp;
        Tree tree;
        long burst,drain;
        float healed,mana;
        int burstKey=-1,burstTarget=-1;
        String sent="";
    }
    private static final net.minecraft.resources.ResourceLocation SHIELD=net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("solrpg","my6_shield");
    static final Map<ServerPlayer,State> states=new WeakHashMap<>();
    static final Map<ServerPlayer,Long> bloom=new WeakHashMap<>();
    static final Map<LivingEntity,Long> frozen=new WeakHashMap<>();
    static final Map<LivingEntity,Long> controlReady=new WeakHashMap<>();
    private static final ThreadLocal<Float> factor=new ThreadLocal<>();
    static boolean casting(){return factor.get()!=null;}
    static float pressure(){Float f=factor.get();return f==null?1:f;}
    static State state(ServerPlayer p){
        State s=states.get(p);
        if(s==null||s.level!=p.level()){s=new State(p.serverLevel());states.put(p,s);}
        return s;
    }
    static void reset(ServerPlayer p){states.remove(p);bloom.remove(p);}
    static int held(ServerPlayer p){return index(SolItems.planetaryKatanaSlug(p.getMainHandItem()));}
    static boolean valid(ServerPlayer p,LivingEntity e){
        return e!=p&&e.isAlive()&&!e.isSpectator()&&!MagicDamage.isAlly(p,e)&&!e.getTags().contains("sol_trainer")&&!e.getTags().contains("astra_npc");
    }
    static boolean boss(LivingEntity e){return MagicDamage.boss(e)||SoulFight.get(e)!=null;}
    private static float skillDamage(State s,LivingEntity target,float base){
        float amount=base*s.multiplier;
        if(!boss(target))return amount;
        float used=s.spent.getOrDefault(target.getUUID(),0f);
        float allowed=budget(amount,target.getMaxHealth(),s.castKey,s.castKey==2&&base==38,used);
        s.spent.put(target.getUUID(),used+allowed);
        return allowed;
    }
    static void deal(ServerPlayer p,LivingEntity target,float dmg){deal(p,target,dmg,1);}
    static boolean deal(ServerPlayer p,LivingEntity target,float dmg,float power){
        if(!valid(p,target))return false;
        float scaled=skillDamage(state(p),target,dmg);
        if(scaled<=0)return false;
        var old=factor.get();
        factor.set(power);
        try{
            boolean landed=target.hurt(p.damageSources().playerAttack(p),scaled);
            if(!landed)state(p).spent.computeIfPresent(target.getUUID(),(id,used)->max(0f,used-scaled));
            return landed;
        }
        finally{if(old==null)factor.remove();else factor.set(old);}
    }
    static List<LivingEntity> circle(ServerPlayer p,Vec3 at,double r){
        return p.serverLevel().getEntitiesOfClass(LivingEntity.class,new AABB(at,at).inflate(r),
            e->valid(p,e)&&e.distanceToSqr(at)<=r*r&&p.hasLineOfSight(e));
    }
    static List<LivingEntity> line(ServerPlayer p,Vec3 dir,double len,double radius){
        var start=p.position().add(0,.9,0);var end=start.add(dir.scale(len));
        return p.serverLevel().getEntitiesOfClass(LivingEntity.class,new AABB(start,end).inflate(radius),
            e->valid(p,e)&&p.hasLineOfSight(e)&&(e.getBoundingBox().inflate(radius).contains(start)||e.getBoundingBox().inflate(radius).clip(start,end).isPresent()));
    }
    static void fx(ServerPlayer p,int k,Vec3 at,Vec3 dir,List<LivingEntity> hits){
        StringBuilder text=new StringBuilder().append(p.getId());
        hits.stream().limit(32).forEach(e->text.append(',').append(e.getId()));
        BossGear.fx(p.serverLevel(),at,"k2/katana_"+id(k),text.toString(),p.getYRot(),k==0&&state(p).enhanced?2:1,80,at.add(dir));
    }
    static void cue(ServerPlayer p,LivingEntity e,int k,int n){
        BossGear.fx(p.serverLevel(),p.position(),"k2/katana_"+id(k),p.getId()+","+e.getId(),0,n,6,e.position());
    }
    static void action(ServerPlayer p,int key,int count,Vec3 to){
        BossGear.fx(p.serverLevel(),p.position(),"my6action",p.getId()+","+key,0,count,8,to);
    }
    static void sound(ServerPlayer p,SoundEvent sound){
        p.serverLevel().playSound(null,p.blockPosition(),sound,SoundSource.PLAYERS,.87f,1.15f);
    }
    static Vec3 blinkEnd(ServerPlayer p,int range){
        var l=p.serverLevel();
        var d=p.getLookAngle().multiply(1,0,1).normalize();
        if(d.lengthSqr()<.9)return null;
        Vec3 last=null;
        for(int i=1;i<=range*4;i++){
            Vec3 v=p.position().add(d.scale(i*.25));
            var pos=BlockPos.containing(v);
            var box=p.getBoundingBox().move(v.subtract(p.position()));
            if(!l.hasChunkAt(pos)||!l.getWorldBorder().isWithinBounds(box)||!l.noCollision(p,box)||
                l.getFluidState(pos).is(net.minecraft.tags.FluidTags.LAVA))break;
            if(i>=4&&safe(p,v))last=v;
        }
        return last!=null&&path(p,last)?last:null;
    }
    static boolean cast(ServerPlayer p,Item item,int k){
        if(k<0||!p.isAlive()||p.isSpectator()||BossRevive.busy(p))return false;
        ServerLevel l=p.serverLevel();State s=state(p);long now=l.getGameTime();
        if(k==4&&s.anchor>now)return rewind(p,s);
        if(s.lock>now||p.getCooldowns().isOnCooldown(item))return false;
        Vec3 look=p.getLookAngle(),origin=p.position();
        Vec3 dest=k==0?blinkEnd(p,s.speed>now?12:9):null;
        if(k==0&&dest==null){p.displayClientMessage(Component.literal("Không có điểm đáp an toàn"),true);return false;}
        if(k==4&&!safe(p,origin)){p.displayClientMessage(Component.literal("Không thể đặt mốc ở đây"),true);return false;}
        List<LivingEntity> chain=k==3?chain(p):List.of();
        if(k==3&&chain.isEmpty()){p.displayClientMessage(Component.literal("Không có mục tiêu trong tầm"),true);return false;}
        if(!SolPlayerMagic.consumeMana(p,mana(k))){
            p.displayClientMessage(Component.translatable("msg.solrpg.no_mana"),true);return false;
        }
        s.castAt=now;s.outcome=0;s.finish=-1000;s.lock=now+160;s.spent.clear();s.castKey=k;s.multiplier=SolPlayerMagic.weaponPower(p);
        p.getCooldowns().addCooldown(item,cooldown(k));
        // Avoid attack animations with independent root motion or duplicate hits.
        p.swing(InteractionHand.MAIN_HAND,true);
        List<LivingEntity> hit=new ArrayList<>();
        switch(k){
            case 0->{
                look=dest.subtract(origin);
                hit.addAll(line(p,look.normalize(),look.length(),1.5));
                s.sliced=hit.stream().map(e->e.getUUID()).distinct().toList();
                s.enhanced=s.speed>now;s.blinkAt=now;s.slashAt=now+5;s.immune=now+2;
                if(s.enhanced){s.speed=0;s.combo=0;s.outcome=5;attributes(p,k,false);}
                p.teleportTo(dest.x,dest.y,dest.z);
                p.setDeltaMovement(Vec3.ZERO);p.hurtMarked=true;p.fallDistance=0;
                sound(p,SoundEvents.AMETHYST_BLOCK_CHIME);
            }
            case 1->{s.swords=6;s.venus=now+160;sound(p,SoundEvents.AMETHYST_BLOCK_CHIME);}
            case 2->{s.war=now+15;s.warDir=look;sound(p,SoundEvents.FIRECHARGE_USE);}
            case 3->{
                hit.addAll(chain);
                for(int i=0;i<chain.size();i++)deal(p,chain.get(i),bolt(chain.size(),i));
                if(chain.size()==1)for(int i=1;i<=2;i++)
                    s.echoes.add(new Echo(now+11*i,chain.get(0).getUUID(),chain.get(0).position(),bolt(1,i),i==2?2:1));
                sound(p,SoundEvents.LIGHTNING_BOLT_THUNDER);
            }
            case 4->{
                s.point=origin;s.hp=p.getHealth();s.anchor=now+100;
                for(var e:circle(p,origin,7)){
                    slow(e,100,boss(e)?0:2);hit.add(e);
                }
                sound(p,SoundEvents.BEACON_ACTIVATE);
            }
            case 5->{
                for(var e:line(p,look,8,2.3)){
                    if(!deal(p,e,18,1)||!e.isAlive())continue;
                    s.latest=e.getId();
                    hit.add(e);boolean big=boss(e);
                    s.weak.put(e.getUUID(),now+(big?100:50));
                    if(!big)control(e,now,30,true);
                    frost(p,s,e,now,false);
                }
                sound(p,SoundEvents.GLASS_BREAK);
            }
            case 6->{
                var pick=p.pick(6,1,false);
                Vec3 at=pick.getLocation();
                if(pick.getType()==HitResult.Type.MISS)at=new Vec3(at.x,origin.y,at.z);
                else if(pick instanceof BlockHitResult block)at=at.add(Vec3.atLowerCornerOf(block.getDirection().getNormal()).scale(.1));
                boolean big=false;int count=0;
                for(var e:circle(p,at,5)){
                    if(!deal(p,e,8,1))continue;
                    count++;big|=boss(e);
                    if(!boss(e)){
                        Vec3 pull=at.subtract(e.position()).scale(.38);e.push(pull.x,.23,pull.z);e.hurtMarked=true;
                    }
                }
                if(count>0)shieldOnce(p,shield(count,big));
                s.echoes.add(new Echo(now+16,null,at,12,1));
                sound(p,SoundEvents.PLAYER_SPLASH_HIGH_SPEED);
                origin=at.subtract(look.scale(4));
            }
            case 7->{
                s.tree=new Tree(origin,now);
                healZone(p,origin,now,true);
                for(var e:circle(p,origin,6)){
                    deal(p,e,14f);hit.add(e);
                    if(boss(e))slow(e,40,0);else control(e,now,40,false);
                }
                sound(p,SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES);
            }
        }
        fx(p,k,origin,look,hit);sync(p,s,k,now);
        return true;
    }
    static void shieldOnce(ServerPlayer p,int percent){
        float hp=p.getMaxHealth()*percent/100f;
        var cap=p.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_ABSORPTION);
        if(cap!=null&&cap.getValue()<hp){
            var slot=SHIELD;
            cap.removeModifier(slot);
            cap.addTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(slot,hp,net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE));
        }
        p.setAbsorptionAmount(max(p.getAbsorptionAmount(),hp));
    }
    static void healZone(ServerPlayer owner,Vec3 at,long now,boolean first){
        for(var q:owner.serverLevel().players()){
            if(!q.isAlive()||q.isSpectator()||BossRevive.busy(q)||q.distanceToSqr(at)>36||
                !(q==owner||q.isAlliedTo(owner)||SolParty.sameParty(q,owner)||MagicDamage.isAlly(owner,q)))continue;
            if(now<bloom.getOrDefault(q,0L))continue;
            bloom.put(q,now+40);
            q.heal(q.getMaxHealth()*(first?.04f:.02f));if(first)shieldOnce(q,6);
        }
    }
    static void slow(LivingEntity e,int ticks,int amp){e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,ticks,amp));}
    static void control(LivingEntity e,long t,int length,boolean ice){
        if(t<controlReady.getOrDefault(e,0L))return;
        controlReady.put(e,t+length+60);
        slow(e,length,6);
        if(ice&&e instanceof Mob){
            frozen.put(e,t+length);e.setTicksFrozen(min(120,e.getTicksRequiredToFreeze()));
        }
    }
    static List<LivingEntity> chain(ServerPlayer p){
        List<LivingEntity> list=new ArrayList<>();
        Vec3 eye=p.getEyePosition(),dir=p.getLookAngle();
        var first=circle(p,p.position(),8).stream().min(Comparator.comparingDouble(e->{
            var box=e.getBoundingBox().inflate(.4);
            var hit=box.clip(eye,eye.add(dir.scale(8)));
            return hit.isPresent()?eye.distanceTo(hit.get()):100+eye.distanceTo(e.position())+12*(1-dir.dot(e.getBoundingBox().getCenter().subtract(eye).normalize()));
        })).orElse(null);
        if(first==null)return list;
        list.add(first);
        while(list.size()<4){
            var prev=list.getLast();
            var next=circle(p,prev.position(),5).stream().filter(e->!list.contains(e)&&prev.hasLineOfSight(e))
                .min(Comparator.comparingDouble(e->e.distanceToSqr(prev))).orElse(null);
            if(next==null)break;
            list.add(next);
        }
        return list;
    }
    static boolean safe(ServerPlayer p,Vec3 dest){
        var l=p.serverLevel();var pos=BlockPos.containing(dest);
        if(!l.hasChunkAt(pos)||!l.getWorldBorder().isWithinBounds(pos)||p.isPassenger()||p.isFallFlying()||
            !l.noCollision(p,p.getBoundingBox().move(dest.subtract(p.position())))||
            !l.getBlockState(pos.below()).isFaceSturdy(l,pos.below(),net.minecraft.core.Direction.UP))return false;
        for(var b:List.of(pos.below(),pos,pos.above())){
            var block=l.getBlockState(b);
            if(!block.getFluidState().isEmpty()||block.is(net.minecraft.tags.BlockTags.FIRE)||block.is(net.minecraft.world.level.block.Blocks.MAGMA_BLOCK)||
                block.is(net.minecraft.world.level.block.Blocks.CACTUS)||block.is(net.minecraft.world.level.block.Blocks.CAMPFIRE)||
                block.is(net.minecraft.world.level.block.Blocks.SOUL_CAMPFIRE)||block.is(net.minecraft.world.level.block.Blocks.SWEET_BERRY_BUSH))return false;
        }
        return true;
    }
    static boolean path(ServerPlayer p,Vec3 dest){
        if(p.distanceToSqr(dest)>32*32||!safe(p,dest))return false;
        var level=p.serverLevel();
        int court=Courts.inCourtArea(level,p.getX(),p.getY(),p.getZ());
        for(var mob:level.getEntitiesOfClass(Mob.class,p.getBoundingBox().inflate(128),BossCombat::custom))
            if(Courts.inside(mob,p.position())!=Courts.inside(mob,dest))return false;
        for(int i=1,n=max(1,(int)ceil(dest.distanceTo(p.position())*4));i<=n;i++){
            var v=p.position().lerp(dest,i/(double)n);
            if(Courts.inCourtArea(level,v.x,v.y,v.z)!=court||!level.hasChunkAt(BlockPos.containing(v))||
                !level.noCollision(p,p.getBoundingBox().move(v.subtract(p.position()))))return false;
        }
        return true;
    }
    static void endAnchor(ServerPlayer p,State s,boolean manual){
        s.anchor=0;s.finish=p.level().getGameTime();s.outcome=manual?1:2;
        Vec3 at=manual?p.position():s.point;
        if(manual)s.immune=s.finish+8;
        action(p,4,manual?1:2,manual?s.point:at);

        p.serverLevel().sendParticles(net.minecraft.core.particles.ParticleTypes.REVERSE_PORTAL,
            at.x,at.y+1,at.z,64,2.2,.65,2.2,.15);

    }
    static void autoRewind(LivingDamageEvent.Pre ev){
        if(!(ev.getEntity() instanceof ServerPlayer p)||!(ev.getSource().getEntity() instanceof Mob)
           ||ev.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY))return;
        State s=states.get(p);
        if(s==null||s.level!=p.level()||s.anchor<=p.level().getGameTime()||held(p)!=4||BossRevive.busy(p))return;
        float hp=p.getHealth(),max=p.getMaxHealth(),hit=ev.getNewDamage();
        if(!shouldRewind(hp,max,hit))return;
        float next=rewindHealth(s.hp,hp,max,hit);
        if(!rewind(p,s,true))return;
        ev.setNewDamage(Math.max(0,hp-next));
        if(next>hp)p.heal(next-hp);
    }
    static boolean rewind(ServerPlayer p,State s){return rewind(p,s,false);}
    static boolean rewind(ServerPlayer p,State s,boolean automatic){
        if(!path(p,s.point)){
            p.displayClientMessage(Component.literal("Đường về bị chặn hoặc điểm neo không an toàn"),true);return false;
        }
        endAnchor(p,s,true);
        p.teleportTo(s.point.x,s.point.y,s.point.z);p.setDeltaMovement(Vec3.ZERO);p.hurtMarked=true;p.fallDistance=0;
        if(!automatic)p.heal(recover(s.hp,p.getHealth(),p.getMaxHealth()));
        sound(p,SoundEvents.BEACON_DEACTIVATE);sync(p,s,4,s.finish);
        return true;
    }

    static void incoming(LivingIncomingDamageEvent event){
        if(event.getEntity().level().isClientSide)return;
        long t=event.getEntity().level().getGameTime();
        if(event.getSource().getEntity() instanceof LivingEntity attacker&&frozen.getOrDefault(attacker,0L)>t){
            event.setCanceled(true);return;
        }
        if(event.getEntity() instanceof ServerPlayer user&&!event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)){
            State guard=states.get(user);
            if(guard!=null&&guard.level==user.level()&&guard.immune>t){event.setCanceled(true);return;}
        }
    }
    static void after(LivingDamageEvent.Post ev){
        if(ev.getNewDamage()<=0)return;
        if(ev.getEntity() instanceof ServerPlayer p){
            var s=states.get(p);
            if(s!=null&&s.war!=0&&ev.getSource().getEntity()!=null&&ev.getNewDamage()>=p.getMaxHealth()*0.08f){
                s.outcome=3;s.war=0;action(p,2,0,p.position());p.displayClientMessage(Component.literal("Đòn bổ bị ngắt"),true);
            }
        }
    }
    static boolean flower(ServerPlayer p,State s,LivingEntity e,long t,int amount){
        var old=s.scent.getOrDefault(e.getUUID(),new Mark(0,0,0));
        int n=step(old.expiry>t?old.count:0,amount,4,t>=old.icd);
        boolean full=n==0;
        s.scent.put(e.getUUID(),new Mark(n,t+100,full?t+100:old.icd));
        cue(p,e,1,full?4:n);
        if(full){
            s.burst=t+9;s.burstKey=1;s.burstTarget=e.getId();
            e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,40,0));
        }
        return full;
    }
    static boolean frost(ServerPlayer p,State s,LivingEntity e,long t,boolean trigger){
        var old=s.frost.getOrDefault(e.getUUID(),new Mark(0,0,0));
        int n=step(old.expiry>t?old.count:0,1,3,trigger&&t>=old.icd);
        boolean full=n==0;
        s.frost.put(e.getUUID(),new Mark(n,t+100,full?t+100:old.icd));
        cue(p,e,5,full?3:n);
        if(full){
            s.burst=t+9;s.burstKey=5;s.burstTarget=e.getId();
            if(!boss(e))slow(e,40,2);
            else if(e instanceof Mob m&&SoulFight.get(e)!=null&&SoulFight.member(m,p)){
                var fight=SoulFight.get(e);fight.meter.add(t,8,fight.party);
            }
        }
        return full;
    }
    static void attack(LivingDamageEvent.Pre ev){
        if(BossGear.isActiveCast()||factor.get()!=null||!(ev.getSource().getDirectEntity() instanceof ServerPlayer p)||
           Training.isAbility(ev.getSource())||ev.getNewDamage()<=0)return;
        int k=held(p);var e=ev.getEntity();if(k<0||!valid(p,e))return;
        State s=state(p);long t=p.level().getGameTime();
        s.latest=e.getId();float damage=ev.getNewDamage();
        switch(k){
            case 0->{
                s.combo=min(3,s.combo+1);
                if(s.combo==3&&t>=s.comboReady){
                    s.combo=0;s.comboReady=t+140;s.speed=t+60;
                    attributes(p,k,true);
                }
                cue(p,e,k,min(2,s.combo));
            }
            case 1->{
                boolean fire=s.venus>t&&s.swords>0;
                if(fire){
                    s.swords=flowerCount(s.swords);damage+=skillDamage(s,e,3);
                    action(p,1,s.swords,e.getBoundingBox().getCenter());
                    if(s.swords==0){
                        damage+=skillDamage(s,e,6);s.venus=0;s.outcome=4;
                        for(var other:circle(p,e.position(),2.5))if(other!=e)deal(p,other,6);
                    }
                }
                if(flower(p,s,e,t,fire?2:1))damage+=6;
            }
            case 2->damage*=1+clamp((1-p.getHealth()/max(1,p.getMaxHealth()))/.9f,0f,1f)*.25f;
            case 3->{
                if(t>=s.boltReady&&p.getRandom().nextInt(100)<25){
                    s.boltReady=t+80;cue(p,e,k,1);damage+=5;
                }
            }
            case 4->{
                if(t>=s.clockReady&&e.hasEffect(MobEffects.MOVEMENT_SLOWDOWN)){
                    s.clockReady=t+100;SolPlayerMagic.reduceOtherCooldowns(p,4,15);cue(p,e,k,1);
                }
            }
            case 5->{
                if(s.weak.getOrDefault(e.getUUID(),0L)>t){
                    s.weak.remove(e.getUUID());damage+=skillDamage(s,e,8);frozen.remove(e);
                    action(p,5,0,e.getBoundingBox().getCenter());
                    if(e instanceof Mob m&&SoulFight.get(e)!=null&&SoulFight.member(m,p)){
                        var fight=SoulFight.get(e);fight.meter.add(t,12,fight.party);
                    }
                }
                if(frost(p,s,e,t,true))damage+=7;
            }
            case 6->{
                if(t>=s.drainReady){
                    s.drainReady=t+80;
                    float hp=p.getHealth(),mana=SolPlayerMagic.getMana(p);
                    p.heal(min(p.getMaxHealth()*.015f,damage*.04f));SolPlayerMagic.addMana(p,2);
                    s.healed=p.getHealth()-hp;s.mana=SolPlayerMagic.getMana(p)-mana;s.drain=t+20;
                    cue(p,e,k,1);
                }
            }
        }
        ev.setNewDamage(damage);
    }
    private static final ResourceLocation POWER=ResourceLocation.fromNamespaceAndPath("solrpg","weapon_power_delta");
    private static final ResourceLocation RUSH=ResourceLocation.fromNamespaceAndPath("solrpg","mercury_rush");
    private static void adjust(AttributeInstance attr,ResourceLocation id,double value,AttributeModifier.Operation op){
        if(attr==null)return;
        var old=attr.getModifier(id);
        if(old!=null&&old.amount()==value)return;
        if(old!=null)attr.removeModifier(id);
        if(value!=0)attr.addTransientModifier(new AttributeModifier(id,value,op));
    }
    static void attributes(ServerPlayer p,int k,boolean rush){
        double weight=weight(k,k<0?SolItems.bossGearId(p.getMainHandItem()):null);
        // Sol.apply already adds 0.25 per point. Apply only the difference.
        double delta=weight==1||!Sol.ready(p)?0:.25*(weight-1)*Sol.score(p,"power").get();
        adjust(p.getAttribute(Attributes.ATTACK_DAMAGE),POWER,delta,AttributeModifier.Operation.ADD_VALUE);
        adjust(p.getAttribute(Attributes.MOVEMENT_SPEED),RUSH,rush?.15:0,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        adjust(p.getAttribute(Attributes.ATTACK_SPEED),RUSH,rush?.08:0,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    }
    static void tick(ServerPlayer p){
        if(p.getAbsorptionAmount()<=0&&p.tickCount%20==0){
            var cap=p.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_ABSORPTION);
            if(cap!=null&&cap.hasModifier(SHIELD))cap.removeModifier(SHIELD);
        }
        int k=held(p);
        State previous=states.get(p);
        attributes(p,k,k==0&&previous!=null&&previous.level==p.level()&&previous.speed>p.level().getGameTime());
        if(k<0&&previous==null)return;
        if(!p.isAlive()||p.isSpectator()||BossRevive.busy(p)){reset(p);return;}
        State s=state(p);long t=p.level().getGameTime();
        if(s.slashAt>0&&t>=s.slashAt){
            s.slashAt=0;
            for(var uuid:s.sliced)if(s.level.getEntity(uuid) instanceof LivingEntity e)
                deal(p,e,s.enhanced?28:22,s.enhanced?1.5f:1f);
            s.sliced=List.of();
            sound(p,SoundEvents.PLAYER_ATTACK_SWEEP);
        }
        if(s.previous!=k){
            if(k!=0){s.combo=0;s.speed=0;}
            if(k!=5)s.weak.clear();
            s.previous=k;
        }
        if(s.war>0){
            if(k!=2){s.war=0;action(p,2,0,p.position());}
            else if(t>=s.war){
                s.war=0;
                float hp=p.getHealth()/max(1,p.getMaxHealth());
                for(var e:line(p,s.warDir,7,2.4))deal(p,e,warDamage(hp),warBreak(hp));
                sound(p,SoundEvents.ANVIL_LAND);
            }
        }
        if(t>=s.venus||k!=1){s.venus=0;s.swords=0;}
        if(k!=4&&s.anchor>t)action(p,4,0,p.position());
        if(k!=4)s.anchor=0;
        else if(s.anchor>0){
            if(t>=s.anchor){endAnchor(p,s,false);sync(p,s,4,t);}
            else if((s.anchor-t)%20==0||s.anchor-t==10||s.anchor-t==5)p.playNotifySound(SoundEvents.UI_BUTTON_CLICK.value(),net.minecraft.sounds.SoundSource.PLAYERS,.22f,1.5f);
        }
        for(var it=s.echoes.iterator();it.hasNext();){
            Echo a=it.next();if(t<a.when)continue;
            it.remove();
            if(a.id==null){
                for(var e:circle(p,a.at,5))deal(p,e,a.damage);
                sound(p,SoundEvents.PLAYER_SPLASH);
            }else if(s.level.getEntity(a.id) instanceof LivingEntity e&&valid(p,e)&&p.distanceToSqr(e)<400&&p.hasLineOfSight(e)){
                if(e.invulnerableTime>10&&t-a.when<6){s.retry=a;continue;}
                deal(p,e,a.damage,a.pressure);action(p,3,1,e.getBoundingBox().getCenter());
            }
        }
        if(s.retry!=null){s.echoes.add(s.retry);s.retry=null;}
        if(s.tree!=null){
            long age=t-s.tree.born;
            if(pulse(age))healZone(p,s.tree.center,t,false);
            if(age>=160)s.tree=null;
        }
        if(k==7&&p.getHealth()<p.getMaxHealth()&&t>=s.growthReady&&p.getLastHurtMobTimestamp()>0&&p.tickCount-p.getLastHurtMobTimestamp()<100){
            float before=p.getHealth();p.heal(p.getMaxHealth()*.01f);s.growthReady=t+100;
            if(p.getHealth()>before)cue(p,p,7,1);
        }
        if(t%40==0){
            s.scent.values().removeIf(m->m.expiry<=t&&m.icd<=t);
            s.frost.values().removeIf(m->m.expiry<=t&&m.icd<=t);
            s.weak.values().removeIf(v->v<=t);
        }
        if(k<0&&s.echoes.isEmpty()&&s.tree==null&&s.lock<=t&&s.comboReady<=t&&s.boltReady<=t&&s.clockReady<=t&&s.drainReady<=t&&s.growthReady<=t&&s.weak.isEmpty()&&s.scent.isEmpty()&&s.frost.isEmpty()&&s.combo==0)states.remove(p);
        if(k>=0&&t%2==0)sync(p,s,k,t);
    }
    static void freezeTick(long t){
        if(!frozen.isEmpty())for(var entry:frozen.entrySet()){
            var mob=entry.getKey();
            if(mob instanceof Mob enemy&&enemy.isAlive()&&entry.getValue()>t){
                enemy.getNavigation().stop();
                enemy.setDeltaMovement(0,enemy.getDeltaMovement().y,0);
            }
        }
        if(t%40==0){
            frozen.values().removeIf(v->v<=t);
            controlReady.values().removeIf(v->v<=t);
        }
    }
    private static class EpicTarget {
        static LivingEntity get(ServerPlayer p){
            var patch=yesman.epicfight.world.capabilities.EpicFightCapabilities.getEntityPatch(p,yesman.epicfight.world.capabilities.entitypatch.player.ServerPlayerPatch.class);
            return patch==null?null:patch.getTarget();
        }
    }
    static void sync(ServerPlayer p,State s,int k,long t){
        int target=-1,count=0,weak=0;
        if((k==1&&!s.scent.isEmpty())||(k==5&&(!s.frost.isEmpty()||!s.weak.isEmpty()))){
            var eye=p.getEyePosition();var end=eye.add(p.getLookAngle().scale(12));
            LivingEntity e=net.neoforged.fml.ModList.get().isLoaded("epicfight")?EpicTarget.get(p):null;
            if(e==null||!valid(p,e)||e.level()!=p.level()||e.distanceToSqr(p)>400||!p.hasLineOfSight(e))
                e=p.serverLevel().getEntitiesOfClass(LivingEntity.class,new AABB(eye,end).inflate(1),
                a->valid(p,a)&&a.getBoundingBox().inflate(.25).clip(eye,end).isPresent()&&p.hasLineOfSight(a))
                .stream().min(Comparator.comparingDouble(p::distanceToSqr)).orElse(null);
            if(e==null){
                var marks=k==1?s.scent:s.frost;
                double best=400;
                for(var entry:marks.entrySet()){
                    var uuid=entry.getKey();
                    if((entry.getValue().expiry<=t||entry.getValue().count==0)&&
                       !(k==5&&s.weak.getOrDefault(uuid,0L)>t))continue;
                    if(s.level.getEntity(uuid) instanceof LivingEntity mob&&mob.distanceToSqr(p)<best&&valid(p,mob)&&p.hasLineOfSight(mob)){
                        best=mob.distanceToSqr(p);e=mob;
                    }
                }
                if(e==null&&s.burst>t&&s.burstKey==k&&s.level.getEntity(s.burstTarget) instanceof LivingEntity b&&valid(p,b)&&p.hasLineOfSight(b))e=b;
            }
            if(e!=null){
                target=e.getId();
                var m=(k==1?s.scent:s.frost).get(e.getUUID());
                if(m!=null&&m.expiry>t)count=m.count;
                if(s.burst>t&&s.burstKey==k&&target==s.burstTarget)count=k==1?4:3;
                if(k==5&&s.weak.getOrDefault(e.getUUID(),0L)>t)weak=target;
            }
        }
        if(k==0)count=t<s.speed?3:min(2,s.combo);
        if(k==7)count=p.getLastHurtMobTimestamp()>0&&p.tickCount-p.getLastHurtMobTimestamp()<100&&p.getHealth()<p.getMaxHealth()?1:0;
        long passive=switch(k){case 0->s.speed;case 3->s.boltReady;case 4->s.clockReady;case 6->s.drainReady;case 7->s.growthReady;default->0;};
        long active=switch(k){case 1->s.venus;case 2->s.war;case 4->s.anchor;case 7->s.tree==null?0:s.tree.born+160;default->0;};
        String data=k+","+count+","+s.swords+","+passive+","+active+","+s.lock+","+weak+","+s.drain+","+Math.round(10*s.healed)+","+Math.round(10*s.mana);
        String extra=s.castKey+","+s.castAt+","+(k==4&&s.anchor>t?Math.round(1000*clamp((1-p.getHealth()/max(1,p.getMaxHealth()))/.8f,0f,1f)):0)+","+s.finish+","+s.outcome;
        extra+=","+s.blinkAt+","+target;
        var arcs=k==3&&t>=s.lock&&!p.getCooldowns().isOnCooldown(p.getMainHandItem().getItem())?chain(p):List.<LivingEntity>of();
        for(int i=0;i<4;i++)extra+=","+(i<arcs.size()?arcs.get(i).getId():-1);
        String snapshot=data+","+extra;
        if(!snapshot.equals(s.sent)||t%20==0){
            s.sent=snapshot;PacketDistributor.sendToPlayer(p,new Sol.Sync("@gear|my6hud|"+data+","+t+","+extra));
        }
    }
}
