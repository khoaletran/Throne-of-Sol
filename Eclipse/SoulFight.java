package sol;

import java.util.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.tags.*;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import static sol.BossArt.*;
import static sol.Conquest.persistent;

/** One server-owned encounter; no scoreboard, commands or saved player state. */
final class SoulFight {
    static final Map<ServerPlayer,Integer> engaged=new WeakHashMap<>();
    final SoulRules.Meter meter=new SoulRules.Meter();
    final SoulRules.Weak weak;
    final String id;
    final SoulTargets targets=new SoulTargets();
    final Map<UUID,SoulRules.Fighter> fighters=new HashMap<>();
    int party=1,phase=1;
    double postureMult=1.0;
    boolean perfect,breached;
    final SoulRaid raid=new SoulRaid();
    long suppressed,opportunity;
    double facing;
    SoulFight(String id){this.id=id;weak=SoulRules.weak(id);}
    static SoulFight get(Entity e){
        if(!(e instanceof Mob m)||!BossCombat.custom(m))return null;
        BossMind mind=BossCombat.minds.get(m.getUUID());
        return mind==null?null:mind.soul;
    }
    static DamageSource source(Mob m,Move move){
        var normal=m.damageSources().mobAttack(m);
        if(SoulRules.cue(move)!=SoulRules.Cue.EVADE)return normal;
        return new DamageSource(normal.typeHolder(),m){
            @Override public boolean is(TagKey<DamageType> key){
                return key.equals(DamageTypeTags.BYPASSES_SHIELD)||
                    key.location().toString().equals("epicfight:unblockable")||super.is(key);
            }
        };
    }
    SoulRules.Fighter fighter(ServerPlayer p){return fighters.computeIfAbsent(p.getUUID(),k->new SoulRules.Fighter());}
    static boolean member(Mob m,ServerPlayer p){
        return p.level()==m.level()&&BossCombat.eligible(m,p)&&persistent(m).getBoolean("in"+p.getUUID())
                &&(persistent(m).getBoolean("rematch")||Ritual.stage(p)==persistent(m).getInt("ritualStep"))&&p.distanceToSqr(m)<96*96
                &&Courts.inside(m,p.position());
    }
    static void signal(ServerPlayer p,String msg,SoundEvent sound){
        p.displayClientMessage(Component.literal(msg),true);
        p.playNotifySound(sound,SoundSource.PLAYERS,.55f,1.2f);
    }
    static final int DEF_NONE=0, DEF_BLOCK=1, DEF_PARRY=2, DEF_BREAK=3;
    // Epic Fight calls this during the real damage resolution, never on a key press.
    static boolean defense(ServerPlayer p,Entity attacker,boolean dodge,boolean precise){
        return defenseResult(p,attacker,dodge,precise)!=DEF_NONE;
    }
    static int defenseResult(ServerPlayer p,Entity attacker,boolean dodge,boolean precise){
        var state=get(attacker);
        if(state==null||!(attacker instanceof Mob m)||!member(m,p))return DEF_NONE;
        var cast=BossCombat.casts.get(m.getUUID());
        if(cast==null||cast.move().support()||BossCombat.activeBossEldenDamage()<=0)return DEF_NONE;
        var d=persistent(m);
        String key="touch_"+p.getUUID();
        if(d.getLong(key)==cast.start()||(!dodge&&SoulRules.cue(cast.move())==SoulRules.Cue.EVADE))return DEF_NONE;
        d.putLong(key,cast.start());
        long now=m.level().getGameTime();
        var f=state.fighter(p);
        state.perfect|=precise;
        String blade=SolItems.planetaryKatanaSlug(p.getMainHandItem());
        if(precise&&dodge&&"katana_saturn".equals(blade)&&now>=d.getLong("chrono"+p.getUUID())){
            d.putLong("chrono"+p.getUUID(),now+60);
            sol.magic.SolPlayerMagic.reduceOtherCooldowns(p,-1,30);
        }
        if(precise&&!dodge&&"katana_earth".equals(blade)&&now>=d.getLong("tree"+p.getUUID())){
            d.putLong("tree"+p.getUUID(),now+200);
            sol.magic.SolPlayerMagic.grantShieldHp(p,p.getMaxHealth()*.04f);
        }
        if(precise)SoulProgress.action(m,p,dodge?1:2);
        if(dodge){
            if(precise){
                f.dodgeUntil=now+30;
                signal(p,"§bNé hoàn hảo  §f•  +30% phá thế",SoundEvents.PLAYER_ATTACK_SWEEP);
                ((ServerLevel)m.level()).sendParticles(ParticleTypes.CLOUD,p.xo,p.yo+.8,p.zo,7,.23,.4,.23,.01);
            }
            return precise?DEF_PARRY:DEF_BLOCK;
        }else{
            f.counterUntil=now+(precise?24:14);
            state.meter.add(now,precise?19:2,state.party,state.postureMult);
            if(precise){
                BossCombat.minds.get(m.getUUID()).memory(p.getUUID()).recordParry(now);
                p.displayClientMessage(Component.literal("§6Đỡ hoàn hảo  §f•  Phản công!"),true);
                return DEF_PARRY;
            }else{
                if(SoulRules.cue(cast.move())==SoulRules.Cue.HEAVY){
                    float[] after=null;
                    if(Sol.trainingEnabled()){
                        float[] st=EpicFightCompat.playerStamina(p);
                        float drain=Math.max(6f,(st[1]>0f?st[1]:25f)*0.30f);
                        after=EpicFightCompat.drainStamina(p,drain,30);
                    }
                    boolean broken=(after!=null&&after[0]<=0.05f)||(!Sol.trainingEnabled()&&p.isBlocking());
                    if(broken){
                        if(p.isUsingItem()){
                            p.getCooldowns().addCooldown(p.getUseItem().getItem(),40);
                            p.stopUsingItem();
                        }
                        p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN,24,1));
                        persistent(p).putLong("solGuardBreakUntil",now+60);
                        p.displayClientMessage(Component.literal("§c⚔ Vỡ Thế! (+25% sát thương đòn kế)"),true);
                        return DEF_BREAK;
                    }
                }
                p.displayClientMessage(Component.literal("§eĐòn phản công sẵn sàng"),true);
                return DEF_BLOCK;
            }
        }
    }
    static void attack(LivingDamageEvent.Pre e){
        var s=get(e.getEntity());
        if(s==null||!(e.getEntity() instanceof Mob m)||e.getNewDamage()<=0||
           !(e.getSource().getEntity() instanceof ServerPlayer p)||!member(m,p))return;
        var src=e.getSource();
        boolean melee=src.getDirectEntity()==p&&!sol.magic.Training.isAbility(src)&&src.is(DamageTypes.PLAYER_ATTACK);
        int slot=sol.magic.Training.abilitySlot(src);
        if(!melee&&slot<0&&!(src.getDirectEntity() instanceof net.minecraft.world.entity.projectile.Projectile))return;
        long t=m.level().getGameTime();
        var f=s.fighter(p);
        float dmg=e.getNewDamage();
        if(s.meter.broken(t)){
            if(melee&&p.distanceToSqr(m)<=49&&!s.meter.spent){
                e.setNewDamage(s.meter.riposte(t,dmg,m.getMaxHealth(),s.party));
                signal(p,"§6Phản kích chí mạng!",SoundEvents.PLAYER_ATTACK_CRIT);
                ((ServerLevel)m.level()).sendParticles(ParticleTypes.CRIT,m.getX(),m.getEyeY(),m.getZ(),16,.55,.5,.55,.2);
            }
            return;
        }
        double angle=Math.atan2(p.getX()-m.getX(),p.getZ()-m.getZ());
        boolean opening=s.meter.weak(t)&&s.weak.angle(Math.cos(angle-s.facing));
        float amount;
        if(slot>=0&&slot<5){
            var art=SoulRules.art(sol.magic.SolPlayerMagic.getPowerId(p));
            int cost=switch(art){
                case IMPACT -> 16;
                case PRECISION -> opening?22:8;
                case CONTROL -> 9;
                case STORM -> s.meter.value>=50?16:10;
                case ALLY -> 12;
                case PRESSURE -> 11;
                case STANDARD -> 8;
            };
            amount=f.charge(slot,sol.magic.SolPlayerMagic.castNumber(p,slot),t,cost);
            if(amount==0)return;
            if(art==SoulRules.Art.PRESSURE||art==SoulRules.Art.CONTROL)s.meter.pressureUntil=t+(art==SoulRules.Art.CONTROL?155:135);
        }else{
            if(t-f.lastPhysical<4)return;
            f.lastPhysical=t;
            amount=!melee?4:switch(Armory116.kind(p,"")){
                case HEAVY -> 11;
                case LONG,SPEAR -> 8;
                case LIGHT,FIST -> 4;
                default -> 5;
            };
            if(melee&&f.counterUntil>t){
                f.counterUntil=0;
                amount=Math.max(amount,15);
                dmg*=1.18f;
                signal(p,"§ePhản công",SoundEvents.PLAYER_ATTACK_STRONG);
            }
        }
        String katana=SolItems.planetaryKatanaSlug(p.getMainHandItem());
        if(melee&&"katana_mars".equals(katana))amount*=1.3f;
        if(melee&&"katana_uranus".equals(katana)&&m.hasEffect(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN))amount*=1.2f;
        if(f.dodgeUntil>t){amount*=1.3f;f.dodgeUntil=0;}
        if(opening){
            s.meter.weakUntil=0;
            s.breached=true;
            SoulProgress.action(m,p,4);
            s.suppressed=Math.max(s.suppressed,t+100);
            amount=Math.max(amount,26);
            dmg*=1.35f;
            signal(p,"§6Đã phá "+s.weak.part(),SoundEvents.GLASS_BREAK);
        }
        e.setNewDamage(dmg);
        amount*=MythicCombat.pressure();
        s.meter.add(t,amount,s.party,s.postureMult);
        if(amount>0)SoulProgress.pressure(m,p,amount);
    }
    void expose(Mob m,long t){
        if(meter.broken(t))return;
        meter.expose(t,weak.ticks());
        var d=persistent(m);
        d.remove("braceUntil");d.remove("counter");d.remove("reflexEvadeUntil");
        d.putLong("next",Math.max(d.getLong("next"),meter.weakUntil));
    }
    int finish(Mob m,BossMind mind,Cast c,long t,int rest){
        var a=c.move();
        facing=c.angle();
        if(targets.used.size()==3&&a.row()==53)meter.expose(t,60);
        if(weak.row()==a.row()&&weak.opens(mind.struck,mind.crashed,perfect))expose(m,t);
        if(opportunity>0){opportunity=0;expose(m,t);}
        if(meter.weak(t)){
            mind.stepUntil=mind.evadeUntil=0;
            mind.chain=0;
            rest=Math.max(rest,(int)(meter.weakUntil-t));
        }
        perfect=false;
        return rest;
    }
    static String hud(Mob m,String skill){
        var s=get(m);
        if(s==null)return skill+"|0|1||0";
        long now=m.level().getGameTime();
        var c=BossCombat.casts.get(m.getUUID());
        var cue=c==null?SoulRules.Cue.GUARD:SoulRules.cue(c.move());
        String hint="";
        if(s.meter.broken(now))hint=s.meter.spent?"Đã phản kích":"Vỡ thế • Đánh gần để phản kích";
        else if(s.meter.weak(now))hint=s.weak.part()+" • "+switch(s.weak.trigger()){
            case SIDE -> "Đánh sườn"; case REAR -> "Đánh sau lưng"; default -> "Đánh ngay!";
        };
        else {
            if(c!=null){
                hint=(SoulRules.ground(c.move())?"↑ Nhảy qua":cue.label)+(c.hold()>0?" • Trễ":"");
                if(c.move().row()==s.weak.row())hint+=" • "+s.weak.hint();
            }
            if(s.targets.banner!=null)hint+=(hint.isEmpty()?"":" • ")+"Cờ đỏ "+s.targets.hits+" đòn";
        }
        int percent=s.meter.broken(now)?100:(int)s.meter.value;
        return skill+"|"+percent+"|"+s.phase+"|"+hint+"|"+cue.ordinal();
    }
    boolean tick(ServerLevel l,Mob m,BossMind mind,int phase,int party,int partyLv,long t){
        this.party=party;this.phase=phase;this.postureMult=BossBalance.overLevelPostureMult(id,partyLv);
        int duration=m.getTags().contains("sol_keeper")?40:mind.plan.tier()==BossMind.Tier.DEMON?30:36;
        var nativeState=SoulPosture.read(m);
        if(meter.tick(t,duration,party==1&&nativeState.broken(),nativeState.percent()*100f/SoulScale.posture(party))){
            SoulProgress.broken(m);
            BossCombat.casts.remove(m.getUUID());
            perfect=false;opportunity=0;
            mind.chain=0;mind.evadeUntil=mind.stepUntil=0;
            var d=persistent(m);
            d.remove("counter");d.remove("braceUntil");d.remove("reflexEvadeUntil");
            d.putLong("restStart",t);d.putLong("next",meter.brokenUntil);
            BossCombat.sync(m,l,new Cast(m.getUUID(),id,t,-3,m.getX(),m.getY(),m.getZ(),-Math.toRadians(m.getYRot()),duration,0,phase,d.getDouble("rangeV11")));
            l.playSound(null,m.blockPosition(),SoundEvents.SHIELD_BREAK,SoundSource.HOSTILE,1,.7f);
            l.sendParticles(ParticleTypes.CRIT,m.getX(),m.getEyeY(),m.getZ(),20,.8,.6,.8,.15);
        }
        targets.tick(l,m,this,t);
        if(meter.broken(t))raid.cancel();
        if(meter.weak(t)&&t%3==0){
            double a=facing+(weak.trigger()==SoulRules.Trigger.REAR?Math.PI:weak.trigger()==SoulRules.Trigger.SIDE?Math.PI/2:0);
            double dist=m.getBbWidth()*.52;
            l.sendParticles(ParticleTypes.END_ROD,m.getX()+Math.sin(a)*dist,m.getY()+m.getBbHeight()*.68,m.getZ()+Math.cos(a)*dist,5,.15,.16,.15,.005);
        }
        if(meter.broken(t)||meter.weak(t)){
            m.getNavigation().stop();
            m.setDeltaMovement(0,m.getDeltaMovement().y,0);
            return true;
        }
        return false;
    }
}
