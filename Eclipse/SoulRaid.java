package sol;

import java.util.*;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.effect.*;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;

// Shared server clock. Positions freeze at warning time. Never stack damage from overlapping circles.
final class SoulRaid {
    final List<Vec3> zones=new ArrayList<>();
    long next,impact;
    UUID prisoner;
    int round;
    void cancel(){zones.clear();prisoner=null;}
    void tick(ServerLevel l,Mob boss,SoulFight s,List<ServerPlayer> party,long t,boolean stalled){
        if(stalled||s.phase<2||party.size()<2){cancel();return;}
        if(next==0){next=t+65;return;}
        boolean chain=s.id.equals("kronar"),roots=s.id.equals("gaia"),fire=s.id.equals("sol_aureon");
        boolean lightning=s.id.equals("jovian"),beast=s.id.equals("typhon"),flag=s.id.equals("ares_varkhan");
        if(flag&&s.breached){cancel();return;}
        if(lightning&&s.targets.used.size()==3){cancel();return;}
        if(t>=next){
            next=t+(s.phase==3?164:208);
            impact=t+(chain?60:42);
            int n=Math.max(1,SoulScale.band(party.size())-(lightning?s.targets.used.size():0));
            if(chain)n=1;
            round++;
            for(int i=0;i<n;i++){
                var p=party.get((round+i)%party.size());
                if(chain)prisoner=p.getUUID();
                var point=p.position();
                if(zones.stream().noneMatch(q->q.distanceToSqr(point)<9))zones.add(point);
            }
            for(var p:party)p.displayClientMessage(Component.literal("§6"+(chain?"Xiềng thời gian • Đồng đội vào vòng để cứu":
                roots?"Rễ trói • Rời vùng mọc rễ":fire?"Nhật thực • Tránh vùng hoàng kim":lightning?"Sét liên hoàn • Tách đội hình":
                beast?"Đa ngoạm • Né sang bên":flag?"Phục kích • Rời vòng vây":"Tách đội hình • Tránh dấu lửa")),true);
        }
        if(zones.isEmpty())return;
        double radius=fire?3.6:beast?2.8:2.3;
        if(chain){
            var victim=party.stream().filter(p->p.getUUID().equals(prisoner)).findFirst().orElse(null);
            if(victim==null){cancel();return;}
            for(var q:party)if(q!=victim&&q.distanceToSqr(zones.getFirst())<4){
                SoulProgress.action(boss,q,5);
                l.sendParticles(ParticleTypes.END_ROD,q.getX(),q.getY()+1,q.getZ(),18,.5,.5,.5,.03);
                cancel();return;
            }
            victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,6,3,false,false));
        }
        if(t<impact){
            if(t%4==0)for(var v:zones)for(int i=0;i<18;i++){
                double a=i*Math.PI/9;
                l.sendParticles(chain?ParticleTypes.END_ROD:impact-t>12?ParticleTypes.FLAME:ParticleTypes.CRIT,
                    v.x+Math.sin(a)*radius,v.y+.18,v.z+Math.cos(a)*radius,1,0,0,0,0);
            }
            return;
        }
        for(var p:party){
            boolean hit=chain?p.getUUID().equals(prisoner):zones.stream().anyMatch(v->v.distanceToSqr(p.position())<=radius*radius);
            if(hit){
                if(roots)p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,32,1));
                p.hurt(boss.damageSources().mobAttack(boss),(float)((5+BossBalance.chapterOf(s.id))));
            }
        }
        cancel();
    }
}
