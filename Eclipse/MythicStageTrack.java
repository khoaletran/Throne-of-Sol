package sol;
import static java.lang.Math.*;

/** Side-stage coordinates in blocks. Right arm is the grip joint, not a separate sword path. */
final class MythicStageTrack {
    static final int LENGTH=240;
    static final String[] KEYS="mercury venus mars jupiter saturn uranus neptune earth".split(" ");
    static final String[] LINES={
        "Một đường kiếm đi trước ánh sáng.","Giấc mộng đã chọn người đánh thức nó.",
        "Chiến ý còn cháy, lưỡi kiếm còn vung.","Khi trời nổi giận, kiếm lên tiếng.",
        "Thời gian cũng từng bị chém đứt.","Một mùa đông được phong ấn trong thép.",
        "Biển sâu đã chọn người kế thừa.","Nơi sự sống bắt đầu, kiếm thức giấc."};
    static double s(double t,double a,double b){double f=clamp((t-a)/(b-a),0,1);return f*f*(3-2*f);}
    static double window(double t,double a,double b,double c,double d){return s(t,a,b)*(1-s(t,c,d));}
    final int k;
    final double t,scale,step,arm,reach,lean,walk,x,y,handX,handY,handZ,bladeX,bladeY,bladeZ,angle,yaw,pitch,roll,zoom,focus,aim,burst;
    MythicStageTrack(int k,double t,double scale){
        this.k=k;this.t=t;this.scale=scale;
        boolean sky=k==3,fast=k==0,heavy=k==2,ice=k==5,tree=k==7;
        double approach=sky?0:tree?1:fast?10:5;
        double arrive=fast?136:heavy?141:tree?100:128;
        walk=s(t,fast?70:tree?24:54,arrive);
        x=approach*(1-walk)+.54*scale;
        step=sin(walk*approach*5.4)*sin(PI*walk)*(fast?1.2:.72);
        reach=s(t,arrive-14,arrive+12);
        double lift=s(t,164,ice?190:184),cut=s(t,189,210);
        burst=s(t,165,201);
        double tug=heavy?window(t,143,150,152,160):0;
        double kneel=tree?window(t,29,50,81,115):sky?window(t,140,155,165,184):0;
        lean=.32*window(t,arrive-8,arrive+10,165,185)+.36*kneel-.17*tug;
        double air=fast?1.25*window(t,111,136,161,185):k==6?1.65*window(t,157,188,193,213):0;
        y=air+scale*(abs(step)*.069-.32*kneel-.10*lean+.06*tug);
        double grab=sky?2.55:fast?1.83:tree?1.35:1.04;
        arm=(1-reach)*(-step)+reach*(grab+(2.65-grab)*lift-(sky?.18:1.70)*cut)+.15*tug;
        handX=x-scale*.61*sin(arm);
        handY=y+scale*(1.375-.61*cos(arm));
        handZ=.3125*scale;
        double join=s(t,arrive-6,arrive+12);
        double drop=heavy?5*(1-s(t,32,62)):sky?5*(1-s(t,108,144)):0;
        double px=fast?2.2*(1-s(t,60,133))+.4*sin(t*.18):0;
        double py=fast?2.7:sky?1.9:tree?.3+.87*s(t,85,110):k==1?.47+.5*s(t,96,123):.95;
        bladeX=px*(1-join)+join*handX;
        bladeY=(py*scale+drop)*(1-join)+join*handY;
        bladeZ=handZ;
        angle=(sky?0:fast?86:180)*(1-lift)+(sky?5:38)*lift+cut*(sky?0:73);
        double close=window(t,110,146,159,194);
        double intro=window(t,8,40,46,89);
        double orbit=s(t,158,216);
        yaw=switch(k){
            case 0 -> 12-32*walk+76*orbit;
            case 1 -> -74+78*walk+48*orbit;
            case 2 -> 27-40*walk+58*orbit;
            case 3 -> -18+81*orbit;
            case 4 -> 24-360*s(t,26,153);
            case 5 -> -20+21*walk+54*orbit;
            case 6 -> -55+95*s(t,25,135)-36*orbit;
            default -> -23+45*walk+38*orbit;
        };
        pitch=sky?6+4*intro+42*window(t,68,95,117,147):tree?10+22*intro:heavy?4:ice?5+9*orbit:13;
        // Subtle Dutch angle during approach & climax, settling back to level for the title reveal.
        double dutchEnv=window(t,12,56,168,206);
        roll=(k%2==0?1:-1)*(4.2*dutchEnv+2.6*window(t,160,165,168,182));
        zoom=((fast?.115:.155)+(sky?.038:.102)*intro+.093*walk+(sky||fast?.068:.145)*close+.016*burst)/max(.86,scale);
        focus=sky?0:x*(.5-.48*intro)*(1-close)+handX*close;
        aim=(1-close)*((1.05+(sky?.7:tree?.47:fast?1.32:0)*intro)*scale+air*.95)+close*(sky?1.41*scale:bladeY)+.37*scale*window(t,167,181,191,210)+.32*scale*burst;
    }
}
