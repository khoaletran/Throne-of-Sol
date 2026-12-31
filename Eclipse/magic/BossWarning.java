package sol.magic;

import sol.BossPattern.Region;

/** Distance along the warning sweep. Sample once when projecting the floor. */
public final class BossWarning {
    private BossWarning(){}
    public static float position(Region r,double x,double z){
        double dx=x-r.x(),dz=z-r.z(),s=Math.sin(r.yaw()),c=Math.cos(r.yaw());
        double ahead=dx*s+dz*c;
        double f=r.width()>0?ahead/r.reach():r.arc()<360?
            .5+Math.atan2(dx*c-dz*s,ahead)/Math.toRadians(r.arc()):
            (Math.hypot(dx,dz)-r.inner())/(r.reach()-r.inner());
        return (float)Math.clamp(f,0,1);
    }
    public static float progress(float age,int hit,int delay){
        return Math.clamp(age/Math.max(1,hit+delay),0,1);
    }

    // Painted inside the projected cells, so symbols follow stairs and never bridge safe gaps.
    public static boolean marker(Region r,double x,double z,boolean rush){
        double dx=x-r.x(),dz=z-r.z();
        if(r.width()>0){
            if(!rush)return false;
            double sn=Math.sin(r.yaw()),cs=Math.cos(r.yaw());
            double side=Math.abs(dx*cs-dz*sn);
            return side<Math.min(1.4,r.width()*.42)
                &&Math.abs((dx*sn+dz*cs+side)%4-2.5)<.36;
        }
        if(r.inner()>0||r.arc()<360)return false;
        double arm=Math.min(1.15,r.reach()*.48);
        return Math.max(Math.abs(dx),Math.abs(dz))<arm&&Math.min(Math.abs(dx),Math.abs(dz))<=.26;
    }
    public static boolean priority(boolean support,float remaining,float sweep,
                                   boolean oldSupport,float oldRemaining,float oldSweep){
        if(support!=oldSupport)return !support;
        if(remaining!=oldRemaining)return remaining<oldRemaining;
        return sweep<oldSweep;
    }
}
