package sol.magic;

import net.minecraft.world.phys.Vec3;
import static java.lang.Math.*;
import static sol.magic.MagicScene.*;
import static sol.magic.Sculpt.ease;

/** Additional silhouettes on the original gear timelines. No entities or persistent state. */
final class RelicCrests {
    private RelicCrests(){}

    static void scars(Ultra u,Vec3 c,double r,double dt,int base,int light){
        double fall=1-ease((dt-12)/8);
        if(fall<=0)return;
        for(int j=0;j<(u.q==0?5:9);j++){
            var path=Ultra.path;path.clear();
            for(int i=0;i<=6;i++){
                double h=j*2.4+.12*sin(i*4+j);
                path.add(u.floor(c,c.add(radial(h).scale(i/6.*r*ease((dt+1)/6)))));
            }
            u.line(.22,base,.87*fall);u.line(.058,light,.96*fall);
        }
    }

    static double sunScale(double t){
        return t<12?1-.28*ease((t-10)/2):1+.9*(1-ease((t-12)/4));
    }

    static void suns(MasterFx a,Vec3 o,Vec3 b,Vec3 p,Vec3 d,Vec3 x,float yaw,double open){
        Ultra u=a.u;
        double t=a.t, turn=1-ease(abs(12-t)/4);
        double spin=t<=12?t*.34:4.08-(t-12)*.44;
        double spread=(2.22+.84*turn)*ease(t/4)*ease((22-t)/8);
        for(int j=-1;j<=1;j+=2){
            var axis=x.scale(cos(spin)).add(UP.scale(sin(spin)));
            Vec3 moon=p.add(axis.scale(j*spread)).add(d.scale(j*.46*open));
            if(Ultra.models+130>6400)continue;
            Ultra.models+=130;
            new MagicScene(u.s.ps(),u.s.buf(),(float)(.65*u.a*Ultra.clarity(moon,.96))).clip(
                "equipment/mercurios_disc",moon,(float)(1.85*1.55*.65*open),yaw+j*34,j<0?-22:18,0,"idle",(float)t);
            u.sprite("light_star",moon,.42,0xffe396,.98,j+1);
            if(u.q>0)a.stroke(moon,p,d.scale(.6*j),.125,0xff9c32);
        }
        int rays=8;
        double size=1.45*sunScale(t);
        if(t>=12)u.wave(p,4,(t-12)*2.1,0xffbd43);
        for(int j=-1;j<=1;j++){
            var path=Ultra.path;path.clear();
            for(int i=0;i<=14;i++){
                double f=i/14.,age=max(0,t-6*f);
                double pos=age<=12?sin(PI*age/24):1-ease((age-12)/10);
                double h=age<=12?age*.34:4.08-(age-12)*.44;
                double w=j*(2.22+.84*(1-ease(abs(12-age)/4)))*ease(age/4)*ease((22-age)/8);
                path.add(o.lerp(b,pos).add(x.scale(cos(h)*w)).add(0,sin(h)*w,0).add(d.scale(j*.46*open)));
            }
            u.line(.38,0xff6521,.44);u.line(.28,0xffab29,.93);u.line(.07,0xfff8bc,.99);
        }
        for(int i=0;i<rays;i++){
            double h=2*PI*i/rays-spin;
            var v=x.scale(cos(h)).add(UP.scale(sin(h)));
            var w=x.scale(-sin(h)).add(UP.scale(cos(h)));
            Vec3 root=p.add(v.scale(1.08*open*size));
            Vec3 tip=p.add(v.scale((1.54+(i%2)*.23+turn*.41)*open*size)).add(w.scale(.27));
            Vec3 ridge=root.lerp(tip,.38).add(d.scale(.17));
            u.face(root.subtract(w.scale(.13)),tip,ridge,root,0xff9b1c,.89);
            u.face(root,ridge,tip,root.add(w.scale(.16)),0xffef97,.97);
        }
    }

    static void armory(MasterFx a,Vec3 c,Vec3 d,Vec3 x,float yaw){
        Ultra u=a.u;
        double t=a.t, beat=t-10;
        // Three ranks land once. The server banner remains after its single hit.
        for(int row=0;row<3;row++){

            for(int j=-3;j<=3;j++){
                if(j==0)continue;
                double h=2*PI*(j<0?j+3:j+2)/6+row*.86+toRadians(yaw);
                var v=radial(h);
                var foot=u.floor(c,c.add(v.scale(2.31+row*1.25)));
                double flight=1-pow(unit((t-1-row*2)/7),2.2);
                double scale=(.86+row*.08)*ease((200-t)/9);
                if(row<2)scale*=1-ease((t-16-row*3)/12);
                if(scale<.02)continue;
                double tilt=toRadians(35+(row*5+abs(j)*3)%16);
                var axis=v.scale(sin(tilt)).add(0,cos(tilt),0);
                var point=foot.add(axis.scale((5.4+row*.8)*flight));
                var handle=point.add(axis.scale(2.19*scale));
                u.mesh("equipment/ares_warbanner_spear",handle,scale,yaw(v),180+(float)toDegrees(tilt),"idle",t);
                if(flight>0||beat<6){
                    var end=point.add(axis.scale(4.7*scale));
                    a.stroke(point,end,Vec3.ZERO,.19,0xff3715);
                    a.stroke(point,end,Vec3.ZERO,.052,0xffdf77);
                }
            }
        }
        // Convex bronze kite shields with a separate gold boss and a swept lower point.
        for(int j=-2;j<=2;j++){
            if(j==0)continue;
            double k=ease((t-5)/6)*ease((200-t)/8);
            var hub=u.floor(c,c.add(radial(toRadians(yaw)+PI+j*.53).scale(5.5))).add(0,k*1.15-.16,0);
            var grip=hub.add(x.scale(.76)).add(0,-.92,0);
            var guard=grip.add(x.scale(.37*j)).add(0,1.72*k,0);
            a.shard(guard,grip,.21,0xc64b25);
            a.stroke(guard.subtract(x.scale(.38)),guard.add(x.scale(.38)),Vec3.ZERO,.16,0xffb254);
            a.stroke(guard,guard.add(0,.46,0),Vec3.ZERO,.15,0x9c4723);
            var boss=hub.subtract(d.scale(.34));
            for(int i=0;i<8;i++){
                double h=i*PI/4,b=h+PI/4;
                var l=hub.add(x.scale(.74*sin(h))).add(0,cos(h)*(i==4?1.12:.87)*k,0);
                var r=hub.add(x.scale(.74*sin(b))).add(0,cos(b)*(i==3?1.12:.87)*k,0);
                u.face(boss,l,r,boss,i%2==0?0x8e1915:0x55111b,.96);

                u.face(l,r,r.lerp(boss,.15),l.lerp(boss,.15),0xffac42,.97);
            }
            a.shard(boss.add(0,-.56,0),boss.add(0,.62,0),.16,0xffda76);
        }
        if(t>=10)scars(u,c,5.5,beat,0x721807,0xff991a);
        if(t>=10&&beat<17){u.wave(c,6,beat,a.skin);a.fault(c,4.8,ease(beat/11),6);}
    }

    static void gears(MasterFx a,Vec3 clock,Vec3 x,Vec3 d,double time,double open){
        Ultra u=a.u;
        for(int j=-1;j<=1;j+=2){
            double r=(j<0?.91:.69)*open;
            var c=clock.add(x.scale(2.81*j)).add(0,.98*j,0).subtract(d.scale(.27));
            int teeth=j<0?12:9;
            for(int i=0;i<teeth;i++){
                double h=(2*PI*i+time*j*1.32)/teeth;
                var v=x.scale(cos(h)).add(UP.scale(sin(h)));
                var w=x.scale(-sin(h)).add(UP.scale(cos(h)));
                Vec3 l=c.add(v.scale(.81*r)),right=c.add(v.scale(1.11*r));
                u.face(l.subtract(w.scale(.17*r)),right.subtract(w.scale(.11*r)),right.add(w.scale(.11*r)),l.add(w.scale(.17*r)),i%2==0?0xe9af56:0xffe59a,.93);
                if(i%3==0)a.stroke(c,l,Vec3.ZERO,.083,0xffd781);
            }
            a.rim(c,x,UP,.78*r,.145,0,PI*2,0xc48f46,.95);
            u.sprite("clock_flake",c,.39,0x68fff7,.94,j+1);
        }
    }

    static void comet(MasterFx a,Vec3 p,Vec3 b){
        Ultra u=a.u;
        double t=a.t,drop=unit(t/16),open=ease(t/5)*(1-ease((t-16)/4));
        var sky=b.add(0,11,0);
        Vec3 last=null;
        for(int i=0;i<=7;i++){
            var star=sky.add(radial(i*6*PI/7-t*.031).scale(3.7*open)).add(0,1.25*cos(4*PI*i/7),0);
            if(last!=null)a.stroke(last,star,Vec3.ZERO,.094*open,0x83dfff);
            u.sprite("light_star",star,.53,0xe5ffff,open,i);
            last=star;
        }
        if(t>=16){
            double dt=t-16;
            scars(u,b,3.2,dt,0x498ad3,0xe4ffff);
            for(int i=0;i<(u.q==0?6:12);i++){
                var ray=radial(i*2.4);
                double q=unit(dt/7),bounce=unit((dt-7)/4);
                double y=4*q*(1-q)*(1.72+i%3*.37)+1.9*bounce*(1-bounce);
                var floor=u.floor(b,b.add(ray.scale(3.18*(1-pow(.83,dt)))));
                if(dt<11)a.shard(floor.add(0,y,0),floor.add(ray.scale(.31)).add(0,y+.42,0),.12,0x8adaff);
                else u.sprite("cold_mist",floor.add(0,.33,0),.77,0xe0f8ff,.76,i);
            }
            return;
        }
        a.stroke(b,sky,Vec3.ZERO,.17,0x99f3ff);
        double k=(1-.28*ease((t-12)/4))*ease(t/6);
        u.shell(p,.86*k,1.27*k,0xf2ffff,0x87ecff,.97);
        for(int i=0;i<12;i++){
            double q=1-ease((t-i%3)/8);
            var ray=radial(i*2.4+t*(.16+.15*q));
            var base=p.add(ray.scale(1.31*k+q*3)).add(0,(i%3-1)*.74,0);
            a.shard(base,p.lerp(base,.61*q).add(0,-1.16*k,0),.36,0x87e6ff);
            u.streak(base,base.add(ray.scale(.66*q)).add(0,.43,0),.029,0xb9fbff);
        }
        for(int j=0;j<6;j++){
            double h=j*PI/3+t*.12;
            Vec3 point=p.add(radial(h).scale(1.31));
            a.shard(point.add(0,1.64,0),p.add(0,-1.18,0),.41,0x52caff);
            u.sprite("frost_crystal",point,.49,0xc5ffff,.95,j);
        }
        u.mesh("equipment/ourion_ice_star_aura",p,4.73*open,(float)t*11,45,"orbit",t);
        for(int i=0;i<(u.q==0?2:4);i++){
            var path=Ultra.path;path.clear();
            for(int j=0;j<=14;j++){
                double f=j/14.,h=i*PI/2+t*.14+f*1.73;
                path.add(p.add(radial(h).scale(1.08+f*.76)).add(0,f*(1+6.4*drop*drop),0));
            }
            u.line(.42,i%2==0?0x68f8ea:0x8482ff,.81);
            u.line(.094,0xeaffff,.98);
        }
    }

    // Tapered, twisting limbs. A gold vein follows each fork during the heal pulse.
    private static void branch(Ultra u,Vec3 root,Vec3 end,double width,double taper,double phase){
        Vec3 dir=end.subtract(root).normalize();
        if(dir.lengthSqr()<.01)return;
        Vec3 side=dir.cross(abs(dir.y)>.91?new Vec3(1,0,0):UP).normalize(),up=side.cross(dir);
        Vec3 prev=null,tip=null;
        for(int i=0;i<=6;i++){
            double h=PI*i/3+phase;
            Vec3 ray=side.scale(cos(h)).add(up.scale(sin(h)));
            var v=root.add(ray.scale(width));var w=end.add(ray.scale(taper));
            if(i>0)u.face(prev,v,w,tip,i==2?0xa17132:i%2==0?0x57301d:0x754423,.96);
            prev=v;tip=w;
        }
    }

    static void tree(MasterFx a,Vec3 c){
        Ultra u=a.u;
        double t=a.t,k=ease((t-14)/12)*ease((160-t)/12);
        if(t<6){
            var seed=c.add(0,4*(1-pow(unit(t/4),2.2)),0);
            a.shard(seed,seed.add(0,.84,0),.32,0x4aff96);
            u.sprite("heal_pollen",seed,.47,0xfffb92,.92,0);
        }
        double lift=ease((t-144)/16);
        if(t>144)for(int i=0;i<(u.q==0?12:32);i++){
            var ray=radial(i*2.4+lift*6);
            var leaf=c.add(ray.scale((2+i%4)*(.95-.66*lift))).add(0,(i%5)+lift*6,0);
            u.sprite("leaf_flutter_4f",leaf,.31,0xceff79,.92,i);
        }
        for(int j=0;j<9;j++){
            double reach=ease((t-4-j%3)/8);
            if(reach<=0)continue;
            var path=Ultra.path;path.clear();
            for(int i=0;i<=8;i++){
                var ray=radial(j*2.4+.19*sin(i*.87));
                path.add(u.floor(c,c.add(ray.scale(.67*i*reach))));
            }
            u.line(.24,0x266645,.9);u.line(.054,0xdfff64,.96);
        }
        if(k<.01)return;
        double pulse=(t%20)/20;
        Vec3 crown=c.add(0,4.65*k,0);
        for(int j=0;j<3;j++){
            Vec3 prev=c.add(radial(j*2.094).scale(.65));
            for(int i=1;i<=7;i++){
                double f=i/7.;
                var next=c.add(radial(j*2.094+f*3.1).scale(.43-.21*f)).add(0,4.65*f*k,0);
                branch(u,prev,next,.48-f*.26,.44-f*.26,j+.16*i);
                prev=next;
            }
        }
        for(int j=0;j<3;j++){
            var v=radial(j*2.094+t*.014);
            var lamp=c.add(v.scale(.66)).add(0,(1.18+2.51*pulse)*k,0);
            u.sprite("heal_pollen",lamp,.32,0xffdf61,.94,j);
        }
        int limbs=u.q==0?6:10;
        for(int j=0;j<limbs;j++){
            double h=j*2*PI/limbs;
            var ray=radial(h);var side=ray.cross(UP);
            var foot=u.floor(c,c.add(ray.scale(4.8)));
            var knee=c.add(ray.scale(1.45)).add(0,.63*k,0);
            branch(u,foot,knee,.07,.32*k,h);
            branch(u,knee,c.add(0,1.7*k,0),.35*k,.45*k,h);
            var joint=c.add(ray.scale(1.69*k)).add(0,(3.73+j%2*.67)*k,0);
            var end=c.add(ray.scale((3.51+.57*sin(4.3*j))*k)).add(0,(4.12+j%3*.78)*k,0);
            branch(u,c.add(0,2.7*k,0),joint,.31*k,.21*k,h);
            branch(u,joint,end,.21*k,.062*k,h);
            if(j%2==0){
                var path=Ultra.path;path.clear();
                path.add(foot);path.add(knee);path.add(c.add(0,1.57*k,0));
                path.add(c.add(ray.scale(.62)).add(0,2.72*k,0));path.add(joint);path.add(end);
                u.line(.112,0xffcb3a,.35+.62*sin(PI*pulse));
                u.line(.034,0xfffaad,.89);
                a.stroke(end,end.add(0,-min(1.5,max(0,end.y-c.y-3.42)),0),side.scale(.28*sin(t*.11+j)),.088,0x72cf67);
            }
            var leafRoot=joint.add(0,.23,0);
            u.leaf(leafRoot,end.add(ray.scale(.85*k)),side.scale(1.32*k),.64*k,0x073e38,0x159260,0xcbea52);
            u.leaf(crown,end.add(0,.72*k,0),side.scale(1.24*k),.98*k,0x236334,0x77af38,0xf6e66b);
            if(j%2==0){
                var bloom=end.add(0,-.76*k,0);
                a.ghost("hoa_rung_thuc",bloom,1.13*k,(float)toDegrees(h),"loop",.92);
                var pos=pulse<.5?foot.lerp(knee,pulse*2):knee.lerp(crown,pulse*2-1);
                u.sprite("light_star",pos.add(ray.scale(.23)),.38,0xffec77,.95,j);
            }
            var petal=end.add(side.scale(.37*sin(j+t*.12))).add(0,-((j*.618+t*.024)%1)*3.64,0);
            u.sprite("petal_drift",petal,.34,0xffd189,k,j);
        }
        a.ghost("hoa_rung_thuc",crown,1.82*k,0,"loop",.91);
        u.spill(c,5.94,0xbdff5a,.31*(1-pulse));
    }
}
