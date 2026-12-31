package sol.magic;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.phys.Vec3;
import static java.lang.Math.*;
import static sol.magic.MagicScene.*;
import static sol.magic.Sculpt.ease;

final class VerdictFx {
    private VerdictFx(){}

    static boolean draw(PoseStack ps,MultiBufferSource buf,String id,BossGearClient.ActiveFx fx,float t){
        boolean solar=id.equals("sol_eclipse_blade_v");
        if(!solar&&!id.equals("kronar_chrono_scythe_v"))return false;
        Vec3 c=fx.start(),d=radial(toRadians(-fx.yaw())),x=d.cross(UP);
        float fade=unit((fx.duration()-t)/4);
        var u=Ultra.open(new MagicScene(ps,buf,fade,t,fx.duration()),c,16,-1);
        if(u==null)return true;
        u.relic=true;
        if(solar)verdict(new MasterFx(u,"hoa"),c,d,x,fx.scale(),fx.end().y-c.y);
        else rewind(new MasterFx(u,"khe_gio"),c,d,x);
        return true;
    }

    private static void verdict(MasterFx a,Vec3 c,Vec3 d,Vec3 x,double radius,double room){
        Ultra u=a.u;
        double t=a.t,dt=t-14;
        double space=min(1,max(.28,room/13)), reveal=ease((t+1)/5);
        double drop=pow(unit((t-7)/7),2.65);
        double blade=2.65*space*reveal*(1-ease((t-26)/9));
        double tip=4.68*space*(1-drop);
        double eclipse=3.21*space*reveal*(1-.28*ease((t-9)/5)*unit((17-t)/3))*(1-ease((t-18)/11));
        Vec3 sun=c.add(d.scale(1.26*space)).add(0,8.72*space,0);
        int steps=u.q==0?18:36;
        if(eclipse>.025){
            for(int i=0;i<steps;i++){
                double h=2*PI*i/steps,step=2*PI/steps;
                Vec3 v=x.scale(cos(h)).add(UP.scale(sin(h)));
                Vec3 w=x.scale(cos(h+step)).add(UP.scale(sin(h+step)));
                Vec3 edge=sun.add(v.scale(eclipse)),next=sun.add(w.scale(eclipse));
                u.face(sun,edge,next,sun,0x14091e,.99);
                u.face(edge,next,sun.add(w.scale(eclipse*1.073)),sun.add(v.scale(eclipse*1.073)),0xffce54,.97);
                var out=edge.add(v.scale(eclipse*(.16+.09*sin(t*.39+3*i))));
                if(i%2==0)a.shard(edge,out,.079*space,0xff5e12);
                u.sprite("flame_lick_4f",edge,.36*space,0xff9d31,.78,i);
            }
            var y=d.scale(.89).add(0,.46,0);
            for(int j=0;j<3;j++){
                var path=Ultra.path;path.clear();
                for(int i=0;i<=24;i++){
                    double h=t*(.12+j*.02)+j*2.094+i*.16;
                    path.add(sun.add(x.scale(eclipse*(1.56+j*.09)*cos(h))).add(y.scale(eclipse*1.29*sin(h))));
                }
                u.line(.29*space,0xff6517,.83);u.line(.076*space,0xffe58b,.96);
            }
        }
        // Point of this equipment mesh is +2.41 model metres above its grip.
        if(blade>.01){
            Vec3 pivot=c.add(0,tip+2.41*blade,0);
            u.mesh("equipment/sol_eclipse_blade",pivot,blade,yaw(d)+17,180,"idle",t);
            for(int j=-1;j<=1;j+=2){
                var start=pivot.add(x.scale(.31*blade*j));
                a.stroke(start,c.add(0,tip+.08,0),x.scale(.12*j),.126*space,0xff9819);
            }
        }
        if(dt<0){
            u.band(c.add(0,.08,0),radius,.085,0,0,0xffac42,.98);
            u.spill(c,radius,0xff881b,.12);
            for(int i=0;i<12;i++){
                double f=(i*.618+t*.085)%1;
                Vec3 ray=radial(i*PI/6);
                var mark=u.floor(c,c.add(ray.scale(radius)));
                a.stroke(mark,mark.subtract(ray.scale(.61)),Vec3.ZERO,.095,0xffc85c);
                var p=c.add(ray.scale(radius*(1-f*f))).add(0,.12+f*.64,0);
                u.streak(p,p.add(ray.scale(.63)),.028,0xffcc6a);
            }
            if(t>6)a.stroke(c,c.add(0,tip,0),Vec3.ZERO,.18,0xffbd58);
        }else{
            double burst=1-pow(1-unit((dt+1)/6),3);
            if(dt<10){
                u.mesh("equipment/sol_eclipse_blade_v",c.add(0,.95,0),1.39*space*burst*(1-ease((dt-5)/5)),yaw(d),0,"eclipse_release",dt*2.3);
                for(int j=-1;j<=1;j+=2){
                    var h=c.add(0,2.47*space,0);
                    var ray=x.scale(3.38*burst).add(0,j*2.48*space*burst,0);
                    a.stroke(h.subtract(ray),h.add(ray),Vec3.ZERO,.38,0xff6813);
                    a.stroke(h.subtract(ray),h.add(ray),Vec3.ZERO,.083,0xffed92);
                }
            }
            RelicCrests.scars(u,c,radius,dt,0x8f2109,0xffbc38);
            u.wave(c,radius,dt*1.67,0xffed8d);
            u.wave(c,radius,dt-2,0xff7421);
            for(int i=0;i<16;i++){
                var v=radial(i*2.4);
                double f=unit(dt/12);
                var edge=u.floor(c,c.add(v.scale(radius*(1-pow(1-f,3)))));
                if(f<1)u.streak(edge.add(0,.84*sin(PI*f),0),edge.subtract(v.scale(.82)),.033,0xffbe3c);
                else u.sprite("ember_spark",edge.add(0,(dt-12)*.1,0),.21,0xff8728,.79,i);
            }
        }
    }

    private static void rewind(MasterFx a,Vec3 c,Vec3 d,Vec3 x){
        Ultra u=a.u;
        double t=a.t,echo=t-20;
        // Same shard path in both directions, followed by a separate final break.
        double scatter=t<12?ease((t-5)/6):t<20?1-pow(unit((t-12)/8),2.2):ease(echo/7);
        double time=t<12?min(t,8):8-28*pow(unit((t-12)/8),2.2);
        double k=ease((t+1)/5)*(1-ease(echo/6));
        Vec3 dial=c.add(d.scale(2.26)).add(0,2.08,0);
        float yaw=yaw(d);
        double size=k*(1-.29*scatter);
        if(size>.02){
            u.mesh("dai_dong_ho_thien_the",dial,.49*size,yaw,90,"rewind",24+time);
            RelicCrests.gears(a,dial,x,d,time,size);
            for(int j=0;j<2;j++){
                double h=(floor(time/2)+ease((time-2*floor(time/2))/.42))*(j==0?.88:.24);
                Vec3 needle=x.scale(sin(h)).add(UP.scale(cos(h)));
                var origin=dial.subtract(d.scale(.36));
                a.shard(origin.subtract(needle.scale(.38)),origin.add(needle.scale(size*(j==0?2.45:1.7))),.18,j==0?0xffdb72:0x80ffff);
            }
        }
        if(t>=5){
            for(int i=0;i<(u.q==0?15:30);i++){
                double h=i*2.4+.74*scatter;
                Vec3 v=x.scale(cos(h)).add(UP.scale(sin(h)));
                var chip=dial.add(v.scale(1.19+(i%5)*.28+scatter*(1.4+i%3*.37)))
                    .subtract(d.scale(scatter*(1.21+i%6*.42))).add(0,-max(0,echo)*.19,0);
                if(t<26)a.shard(chip,chip.add(v.scale(.69*scatter)).add(0,.18,0),.13*scatter,0x76e2df);
                u.sprite("chrono_sand",chip,.29,0xffce65,.91,i);
                if(t>12&&t<20)u.streak(chip,chip.add(v.scale(.91)),.027,0x8effff);
            }
            if(t<20)for(int i=0;i<7;i++){
                var ray=radial(i*2.4);
                var v=x.scale(ray.x).add(UP.scale(ray.z));
                a.stroke(dial.subtract(d.scale(.29)),dial.add(v.scale(2.97*size)),x.scale(.27*sin(i)),.064*scatter,0xf6ffff);
            }
        }
        double first=unit((t+.6)/6);
        if(t<6)a.crescent(c,d,3.79,169,31,.6,first);
        if(t<25){
            Vec3 line=x.scale(3.3).add(0,1.16,0);
            a.stroke(c.subtract(line),c.add(line),UP.scale(.65),.12,0x34dfe4);
            u.mesh("equipment/kronar_chrono_scythe_v",c,1.61*(1-ease((t-5)/4)),yaw,0,"time_cut_reverse",t);
        }
        if(t>=16&&t<29){
            double sweep=ease((t-16)/8);
            Vec3 grip=c.add(x.scale(3.4-6.8*sweep)).add(0,.85,0);
            double reach=2.25*ease((t-16)/3)*(1-ease((t-23)/6));
            u.s.ps().pushPose();
            var ps=u.s.ps();ps.translate(grip.x,grip.y,grip.z);
            SolBlockModel.renderClip("equipment/kronar_chrono_scythe",ps,u.s.buf(),(float)reach,yaw,0,
                (float)(-82+164*sweep),(float)(.86*u.a*Ultra.clarity(grip,1.46)),15728880,true,"idle",0);
            ps.popPose();
            if(echo>=0){
                a.crescent(c,d,4.12,173,-37,.7,.92-.87*ease(echo/8));
                var line=x.scale(3.44).add(0,-1.7,0);
                a.stroke(c.subtract(line),c.add(line),UP.scale(-.39),.33,0x64faff);
                u.wave(u.floor(c,c),4.2,echo*2.1,0x8cffff);
                for(int i=0;i<12;i++){
                    var ray=radial(i*2.4);
                    var v=x.scale(ray.x).add(UP.scale(ray.z));
                    var at=c.add(v.scale(3.7*(1-ease(echo/9))));
                    u.streak(at,at.add(v.scale(.81)),.031,0x70ffff);
                }
            }
        }
    }
}
