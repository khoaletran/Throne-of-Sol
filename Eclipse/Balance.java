package sol;
import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.damagesource.*;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.*;
import net.neoforged.neoforge.event.entity.living.*;
import com.awakenedmod.awakened.core.PowerService;
import com.awakenedmod.awakened.core.stamina.StaminaSystem;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;
import yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch;
import static sol.Sol.*;

final class Balance {
    static final class State {
        int cooldown,hitTick=-1,shot=-999,cast=-999,spent=-999;
        float stolen,mana=-1;
        final Map<LivingEntity,Frost> frost=new WeakHashMap<>();
    }
    static final class Frost {int first,count,cd,mark;}
    static final Map<ServerPlayer,State> states=new WeakHashMap<>();
    static State state(ServerPlayer p){
        var s=states.computeIfAbsent(p,k->new State());
        if(s.hitTick!=p.tickCount){s.stolen=0;s.hitTick=p.tickCount;}
        return s;
    }
    static boolean spell(DamageSource src){
        if(src.is(DamageTypes.MAGIC)||src.is(DamageTypes.INDIRECT_MAGIC))return true;
        var type=src.typeHolder().unwrapKey().orElse(null);
        if(type==null||!type.location().getNamespace().equals("awakened"))return false;
        String id=type.location().getPath();
        return id.equals("ability")||id.startsWith("ability_")||id.equals("pyro_fireball")||id.equals("ruin_decay");
    }
    static boolean physical(DamageSource src){
        if(spell(src))return false;
        return !src.is(DamageTypeTags.IS_FIRE)&&!src.is(DamageTypeTags.IS_FREEZING)
            &&!src.is(DamageTypeTags.IS_FALL)&&!src.is(DamageTypes.MAGIC)&&!src.is(DamageTypes.INDIRECT_MAGIC)
            &&!src.is(DamageTypeTags.BYPASSES_ARMOR);
    }
    static void observe(ServerPlayer p){
        if(race(p)!=7)return;
        State s=state(p);
        float now=PowerService.data(p).stamina();
        if(now<s.mana)s.spent=p.tickCount;
        s.mana=now;
    }
    static void defend(ServerPlayer p,LivingDamageEvent.Pre e){
        int r=race(p),t=tier(p,r);
        DamageSource src=e.getSource();
        float d=e.getNewDamage();
        if(src.is(DamageTypeTags.IS_FIRE)){
            d*=switch(r){
                case 4 -> t==1?1.35f:t==2?1.25f:1.20f;
                case 6 -> 1.20f;
                case 8 -> t==1?.65f:t==2?.45f:.25f;
                case 9 -> 1-.15f*t;
                default -> 1;
            };
        }
        if(src.is(DamageTypeTags.IS_FREEZING))d*=r==4?.85f-.15f*t:r==9?1.2f:1;
        if(r==3&&src.is(DamageTypes.MAGIC)&&src.getEntity()==null&&p.hasEffect(MobEffects.POISON))
            d*=.95f-.15f*t;
        if(t==3&&src.getEntity() instanceof LivingEntity attacker&&attacker!=p){
            State s=state(p);
            if(r==4){
                Frost f=s.frost.get(attacker);
                if(f!=null&&f.mark>p.tickCount){d*=.9f;f.mark=0;}
            }
            if(r==5&&physical(src)&&e.getOriginalDamage()>=6&&p.tickCount>=s.cooldown){
                d*=.75f;s.cooldown=p.tickCount+240;
            }
        }
        e.setNewDamage(d);
    }
    static void after(LivingDamageEvent.Post e){
        if(e.getNewDamage()<=0)return;
        var src=e.getSource();
        var target=e.getEntity();
        if(target instanceof ServerPlayer victim&&race(victim)==1&&tier(victim,1)==3&&
            src.getEntity() instanceof LivingEntity enemy&&enemy!=victim&&victim.isAlive()){
            float threshold=victim.getMaxHealth()*.30f;
            State s=state(victim);
            if(victim.getHealth()<threshold&&victim.getHealth()+e.getNewDamage()>=threshold&&victim.tickCount>=s.cooldown){
                victim.addEffect(new MobEffectInstance(MobEffects.ABSORPTION,160,0));s.cooldown=victim.tickCount+600;
            }
        }
        if(!(src.getEntity() instanceof ServerPlayer p)||target==p)return;
        int r=race(p),t=tier(p,r),now=p.tickCount;
        boolean melee=src.getDirectEntity()==p&&physical(src);
        State s=state(p);
        if(r==8&&melee&&s.stolen<2){
            float heal=Math.min(2-s.stolen,e.getNewDamage()*(t==1?.05f:t==2?.08f:.10f));
            p.heal(heal);s.stolen+=heal;
        }
        if(r==4&&t>=2){
            Frost f=s.frost.computeIfAbsent(target,k->new Frost());
            if(now>=f.cd){
                if(f.count==0||now-f.first>100){f.count=0;f.first=now;}
                if(++f.count>=t){
                    f.cd=now+(t==2?120:200);f.count=0;
                    var slow=new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,t==2?20:40,t-2);
                    if(t==3&&!target.canBeAffected(slow))f.mark=now+80;
                    else target.addEffect(slow);
                }
            }
        }
        if(t!=3||!(target instanceof Enemy))return;
        if(r==9&&melee){
            if(now>=s.cooldown&&p.getHealth()<p.getMaxHealth()*.5f){
                s.cooldown=now+500;t3BuffUntil.put(p.getUUID(),now+120);
            }
            if(t3BuffUntil.getOrDefault(p.getUUID(),0)>now)target.igniteForSeconds(3);
        }
        if(now<s.cooldown)return;
        if(r==6&&(melee||src.getDirectEntity() instanceof AbstractArrow)){
            var patch=EpicFightCapabilities.getEntityPatch(p,PlayerPatch.class);
            if(patch!=null&&patch.getStamina()<.4f*patch.getMaxStamina()){
                patch.setStamina(Math.min(patch.getMaxStamina(),patch.getStamina()+(p.isSwimming()?9:5)));
                s.cooldown=now+240;
            }
        }
        if(r==7){
            observe(p);
            if(src.getDirectEntity() instanceof AbstractArrow)s.shot=now;
            else if(now-s.spent<=40&&(!physical(src)||src.type().msgId().contains("awakened")))s.cast=now;
            if(now-s.shot<=100&&now-s.cast<=100){
                var power=PowerService.data(p);
                power.setStamina(Math.min(StaminaSystem.max(p),power.stamina()+.06f*StaminaSystem.baseMax()));
                PowerService.sync(p);s.cooldown=now+300;
            }
        }
    }
    static void kill(LivingDeathEvent e){
        if(!(e.getSource().getEntity() instanceof ServerPlayer p)||race(p)!=8||tier(p,8)!=3||
            !(e.getEntity() instanceof Enemy)||e.getEntity() instanceof OwnableEntity||
            Conquest.persistent(e.getEntity()).getInt("solXpSource")<0)return;
        State s=state(p);
        if(p.tickCount<s.cooldown)return;
        s.cooldown=p.tickCount+200;p.heal(2);
        var patch=EpicFightCapabilities.getEntityPatch(p,PlayerPatch.class);
        if(patch!=null)patch.setStamina(Math.min(patch.getMaxStamina(),patch.getStamina()+8));
    }
}
