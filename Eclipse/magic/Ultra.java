package sol.magic;

import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.*;
import static sol.magic.MagicScene.*;
import static java.lang.Math.*;

/** One render-thread scratch arena. No world entities or cross-frame particle simulation. */
final class Ultra {
    private static final ResourceLocation WHITE=ResourceLocation.withDefaultNamespace("textures/block/white_concrete.png");
    static final ArrayList<Vec3> path=new ArrayList<>(65);
    private static final class Streak { Vec3 head,tail; }
    private static final Streak[] pool=new Streak[320];
    static {for(int i=0;i<pool.length;i++)pool[i]=new Streak();}
    private static Frustum frustum;
    static int particles,quads,models;
    private static int limit,maxParticles;
    static void begin(Frustum f){
        frustum=f;Afterglow.coverage=0;
        particles=quads=models=0;
        int q=SpellMotion.quality();
        limit=q==2?5400:q==1?2900:1100;
        maxParticles=q==2?320:q==1?160:48;
    }
    static int left(){return limit-quads;}
    static boolean reserve(int n){
        if(n<0||n>left())return false;
        quads+=n;return true;
    }
    static boolean visible(Vec3 c,double radius){
        var mc=Minecraft.getInstance();
        if(mc.gameRenderer==null||mc.gameRenderer.getMainCamera()==null)return false;
        return mc.gameRenderer.getMainCamera().getPosition().distanceToSqr(c)<=4096
            &&(frustum==null||frustum.isVisible(new AABB(c,c).inflate(Math.max(.1,radius))));
    }
    static float sightlineFade(Vec3 camera,Vec3 eye,Vec3 pos,double h,double scale){
        var mc=Minecraft.getInstance();
        if(mc.options==null||!mc.options.getCameraType().isFirstPerson())return 1f;
        double x=eye.x-camera.x,y=eye.y-camera.y,z=eye.z-camera.z;
        double u=pos.x-camera.x,v=pos.y-camera.y,w=pos.z-camera.z;
        double f=unit((x*u+y*v+z*w)/max(.0001,x*x+y*y+z*z));
        u-=f*x;v-=f*y;w-=f*z;
        double dist=u*u+v*v+w*w;
        if(dist>=100)return 1;
        double radius=clamp(h*scale*.51,.26,5.8);
        double k=unit((sqrt(dist)-.56*radius)/(.82*radius));
        return (float)(.18+.82*k*k*(3-2*k));
    }
    // Keep the middle of the first-person view open even when camera and eye coincide.
    static float clarity(Vec3 p,double radius){
        var mc=Minecraft.getInstance();
        if(mc.player==null||AwakenFilm.detached())return 1;
        if(mc.options==null||!mc.options.getCameraType().isFirstPerson())return 1f;
        var camera=mc.gameRenderer.getMainCamera();
        Vec3 cp=camera.getPosition();
        float alpha=sightlineFade(cp,mc.player.getEyePosition(),p,2*radius,1);
        Vec3 delta=p.subtract(cp);
        double depth=delta.dot(new Vec3(camera.getLookVector()));
        if(depth<=0||depth>10)return alpha;
        double offset=sqrt(max(0,delta.lengthSqr()-depth*depth));
        return min(alpha,.18f+.82f*unit((offset-depth*.042-radius*.24)/max(.33,radius*.71)));
    }
    final MagicScene s;
    final SolLayers fx;
    final int q,n; final double lod;
    final double t,a;
    final boolean filming;
    boolean micro;
    final Vec3 eye;
    private Ultra(MagicScene scene,int quality,double factor){
        filming=AwakenFilm.detached();s=scene;q=quality;lod=factor;n=max(8,(int)round((q==0?16:32)*factor));t=s.age();
        fx=new SolLayers(s.buf(),s.ps().last().pose());
        eye=Minecraft.getInstance().player.getEyePosition();
        a=s.alpha()*(SpellMotion.reduced()?.55:1);
    }
    static Ultra open(MagicScene s,Vec3 c,double r,int id){
        var mc=Minecraft.getInstance();
        if(mc.player==null||mc.gameRenderer==null||mc.gameRenderer.getMainCamera()==null)return null;
        double d=mc.gameRenderer.getMainCamera().getPosition().distanceTo(c);
        if(d>64||s.alpha()<=.01||quads>=limit||frustum!=null&&!frustum.isVisible(new AABB(c,c).inflate(r)))return null;
        return new Ultra(s,min(FxOptions.source(id),d<16?2:d<=36?1:0),d<16?1:d<=36?.65:d<=56?.4:.32);
    }
    boolean relic;
    // Photon composites the unlit emissive pass before the sky. Use the ordinary
    // full-bright translucent path for relics, retaining vertex alpha and depth.
    private RenderType surface(){
        return relic&&SolBlockModel.shaders()?RenderType.entityTranslucent(WHITE):RenderType.entityTranslucentEmissive(WHITE);
    }
    private float inView(Vec3 pos,double width){
        var mc=Minecraft.getInstance();
        if(mc.options==null||!mc.options.getCameraType().isFirstPerson())return 1f;
        float k=sightlineFade(fx.eye,eye,pos,width,1);
        if(relic&&fx.eye.distanceToSqr(pos)<100)k=min(k,clarity(pos,width*.55));
        if(micro||fx.eye.distanceToSqr(pos)>196)return k;
        var camera=Minecraft.getInstance().gameRenderer.getMainCamera();
        double x=pos.x-fx.eye.x,y=pos.y-fx.eye.y,z=pos.z-fx.eye.z;
        var look=camera.getLookVector();
        double d=x*look.x+y*look.y+z*look.z;
        if(d<=0)return k;
        double gap=sqrt(max(0,x*x+y*y+z*z-d*d));
        return min(k,.18f+.82f*unit((gap-.13-d*.055)/(.36+.061*d)));
    }
    private void point(VertexConsumer v,Vec3 p,int rgb,double opacity){
        if(Afterglow.coverage>.30&&opacity<.85&&!filming)opacity*=.56;
        float f=filming?1:inView(p,micro?.22:1.6);
        v.addVertex(s.ps().last().pose(),(float)p.x,(float)p.y,(float)p.z)
            .setColor(rgb|((int)(255*unit(a*opacity*f))<<24)).setUv(.5f,.5f)
            .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0,1,0);
    }
    void face(Vec3 b,Vec3 c,Vec3 d,Vec3 e,int rgb,double opacity){
        if(!reserve(1))return;
        // Depth-writing base for the solid centre of relics. Keep fading surfaces translucent.
        boolean solid=relic&&SolBlockModel.shaders()&&a*opacity>=.61
                &&inView(b,1.6)>.62f&&inView(d,1.6)>.62f;
        var v=s.buf().getBuffer(solid?RenderType.entityCutoutNoCull(WHITE):surface());
        point(v,b,rgb,opacity);point(v,c,rgb,opacity);point(v,d,rgb,opacity);point(v,e,rgb,opacity);
    }
    // Two concentric rows with vertex gradients instead of a texture with a hard ring.
    // Every vertex samples the local collision surface. Reject faces across ledges.
    void spill(Vec3 floor,double radius,int color,double strength){
        if(strength<=.01||radius<.1||q==0||lod<.5)return;
        int segments=q==2?16:12;
        if(!reserve(segments*2))return;
        var v=s.buf().getBuffer(surface());
        Vec3 c=floor.add(0,-.03,0),l=null,r=null;
        double alpha=min(.38,strength);
        for(int i=0;i<=segments;i++){
            var ray=radial(2*PI*i/segments);
            var near=floor(floor,floor.add(ray.scale(radius*.46))).add(0,-.03,0);
            var far=floor(floor,floor.add(ray.scale(radius))).add(0,-.03,0);
            if(i>0&&abs(near.y-c.y)<.55&&abs(l.y-c.y)<.55){
                point(v,c,color,alpha);point(v,l,color,.57*alpha);
                point(v,near,color,.57*alpha);point(v,c,color,alpha);
                if(abs(far.y-near.y)<.55&&abs(r.y-l.y)<.55){
                    point(v,l,color,.57*alpha);point(v,r,color,0);
                    point(v,far,color,0);point(v,near,color,.57*alpha);
                }
            }
            l=near;r=far;
        }
    }
    void line(double w,int rgb,double opacity){
        int count=path.size()-1;
        if(count<1||!reserve(count))return;
        float fade=1;
        // A path born at a hand can extend well past the crosshair.
        // Use its midpoint to avoid dimming the full flight for touching the start socket.
        if(!filming)fade=inView(path.get(count/2),micro?.22:1.4);
        if(Afterglow.coverage>.30&&opacity<.85&&!filming)fade*=.56;
        fx.strip(path,w,rgb,a*opacity*fade,true,relic);
    }
    void sprite(String id,Vec3 p,double radius,int rgb,double opacity,int seed){
        if(particles>=maxParticles||opacity<=.01||radius<=0||!reserve(1))return;
        double visible=filming?1:inView(p,radius*2);
        fx.sprite(id,p,radius,rgb,opacity*a*visible,t+seed*3,relic);
        particles++;
    }
    void streak(Vec3 head,Vec3 tail,double w,int color){
        if(lod<.5||left()<1||particles>=maxParticles*lod||particles+SolVfxEngine.sparkCount()>=320||FxOptions.detail(FxOptions.Layer.SPARK,q)==0)return;
        w=clamp(w,.012,.035);
        tail=head.add(tail.subtract(head).normalize().scale(clamp(head.distanceTo(tail),w*12,1.65)));
        Streak p=pool[particles++];p.head=head;p.tail=tail;
        Vec3 side=head.subtract(tail).cross(fx.eye.subtract(head)).normalize().scale(w);
        Vec3 mid=p.head.lerp(p.tail,.32);
        face(head,mid.add(side),tail,mid.subtract(side),color,.94);
    }
    void mesh(String id,Vec3 p,double scale,float yaw,float pitch,String clip,double time){
        var m=SolBlockModel.get(id);
        if(m==null||scale<.001||models+m.quads.length>6400&&!id.equals("viem_de")&&!id.equals("thien_thach_giang"))return;
        models+=m.quads.length;
        double diameter=m.height*scale;
        Afterglow.coverage+=min(.6,.38*diameter*diameter/max(1,fx.eye.distanceToSqr(p)));
        float fade=filming?1:clarity(p,m.height*scale*.5);
        new MagicScene(s.ps(),s.buf(),s.alpha()*fade).clip(id,p,(float)scale,yaw,pitch,0,clip,(float)time);
    }
    Vec3 floor(Vec3 c,Vec3 p){
        return new Vec3(p.x,groundY(c,p.x,p.z)+.07,p.z);
    }
    void band(Vec3 c,double r,double w,double tilt,double yaw,int col,double opacity){
        if(r<.05)return;
        Vec3 u=radial(yaw),v=radial(yaw+PI/2).scale(cos(tilt)).add(0,sin(tilt),0);
        path.clear();
        for(int i=0;i<=n;i++){
            double angle=i*2*PI/n;
            path.add(c.add(u.scale(r*cos(angle))).add(v.scale(r*sin(angle))));
        }
        if(reserve(n))fx.strip(path,1.6*w,col,a*opacity*(relic?inView(c,r):1),false,relic);
    }
    void shell(Vec3 c,double r,double h,int color,int edge,double opacity){
        int rows=4+2*q;
        double erosion=s.life()>0?Sculpt.ease((t/s.life()-.65)/.35):0;
        Afterglow.coverage+=min(.56,abs(r*h)*opacity/max(1,fx.eye.distanceToSqr(c)));
        for(int j=0;j<rows;j++){
            double b=PI*(j/(double)rows-.5),e=b+PI/rows;
            Vec3 lo=null,hi=null;
            for(int i=0;i<=n;i++){
                double k=i*2*PI/n;
                Vec3 normal=radial(k).scale(cos(b)).add(0,sin(b),0);
                Vec3 l=c.add(radial(k).scale(r*cos(b))).add(0,h*sin(b),0);
                Vec3 u=c.add(radial(k).scale(r*cos(e))).add(0,h*sin(e),0);
                double rim=abs(normal.dot(fx.eye.subtract(c).normalize()));
                double cell=.53+.24*sin(3*k+b*5)+.22*sin(7*k-3*b);
                if(i>0&&cell>erosion){
                    boolean border=erosion>0&&cell<erosion+.12;
                    face(lo,l,u,hi,border?Sculpt.mix(color,0xfff8ed,.34):rim<.23?edge:color,
                        opacity*(border?.98:.64+.36*(1-rim)));
                }
                lo=l;hi=u;
            }
        }
    }
    void gravity_accretion_disk_3d(Vec3 base,double radius){
        double r=radius*unit(t/4);
        Vec3 c=base.add(0,r*.29,0);
        // IV3 Kéo Tâm upgrade: dark horizon core (with eye guard), 2 sharp accretion rings, 3D debris & purple motes
        var player=Minecraft.getInstance().player;
        if(player==null||player.getEyePosition().distanceTo(c)>r*.22+.56)
            shell(c,r*.22,r*.22,0x0e061a,0xcfa8ff,1);
        band(c,.225*r,.043*r,.38,t*.042,0x19092e,.98);
        band(c,.276*r,.087*r,.38,t*.042,0x9456ff,.91);
        for(int i=0;i<(q==0?14:28);i++){
            double f=(i*.618+t*.034)%1,k=2.4*i+1.13*f-3.63*log(1-.75*f);
            Vec3 p=c.add(radial(k).scale(r*(1-.79*f))).add(0,r*.21*(1-f)*sin(k+.32),0);
            if(i%7==0)mesh("manh_vo_dat",p,.24*(1-f*.7),i*36+(float)t*7,0,"loop",t);
            sprite("gravity_mote_purple",p,.12+.19*f,0xe6baff,.99,i);
            streak(p,p.add(radial(k-1.92).scale(.62)),.023,0xcfa8ff);
        }
    }
    void inhale(Vec3 c,double r){
        for(int i=0;i<14+q*7;i++){
            double f=(t*.038+i*.618)%1;
            Vec3 ray=radial(i*2.4+f*f).add(0,sin(i*13),0).normalize();
            Vec3 p=c.add(ray.scale(r*(1.65-.75*f*f)));
            streak(p,p.add(ray.scale(.15+f*.85)),.075,0xfff2b2);
        }
    }
    void wave(Vec3 c,double r,double dt,int color){
        if(dt>=0&&dt<18)band(c.add(0,.23+dt*.015,0),r*(1-pow(1-dt/18,2)),.35,0,0,color,1-dt/18);
    }
    void sun(Vec3 o,Vec3 c,double radius,double r,int caster){
        if(t<56){
            var p=o.lerp(c,pow(unit((t-16)/40),2));
            double h=sunRadius(caster,p,radius)*(1-.45*AwakenFilm.ease((t-48)/4));
            mesh("viem_de",p,h*2/SolBlockModel.heightOf("viem_de",27),(float)t*2,0,"loop",t);
            if(t<52)inhale(p,h);
            var draw=new MasterFx(this,"hoa");
            if(t<52)draw.spiral(p,h*1.62,h,.026,15);
            for(int i=0;i<3;i++)draw.rim(p,radial(i*2.094+t*.035),UP,h*1.12,h*.048,t*.085+i,4.38,0xff6a1a,t>=52?.25:.84);
            return;
        }
        double dt=t-56;
        var heat=new MasterFx(this,"hoa");
        Afterglow.climax(heat,c,r,dt);
        Afterglow.surface(heat,c,UP,5,dt);
        Afterglow.bounce(heat,c,r*.72,unit(1-dt/20));
        if(dt<23){
            var flare=new ElementFlow(heat);
            for(int i=0;i<7;i++){
                Vec3 axis=radial(i*2.399+dt*.032);
                double span=r*(.54+.29*(i%2))*Sculpt.snap(dt/23);
                flare.fold(c.add(axis.scale(span*.28)).add(0,1,0),c.add(axis.scale(span)).add(0,.61,0),
                    axis.scale(.46).add(0,span*(.68+.24*sin(i*2.66)),0),.74,3.72,Sculpt.ease((23-dt)/14));
            }
        }
        // Layer light IV3 flame_lick_4f + ember_spark sprites alongside IV2 3D flares
        double sparkPower=unit(1-dt/36);
        if(sparkPower>.04)for(int i=0;i<(q==0?6:12);i++){
            double f=(dt*.058+i*.618)%1;
            Vec3 ray=radial(i*2.4+f*.27);
            Vec3 sp=c.add(ray.scale(r*(.18+.35*f)*Sculpt.snap(dt/14))).add(0,1+f*7,0);
            sprite("flame_lick_4f",sp,(1.8+1.0*(1-f))*sparkPower,i%2==0?0xff6a1a:0xfff9d6,sparkPower*(1-f*.6),i);
            sprite("ember_spark",sp.add(0,f*5,0),.38,0xffcd61,sparkPower,i);
        }
        if(dt<16)heat.plasma(c.add(0,3,0),r*.61*Sculpt.snap(dt/17),r*.47*Sculpt.snap(dt/16),unit(1-dt/17));
        if(dt>=6)heat.flashField(c,r,(dt-6)/15);
        if(dt<15){
            double b=1-pow(1-dt/15,3);
            var mid=c.add(0,1+b*2,0);
            shell(mid,r*.34*b,r*.48*b,0xff6a1a,0xfff2b2,.72*(1-dt/15));
            shell(mid,r*.63*b,r*.38*b,0x7a1408,0xff6a1a,.38*(1-dt/15));
        }
        if(dt>0&&dt<17){
            double r0=r*(1-pow(1-dt/17,3))*.56;
            for(int i=0;i<8+q*2;i++){
                double angle=i*2.39996+dt*.043;
                path.clear();
                for(int j=0;j<=14;j++){
                    double f=j/14.,curve=sin(f*PI);
                    path.add(c.add(radial(angle+.9*f).scale(r0*(.73+.23*curve)))
                        .add(0,.5+r0*(.48+.62*curve)*(1+.21*sin(i)),0));
                }
                line(.49,0xff6a1a,(1-dt/17)*.93);
                line(.145,0xfff2b2,(1-dt/17)*1.37);
            }
        }
        wave(c,r*.65,dt,0xfff2b2);wave(c,r,dt-4,0xff6a1a);
        wave(c,r,t-76,0xff6a1a);wave(c,r,t-92,0xff6a1a);
        for(int i=0;i<7;i++){
            double k=i*2.39996+(i%3)*.18;
            Vec3 dir=new Vec3(cos(k),0,sin(k));
            Vec3 p=c.add(dir.scale(max(6,r*.45)+(i%3)*2.2));
            if(t<83){
                double scale=(1.3+i%3*.44)*unit(dt/8)*unit((83-t)/12);
                mesh("cot_lua_bung_3d",floor(c,p),scale,i*41,0,t<64?"spawn":"loop",t<64?dt:t-64);
            }
            path.clear();
            for(int j=0;j<=10;j++)path.add(floor(c,c.lerp(p,j*.1*unit(dt/8)).add(radial(k+j*5).scale(.5))));
            line(.23,0x7a1408,.98);line(.07,0xff6a1a,.95);
            if(dt<14)streak(p.add(0,dt*(1-dt/14),0),p.add(0,dt*(1-dt/14)-.75,0),.1,0xfff2b2);
        }
    }
    private Vec3 orbit(Vec3 c,double y,double f){
        return c.add(-20*(1-f),y*(1-f*f)+6,-15*(1-f)+10*sin(PI*f));
    }
    void meteor(Vec3 c,double y,double r,int hit){
        double dt=t-hit;
        if(dt<0){
            mesh("vong_trong_luc_fujitora",c,r/6,(float)t,0,"loop",t);
            if(t<24)return;
            if(dt>=-7)new MasterFx(this,"trong_luc").pillar(c.add(0,21,0),c,.83,-dt);
            double f=(t-24)/(hit-24);
            Vec3 p=orbit(c,y,f),vel=p.subtract(orbit(c,y,f-.02));
            if(fx.eye.distanceTo(p)>64)return;
            var stream=new ElementFlow(new MasterFx(this,"trong_luc"));
            Vec3 axis=vel.normalize(),x=Sculpt.basis(axis),z=axis.cross(x);
            double reach=unit((t-24)/9);
            for(int j=0;j<5;j++){
                double angle=j*1.25664+t*.057;
                Vec3 ray=Sculpt.polar(x,z,angle);
                Vec3 tip=p.add(ray.scale(r*.47)).add(axis.scale(r*.17));
                Vec3 end=p.subtract(axis.scale((23+j*1.77)*reach)).add(ray.scale(r*.76*reach));
                stream.fold(tip,end,ray.scale(r*.26),1.21,2.87,dt>=-3?.51:.93);
                if(dt< -3)streak(tip,tip.subtract(axis.scale(1.52)),.21,0xe2bbff);
            }
            mesh("thien_thach_giang",p,(12+r*.4)/14.17,yaw(vel),pitch(vel),"loop",t);
            for(int i=0;i<4+q;i++){
                path.clear();
                for(int j=0;j<=18;j++){
                    double b=j/18.;
                    path.add(orbit(c,y,f-b*.28).add(radial(i*2.4+b*2+t*.06).scale(r*.36*(1-b))));
                }
                line(.7+vel.length()*.16,0x7a5ad6,dt>=-3?.25:.52);line(.22,0xcfa8ff,dt>=-3?.32:.96);
            }
        }else{
            var impact=new MasterFx(this,"trong_luc");
            Afterglow.climax(impact,c,r,dt);
            Afterglow.surface(impact,c,UP,5,dt);
            impact.fault(c,r,dt/23,11);
            impact.flashField(c,r,dt/16);
            wave(c,r,dt,0xcfa8ff);wave(c,r,dt-4,0x7a5ad6);wave(c,r,dt-10,0xcfa8ff);
            if(dt<18)shell(c,r*unit(dt/12),r*.43*unit(dt/6),0x7a5ad6,0xcfa8ff,.48*(1-dt/18));
            for(int i=0;i<20&&dt<26;i++){
                Vec3 dir=radial(i*2.4);
                Vec3 p=c.add(dir.scale(r*dt/26)).add(0,dt*(1-dt/26),0);
                streak(p,p.subtract(dir).add(0,dt/13-1,0),.28,0x7a5ad6);
            }
        }
    }
    // Folded, tapered lamina with a raised central vein.
    void leaf(Vec3 root,Vec3 tip,Vec3 side,double bend,int dark,int mid,int light){
        Vec3 l=root,h=root,r=root;
        for(int j=1;j<=8;j++){
            double f=j/8.,w=sin(PI*f);
            Vec3 b=root.lerp(tip,f).add(0,bend*w,0);
            Vec3 left=b.subtract(side.scale(w)),right=b.add(side.scale(w)),ridge=b.add(0,w*.34,0);
            face(l,left,ridge,h,dark,.87);face(h,ridge,right,r,mid,.84);
            face(h,ridge,ridge.add(side.scale(.085*w)),h.add(side.scale(.08*w)),light,.96);
            l=left;r=right;h=ridge;
        }
    }
    void roc_storm_canopy_3d(Vec3 c,double r,float yaw){
        double b=unit(t/8)*(1+.07*sin(t*.42));
        Vec3 root=c.add(0,2,0);
        var storm=new MasterFx(this,"roc");
        var front=new ElementFlow(storm);
        for(int j=0;j<3;j++){
            double v=t*.083+j*2.094;
            Vec3 source=c.add(radial(v).scale(r*.67)).add(0,13.3,0);
            Vec3 tip=c.add(radial(v+.37).scale(r*.73)).add(0,4.84+.74*sin(t*.4+j),0);
            storm.fork(source,tip,.204,j);
        }
        for(int i=0;i<4;i++){
            double angle=t*.071+i*PI/2;
            var ray=radial(angle);
            front.fold(c.add(ray.scale(r*.46)).add(0,3,0),c.add(radial(angle+1.33).scale(r*.97)).add(0,12.86,0),
                ray.scale(r*.46),.52,2.61,b);
        }
        for(int i=0;i<3;i++){
            var top=c.add(radial(t*.038+2.094*i).scale(r*.58)).add(0,12.4+.76*i,0);
            storm.rim(c.add(0,12.4+i*.51,0),radial(0),radial(PI/2),r*(.65+.14*i),.39,t*.13+i*2.09,4.9,0x204b7a,.72);
            storm.fork(top,top.add(radial(i*2.094).scale(3)).add(0,-3.41,0),.13,i);
        }
        for(int i=0;i<4;i++){
            double k=toRadians(yaw)+i*PI/2+.68;
            Vec3 dir=radial(k),side=radial(k+PI/2);
            for(int j=0;j<7;j+=q==0?2:1){
                Vec3 start=root.add(dir.scale(j*.52*b));
                Vec3 end=root.add(dir.scale((5+j*.62)*b)).add(side.scale((j-4)*.84*b)).add(0,(2+j*.68)*b,0);
                leaf(start,end,side.scale(.6*b),1.3*b,0x204b7a,0x58b8d8,0xfff099);
            }
            path.clear();
            for(int j=0;j<=n;j++){
                double f=(double)j/n;
                Vec3 p=c.add(radial(k+t*.14+6*f).scale(r*sin(PI*(.16+.84*f))*b)).add(0,12*f,0);
                path.add(p);
                if(j%4==1)streak(p,p.add(radial(k+t*.14+6*f-PI/2)).add(0,-.45,0),.15,0xfff099);
            }
            line(.32,0x58b8d8,.74);line(.068,0xfff099,.96);
        }
        if(t>44||abs(t-15)<2||abs(t-30)<2){
            for(int i=0;i<3;i++){
                path.clear();
                Vec3 tip=c.add(radial(i*2.094).scale(i*3));
                for(int j=0;j<=12;j++)path.add(c.add(0,16,0).lerp(tip,j/12.).add(radial(j*17+i).scale(sin(j*PI/12))));
                line(.31,0x58b8d8,.76);line(.115,0xfff099,1);
                Vec3 fork=path.get(6);
                path.clear();path.add(fork);
                path.add(fork.add(radial(i*2.094).scale(2)).add(0,-1,0));
                path.add(fork.add(radial(i*2.094).scale(2.6)).add(0,-3,0));
                path.add(tip.add(radial(i*2.094).scale(4)));
                line(.074,0xfff099,.85);
            }
        }
    }
    void prepare(Vec3 c,double f){
        for(int i=0;i<6;i++){
            Vec3 ray=radial(i*PI/3+t*.035);
            Vec3 p=c.add(ray.scale(1.8-f));
            streak(p.add(0,3*f,0),p,.085,i%2==0?0xff2e4c:0xf5f5ff);
        }
    }
    static boolean natural(String key,MagicScene s,SolMagicNet.NaturalVfxPayload d,Vec3 o,Vec3 c,float yaw){
        if(!pilot(key))return false;
        Ultra u=open(s,c,d.rHit()+o.distanceTo(c),d.caster());
        if(u!=null)switch(key){
            case "nhat_viem"->u.sun(o,c,d.rVis()*.5,d.rHit(),d.caster());
            case "thien_bang_ngu_bao"->u.roc_storm_canopy_3d(c,d.rHit(),yaw);
        }
        return true;
    }
    static boolean pilot(String k){
        return k.equals("nhat_viem")||k.equals("thien_bang_ngu_bao");
    }
    // Short echoes have no contact or hit feedback. Use the actual stroke as a tangent only.
    void domain(Vec3 c,double r,double remaining,long seed){
        if(q>0&&t<14)band(c.add(0,.17,0),r*Sculpt.ease(t/14),.13,0,0,0xffb2bb,.22);
        if(lod<.5||remaining<=0||t<6)return;
        int count=q==2?17:q==1?12:5;
        for(int i=0;i<count;i++){
            double clock=t-6+i*3.7,age=clock%9;
            if(age>5)continue;
            int cycle=(int)(clock/9);
            var stroke=CutSpaceServer.stroke(c,seed,(i+cycle)%CutSpaceServer.LANES,cycle);
            Vec3 tangent=stroke.end().subtract(stroke.start()).normalize();
            double f=age/5,k=i*2.4+cycle*1.71+(seed&255)*.013;
            Vec3 p=c.add(radial(k).scale((.28+.53*abs(sin(3*k)))*r)).add(0,3.6+7*abs(cos(k*1.7)),0);
            Vec3 d=tangent.add(0,sin(k*7)*1.7,0).normalize().scale(1.86+2.72*abs(sin(k)));
            path.clear();
            for(int j=0;j<=6;j++){
                double x=j/3.-1;
                path.add(p.add(d.scale(x*Sculpt.snap(f*2)+.36*f-.18)).add(0,.27*(1-x*x),0));
            }
            double fade=sin(PI*f)*unit(remaining/6);
            if(i%2==0&&age<4.4){
                var flow=new ElementFlow(new MasterFx(this,"cat_khong_gian"));
                flow.fold(path.get(0),path.get(6),UP.scale(.21),.283,1.36,fade);
            }
            line(.34,0x08060e,.77*fade);line(.263,0xff2e4c,.84*fade);
            line(.093,0xf5f5ff,.98*fade);
            if(q>0&&age<3.64&&FxOptions.detail(FxOptions.Layer.TRAIL,q)>0){
                Vec3 x=d.normalize(),normal=x.cross(UP).normalize();
                Vec3 middle=path.get(3);
                for(int j=-1;j<=1;j+=2){
                    Vec3 at=middle.add(normal.scale(j*age*.26)).add(0,.26*j,0);
                    face(at,at.add(x.scale(.61)),at.add(normal.scale(.22)),at,0xb4d9ff,.64*fade);
                }
            }
        }
    }
}
