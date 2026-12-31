package sol.magic;
import java.util.*;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.effect.*;

public class SolCloneEntity extends PathfinderMob {
    static final EntityDataAccessor<Integer> OWNER=SynchedEntityData.defineId(SolCloneEntity.class,EntityDataSerializers.INT);
    static final EntityDataAccessor<Integer> FORM=SynchedEntityData.defineId(SolCloneEntity.class,EntityDataSerializers.INT);
    boolean stationed;
    int flurryTicks,impact,fuse,giantCooldown,blockProjCd,wardProcs;
    boolean drainsMana;
    float chainMul=1.0f;
    enum Mode {ATTACK,FLANK,ORBIT,DECOY,SPIRIT}
    UUID ownerUuid;
    LivingEntity formationTarget;int formationEnd;
    String power;
    Mode mode=Mode.ATTACK;
    int cloneSlot,ttlTicks,guard,anchorTicks;
    Vec3 anchor;
    public SolCloneEntity(EntityType<? extends SolCloneEntity> type,Level world){
        super(type,world);xpReward=0;setCanPickUpLoot(false);setPersistenceRequired();
    }
    @Override protected void defineSynchedData(SynchedEntityData.Builder b){super.defineSynchedData(b);b.define(OWNER,-1);b.define(FORM,0);}
    public Entity owner(){return level().getEntity(getEntityData().get(OWNER));}
    @Override public boolean isAlliedTo(Entity e){
        var p=owner();return e==p||e instanceof SolCloneEntity c&&c.owner()==p||p!=null&&p!=this&&!(p instanceof SolCloneEntity)&&p.isAlliedTo(e)||super.isAlliedTo(e);
    }
    @Override public boolean hurt(net.minecraft.world.damagesource.DamageSource src, float amount){
        Entity atk=src.getEntity();
        if(atk!=null&&(atk==owner()||(owner()!=null&&atk.getUUID().equals(ownerUuid))
            ||(atk instanceof ServerPlayer sp&&MagicDamage.isAlly(sp,this))))return false;
        return super.hurt(src,amount);
    }
    @Override protected boolean shouldDropLoot(){return false;}
    @Override public boolean shouldDropExperience(){return false;}
    @Override public boolean canPickUpLoot(){return false;}
    @Override public void handleEntityEvent(byte event){
        if(event==87&&level().isClientSide){
            Accents.katsu(position(),getScale());
            SolLayers.hit(position());
            if(getScale()>1.8f){
                SolVfxEngine.spawnImpactDebris(position(),20,1.3f);
                SolVfxEngine.shakeNear(position(),2.2f,16,42);
            }
            return;
        }
        super.handleEntityEvent(event);
    }
    void prime(int delay){if(fuse==0)fuse=delay;}
    static Vec3 followPoint(Vec3 feet,float yaw){
        Vec3 f=Vec3.directionFromRotation(0,yaw);
        return feet.add(f.cross(new Vec3(0,1,0)).scale(1.25)).subtract(f.scale(.85)).add(0,.35,0);
    }
    void strike(){
        impact=14;swing(net.minecraft.world.InteractionHand.MAIN_HAND);
        level().broadcastEntityEvent(this,(byte)88);
    }
    void vanish(boolean burst){
        if(stationed&&owner() instanceof ServerPlayer user)Companions.endWard(user,this);
        if(isRemoved())return;
        if(level() instanceof ServerLevel l){
            if(giantCooldown>0&&owner() instanceof ServerPlayer user&&power.equals(SolPlayerMagic.getPowerId(user)))
                SolPlayerMagic.startCooldown(user,4,giantCooldown);
            if(burst){
                l.broadcastEntityEvent(this,(byte)87);
                l.sendParticles(ParticleTypes.EXPLOSION,getX(),getY()+1,getZ(),giantCooldown>0?14:2,1,.7,1,.05);
                l.playSound(null,blockPosition(),net.minecraft.sounds.SoundEvents.GENERIC_EXPLODE.value(),net.minecraft.sounds.SoundSource.PLAYERS,.8f,giantCooldown>0?.56f:1.25f);
            }
            l.sendParticles(ParticleTypes.POOF,getX(),getY()+.9,getZ(),14,.4,.6,.4,.05);
            l.sendParticles(ParticleTypes.SNOWFLAKE,getX(),getY()+.9,getZ(),14,.4,.6,.4,.1);
            if(owner() instanceof ServerPlayer p&&(burst||mode==Mode.DECOY)){
                boolean giant=giantCooldown>0;
                double blastR=giant?12.0:(3.0*chainMul);
                if(burst)TempTerrainManager.crater(p,position(),giant?8:3,giant?3:2,giant?240:140,TempTerrainManager.CraterStyle.SCORCHED);
                if(giant&&burst){
                    l.playSound(null,blockPosition(),net.minecraft.sounds.SoundEvents.WARDEN_SONIC_BOOM,net.minecraft.sounds.SoundSource.PLAYERS,1.8f,0.52f);
                    l.sendParticles(ParticleTypes.EXPLOSION_EMITTER,getX(),getY()+3.0,getZ(),6,3.0,2.0,3.0,0.05);
                }
                for(var e:l.getEntitiesOfClass(Mob.class,getBoundingBox().inflate(blastR),v->MagicDamage.aggressive(v)&&!isAlliedTo(v)&&!MagicDamage.isAlly(p,v)&&distanceToSqr(v)<=blastR*blastR)){
                    double dist=distanceTo(e);
                    float falloff=(giant&&dist>8.0)?(float)(1.0-0.4*((dist-8.0)/Math.max(1.0,blastR-8.0))):1.0f;
                    float baseDmg=giant?MagicDamage.skillBase(p,5):MagicDamage.skillBase(p,1);
                    if(burst&&MagicDamage.hit(p,e,baseDmg*chainMul*falloff*SolPlayerMagic.abilityPower(p,giant?4:0),giant?5:1))SolMagicNet.hit(p,e);
                    e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,giant?60:36,2));
                }
            }
        }
        discard();
    }
    @Override public void die(net.minecraft.world.damagesource.DamageSource src){if(owner() instanceof ServerPlayer p && mode!=Mode.SPIRIT&&mode!=Mode.DECOY&&src.getEntity() instanceof Enemy)
            SupernaturalPowersServer.refund(p);
        super.die(src);vanish(mode!=Mode.SPIRIT&&mode!=Mode.DECOY);}
    @Override public void tick(){
        super.tick();
        if(level().isClientSide)return;
        if(!(owner() instanceof ServerPlayer p)||!p.getUUID().equals(ownerUuid)||!p.isAlive()||p.isRemoved()
            ||!power.equals(SolPlayerMagic.getPowerId(p))||--ttlTicks<=0||distanceToSqr(p)>48*48){vanish(false);return;}
        if(fuse>0){
            ((ServerLevel)level()).sendParticles(ParticleTypes.FLAME,getX(),getY()+getBbHeight()*.5,getZ(),8,.35,.7,.35,.03);
            if(--fuse==0){vanish(true);return;}
        }
        if(guard>0)guard--;
        if(drainsMana&&mode==Mode.ATTACK&&giantCooldown==0&&!SolPlayerMagic.drainSustained(p,0.09f)){vanish(false);return;}
        if(mode==Mode.SPIRIT){
            if(!SolPlayerMagic.drainSustained(p,.075f)){vanish(false);return;}
            if(blockProjCd>0)blockProjCd--;
            else{
                var proj=level().getEntitiesOfClass(net.minecraft.world.entity.projectile.Projectile.class,p.getBoundingBox().inflate(3.5),pr->pr.getOwner()!=p&&!MagicDamage.isAlly(p,pr.getOwner())).stream().findFirst().orElse(null);
                if(proj!=null){
                    if(proj.getOwner() instanceof LivingEntity shooter)Training.hit(p,shooter,2);
                    proj.discard();blockProjCd=SupernaturalPowersServer.spiritProjBlockCd(p);
                    SolPlayerMagic.restoreMana(p,5.0f);
                    SolPlayerMagic.reduceCooldown(p,3,20);
                    ((ServerLevel)level()).playSound(null,proj.blockPosition(),net.minecraft.sounds.SoundEvents.SHIELD_BLOCK,net.minecraft.sounds.SoundSource.PLAYERS,0.9f,1.25f);
                    ((ServerLevel)level()).sendParticles(ParticleTypes.END_ROD,proj.getX(),proj.getY(),proj.getZ(),8,.15,.15,.15,.04);
                    net.neoforged.neoforge.network.PacketDistributor.sendToPlayersNear((ServerLevel)level(),null,getX(),getY(),getZ(),96.0,
                        new SolMagicNet.Motion(p.getId(),"sol_ho_linh",12,0));
                }
            }
            if(stationed&&--anchorTicks<=0)Companions.endWard(p,this);
            setDeltaMovement(Vec3.ZERO);
            boolean flurry=flurryTicks>0;
            if(flurry)flurryTicks--;
            setPos(stationed?anchor:flurry?p.getEyePosition().add(p.getLookAngle().scale(3.2)).add(0,-.5,0):followPoint(p.position(),p.getYRot()));
            if(stationed&&tickCount%10==1){
                var enemy=level().getEntitiesOfClass(Mob.class,getBoundingBox().inflate(2.5,3,2.5),
                    e->MagicDamage.aggressive(e)&&e.isAlive()&&!isAlliedTo(e)&&!MagicDamage.isAlly(p,e)&&hasLineOfSight(e))
                    .stream().min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
                if(enemy!=null){
                    getLookControl().setLookAt(enemy,40,40);strike();
                    if(Training.hurt(enemy,p.damageSources().indirectMagic(this,p),4f*SolPlayerMagic.abilityPower(p))){

                        SolMagicNet.hit(p,enemy);
                        enemy.knockback(.68,getX()-enemy.getX(),getZ()-enemy.getZ());
                    }
                }
            }
            if(impact>0)impact--;
            getEntityData().set(FORM,stationed?(impact>0?5:2):flurry?8:impact>0?6:0);
            return;
        }
        if(formationTarget==null?tickCount%4!=1:(formationEnd-tickCount)%4!=0)return;
        var enemies=level().getEntitiesOfClass(Mob.class,getBoundingBox().inflate(giantCooldown>0?28:10),e->MagicDamage.aggressive(e)&&e.isAlive()&&!isAlliedTo(e)&&!MagicDamage.isAlly(p,e));
        for(var e:enemies)if(distanceToSqr(e)<(giantCooldown>0?784:64)&&!MagicDamage.boss(e)&&e.getMaxHealth()<150&&e.hasLineOfSight(this))e.setTarget(this);
        if(mode==Mode.DECOY){getNavigation().stop();return;}
        LivingEntity target=p.getLastHurtMob();
        if(p.tickCount-p.getLastHurtMobTimestamp()>160)target=null;
        if(target==null||MagicDamage.isAlly(p,target)||!target.isAlive()||isAlliedTo(target)||target instanceof net.minecraft.world.entity.player.Player||distanceToSqr(target)>144)
            target=enemies.stream().min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
        if(formationTarget!=null){
            if(tickCount>=formationEnd||!formationTarget.isAlive()||formationTarget.level()!=level()||!NaturalPowersServer.validTarget(p,formationTarget))formationTarget=null;
            else target=formationTarget;
        }
        double a=cloneSlot*Math.PI/3+tickCount*.02;
        Vec3 goal=target!=null?target.position():p.position();
        {
            if(target==null||formationTarget==null&&mode!=Mode.ATTACK&&tickCount<20)goal=goal.add(Math.cos(a)*2.85,0,Math.sin(a)*2.85);
            if(goal.distanceToSqr(position())>1)getNavigation().moveTo(goal.x,goal.y,goal.z,1.23);
        }
        if(target!=null){
            getLookControl().setLookAt(target,40,40);
            if(distanceToSqr(target)<5&&hasLineOfSight(target)&&(formationTarget==null?tickCount%16==1:(formationEnd-tickCount)%16==0)){
                impact=11;
                swing(net.minecraft.world.InteractionHand.MAIN_HAND);
                float hitDmg=(formationTarget!=null?5f:3f)*SolPlayerMagic.abilityPower(p);
                if(Training.hurt(target,p.damageSources().indirectMagic(this,p),hitDmg)){

                    SolPassives.cloneHit(p);
                    SolMagicNet.hit(p,target);
                }
            }
        }
    }
}
