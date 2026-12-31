package sol;

import java.util.*;
import static java.lang.Math.*;
import sol.BossArt.Move;

/** Evaluate in local, unscaled space. No world mutation or client input. */
final class BossTactics {
    record Choice(int index,double offset,double shift){}
    private static final Map<String,List<BossPattern.Region>> shapes=new HashMap<>();
    static int phase(double hp,int previous){
        return max(clamp(previous,1,3),hp>.70?1:hp>.35?2:3);
    }
    static boolean brace(long now,long until,long ready,double distance){
        return now<until&&now>=ready&&distance<5;
    }
    static boolean brace(long now,long until,long ready,double distance,boolean king,boolean rangedOrBurstPressure){
        if(now<ready)return false;
        if(now<until&&distance<(king?6.5:5.5))return true;
        return rangedOrBurstPressure&&distance<(king?14.0:10.0);
    }
    static float guarded(float damage,double angle,double dx,double dz,BossMind.Tier tier){
        return guarded(damage,angle,dx,dz,tier,true);
    }
    static float guarded(float damage,double angle,double dx,double dz,BossMind.Tier tier,boolean melee){
        double reduction=melee?tier.guard:tier.rangedGuard();
        return dx*sin(angle)+dz*cos(angle)>.5*hypot(dx,dz)?(float)(damage*(1-reduction)):damage;
    }
    // Clip the player's path to the lane, then minimise relative distance to the moving boss.
    static boolean crosses(BossPattern.Region r,double radius,double bx,double bz,double ex,double ez,
                           double px,double pz,double x,double z){
        double s=sin(r.yaw()),c=cos(r.yaw()),dx=x-px,dz=z-pz;
        double lo=0,hi=1;
        for(int axis=0;axis<2;axis++){
            double u=axis==0?s:c,v=axis==0?c:-s;
            double q=(px-r.x())*u+(pz-r.z())*v,delta=dx*u+dz*v;
            double a=axis==0?0:-r.width()/2,b=axis==0?r.reach():r.width()/2;
            if(abs(delta)<1e-9){if(q<a||q>b)return false;continue;}
            double t0=(a-q)/delta,t1=(b-q)/delta;
            lo=max(lo,min(t0,t1));hi=min(hi,max(t0,t1));
            if(lo>hi)return false;
        }
        double rx=px-bx,rz=pz-bz,vx=dx-(ex-bx),vz=dz-(ez-bz);
        double t=clamp(-(rx*vx+rz*vz)/max(1e-12,vx*vx+vz*vz),lo,hi);
        return hypot(rx+t*vx,rz+t*vz)<=radius;
    }
    static int power(Move move,int phase){
        return 13+3*phase+(move.hit()>=45?7:move.hit()>=30?3:0);
    }
    static int recovery(Move a,int phase,boolean chain){
        int desired=a.hit()>=40?34:a.hit()>=25?16:9;
        return max(3,(chain?(a.hit()<25?5:8):desired+3-phase)-(a.end()-a.hit()));
    }
    static Choice choose(Move[] moves,int phase,int turn,int last,double dist,boolean pressure,boolean heal){
        return choose(moves,phase,turn,last,dist,pressure,heal,null);
    }
    static Choice choose(Move[] moves,int phase,int turn,int last,double dist,boolean pressure,boolean heal,BossMind mind){
        int count=moves.length;
        Choice best=null;
        double top=-Double.MAX_VALUE;
        for(int j=0;j<count;j++){
            int i=floorMod(turn+j,count);
            Move a=moves[i];
            if(a.phase()>phase)continue;
            if(a.support()&&(!heal||pressure||i==last))continue;
            String spec=a.area();
            boolean target=spec.startsWith("target:")||spec.startsWith("cluster:");
            if(target&&dist>32&&!a.id().equals("seed"))continue;
            var zones=shapes.computeIfAbsent(spec,k->BossPattern.make(k,0,0,0,0,0,0));
            double shift=spec.startsWith("cluster:")?zones.getFirst().z():0;
            double offset=0;
            if(!target&&!a.support()){
                // Rotate split patterns to aim one lobe while preserving the gap.
                boolean found=false;
                for(int n=0;n<=18&&!found;n++){
                    double theta=toRadians(((n+1)/2)*10*((n+turn)%2==0?1:-1));
                    for(var z:zones)if(z.contains(-sin(theta)*dist,cos(theta)*dist)){
                        offset=theta;found=true;break;
                    }
                }
                if(!found)continue;
            }
            double score=-j*3-abs(offset)*2-(last==i?80:0);
            if(pressure)score-=a.hit()*.55;
            if(dist>7&&a.rush())score+=4;
            if(dist<4&&a.rush())score-=2;
            if(phase>1&&a.phase()==phase)score+=2;
            if(a.support()&&turn==0)score-=50;
            if(mind!=null){
                if(a.support()&&(last>=0&&moves[last].support()||mind.chain>=2))continue;
                score+=mind.bonus(a,dist,phase);
            }
            if(score>top){top=score;best=new Choice(i,offset,shift);}
        }
        return best;
    }
}
