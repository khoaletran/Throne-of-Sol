package sol.magic;

import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.Entity;
import static java.lang.Math.*;
import static sol.magic.MagicScene.*;

/** All poses, lights and apparitions are local. */
final class Reveal {
    static void frame(MasterFx a,Entity owner,Vec3 feet,Vec3 chest,Vec3 forward,Vec3 side,double k,float pt){
        var u=a.u;
        double t=u.t,age=t-17;
        Vec3 heart=chest.add(forward.scale(.34)),back=chest.subtract(forward.scale(.83));
        // IV3 per-school ground-conforming Terrain Seal layered beneath IV2 3D Reveal
        double mark=Sculpt.ease(t/13)*Sculpt.ease((76-t)/14);
        if(mark>.02){
            String glyph=Fields.motes(a.school);
            int rays=switch(a.school){
                case "hoa","nemea" -> 9;
                case "bang","thuy","hat_nhan" -> 6;
                case "khe_gio","anh_sang" -> 12;
                case "kiem_linh","fenrir","phan_than" -> 3;
                case "cat_khong_gian","roc","cu_the","loi" -> 4;
                case "trong_luc","gio","ho_linh","dich_chuyen" -> 2;
                default -> 7;
            };
            u.spill(feet,1.8*mark,a.skin,.31*mark);
            for(int i=0;i<rays;i++){
                double angle=2*PI*i/rays;
                Vec3 ray=radial(angle),tangent=radial(angle+PI/2);
                double sweep=switch(a.school){
                    case "thuy","gio","trong_luc","moc" -> .79;
                    case "loi","to_tuyen","bong_toi" -> i%2==0?.43:-.43;
                    default -> 0;
                };
                var p=u.floor(feet,feet.add(ray.scale(mark*(1.36+.32*(i%2)))));
                a.stroke(feet.add(0,.05,0),p,tangent.scale(sweep*mark),.089*mark,a.skin);
                if(i%(u.q==0?2:1)==0){
                    double q=(t*.053+i*.618)%1;
                    u.sprite(glyph,p.add(0,.16+.46*q,0),.26*mark,a.core,.92,i);
                }
            }
        }
        if(t>=52&&t<72){
            double bf=(t-52)/20;
            String glyph=Fields.motes(a.school);
            int count=u.q==0?10:20;
            for(int i=0;i<count;i++){
                var dir=radial(i*2.4);
                var p=u.floor(feet,feet.add(dir.scale((2.6+.34*(i%5))*Sculpt.snap(bf)))).add(0,.23+.41*sin(bf*PI),0);
                u.sprite(i%3==0?"heavy_dust_4f":glyph,p,.42,i%3==0?a.skin:a.core,1-bf,i);
                if(i%3==1)u.streak(p,p.subtract(dir.scale(.59)),.021,a.core);
            }
        }
        if(t<17){
            double f=Sculpt.ease(t/12),d=Sculpt.squeeze(17-t);
            for(int j=-1;j<=1;j+=2){
                Vec3 shoulder=chest.add(side.scale(.31*j)).add(forward.scale(.23)).add(0,.18,0);
                a.stroke(heart,shoulder,UP.scale(.073),.039*f,0xffe6bd);
                a.stroke(shoulder,shoulder.add(0,-.18,0).add(forward.scale(.48)),side.scale(.047*j),.028*f,0xfcd6aa);
            }
            if(u.q>0)for(int i=0;i<7;i++){
                Vec3 ray=radial(i*2.4+t*.021);
                Vec3 p=feet.add(ray.scale(1.34+.5*(i%3))).add(0,.08+f*(.36+.24*(i%4)),0);
                a.shard(p,p.add(ray.scale(.14)).add(0,.18*d,0),.083*d,0x977b62);
            }
            a.spiral(heart,1.72*d,-.96,.059,11);
            return;
        }
        if(t<19)Afterglow.climax(a,feet,2.44,t-17);
        if(age<44)Afterglow.bounce(a,feet,1.2+2.47*Sculpt.snap(age/18),Sculpt.ease((44-age)/21));
        if(t>=64)a.flashField(feet,2.31,(t-64)/11);
        if(age<9){
            for(int i=0;i<12;i++){
                double angle=i*PI/6+.15;
                Vec3 d=side.scale(cos(angle)).add(0,sin(angle),0);
                a.shard(heart.add(d.scale(.27+age*.21)),heart.add(d.scale(.53+age*.42)),.074*(1-age/9),a.skin);
            }
        }
        if(k<.035)return;
        double m=Sculpt.ease((t-20)/9)*Sculpt.ease((63-t)/11);
        float yaw=yaw(forward);
        Vec3 base=feet.subtract(forward.scale(1.67));
        Vec3 rear=back.subtract(forward.scale(.88));
        int core=a.core,skin=a.skin,edge=a.edge;
        // Carry the colour out of the chest and break into two opposing streams.
        if(age<18){
            var flow=new ElementFlow(a);
            for(int j=-1;j<=1;j+=2){
                var shoulder=chest.add(side.scale(.23*j)).add(0,.18,0);
                double f=Sculpt.snap(age/21);
                var distal=rear.add(side.scale((1.17+1.71*f)*j)).add(0,.6+1.05*sin(age*.135),0);
                flow.fold(shoulder,distal,UP.scale(-.88*f).add(side.scale(.31*j)),.19*k,3.1*j,Sculpt.ease((18-age)/9));
            }
        }
        for(int j=-1;j<=1;j+=2){
            Vec3 wrist=chest.add(side.scale(.92*j)).add(0,.43,0);
            a.shard(wrist,wrist.add(side.scale(.26*j*k)).add(0,.13,0),.092*k,skin);
        }
        if(m>.05&&u.q>0){
            var flow=new ElementFlow(a);
            switch(a.school){
                case "loi","cat_khong_gian","kiem_linh","to_tuyen" -> {
                    for(int j=-1;j<=1;j+=2){
                        Vec3 at=rear.add(side.scale(1.4*j));
                        flow.fold(at.add(0,-1.61,0),at.add(side.scale(1.48*j)).add(0,1.94,0),
                            side.scale(-.24*j),.11,-1.77,m);
                    }
                }
                case "moc","gio","roc","thuy" -> {
                    for(int j=-1;j<=1;j+=2)for(int i=0;i<3;i++){
                        Vec3 start=rear.add(side.scale(.56*j)).add(0,-.41,0);
                        Vec3 end=start.add(side.scale((1.47+i*.55)*j)).add(0,1.87-i*.72,0);
                        flow.fold(start,end,UP.scale(.81+.2*sin(t*.18+i)),.139,j*2.54,m);
                    }
                }
                case "thach","cu_the","bang","nemea" -> {
                    for(int i=0;i<5;i++){
                        Vec3 d=side.scale((i-2)*1.15);
                        Vec3 v=base.add(d);
                        flow.fold(v,v.add(0,1.83-.23*abs(i-2),0),d.scale(.18),.31,1.53,m);
                    }
                }
                case "anh_sang","ho_linh","hat_nhan","hoa" -> {
                    for(int j=-1;j<=1;j+=2){
                        var beam=base.add(side.scale(1.38*j));
                        flow.fold(beam,beam.add(0,4.21,0),side.scale(.47*j),.21,2.37,m);
                    }
                }
                default -> {
                    // Reverse arcs stay behind the face during orbit.
                    for(int j=-1;j<=1;j+=2){
                        Vec3 start=rear.add(0,-1.21,0);
                        flow.fold(start,rear.add(0,1.76,0),side.scale(2.36*j),.132,j*2.56,m);
                    }
                }
            }
        }
        switch(a.school){
            case "hoa" -> {
                Vec3 sun=rear.add(0,.27,0);
                a.plasma(sun,1.83*k,1.83*k,.93*k);
                for(int i=0;i<14;i++){
                    double theta=i*PI/7+t*.027;
                    Vec3 d=Sculpt.polar(side,UP,theta);
                    Vec3 tangent=Sculpt.polar(side,UP,theta+.92);
                    Vec3 start=sun.add(d.scale(1.51*k));
                    a.stroke(start,start.add(tangent.scale((1.04+.38*sin(t*.19+i))*k)),d.scale(.45*k),.12*k,i%3==0?core:skin);
                }
            }
            case "loi" -> {
                for(int j=-1;j<=1;j+=2){
                    Vec3 hand=chest.add(side.scale(j)).add(0,.42,0);
                    a.fork(rear.add(side.scale(j*3.35*k)).add(0,3.2*k,0),hand,.122*k,j);
                    a.fork(hand,base.add(side.scale(2.72*j*k)),.081*k,j+2);
                }
                a.fault(feet,3.35,age/42,7);
            }
            case "thuy" -> {
                for(int j=-1;j<=1;j+=2){
                    Vec3 at=rear.add(side.scale(j*2.11*k));
                    a.crescent(at,UP,1.83*k,229,23*j,.65,.46);
                    for(int i=0;i<5;i++){
                        Vec3 tip=at.add(side.scale(j*(i-2)*.27)).add(0,1.37+.39*sin(t*.16+i),0);
                        a.shard(tip,tip.add(0,.33,0),.067*k,core);
                    }
                }
                a.wavelet(feet,2.6*k,.74,.74);
            }
            case "bong_toi" -> {
                a.ghost("mieng_hut_bong",base,.63*k,yaw,"loop",.51*m);
                for(int j=-1;j<=1;j+=2)a.ghost("ban_tay_bong_keo",base.add(side.scale(2.57*j)),3.39*k,yaw+j*39,"loop",.73*m);
                a.spiral(rear,3.4,1.85,.026,18);
            }
            case "anh_sang" -> {
                a.rim(back.add(0,.73,0),side,UP,1.24*k,.096,0,2*PI,skin,.98);
                a.pillar(base.add(0,6.3,0),base,.65*k,69-t);
                for(int j=-1;j<=1;j+=2)for(int i=0;i<7;i++){
                    Vec3 p=back.add(side.scale(j*.41)).add(0,.17,0);
                    a.petal(p,side.scale(j*(1.55-.099*i)).add(0,1.18-i*.29,0),2.24*k,.28*k,.64);
                }
            }
            case "bang" -> {
                for(int i=0;i<6;i++){
                    var at=rear.add(Sculpt.polar(side,UP,i*PI/3+t*.016).scale(1.74*k));
                    a.shard(at.add(0,-.48,0),at.add(0,.56,0),.181*k,skin);
                }
                a.fault(feet,3.81,age/42,8);
            }
            case "gio" -> {
                for(int j=-1;j<=1;j+=2)a.crescent(back,side.scale(j),2.42*k,182,52*j,.52,.46);
                a.spiral(chest,2.76,-1.72,.034,14);
            }
            case "moc" -> {
                for(int i=0;i<7;i++){
                    Vec3 d=radial(2.4*i);
                    var at=base.add(d.scale(1.12+.37*(i%3)));
                    a.ghost("choi_gai_cam_dat",at,(.87+.29*(i%3))*k,i*73,"loop",.69*m);
                    a.stroke(at,back,d.scale(1.47),.16*k,skin);
                }
                for(int j=-1;j<=1;j+=2)a.ghost("nhanh_gai_quat_3d",base.add(side.scale(1.28*j)).add(0,.72,0),.49*k,yaw+28*j,"loop",.67*m);
            }
            case "thach" -> {
                a.fault(feet,4.34,age/44,8);
                for(int i=0;i<9;i++){
                    Vec3 at=rear.add(Sculpt.polar(side,UP,i*.698+t*.016).scale(2.46*k));
                    a.ghost("manh_vo_dat",at,(.36+.14*(i%3))*k,(float)t*2+i*39,"loop",.74*m);
                }
            }
            case "cat_khong_gian" -> {
                for(int j=-1;j<=1;j+=2){
                    var d=side.scale(3.5*k).add(0,j*1.51*k,0);
                    for(int i=0;i<9;i++){
                        Vec3 p=back.add(d.scale((i/4.-1))).add(0,.18*sin(t*.09+i),0);
                        Vec3 tip=p.add(side.scale(.62*j)).add(0,.43*cos(i),0);
                        a.stroke(p,tip,UP.scale(-.11),.048,a.edge);
                        a.shard(tip,tip.add(0,.47,0),.095*k,a.skin);
                    }
                    a.crescent(back,side.scale(j),2.9*k,112,j*62,.28,.51);
                }
            }
            case "trong_luc" -> {
                a.spiral(back,4.1,1.57,.026,23);
                for(int i=0;i<9;i++){
                    double angle=t*.064+2.4*i;
                    var at=back.add(radial(angle).scale((2.65+.47*(i%3))*k)).add(0,sin(angle)*1.24,0);
                    a.ghost("manh_vo_dat",at,.38+.17*(i%3),(float)t*3+i*36,"loop",m*.76);
                }
            }
            case "khe_gio" -> {
                a.dial(rear,side,2.41*k,12);
                for(int j=-1;j<=1;j+=2)a.rim(rear,side,UP.add(forward.scale(.74*j)),2.62*k,.076,j*t*.094,4.32,j<0?edge:skin,.88);
            }
            case "dich_chuyen" -> {
                for(int j=-1;j<=1;j+=2){
                    Vec3 at=back.add(side.scale(j*2.47*k));
                    a.rift(at,forward.yRot(j*.49f),1.36,k,.28*j);
                    a.spiral(at,1.27,1.6,.043,9);
                }
            }
            case "phan_than" -> {
                for(int j=-1;j<=1;j+=2)for(int i=0;i<7;i++){
                    Vec3 at=chest.add(side.scale(j*(1.43+.24*i))).add(0,sin(i+t*.18)*.89,0);
                    a.shard(at,at.add(side.scale(.31*j)),.094*k,skin);
                }
            }
            case "to_tuyen" -> {
                for(int i=0;i<10;i++){
                    Vec3 node=rear.add(Sculpt.polar(side,UP,PI*.2*i).scale(2.39*k));
                    Vec3 target=rear.add(Sculpt.polar(side,UP,PI*.2*(i+4)).scale(2.39*k));
                    a.stroke(node,target,Vec3.ZERO,.043,skin);
                    a.shard(node,node.add(0,.33,0),.093*k,core);
                }
            }
            case "ho_linh" -> {
                a.ghost("ho_linh_stand",base,5.17*k,yaw,t<34?"guard":"attack",.69*m);
                for(int j=-1;j<=1;j+=2)a.ghost("khien_linh_che_chu",base.add(side.scale(j*2.06)),2.45*k,yaw+j*29,"loop",.54*m);
            }
            case "fenrir" -> {
                a.ghost("vuot_bang_fenrir",base.add(side.scale(1.83)).add(0,.83,0),1.48*k,yaw-45,"loop",.58*m);
                a.ghost("fenrir",base.add(side.scale(-1.34)),4.11*k,yaw+28,"howl",.71*m);
                a.rim(rear.add(0,1,0),side,UP,2.36*k,.29,.47+t*.027,5.51,core,.87);
            }
            case "nemea" -> {
                a.ghost("nemea",base.subtract(forward.scale(1.34)),4.45*k,yaw,"roar",.72*m);
                for(int i=0;i<18;i++){
                    Vec3 d=Sculpt.polar(side,UP,i*PI/9-t*.016);
                    a.stroke(rear.add(d.scale(1.56*k)),rear.add(d.scale((2.74+.21*sin(i+t*.16))*k)),side.scale(.26*k),.14*k,skin);
                }
            }
            case "roc" -> {
                for(int j=-1;j<=1;j+=2)for(int i=0;i<6;i++){
                    Vec3 at=back.add(side.scale(j*(1.72+.37*i)*k)).add(0,(-1.37+.16*i)*k+.18*sin(t*.23+i),0);
                    a.ghost("long_vu_roc",at,(.77+i*.11)*k,yaw+j*i*13,"loop",m*.68);
                }
            }
            case "cu_the" -> {
                if(owner instanceof net.minecraft.client.player.AbstractClientPlayer p&&u.q>0)
                    SpellMotion.echo(u.s.ps(),u.s.buf(),p,base,yaw*-1,0,0,(float)(3.07*k),((int)(118*m)<<24)|0xffb471,false);
                a.ghost("cu_bua_dap",base.add(side.scale(2.4)),3.91*k,yaw+44,"loop",.67*m);
                a.fault(feet,4.3,age/41,8);
            }
            case "hat_nhan" -> {
                a.plasma(rear,1.78*k,1.87*k,.8*m);
                for(int i=0;i<3;i++)a.rim(rear,side,UP.yRot(i).add(forward.scale(.89*cos(i*2))),2.44*k,.087,t*.14+i,4.81,skin,.91);
            }
            case "kiem_linh" -> {
                for(int i=-3;i<=3;i++){
                    double h=Sculpt.ease((age-abs(i)*2)/10)*k;
                    Vec3 at=base.add(side.scale(i*.98)).add(0,.26*sin(t*.13+i),0);
                    a.ghost(i==0?"kiem_linh_cam_tay":"cu_kiem_giang_lam",at,(4.81-abs(i)*.68)*h,yaw+23*i,"loop",.74*m);
                }
            }
        }
    }
}
