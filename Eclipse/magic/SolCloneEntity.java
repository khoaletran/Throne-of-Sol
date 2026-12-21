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
    int travel,impact,fuse,giantCooldown,blockProjCd;
    boolean drainsMana;
    float chainMul=1.0f;
    enum Mode {ATTACK,FLANK,ORBIT,DECOY,SPIRIT}
    UUID ownerUuid;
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
        if(atk!=null&&(atk==owner()||(owner()!=null&&atk.getUUID().equals(ownerUuid))))return false;
        return super.hurt(src,amount);
    }
    @Override protected boolean shouldDropLoot(){return false;}
    @Override public boolean shouldDropExperience(){return false;}
    @Override public boolean canPickUpLoot(){return false;}
    @Override public void handleEntityEvent(byte event){
        if(event==87&&level().isClientSide){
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
    void vanish(boolean burst){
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
                double blastR=giant?24.0:(3.0*chainMul);
                if(burst)TempTerrainManager.crater(p,position(),giant?11:3,giant?4:2,giant?240:140,TempTerrainManager.CraterStyle.SCORCHED);
                if(giant&&burst){
                    l.playSound(null,blockPosition(),net.minecraft.sounds.SoundEvents.WARDEN_SONIC_BOOM,net.minecraft.sounds.SoundSource.PLAYERS,1.8f,0.52f);
                    l.sendParticles(ParticleTypes.EXPLOSION_EMITTER,getX(),getY()+3.0,getZ(),6,3.0,2.0,3.0,0.05);
                }
                for(var e:l.getEntitiesOfClass(Mob.class,getBoundingBox().inflate(blastR),v->v instanceof Enemy&&!isAlliedTo(v)&&distanceToSqr(v)<=blastR*blastR)){
                    double dist=distanceTo(e);
                    float falloff=(giant&&dist>12.0)?(float)(1.0-0.4*((dist-12.0)/12.0)):1.0f;
                    if(burst&&MagicDamage.hit(p,e,(giant?100f:7f)*chainMul*falloff*SolPlayerMagic.abilityPower(p),giant?5:1))SolMagicNet.hit(p,e);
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
            if(!SolPlayerMagic.drainSustained(p,.125f)){vanish(false);return;}
            if(blockProjCd>0)blockProjCd--;
            else{
                var proj=level().getEntitiesOfClass(net.minecraft.world.entity.projectile.Projectile.class,p.getBoundingBox().inflate(3.5),pr->pr.getOwner()!=p).stream().findFirst().orElse(null);
                if(proj!=null){
                    proj.discard();blockProjCd=80;impact=8;
                    SolPlayerMagic.restoreMana(p,12.0f);
                    SolPlayerMagic.reduceCooldown(p,3,40);
                    ((ServerLevel)level()).sendParticles(ParticleTypes.END_ROD,proj.getX(),proj.getY(),proj.getZ(),6,.15,.15,.15,.04);
                }
            }
            if(anchorTicks>0&&!stationed){
                if(position().distanceToSqr(anchor)<.5)stationed=true;
                else if(++travel>70){anchorTicks=0;travel=-18;}
            }
            if(travel<0)travel++;
            if(impact>0)impact--;
            getEntityData().set(FORM,guard>0?(impact>0?7:4):stationed?(impact>0?5:2):anchorTicks>0?1:travel<0?3:impact>0?6:0);
        }
        if(mode==Mode.SPIRIT&&stationed&&anchor!=null&&tickCount%8==0&&level() instanceof ServerLevel sl){
            for(int i=-2;i<=2;i+=2){
                sl.sendParticles(ParticleTypes.END_ROD,anchor.x+i,anchor.y+0.2,anchor.z-2.5,1,0,0,0,0);
                sl.sendParticles(ParticleTypes.END_ROD,anchor.x+i,anchor.y+0.2,anchor.z+2.5,1,0,0,0,0);
                sl.sendParticles(ParticleTypes.END_ROD,anchor.x-2.5,anchor.y+0.2,anchor.z+i,1,0,0,0,0);
                sl.sendParticles(ParticleTypes.END_ROD,anchor.x+2.5,anchor.y+0.2,anchor.z+i,1,0,0,0,0);
            }
        }
        if(tickCount%4!=1)return;
        var enemies=level().getEntitiesOfClass(Mob.class,getBoundingBox().inflate(giantCooldown>0?28:10),e->e instanceof Enemy&&e.isAlive()&&!isAlliedTo(e));
        if(mode!=Mode.SPIRIT)for(var e:enemies)if(distanceToSqr(e)<(giantCooldown>0?784:64)&&e.getMaxHealth()<150&&e.hasLineOfSight(this))e.setTarget(this);
        if(mode==Mode.DECOY){getNavigation().stop();return;}
        LivingEntity target=p.getLastHurtMob();
        if(p.tickCount-p.getLastHurtMobTimestamp()>160)target=null;
        if(target==null||!target.isAlive()||isAlliedTo(target)||target instanceof net.minecraft.world.entity.player.Player||distanceToSqr(target)>144)
            target=enemies.stream().min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
        if(mode==Mode.SPIRIT&&stationed&&anchor!=null){
            target=level().getEntitiesOfClass(Mob.class,new AABB(anchor,anchor).inflate(2.5,3.0,2.5),e->e instanceof Enemy&&e.isAlive()&&!isAlliedTo(e))
                .stream().min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
        }else if(mode==Mode.SPIRIT&&(travel<0||anchorTicks>0&&!stationed||anchorTicks==0&&target!=p.getLastHurtMob()))target=null;
        if(guard>0)target=null;
        double a=cloneSlot*Math.PI/3+tickCount*.02;
        Vec3 goal=target!=null?target.position():p.position();
        if(drainsMana&&mode==Mode.ATTACK&&giantCooldown==0&&!SolPlayerMagic.drainSustained(p,0.09f)){vanish(false);return;}
        if(mode==Mode.SPIRIT){
            if(guard>0)goal=p.getEyePosition().add(p.getLookAngle().scale(1.25)).add(0,-.4,0);
            else if(stationed)goal=anchor;
            else if(target!=null)goal=goal.add(0,.8,0);
            else if(anchorTicks>0)goal=anchor;
            else goal=p.position().add(CutSpaceServer.horizontalForward(p).cross(new Vec3(0,1,0)).scale(1.32)).subtract(CutSpaceServer.horizontalForward(p).scale(.42)).add(0,1.65+.12*Math.sin(a*5),0);
            Vec3 diff=goal.subtract(position());setDeltaMovement(diff.normalize().scale(Math.min(.62,diff.length()*.25)));
        }else{
            if(target==null||mode!=Mode.ATTACK&&tickCount<20)goal=goal.add(Math.cos(a)*2.85,0,Math.sin(a)*2.85);
            if(goal.distanceToSqr(position())>1)getNavigation().moveTo(goal.x,goal.y,goal.z,1.23);
        }
        if(target!=null){
            getLookControl().setLookAt(target,40,40);
            if(distanceToSqr(target)<(stationed?25:5)&&hasLineOfSight(target)&&tickCount%(stationed?10:16)==1){
                impact=11;
                swing(net.minecraft.world.InteractionHand.MAIN_HAND);
                if(target.hurt(p.damageSources().indirectMagic(this,p),(stationed?4f:3f)*SolPlayerMagic.abilityPower(p))){
                    SolMagicNet.hit(p,target);
                    if(anchorTicks>0)target.knockback(.68,getX()-target.getX(),getZ()-target.getZ());
                }
            }
        }
    }
}
