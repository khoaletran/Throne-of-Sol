package sol.magic;
import java.util.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.level.ClipContext;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.bus.api.IEventBus;
import static sol.magic.SolCloneEntity.Mode.*;

final class Companions {
    static final DeferredRegister<EntityType<?>> TYPES=DeferredRegister.create(Registries.ENTITY_TYPE,"solrpg");
    static final java.util.function.Supplier<EntityType<SolCloneEntity>> CLONE=TYPES.register("sol_clone",()->EntityType.Builder.<SolCloneEntity>of(SolCloneEntity::new,MobCategory.MISC).sized(.6f,1.8f).noSave().noSummon().clientTrackingRange(8).build("solrpg:sol_clone"));
    static final java.util.function.Supplier<EntityType<SolSpiritEntity>> SPIRIT=TYPES.register("sol_spirit",()->EntityType.Builder.<SolSpiritEntity>of(SolSpiritEntity::new,MobCategory.MISC).sized(.55f,.64f).noSave().noSummon().clientTrackingRange(8).build("solrpg:sol_spirit"));
    static void register(IEventBus bus){
        TYPES.register(bus);
        bus.addListener((EntityAttributeCreationEvent ev)->{
            var attr=Mob.createMobAttributes().add(Attributes.MAX_HEALTH,14).add(Attributes.MOVEMENT_SPEED,.31).add(Attributes.ATTACK_DAMAGE,3).build();
            ev.put(CLONE.get(),attr);ev.put(SPIRIT.get(),attr);
        });
        NeoForge.EVENT_BUS.addListener((LivingDamageEvent.Pre ev)->{
            if(ev.getEntity() instanceof ServerPlayer p&&"sol_ho_linh".equals(SolPlayerMagic.getPowerId(p))&&ev.getNewDamage()>0&&!ev.getSource().is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)){
                var spirit=spirit(p);
                if(spirit!=null&&spirit.guard>0){
                    if(spirit.impact==0){
                        if(ev.getSource().getEntity() instanceof Mob enemy)enemy.knockback(.6,p.getX()-enemy.getX(),p.getZ()-enemy.getZ());
                        SolPlayerMagic.restoreMana(p,10.0f);
                        SolPlayerMagic.reduceCooldown(p,3,40);
                    }
                    spirit.impact=8;ev.setNewDamage(ev.getNewDamage()*.60f);
                }
            }
        });
    }
    static List<SolCloneEntity> list(ServerPlayer p){
        return p.serverLevel().getEntitiesOfClass(SolCloneEntity.class,p.getBoundingBox().inflate(64),c->p.getUUID().equals(c.ownerUuid)&&c.isAlive());
    }
    static SolCloneEntity spirit(ServerPlayer p){return list(p).stream().filter(c->c instanceof SolSpiritEntity).findFirst().orElse(null);}
    static SolCloneEntity giant(ServerPlayer p){return list(p).stream().filter(c->c.giantCooldown>0).findFirst().orElse(null);}
    static void clear(ServerPlayer p){for(var c:list(p))c.discard();}
    static boolean safe(ServerPlayer p,Vec3 point){
        var l=p.serverLevel();
        var box=p.getBoundingBox().move(point.subtract(p.position())).deflate(.001);
        return l.getWorldBorder().isWithinBounds(box)&&l.noCollision(p,box)&&!l.noCollision(p,box.move(0,-.12,0))
            &&!l.containsAnyLiquid(box)&&point.y>l.getMinBuildHeight();
    }
    static Vec3 destination(ServerPlayer p,double range){
        var eye=p.getEyePosition();var l=p.serverLevel();
        Vec3 dir=p.getLookAngle();
        double max=eye.distanceTo(p.pick(range,0,false).getLocation());
        for(double d=max;d>=1;d-=.4){
            Vec3 v=eye.add(dir.scale(d)).add(0,.45,0);
            var hit=l.clip(new ClipContext(v,v.add(0,-4.5,0),ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p));
            if(hit.getType()==HitResult.Type.BLOCK&&safe(p,hit.getLocation()))return hit.getLocation();
        }
        return null;
    }
    static SolCloneEntity spawn(ServerPlayer p,SolCloneEntity.Mode mode,int index,Vec3 v,int ttl){
        var l=p.serverLevel();
        SolCloneEntity c=mode==SolCloneEntity.Mode.SPIRIT?SPIRIT.get().create(l):CLONE.get().create(l);
        if(c==null)return null;
        c.ownerUuid=p.getUUID();c.getEntityData().set(SolCloneEntity.OWNER,p.getId());
        c.power=SolPlayerMagic.getPowerId(p);c.cloneSlot=index;c.mode=mode;c.ttlTicks=ttl;
        c.moveTo(v.x,v.y,v.z,p.getYRot(),0);
        if(!l.noCollision(c))c.setPos(p.position());
        if(!l.addFreshEntity(c))return null;
        return c;
    }
    static void decoy(ServerPlayer p){clear(p);spawn(p,DECOY,0,p.position(),100);}
    static boolean cast(ServerPlayer p,SolMagicRegistry.SkillSpec s){
        var all=list(p);int slot=s.slot();String k=s.slug();
        if(k.equals("goi_linh")&&spirit(p)!=null){spirit(p).vanish(false);return true;}
        if(k.equals("hop_linh")&&SupernaturalPowersServer.isMerged(p)){
            SupernaturalPowersServer.unmerge(p);
            p.displayClientMessage(net.minecraft.network.chat.Component.literal("§7[Hộ Linh] Đã tách hợp thể."),true);
            return true;
        }

        boolean clone=SolPlayerMagic.getPowerId(p).equals("sol_phan_than");
        if(clone&&slot==4){
            var g=giant(p);
            if(g!=null){
                if(g.fuse>0)return false;
                g.prime(6);
                p.displayClientMessage(net.minecraft.network.chat.Component.literal("§c[Phân Thân] Kích nổ Cự Ảnh!"),true);
                return true;
            }
        }
        if(SolPlayerMagic.cooldownLeft(p,slot)>0)return false;
        if(clone){
            var smalls=all.stream().filter(c->c.giantCooldown==0&&!(c instanceof SolSpiritEntity)).toList();
            if(slot==0&&smalls.isEmpty()){SolPlayerMagic.fail(p,"Chưa có phân thân nhỏ để kích nổ");return false;}
            if(slot==1){
                int maxClones=Math.min(3,1+SolPlayerMagic.mastery(p)/20);
                if(all.stream().filter(c->c.mode==ATTACK&&c.giantCooldown==0).count()>=maxClones){
                    SolPlayerMagic.fail(p,"Tối đa "+maxClones+" phân thân ở Mastery hiện tại.");
                    return false;
                }
            }
        }
        var unit=all.stream().filter(c->clone!=(c instanceof SolSpiritEntity)).min(Comparator.comparingDouble(p::distanceToSqr)).orElse(null);
        if(!clone&&slot!=0&&unit==null){SolPlayerMagic.fail(p,"Hãy gọi Hộ Linh trước");return false;}
        boolean swap=k.equals("gia_the")||(k.equals("che_chu")&&unit!=null&&unit.stationed);
        Vec3 dest=null;
        if(swap){
            boolean stationedSpirit=!clone&&unit!=null&&(unit.stationed||unit.anchorTicks>0);
            double maxSwapDist=stationedSpirit?48.0:24.0;
            if(unit==null||unit.distanceTo(p)>maxSwapDist){SolPlayerMagic.fail(p,"Chưa có đồng hành ở gần");return false;}
            var v=(stationedSpirit&&unit.anchor!=null&&unit.position().distanceToSqr(unit.anchor)>4.0)?unit.anchor:unit.position().add(0,.5,0);
            // A hovering companion can straddle a ledge or a temporary crater rim.
            for(int i=0;i<9;i++){
                double angle=(i-1)*Math.PI/4;
                var from=i==0?v:v.add(Math.cos(angle),.5,Math.sin(angle));
                var hit=p.level().clip(new ClipContext(from,from.add(0,-8,0),ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p));
                if(hit.getType()!=HitResult.Type.BLOCK||!safe(p,hit.getLocation()))continue;
                if(i!=0&&p.level().clip(new ClipContext(v,from,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p)).getType()!=HitResult.Type.MISS)continue;
                dest=hit.getLocation();break;
            }
            if(dest==null){SolPlayerMagic.fail(p,"Không có chỗ đứng an toàn cạnh đồng hành");return false;}
        }
        if(!SolPlayerMagic.consumeMana(p,k.equals("goi_linh")?.125f:s.manaCost()))return false;
        if(!clone&&slot!=4)SolPlayerMagic.startCooldown(p,slot,s.cooldownTicks());
        if(clone&&slot!=4)SolPlayerMagic.startCooldown(p,slot,s.cooldownTicks());
        if(clone&&slot==0){
            var smalls=all.stream().filter(c->c.giantCooldown==0&&!(c instanceof SolSpiritEntity)).toList();
            int delay=4;
            for(var c:smalls){
                int nearby=0;
                for(var o:smalls)if(o!=c&&o.position().distanceToSqr(c.position())<49.0)nearby++;
                c.chainMul=Math.min(1.9f,1.0f+0.3f*nearby);
                c.prime(delay);delay+=4;
            }
            return true;
        }
        var start=p.position();var dir=CutSpaceServer.horizontalForward(p);
        if(clone&&swap){
            unit.teleportTo(start.x,start.y,start.z);
            p.teleportTo(dest.x,dest.y,dest.z);
            unit.prime(5);
            for(var at:List.of(start,dest)){
                p.serverLevel().sendParticles(net.minecraft.core.particles.ParticleTypes.POOF,at.x,at.y+1,at.z,20,.5,.65,.5,.08);
                for(var e:p.level().getEntitiesOfClass(Mob.class,new AABB(at,at).inflate(3),e->e instanceof net.minecraft.world.entity.monster.Enemy))
                    e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,36,2));
            }
            SupernaturalPowersServer.companionFx(p,slot,start,dest);
            return true;
        }
        if(clone){
            int count=slot==3?3:1;
            while(all.size()+count>6){
                var oldest=all.stream().filter(c->c.giantCooldown==0).max(Comparator.comparingInt(c->c.tickCount)).orElseThrow();
                all.remove(oldest);oldest.vanish(false);
            }
            Vec3 center=slot==3?destination(p,9):start;
            if(center==null)center=start;
            for(int i=0;i<count;i++){
                double a=slot==3?2*Math.PI*i/3:slot==4?Math.PI/2:all.size()*2.4;
                Vec3 v=center.add(dir.scale(2.85*Math.sin(a))).add(dir.cross(new Vec3(0,1,0)).scale(2.85*Math.cos(a)));
                var copy=spawn(p,slot==3?FLANK:ATTACK,i,v,slot==4?500:slot==1?Integer.MAX_VALUE:240);
                if(copy==null){if(slot==4)SolPlayerMagic.restoreMana(p,s.manaCost());return false;}
                if(slot==1)copy.drainsMana=true;
                if(slot==4){
                    // Player skin giant clone: exactly 6 blocks tall (1.8 * 3.33 = 6.0)
                    copy.getAttribute(Attributes.SCALE).setBaseValue(3.33);
                    copy.getAttribute(Attributes.MAX_HEALTH).setBaseValue(180);copy.setHealth(180);
                    if(!p.serverLevel().noCollision(copy)){copy.setPos(start);}
                    copy.giantCooldown=s.cooldownTicks();
                }
            }
            SupernaturalPowersServer.companionFx(p,slot,start,center);
            return true;
        }
        if(slot==4){
            clear(p);SupernaturalPowersServer.merge(p);
            p.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED,40,2,true,false));
            p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE,40,0,true,false));
            net.neoforged.neoforge.network.PacketDistributor.sendToPlayersNear(p.serverLevel(),null,p.getX(),p.getY(),p.getZ(),96.0,
                new SolMagicNet.NaturalVfxPayload(p.getId(),p.tickCount,SolPlayerMagic.getPowerId(p),(byte)5,start.x,start.y,start.z,start.x,start.y,start.z,0,1,2,3,6000,p.serverLevel().getRandom().nextLong()));
            return true;
        }
        if(slot==2){ // S3 Linh Trận & Hoán Vị (CHANGE)
            if(unit!=null&&unit.stationed){
                unit.teleportTo(start.x,start.y,start.z);
                unit.anchor=start.add(0,.6,0);unit.anchorTicks=Math.max(unit.anchorTicks,1);
                p.teleportTo(dest.x,dest.y,dest.z);
                for(var at:List.of(start,dest)){
                    p.serverLevel().sendParticles(net.minecraft.core.particles.ParticleTypes.POOF,at.x,at.y+1,at.z,20,.5,.65,.5,.08);
                    for(var e:p.level().getEntitiesOfClass(Mob.class,new AABB(at,at).inflate(4),e->e instanceof net.minecraft.world.entity.monster.Enemy))
                        e.knockback(.95,at.x-e.getX(),at.z-e.getZ());
                }
            }else{
                unit.ttlTicks=Integer.MAX_VALUE;
                unit.anchor=p.pick(16,0,false).getLocation().subtract(p.getLookAngle().scale(.45)).add(0,.45,0);
                unit.stationed=true;unit.anchorTicks=200;unit.guard=200;unit.travel=0;
                net.neoforged.neoforge.network.PacketDistributor.sendToPlayersNear(p.serverLevel(),null,unit.anchor.x,unit.anchor.y,unit.anchor.z,96.0,
                    new SolMagicNet.NaturalVfxPayload(p.getId(),p.tickCount,SolPlayerMagic.getPowerId(p),(byte)3,unit.anchor.x,unit.anchor.y,unit.anchor.z,unit.anchor.x,unit.anchor.y,unit.anchor.z,0,1,7,7.5f,200,p.serverLevel().getRandom().nextLong()));
            }
            return true;
        }
        if(slot==3){ // S4 Linh Phá Trảm (16m execute slash)
            Vec3 eye=p.getEyePosition(),aim=p.getLookAngle().normalize();
            Vec3 end=eye.add(aim.scale(16.0));
            for(var e:p.serverLevel().getEntitiesOfClass(LivingEntity.class,new AABB(eye,end).inflate(2.5),ev->NaturalPowersServer.validTarget(p,ev))){
                Vec3 rel=e.getBoundingBox().getCenter().subtract(eye);
                double af=rel.dot(aim);
                if(af<-0.5||af>16.0||rel.subtract(aim.scale(af)).length()>2.5+e.getBbWidth()*0.5)continue;
                float execMul=e.getHealth()<e.getMaxHealth()*0.5f?1.35f:1.0f;
                if(MagicDamage.hit(p,e,34f*SolPlayerMagic.abilityPower(p)*ChargeSystem.factor()*execMul))SolMagicNet.hit(p,e);
            }
            for(int i=3;i<=14;i+=3)TempTerrainManager.crater(p,p.position().add(dir.scale(i)),1.2,1,120,TempTerrainManager.CraterStyle.STONE);
            p.serverLevel().playSound(null,p.blockPosition(),net.minecraft.sounds.SoundEvents.PLAYER_ATTACK_STRONG,net.minecraft.sounds.SoundSource.PLAYERS,1.2f,0.65f);
            net.neoforged.neoforge.network.PacketDistributor.sendToPlayersNear(p.serverLevel(),null,eye.x,eye.y,eye.z,96.0,
                new SolMagicNet.NaturalVfxPayload(p.getId(),p.tickCount,SolPlayerMagic.getPowerId(p),(byte)4,eye.x,eye.y-0.3,eye.z,end.x,end.y,end.z,(float)aim.x,(float)aim.z,2.5f,4.5f,18,p.serverLevel().getRandom().nextLong()));
            return true;
        }
        if(unit==null)unit=spawn(p,SolCloneEntity.Mode.SPIRIT,0,start.add(0,1.5,0),Integer.MAX_VALUE);
        if(unit!=null){unit.ttlTicks=Integer.MAX_VALUE;unit.anchorTicks=0;}
        SupernaturalPowersServer.companionFx(p,slot,start,unit!=null?unit.position():p.position());
        return true;
    }
}
