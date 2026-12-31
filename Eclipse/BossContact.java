package sol;

import static java.lang.Math.*;
import sol.BossPattern.Region;
import sol.BossArt.Move;

/** The floor is the outer limit. After impact only moving geometry can catch a late arrival. */
final class BossContact {
    static boolean intersects(float[] box,double scale,double x,double y,double z,
                              double px,double py,double pz,double radius,double height){
        double lo=0,hi=1;
        for(int axis=0;axis<3;axis++){
            double from=axis==0?px:axis==1?py:pz;
            double delta=(axis==0?x:axis==1?y:z)-from;
            double min=scale*box[2+axis]-(axis==1?height:radius);
            double max=scale*box[5+axis]+(axis==1?0:radius);
            if(abs(delta)<1e-8){if(from<min||from>max)return false;continue;}
            double a=(min-from)/delta,b=(max-from)/delta;
            lo=max(lo,min(a,b));hi=min(hi,max(a,b));
            if(hi<lo)return false;
        }
        return true;
    }
    static boolean late(Move a,Region r,int age,double yaw,double bx,double bz,double size,double range,
                        double x,double y,double z,double px,double py,double pz,double radius,double height){
        if(age<0||a.support()||a.volumes()==null||!r.contains(x,z))return false;
        for(var box:a.volumes()){
            if(box[0]!=age)continue;
            boolean body=box[1]!=0;
            double angle=body?yaw:r.yaw(),s=sin(angle),c=cos(angle);
            double ox=body?bx:r.x(),oz=body?bz:r.z();
            double d=body?0:a.propOffset(r);
            double h=a.projectile()?1.15*range:.025;
            double old=d;
            if(a.projectile()){
                d=r.reach()*a.travel(age);
                old=r.reach()*a.travel(age-1);
            }
            if(intersects(box,body?size:range,
                (x-ox)*c-(z-oz)*s,y-(body?0:h),(x-ox)*s+(z-oz)*c-d,
                (px-ox)*c-(pz-oz)*s,py-(body?0:h),(px-ox)*s+(pz-oz)*c-old,radius,height))return true;
        }
        return false;
    }
}
