package sol.magic;

import static java.lang.Math.*;

/** Server and client share durations. Original effect meshes keep their own key frames. */
public record CineTimeline(int peak,int returnAt,int length,int titleIn,int titleOut){
    public static final CineTimeline POWER=new CineTimeline(40,104,120,52,112);
    public static final CineTimeline T2=new CineTimeline(40,96,120,46,112);
    public static final CineTimeline T3=new CineTimeline(50,122,150,56,140);
    public static CineTimeline tier(int tier){
        return switch(tier){case 2->T2;case 3->T3;default->throw new IllegalArgumentException("tier");};
    }
    public static boolean valid(int race,int tier){return race>=1&&race<=9&&(tier==2||tier==3);}
    int shards(){return length==150?36:24;}
    float borderScale(float t){return (float)(1+.18*(1-smooth(t/peak)));}
    float crack(float t){
        int span=length==150?10:8;
        return t>=peak?0:(float)smooth(1+(t-peak)/span);
    }
    float flash(float t){return t<peak?0:.30f*(float)(1-smooth((t-peak)/3));}
    static float modelTime(float t){
        if(t<40)return t*17/40;
        if(t<54)return 17+t-40;
        if(t<90)return 31+(t-54)*22/36;
        if(t<104)return 53+(t-90)*15/14;
        return min(76,68+(t-104)/2);
    }
    static double smooth(double t){double f=clamp(t,0,1);return f*f*(3-2*f);}
    double exit(double t){return smooth((t-returnAt)/(length-returnAt));}
    float title(float t){return (float)(smooth((t-titleIn)/6)*smooth((titleOut-t)/8));}
    record Shot(double angle,double height,double distance){}
    // Orbit endpoints are in radians, offsets in blocks. Progress is already eased.
    static Shot orbit(String key,double f){
        double a,h,d=5;
        switch(key){
            case "hoa" -> {a=-1.05+2.10*f;h=-1.3+1.6*f;}
            case "loi" -> {a=.7-.84*f;h=2.6-3.2*f;}
            case "thuy" -> {a=-.94+1.88*f;h=.34+sin(2*PI*f);}
            case "bong_toi" -> {a=PI-.42-2.2*f;h=1.37-1.44*f;d=5.3;}
            case "anh_sang" -> {a=0;h=-1.2+.91*f;d+=f;}
            case "bang" -> {a=-.76+1.57*f;h=2.3-3*f;}
            case "gio" -> {a=-1.6+3.2*f;h=-1+2.6*f;}
            case "moc" -> {a=-.38+.86*f;h=-1.1+2.65*f;}
            case "thach" -> {a=-.61+.96*f;h=-1.4+.08*sin(23*f);}
            case "cat_khong_gian" -> {a=.63-1.14*f;h=.65-1.2*f;}
            case "trong_luc" -> {a=-.6+f;h=3.2-4*f;d+=.8;}
            case "khe_gio" -> {a=.81-1.58*f;h=.42;d-=sin(f*PI);}
            case "dich_chuyen" -> {a=-.86+.86*(smooth(f*6-1)+smooth(f*6-4));h=.1;}
            case "phan_than" -> {a=-PI/2+PI*f;h=.55;d=6.2;}
            case "to_tuyen" -> {a=-.83+.93*f;h=.52;d=4.1+1.7*f;}
            case "ho_linh" -> {a=2.9-2.46*f;h=-.68;d+=1.45*f;}
            case "fenrir" -> {a=.81-.75*f;h=-1.35+.6*f;}
            case "nemea" -> {a=.06*sin(16*f);h=-.25;d-=.97*f;}
            case "roc" -> {a=-.45+.88*f;d+=.58*f;h=-.8+3*f;}
            case "cu_the" -> {a=.33;h=-1.55;d+=2*f;}
            case "hat_nhan" -> {a=.11;h=.21;d+=1.65*smooth(4*f);}
            case "kiem_linh" -> {a=-1.45+2.9*f;h=-.64+1.24*f;}
            default -> throw new IllegalArgumentException(key);
        }
        return new Shot(a,h,d);
    }
    static Shot race(int id,boolean high,double f){
        double a,h;
        switch(id){
            case 1 -> {a=.45*f;h=-.9+1.5*f;}
            case 2 -> {a=-1.1+2.7*f;h=-.8+2.6*f;}
            case 3 -> {a=-.5+f;h=-1.3+.7*f;}
            case 4 -> {a=-.8+1.5*f;h=2.1-2.5*f;}
            case 5 -> {a=-.65+1.2*f;h=-1.45;}
            case 6 -> {a=-.9+2*f;h=1.2*sin(2*PI*f);}
            case 7 -> {a=-.3+1.2*f;h=-.4+2*f;}
            case 8 -> {a=.45-1.2*f;h=1.1-2*f;}
            case 9 -> {a=-.85+1.7*f;h=-.9+2.3*f;}
            default -> throw new IllegalArgumentException();
        }
        return new Shot(a*(high?1.12:1),h,high?5.6:4.5);
    }
}
