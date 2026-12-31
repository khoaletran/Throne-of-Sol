package sol;

import java.util.*;
import static java.lang.Math.*;

/** World-space footprints, common to warning mesh and server damage. Angles face +Z. */
public final class BossPattern {
    private static final double[] PARTY={1.0,1.10,1.19,1.27,1.34,1.40,1.45,1.50};
    public static double body(double base,int count){
        return min(8.0,base*PARTY[Math.clamp(count,1,8)-1]);
    }
    public static double reachScale(double body,double base){
        return sqrt(max(1,body/base));
    }
    public static double combatReach(double body,double base,boolean king){
        return reachScale(body,base)*(king?1.45:1.32);
    }
    public static double moveReachScale(double baseScale,int moveHit,boolean king){
        if(moveHit<25)return baseScale*0.88;
        if(moveHit<40)return baseScale*(king?1.20:1.12);
        return baseScale*(king?1.55:1.35);
    }
    public static List<Region> expand(List<Region> regions,String spec,double x,double z,double tx,double tz,double scale){
        if(scale==1)return regions;
        boolean targeted=spec.startsWith("target:")||spec.startsWith("cluster:");
        var result=new ArrayList<Region>(regions.size());
        for(var r:regions){
            boolean center=targeted&&!(spec.startsWith("cluster:")&&r.x==x&&r.z==z);
            double ox=center?tx:x,oz=center?tz:z;
            result.add(new Region(ox+(r.x-ox)*scale,oz+(r.z-oz)*scale,r.yaw,
                r.reach*scale,r.width*scale,r.inner*scale,r.arc,r.delay));
        }
        return result;
    }
    public record Region(double x,double z,double yaw,double reach,double width,double inner,double arc,int delay) {
        public boolean contains(double px,double pz){
            double dx=px-x,dz=pz-z;
            double ahead=dx*sin(yaw)+dz*cos(yaw);
            if(width>0)return ahead>=0 && ahead<=reach && abs(dx*cos(yaw)-dz*sin(yaw))<=width/2;
            double r=hypot(dx,dz);
            return r>=inner && r<=reach && (arc>=360 || ahead>=cos(toRadians(arc/2))*r);
        }
        public double cx(){return x+(width>0?sin(yaw)*reach/2:0);}
        public double cz(){return z+(width>0?cos(yaw)*reach/2:0);}
    }

    public static List<Region> make(String spec,double x,double z,double yaw,double tx,double tz,int stagger){
        var parts=spec.split(":");
        double[] v=new double[6];
        for(int j=1;j<parts.length;j++)v[j]=Double.parseDouble(parts[j]);
        double a=v[1],b=v[2],c=v[3],d=v[4],s=sin(yaw),f=cos(yaw);
        var out=new ArrayList<Region>();
        switch(parts[0]){
            case "target" -> out.add(new Region(tx,tz,yaw,a,0,0,360,0));
            case "disk" -> out.add(new Region(x+s*b,z+f*b,yaw,a,0,0,360,0));
            case "ring" -> out.add(new Region(x,z,yaw,b,0,a,360,0));
            case "pair" -> {
                for(int k:new int[]{-1,1})out.add(new Region(x+s*5+k*f*b,z+f*5-k*s*b,yaw,a,0,0,360,0));
            }
            case "cluster","orbit" -> {
                boolean target=parts[0].equals("cluster");
                if(d>0)out.add(new Region(x,z,yaw,d,0,0,360,0));
                for(int j=0;j<b;j++){
                    double angle=yaw+2*PI*j/b;
                    out.add(new Region((target?tx:x)+sin(angle)*c,(target?tz:z)+cos(angle)*c,angle,a,0,0,360,j*stagger));
                }
            }
            case "fan","fans","petals" -> {
                boolean radial=parts[0].equals("petals");
                int n=max(1,(int)c);
                for(int j=0;j<n;j++){
                    double angle=yaw+(radial?2*PI*j/n:toRadians((j-(n-1)*.5)*d));
                    out.add(new Region(x,z,angle,a,0,radial?d:0,b,0));
                }
            }
            case "line","lanes","rays" -> {
                int n=max(1,(int)c);
                for(int j=0;j<n;j++){
                    double offset=(j-(n-1)*.5)*d;
                    boolean ray=parts[0].equals("rays");
                    out.add(new Region(x+(ray?0:offset*f),z-(ray?0:offset*s),yaw+(ray?toRadians(offset):0),b,a,0,0,0));
                }
            }
            case "triangle" -> {
                for(int j=0;j<3;j++){
                    double angle=yaw+2*PI*j/3;
                    out.add(new Region(x+sin(angle)*a/sqrt(3),z+cos(angle)*a/sqrt(3),angle+5*PI/6,a,b,0,0,0));
                }
            }
            default -> throw new IllegalArgumentException(spec);
        }
        return out;
    }
}
