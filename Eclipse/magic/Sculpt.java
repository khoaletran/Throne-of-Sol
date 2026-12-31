package sol.magic;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import static java.lang.Math.*;
import static sol.magic.MagicScene.*;

/** Geometry in world space. Per-cast axes are supplied by the gameplay payload. */
class Sculpt extends Accents {
    final String school;
    final int seg;
    final double pulse;
    Sculpt(Ultra u,String key){
        super(u,key);
        school=key;
        seg=max(6,u.n*3/4);
        pulse=.5+.5*sin(t*.24);
    }
    static double ease(double f){return AwakenFilm.ease(f);}
    static double snap(double f){return f>=1?1:1-pow(2,-10*unit(f));}
    static double squeeze(double until){return 1-.45*ease(1-until/5);}
    static Vec3 basis(Vec3 axis){return axis.cross(abs(axis.y)>.94?new Vec3(1,0,0):UP).normalize();}
    static Vec3 polar(Vec3 x,Vec3 y,double k){return x.scale(cos(k)).add(y.scale(sin(k)));}
    static int mix(int a,int b,double v){
        double f=unit(v),w=1-f;
        return ((int)((a>>16&255)*w+(b>>16&255)*f)<<16)|((int)((a>>8&255)*w+(b>>8&255)*f)<<8)|(int)((a&255)*w+(b&255)*f);
    }
    // Diamond cross-section with an independently tilted cutting edge.
    void crescent(Vec3 p,Vec3 dir,double r,double span,double degrees,double width,double phase){
        if(r<=.02||phase<=0||phase>=1)return;
        Vec3 f=dir.normalize(),x=basis(f),y=x.cross(f).normalize();
        Vec3 a=polar(x,y,toRadians(degrees)),n=f.cross(a).normalize();
        double front=snap(phase*2.5),tail=ease((phase-.27)/.73);
        double arc=toRadians(span),amp=width*unit((1-phase)*4);
        Vec3 last=null,lo=null,hi=null,spine=null;
        for(int i=0;i<=seg;i++){
            double q=i/(double)seg,k=arc*(tail+q*(front-tail)-.5),w=amp*pow(max(0,sin(PI*q)),.73);
            Vec3 axis=polar(f,a,k);
            Vec3 tip=p.add(axis.scale(r)),inner=tip.subtract(axis.scale(w));
            Vec3 upper=tip.subtract(axis.scale(w*.29)).add(n.scale(w*.21));
            Vec3 lower=upper.subtract(n.scale(w*.42));
            if(i>0){
                u.face(last,tip,upper,hi,core,.97);
                u.face(hi,upper,inner,spine,skin,.88);
                u.face(spine,inner,lower,lo,mix(skin,edge,.64),.74);
                u.face(lo,lower,tip,last,core,.95);
            }
            last=tip;lo=lower;hi=upper;spine=inner;
        }
        if(u.q>0&&phase<.62){
            var tan=polar(f,a,arc*(front-.5)+PI*.5);
            u.streak(last.add(tan.scale(.42)),last,.046,core);
        }
    }
    // Elliptical torus segment. The outer erosion boundary retreats from each end.
    void rim(Vec3 c,Vec3 x,Vec3 y,double radius,double w,double start,double arc,int color,double alpha){
        if(w<=.001||radius<=.01||alpha<.03)return;
        int steps=max(5,(int)(abs(arc)*u.n/(2*PI)));
        Vec3 lo=null,hi=null;
        for(int i=0;i<=steps;i++){
            double f=i/(double)steps,k=start+arc*f;
            double width=w*(abs(arc)>6.27?1:sin(PI*f));
            Vec3 d=polar(x,y,k),a=c.add(d.scale(radius-width*.4)),b=c.add(d.scale(radius+width*.6));
            if(i>0)u.face(lo,a,b,hi,color,alpha);
            lo=a;hi=b;
        }
    }
    void pillar(Vec3 start,Vec3 end,double r,double life){
        Vec3 axis=end.subtract(start);
        if(axis.lengthSqr()<.02||r<.02)return;
        Vec3 dir=axis.normalize(),x=basis(dir),y=dir.cross(x);
        double fade=ease(life/5),erode=1-fade;
        for(int layer=0;layer<2;layer++){
            double thick=r*(layer==0?.73:.18);
            for(int i=0;i<6;i++){
                double k=i*PI/3;
                Vec3 v=polar(x,y,k).scale(thick),w=polar(x,y,k+PI/3).scale(thick);
                double cut=erode*(.3+.14*sin(2.3*i));
                Vec3 a=start.lerp(end,cut),b=end.lerp(start,cut*.8);
                u.face(a.add(v),a.add(w),b.add(w),b.add(v),layer==0?skin:core,fade*(layer==0?.27:.9));
            }
        }
        if(u.lod<.5)return;
        for(int j=0;j<2;j++){
            Vec3 plane=(j==0?x:y).scale(.39*r*fade);
            u.face(start.subtract(plane),start.add(plane),end.add(plane),end.subtract(plane),skin,.16*fade);
            var path=Ultra.path;path.clear();
            double scroll=(j==0?1:-1)*t*.081;
            for(int i=0;i<=seg;i++){
                double f=i/(double)seg;
                double k=2*PI*(f*1.28+scroll)+j*PI;
                path.add(start.add(axis.scale(f)).add(polar(x,y,k).scale(r*(.64+.18*sin(PI*f)))));
            }
            u.line(.136*r,skin,.87*fade);
            if(Ultra.reserve(seg))SolVfxEngine.drawRibbon(u.s.buf(),u.s.ps().last().pose(),SolVfxEngine.RIBBON_SLASH_WHITE,path,
                (float)(.11*r),core,(float)(.88*fade*u.a),(float)scroll);
        }
        for(int i=0;i<2+u.q;i++){
            double f=(t*.056+i/(2.+u.q))%1;
            var c=start.lerp(end,f);
            rim(c,x,y,r*(.8+.3*f),r*.145,0,2*PI,i==0?skin:core,.81*fade*sin(PI*f));
        }
    }
    void rift(Vec3 center,Vec3 normal,double r,double strength,double angle){
        if(strength<.03)return;
        Vec3 z=normal.normalize(),x=basis(z),y=z.cross(x);
        Vec3 a=polar(x,y,angle).scale(strength),b=polar(y,x,-angle).scale(1.42);
        double h=.21*r;
        Vec3 last=center.add(a.scale(r));
        for(int i=1;i<=8;i++){
            Vec3 at=center.add(polar(a,b,i*PI*.25).scale(r));
            Vec3 inset=at.lerp(center,.18).subtract(z.scale(h));
            Vec3 prev=last.lerp(center,.18).subtract(z.scale(h));
            u.face(last,at,inset,prev,i%2==0?skin:edge,.85);
            u.face(prev,inset,center,center,0x1c0a43,.38);
            last=at;
        }
        for(int i=0;i<3;i++)rim(center,a,b,r*1.09,.073*r,t*.095+i*2.094,1.71,core,.86);
    }
    void fault(Vec3 c,double r,double f,int branches){
        if(f<0||f>=1||r<=0||u.lod<.5)return;
        double reach=snap(f*2.2);
        for(int j=0;j<branches;j++){
            double angle=j*2.399963;
            var path=Ultra.path;path.clear();
            for(int i=0;i<=7;i++){
                double erosion=ease((f-.57)/.43)*(.76+.19*sin(i*6.3+j*7.17));
                double distance=r*reach*(i/7.)*(1-erosion);
                Vec3 p=c.add(radial(angle+.11*sin(j*8+i*4)).scale(distance));
                path.add(u.floor(c,p));
            }
            if(f>.65){
                Vec3 end=path.get(7);
                u.streak(end,end.lerp(path.get(6),.76),.062*(1-f),core);
            }
            u.line(.17,edge,.93*(1-f*f));u.line(.061,core,.97*(1-f*f));
        }
    }
    // Internal filaments follow the surface instead of floating on a billboard.
    void plasma(Vec3 center,double r,double h,double energy){
        if(energy<=.01||r<.05)return;
        u.shell(center,r*.55,h*.58,core,skin,.72*energy);
        u.shell(center,r,h,skin,edge,.26*energy);
        if(u.lod<.5)return;
        for(int i=0;i<5+u.q*2;i++){
            var path=Ultra.path;path.clear();
            for(int j=0;j<=seg;j++){
                double f=j/(double)seg,k=f*PI;
                double angle=i*2.4+sin(8*f+i+t*.11)*.18+.8*f+t*.024;
                double cell=1+.055*cos(f*19-i*6.4+t*.16);
                path.add(center.add(radial(angle).scale(sin(k)*r*cell)).add(0,cos(k)*h,0));
            }
            u.line(r*.043,skin,.81*energy);u.line(r*.012,core,.96*energy);
        }
    }
    void spiral(Vec3 c,double r,double h,double rate,int count){
        if(u.lod<.5)return;
        for(int i=0;i<count;i++){
            double f=(i*.618+t*rate)%1,rho=r*(1-f*f);
            double angle=2.4*i+.7*f-2.62*log(1-.83*f);
            Vec3 p=c.add(radial(angle).scale(rho)).add(0,h*(1-f),0);
            Vec3 vel=radial(angle+PI/2).scale(rho*(.7+2.17/(1-.83*f))).subtract(radial(angle).scale(2*r*f)).add(0,-h,0).scale(rate);
            u.streak(p,p.subtract(vel.normalize().scale(clamp(.18+2.6*vel.length(),.16,1.65))),.025+.038*f,i%3==0?core:skin);
        }
    }
    void wake(Vec3 origin,Vec3 head,Vec3 dir,double width,double velocity,double remaining){
        double speed=clamp(velocity,.15,1.55);
        double len=min(head.distanceTo(origin),(.86+speed*2.4)*ease((remaining+5)/5));
        if(len<.01||width<=0)return;
        Vec3 axis=dir.normalize(),x=basis(axis),y=axis.cross(x);
        for(int j=0;j<=(u.q>0?2:0);j++){
            var path=Ultra.path;path.clear();
            for(int i=0;i<=8;i++){
                double k=i/8.;
                path.add(head.subtract(axis.scale(k*len)).add(polar(x,y,j*2.39+t*.11-3*k).scale(j==0?0:width*(1.25-k*.54))));
            }
            double w=width*(j==0?1:.36)*(.78+.32*speed);
            u.line(w,skin,.89);u.line(w*.27,core,.97);
        }
        if(u.q>0)for(int i=0;i<5;i++){
            double q=(t*.11+i*.2)%1;
            Vec3 at=head.add(polar(x,y,i*2.4).scale(width*(1+q))).subtract(axis.scale(len*.72*q));
            u.streak(at,at.subtract(axis.scale(clamp(.18+2.6*speed,.16,1.65)*(1-q))),width*.18,core);
        }
    }
    void ward(Vec3 c,Vec3 dir,double radius,double phase,int count){
        Vec3 x=basis(dir),y=dir.cross(x).normalize();
        for(int i=0;i<count;i++){
            double k=i*2*PI/count+t*.026;
            Vec3 p=c.add(polar(x,y,k).scale(radius));
            rim(p,x,y,radius*.24,.052,PI*.5,2*PI,skin,.33*phase);
            shard(p,p.add(polar(x,y,k).scale(.18*phase)),.052*phase,core);
        }
    }
    void flashField(Vec3 c,double r,double f){
        if(f<=0||f>=1||u.lod<.5)return;
        for(int i=0;i<9+u.q*4;i++){
            var ray=radial(i*2.4);
            var tip=u.floor(c,c.add(ray.scale(r*(1-pow(.88,f*18))))).add(0,.72*sin(f*PI),0);
            u.streak(tip,tip.subtract(ray.scale(clamp(r*.14*pow(.88,f*14),.16,1.65))),.06+.076*(1-f),i%3==0?core:skin);
        }
    }
}
