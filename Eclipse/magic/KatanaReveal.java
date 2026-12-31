package sol.magic;

import com.mojang.math.Axis;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import static java.lang.Math.*;

public final class KatanaReveal {
    private static void star(GuiGraphics g,int x,int y,int r,int c){
        g.fill(x-r,y,x+r+1,y+1,c);
        g.fill(x,y-r,x+1,y+r+1,c);
    }
    // Project the actual blade centre at the sweep height into the rotated GUI plane.
    private static double spine(SolBlockModel.BakedMesh sword,double y){
        double lo=Double.POSITIVE_INFINITY,hi=Double.NEGATIVE_INFINITY;
        for(var quad:sword.quads){
            if(quad.bone!=1)continue;
            for(int i=0;i<4;i++){
                float[] a=quad.p[i],b=quad.p[(i+1)%4];
                if(y<min(a[1],b[1])||y>max(a[1],b[1])||b[1]==a[1])continue;
                double x=a[0]+(b[0]-a[0])*(y-a[1])/(b[1]-a[1]);
                lo=min(lo,x);hi=max(hi,x);
            }
        }
        return lo<=hi?(lo+hi)*.5:0;
    }
    public static void draw(GuiGraphics g,String id,int x,int y,int w,float age,boolean gold){
        String sheath="saya_"+id.substring(7);
        var sword=SolBlockModel.get(id);
        var saya=SolBlockModel.get(sheath);
        if(sword==null||saya==null)return;
        int color=Arsenal.tint(id),tier=gold?0xffce69:0xff435f;
        double f=Sculpt.snap(age/8),pull=Sculpt.ease((age-8)/10),finish=Sculpt.ease((age-18)/6);
        double len=sword.minY+sword.height-.072,depth=saya.minY+saya.height-.069;
        float sc=(float)(min(w*.92,210)/(sword.height+depth+.13)*(.6+.4*f));
        double slide=pull*len+.13*finish;
        double mouth=(slide+sword.minY-.072-depth)*sc*.5;
        double display=Sculpt.ease((age-18)/7);
        double guard=mouth-slide*sc;
        double swordScale=sc+(min(w*.81,274)/sword.height-sc)*display;
        guard+=((.072-sword.minY-sword.height*.5)*swordScale-guard)*display;
        int n=SpellMotion.quality()==0?10:24;
        g.fill(x-w/2,y-52,x+w/2,y+36,((int)(224*f)<<24)|0x05060a);
        var ps=g.pose();
        ps.pushPose();
        if(display>0){
            // A broad patch of colour behind the metal, never over the blade.
            for(int i=12;i>0;i--){
                int a=(int)(display*(13-i)*.9);
                int r=(int)(w*(.24+i*.019));
                g.fill(x-r,y-8-i*3,x+r,y-8+i*3,(a<<24)|color);
            }
        }
        ps.translate(x,y-10-3*display,0);
        ps.mulPose(Axis.ZP.rotationDegrees((float)(-18+8*display)));
        for(int i=0;i<n;i++){
            double q=(age*.061+i*.618)%1,a=i*2.4+age*.23+q*2;
            double r=age<18?35*(1-q):min(36,(age-18)*4)*(1-.28*q);
            int px=(int)(mouth+cos(a)*r*1.5),py=(int)(sin(a)*r);
            if(age>=24){a=2*PI*i/n;r=24+5*finish;px=(int)(cos(a)*r*1.7);py=(int)(sin(a)*r);}
            int ink=age>=24?tier:color;
            star(g,px,py,i%4==0?1:0,0xbb000000|ink);
            if(age>=18&&age<24){
                ps.pushPose();ps.translate(px,py,0);
                ps.mulPose(Axis.ZP.rotation((float)a));
                switch(id.substring(7)){
                    case "venus","earth" -> {g.fill(-3,-1,3,1,0xee000000|ink);g.fill(-1,-2,1,2,0xcc000000|ink);}
                    case "jupiter" -> {g.fill(-6,0,0,1,0xff000000|ink);g.fill(0,-2,1,1,-1);g.fill(1,-2,6,-1,0xff000000|ink);}
                    case "saturn" -> g.fill(-3,0,3,1,i%3==0?0xffffc65a:0xff45d9e8);
                    case "uranus" -> star(g,0,0,3,0xffdfffff);
                    case "neptune" -> {g.fill(-5,-1,2,1,0xff1687c8);g.fill(-3,-2,3,-1,0xffecfcff);}
                    case "mars" -> {g.fill(-6,-1,3,1,0xffff5126);g.fill(-3,0,1,1,0xffffe498);}
                    default -> g.fill(-8,0,4,1,0xffeffaff);
                }
                ps.popPose();
            }
        }
        g.flush();
        int light=LightTexture.FULL_BRIGHT;
        ps.pushPose();
        ps.translate(guard,0,125);
        ps.mulPose(Axis.ZP.rotationDegrees(-90));
        ps.translate(0,-.072*swordScale,0);
        if(age<=8)SolBlockModel.renderKatanaHilt(id,ps,g.bufferSource(),sc,light,.072f);
        else SolBlockModel.presentSword(sword,ps,g.bufferSource(),(float)swordScale,age);
        ps.popPose();
        if(age<24){
            ps.pushPose();
            ps.translate(mouth+finish*w*.12,finish*13,155);
            ps.mulPose(Axis.ZP.rotationDegrees(-90));
            ps.translate(0,-.069*sc,0);
            SolBlockModel.render(sheath,ps,g.bufferSource(),sc,0,0,0,(float)(1-finish),light,finish>0);
            ps.popPose();
        }
        g.flush();
        ps.translate(0,0,180);
        if(age>=18&&age<23)star(g,(int)mouth,0,(int)(12*(23-age)/5),-1);
        if(gold&&age>=26&&age<34){
            double travel=len*(age-26)/8;
            int hit=(int)round(guard+travel*swordScale);
            int sy=(int)round(-swordScale*spine(sword,.072+travel));
            for(int j=-6;j<=6;j++)g.fill(hit+j,sy-3,hit+j+1,sy+4,((7-abs(j))*24<<24)|0xffce57);
            star(g,hit,sy,8,0xffffd56a);star(g,hit,sy,3,-1);
        }
        ps.popPose();
    }
}
