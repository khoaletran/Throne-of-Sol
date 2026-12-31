package sol.magic;

import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.*;

final class SolPassives {
    private static final Map<java.util.UUID,SolPassives> states=new HashMap<>();
    private static SolPassives of(ServerPlayer p){return states.computeIfAbsent(p.getUUID(),key->new SolPassives());}
    static void clear(ServerPlayer p){SolPassives s=states.remove(p.getUUID());if(s!=null)s.bleeding.clear();}
    static void reset(){states.clear();}
    private int next,phase,charge,blade,shieldUntil;
    private float shield;
    private Vec3 last;
    private final Map<LivingEntity,Integer> bleeding=new HashMap<>();
    static void bleed(ServerPlayer p,LivingEntity target){of(p).bleeding.put(target,p.tickCount+80);}
    static void cast(ServerPlayer p,SolMagicRegistry.SkillSpec s){
        var state=of(p);
        switch(SolPlayerMagic.getPowerId(p)){
            case "sol_khe_gio" -> {
                if(p.tickCount<state.next)return;
                int longest=0,index=-1;
                for(int i=0;i<5;i++)if(i!=s.slot()&&SolPlayerMagic.cooldownLeft(p,i)>longest){
                    longest=SolPlayerMagic.cooldownLeft(p,i);index=i;
                }
                if(index>=0){SolPlayerMagic.reduceCooldown(p,index,10);state.next=p.tickCount+40;}
            }
            case "sol_dich_chuyen" -> state.phase=p.tickCount+12;
            case "sol_gio" -> {if(s.slot()==1||s.slot()==2)wind(p);}
            case "sol_moc" -> {
                if(s.slot()==2||s.slot()==4)SolCasts.sprout(p,p.position());
                if(s.slot()==3)SolCasts.sprout(p,NaturalPowersServer.projectilePoint(p,12));
            }
        }
    }
    static void wind(ServerPlayer p){p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED,40,0,true,false));}
    static boolean friend(ServerPlayer p,LivingEntity e){
        return p==e||p.isAlliedTo(e)||e instanceof ServerPlayer a&&(sol.SolParty.sameParty(p,a)
            ||net.neoforged.fml.ModList.get().isLoaded("ftbteams")&&sol.FtbCompat.sameTeam(p,a));
    }
    static void aid(ServerPlayer p,LivingEntity ally,float actual){
        if(p==ally||actual<=0)return;
        if(ally instanceof ServerPlayer q)sol.SoulProgress.assist(p,q);
        String power=SolPlayerMagic.getPowerId(p);
        if(power.equals("sol_moc"))p.heal(Math.min(2,actual*.2f));
        if(power.equals("sol_anh_sang")){
            var s=of(p);s.shield=3;s.shieldUntil=p.tickCount+80;
        }
    }
    static void cloneHit(ServerPlayer p){
        var s=of(p);if(p.tickCount>=s.next){SolPlayerMagic.restoreMana(p,2);s.next=p.tickCount+20;}
    }
    static void tick(ServerPlayer p){
        if(!p.isAlive()||!SolPlayerMagic.hasPower(p))return;
        var state=of(p);String power=SolPlayerMagic.getPowerId(p);
        if(power.equals("sol_loi")){
            if(state.last!=null&&state.last.distanceToSqr(p.position())>=1&&state.last.distanceToSqr(p.position())<16){
                state.charge=Math.min(20,state.charge+1);state.last=p.position();
            }else if(state.last==null||state.last.distanceToSqr(p.position())>=16)state.last=p.position();
        }
        if(p.tickCount%10!=0)return;
        if(power.equals("sol_thuy")&&p.isInWater()){
            p.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING,25,0,true,false));
            p.addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE,25,0,true,false));
        }
        if(power.equals("sol_bong_toi")&&p.level().getMaxLocalRawBrightness(p.blockPosition())<7){
            for(var mob:p.level().getEntitiesOfClass(Mob.class,p.getBoundingBox().inflate(28),m->m.getTarget()==p&&m.distanceToSqr(p)>144&&!MagicDamage.boss(m)))
                if(mob.getLastHurtByMob()!=p)mob.setTarget(null);
        }
        if(power.equals("sol_fenrir")){
            var dir=CutSpaceServer.horizontalForward(p);
            if(p.isSprinting()&&!MagicDamage.targets(p.level(),p.getBoundingBox().inflate(14),e->NaturalPowersServer.validTarget(p,e)
                &&e.getHealth()<e.getMaxHealth()*.35f&&p.hasLineOfSight(e)&&e.position().subtract(p.position()).normalize().dot(dir)>.7).isEmpty())wind(p);
            if(p.tickCount%20==0)state.bleeding.entrySet().removeIf(entry->{
                var e=entry.getKey();
                if(e.level()!=p.level()||!NaturalPowersServer.validTarget(p,e)||e.distanceToSqr(p)>48*48)return true;
                MagicDamage.hit(p,e,1.8f*SolPlayerMagic.abilityPower(p,1),2);
                return entry.getValue()<=p.tickCount;
            });
        }
    }
    static void install(){
        NeoForge.EVENT_BUS.addListener((LivingDamageEvent.Pre ev)->{
            if(ev.getNewDamage()<=0)return;
            var victim=ev.getEntity();
            if(victim instanceof ServerPlayer p){
                String power=SolPlayerMagic.getPowerId(p);
                var s=of(p);float value=ev.getNewDamage();
                if(ev.getSource().is(net.minecraft.world.damagesource.DamageTypes.FALL)
                    &&Set.of("sol_roc","sol_trong_luc","sol_gio").contains(power))value*=.65f;
                if(power.equals("sol_dich_chuyen")&&s.phase>p.tickCount)value*=.7f;
                if(power.equals("sol_nemea")&&s.next<=p.tickCount&&p.getHealth()-value<=p.getMaxHealth()*.25){
                    s.shield=p.getMaxHealth()*.15f;s.shieldUntil=p.tickCount+60;s.next=p.tickCount+600;
                }
                if(s.shieldUntil>p.tickCount&&s.shield>0){
                    float absorbed=Math.min(s.shield,value);s.shield-=absorbed;value-=absorbed;
                    Training.defend(p,ev.getSource().getEntity(),absorbed);
                }
                ev.setNewDamage(value);
            }
            if(victim instanceof SolSpiritEntity unit&&unit.owner() instanceof ServerPlayer owner&&unit.distanceToSqr(owner)<100)
                ev.setNewDamage(ev.getNewDamage()*.9f);
            if(!(ev.getSource().getEntity() instanceof ServerPlayer p)||p==victim||MagicDamage.isAlly(p,victim))return;
            var state=of(p);boolean melee=ev.getSource().is(net.minecraft.world.damagesource.DamageTypes.PLAYER_ATTACK);
            boolean weaponHit=melee||ev.getSource().getDirectEntity() instanceof net.minecraft.world.entity.projectile.AbstractArrow;
            String pid=SolPlayerMagic.getPowerId(p);
            if(weaponHit){
                float markBonus=SkillMarks.onWeaponHit(p,victim);
                if(markBonus>0)ev.setNewDamage(ev.getNewDamage()+markBonus);
            }
            switch(pid){
                case "sol_hoa" -> {if(victim.isOnFire()&&ev.getSource().is(net.minecraft.world.damagesource.DamageTypes.INDIRECT_MAGIC))ev.setNewDamage(ev.getNewDamage()*1.08f);}
                case "sol_loi" -> {
                    if(state.next<=p.tickCount){
                        state.next=p.tickCount+6;state.charge+=4;
                        if(state.charge>=20){
                            state.charge=0;ev.setNewDamage(ev.getNewDamage()+3);
                            NaturalPowersServer.spawnVisualLightning(p.serverLevel(),victim.getX(),victim.getY(),victim.getZ());
                        }
                    }
                }
                case "sol_bang" -> {
                    var slow=victim.getEffect(MobEffects.MOVEMENT_SLOWDOWN);
                    if(slow!=null&&slow.getDuration()<100&&state.next<=p.tickCount){
                        state.next=p.tickCount+20;
                        victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,slow.getDuration()+8,slow.getAmplifier()));
                        victim.setTicksFrozen(Math.max(victim.getTicksFrozen(),Math.min(180,victim.getTicksFrozen()+20)));
                    }
                }
                case "sol_to_tuyen" -> {
                    if(state.next<=p.tickCount&&ev.getSource().is(net.minecraft.world.damagesource.DamageTypes.INDIRECT_MAGIC)){
                        state.next=p.tickCount+60;
                        victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,20,0));
                    }
                }
                case "sol_cu_the" -> {
                    if(melee&&V3BodyNuclearSwordServer.enlarged(p)&&!MagicDamage.boss(victim)){
                        Vec3 v=CutSpaceServer.horizontalForward(p);victim.push(v.x*.35,.08,v.z*.35);
                        if(victim.isBlocking()&&p.getRandom().nextFloat()<.15f)victim.stopUsingItem();
                    }
                }
                case "sol_kiem_linh" -> {
                    if(melee&&sol.SolItems.kiemHonBlade(p.getMainHandItem())&&state.next<=p.tickCount){
                        state.next=p.tickCount+4;
                        if(state.blade>=4){
                            if((V3BodyNuclearSwordServer.iconState(p,"sol_kiem_linh")&SkillIcons.BUFF)==0){
                                ev.setNewDamage(ev.getNewDamage()*1.15f);state.blade=0;
                            }
                        }else state.blade++;
                    }
                }
            }
        });
    }
}
