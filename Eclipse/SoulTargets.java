package sol;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.*;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.*;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

final class SoulTargets {
    private static final class Flag extends ArmorStand {
        final Mob owner;
        Flag(ServerLevel l,Mob m,Vec3 pos){
            super(l,pos.x,pos.y,pos.z);
            owner=m;
            setInvisible(true);
            setNoGravity(true);
            setInvulnerable(true);
            setItemSlot(EquipmentSlot.HEAD,new ItemStack(Items.RED_BANNER));
        }
        @Override public boolean shouldBeSaved(){return false;}
        @Override public void tick(){
            super.tick();
            var fight=SoulFight.get(owner);
            if(!owner.isAlive()||fight==null||!fight.targets.flags.containsKey(this))discard();
        }
    }
    ArmorStand banner;
    final java.util.Map<ArmorStand,Integer> flags=new java.util.LinkedHashMap<>();
    int hits;
    long expires,lastHit=-100,overload=-1;
    Vec3[] rods;
    final java.util.Set<Vec3> used=new java.util.HashSet<>();
    static void install(){
        var bus=NeoForge.EVENT_BUS;
        bus.addListener((PlayerInteractEvent.EntityInteractSpecific e)->{if(e.getTarget() instanceof Flag)e.setCanceled(true);});
        bus.addListener((PlayerInteractEvent.EntityInteract e)->{if(e.getTarget() instanceof Flag)e.setCanceled(true);});
        bus.addListener((LivingIncomingDamageEvent e)->{if(e.getEntity() instanceof Flag)e.setCanceled(true);});
        bus.addListener((AttackEntityEvent e)->{
            if(!(e.getTarget() instanceof Flag flag))return;
            e.setCanceled(true);
            if(!(e.getEntity() instanceof ServerPlayer p)||!SoulFight.member(flag.owner,p)||p.distanceToSqr(flag)>25)return;
            var s=SoulFight.get(flag.owner);
            if(s==null||!s.targets.flags.containsKey(flag))return;
            var target=s.targets;
            long t=p.level().getGameTime();
            if(t-target.lastHit<5)return;
            target.lastHit=t;
            p.serverLevel().sendParticles(ParticleTypes.CRIT,flag.getX(),flag.getY()+1,flag.getZ(),9,.2,.3,.2,.1);
            SoulProgress.action(flag.owner,p,5);
            target.hits--;
            if(target.flags.merge(flag,-1,Integer::sum)<=0)target.removeFlag(s,flag.owner,flag,t);
        });
    }
    void clear(){
        flags.keySet().forEach(ArmorStand::discard);
        flags.clear();banner=null;hits=0;
    }
    void removeFlag(SoulFight s,Mob m,ArmorStand flag,long t){
        hits-=flags.remove(flag);
        flag.discard();
        if(flags.isEmpty())breakFlag(s,m,t);
        else banner=flags.keySet().iterator().next();
    }
    private void breakFlag(SoulFight s,Mob m,long t){
        clear();
        s.breached=true;
        s.suppressed=t+160;
        BossMinions.cleanup((ServerLevel)m.level(),m.getUUID());
        sol.Conquest.persistent(m).putInt("minionAlive",0);
        s.meter.add(t,18,s.party);
        if(BossCombat.casts.containsKey(m.getUUID()))s.opportunity=t;
        else s.expose(m,t);
    }
    static Vec3 floor(ServerLevel l,Mob m,double x,double z){
        var origin=BlockPos.containing(x,m.getY(),z);
        for(int dy=3;dy>=-5;dy--){
            var pos=origin.above(dy);
            if(l.getBlockState(pos.below()).isSolidRender(l,pos.below())&&l.isEmptyBlock(pos)&&l.isEmptyBlock(pos.above()))
                return Vec3.atBottomCenterOf(pos);
        }
        return new Vec3(x,m.getY(),z);
    }
    void tick(ServerLevel l,Mob m,SoulFight s,long t){
        if(banner!=null){
            if(t>=expires||!banner.isAlive())clear();
            else if(t%4==0)for(var f:flags.keySet())l.sendParticles(ParticleTypes.FLAME,f.getX(),f.getY()+1,f.getZ(),8,.08,.6,.08,0);
        }
        if(s.weak.trigger()!=SoulRules.Trigger.ROD)return;
        if(rods==null){
            rods=new Vec3[3];
            for(int i=0;i<3;i++){
                double a=i*Math.PI*2/3;
                rods[i]=floor(l,m,m.getX()+6*Math.sin(a),m.getZ()+6*Math.cos(a));
            }
        }
        if(t%4==0&&!s.meter.weak(t)&&!s.meter.broken(t))
            for(var r:rods)if(!used.contains(r))for(int i=0;i<5;i++)
                l.sendParticles(i==4?ParticleTypes.ELECTRIC_SPARK:ParticleTypes.END_ROD,r.x,r.y+.25+i*.55,r.z,2,.05,.08,.05,0);
    }
    void cast(ServerLevel l,Mob m,SoulFight s,BossArt.Cast c,long age,long t){
        int row=c.move().row(),hit=c.move().hit();
        if(row==42&&age==hit&&!s.breached&&s.suppressed<=t&&banner==null){
            var zone=c.zones().getFirst();
            int count=Math.min(3,1+(s.party-1)/2);
            for(int i=0;i<count;i++){
                double shift=i==0?0:i==1?4:-4;
                var pos=floor(l,m,zone.x()+shift*Math.cos(c.angle()),zone.z()-shift*Math.sin(c.angle()));
                if(i>0&&!Courts.inside(m,pos))continue;
                var flag=new Flag(l,m,pos);
                if(l.addFreshEntity(flag)){
                    int hp=s.phase>=3?3:2;
                    flags.put(flag,hp);banner=flag;hits+=hp;expires=t+240;
                }
            }
        }
        if(row==41&&age>=hit&&banner!=null)for(var flag:java.util.List.copyOf(flags.keySet()))
            if(m.distanceToSqr(flag)<9)removeFlag(s,m,flag,t);
        if(row==53&&rods!=null&&age>=hit&&overload!=c.start()){
            for(var zone:c.zones())if(age==hit+zone.delay())for(var r:rods)if(zone.contains(r.x,r.z)&&used.add(r)){
                s.breached=true;
                for(var p:l.players())if(SoulFight.member(m,p)&&p.distanceToSqr(r)<36)SoulProgress.action(m,p,5);
                if(used.size()==3){
                    s.suppressed=t+200;
                    m.removeEffect(net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE);
                    s.meter.expose(t,60);
                    sol.Conquest.persistent(m).putLong("next",t+60);
                }
                overload=c.start();
                s.opportunity=t;
                l.sendParticles(ParticleTypes.ELECTRIC_SPARK,r.x,r.y+1,r.z,40,.6,1,.6,.2);
                return;
            }
        }
    }
}
