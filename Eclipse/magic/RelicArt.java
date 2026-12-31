package sol.magic;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.phys.Vec3;
import static java.lang.Math.*;
import static sol.magic.MagicScene.*;
import static sol.magic.Sculpt.ease;

/** World cues for the three targeted relic skills. Anchors and timings come from gear packets. */
final class RelicArt {
    static boolean render(PoseStack ps,MultiBufferSource buf,String id,BossGearClient.ActiveFx fx,float age){
        String family=switch(id){
            case "nereion_surf","nereion_break" -> "thuy";
            case "vespera_mirror_field" -> "anh_sang";
            case "gaia_pollen" -> "moc";
            case "jovian_thunderfall","jovian_discharge" -> "loi";
            default -> null;
        };
        if(family==null)return false;
        Vec3 origin=fx.start();
        int owner=-1;
        if(id.equals("nereion_surf")||id.equals("gaia_pollen")){
            try{owner=Integer.parseInt(fx.clip());}catch(NumberFormatException ignored){return true;}
            var mc=Minecraft.getInstance();
            var entity=mc.level.getEntity(owner);
            if(entity==null||entity.distanceToSqr(origin)>196)return true;
            origin=entity.getPosition(age-(float)floor(age));
        }
        boolean rider=id.startsWith("nereion")&&Minecraft.getInstance().options.getCameraType().isFirstPerson()
            &&origin.distanceToSqr(Minecraft.getInstance().player.position())<9;
        var u=Ultra.open(new MagicScene(ps,buf,unit((fx.duration()-age)/3)*(rider?.28f:1f),age,fx.duration()),origin,14,owner);
        if(u==null)return true;
        u.relic=true;
        var a=new MasterFx(u,family);
        switch(id){
            case "nereion_surf","nereion_break" -> surf(a,origin,fx.end().subtract(fx.start()).normalize(),id.endsWith("break"),rider);
            case "vespera_mirror_field" -> mirrors(a,origin,fx.scale());
            case "gaia_pollen" -> {
                double pulse=age/20.;
                for(int i=0;i<(u.q==0?2:5);i++){
                    double f=(pulse+i*.21)%1;
                    var pollen=origin.add(radial(6*f+i).scale(.79)).add(0,3.6*(1-f),0);
                    u.sprite(i%2==0?"heal_pollen":"leaf_flutter_4f",pollen,.16,0xffdf6a,sin(PI*f),i);
                }
            }
            case "jovian_discharge" -> {
                for(int i=0;i<3;i++){
                    var tip=fx.end().add(radial(i*2.094+age*.4).scale(.91));
                    a.fork(tip,origin,.13,i);
                    a.stroke(tip,origin,UP.scale(.31),.18,0xc079ff);
                }
            }
            case "jovian_thunderfall" -> storm(a,origin,fx.end().y-origin.y,fx.scale());
        }
        return true;
    }

    // Continuous cross-sections form a single rolling front. The centre dips below the rider.
    private static void surf(MasterFx a,Vec3 c,Vec3 d,boolean breaking,boolean rider){
        Ultra u=a.u;
        double t=a.t,k=breaking?1-ease(t/8):ease((t+1)/3),width=breaking?2.65+t*.11:2.65;
        if(breaking){
            u.wave(c,3.7,t*2.3,0xb4ffff);
            u.wave(c,2.91,(t-1)*2.1,0x18aecf);
            a.twist(c,1.36,.21,1.85*sin(t*PI/8),1.26,t*.21,.17,0x97ffff);
        }else k*=1-.28*ease((t-9)/3);
        Vec3 x=d.cross(UP);
        int n=u.q==0?10:22, rows=u.q==0?5:9;
        for(int j=0;j<=rows;j++){
            double v=j/(double)rows;
            int color=v<.6?Sculpt.mix(0x06213b,0x078bbc,v/.6):Sculpt.mix(0x078bbc,0xa3ffff,(v-.6)/.4);
            Vec3 old=null,lower=null;
            var path=Ultra.path;
            path.clear();
            for(int i=0;i<=n;i++){
                double f=2.*i/n-1,w=abs(f);
                double h=(.28+1.48*sin(w*2.36)+.13*sin(f*9+t*.84))*k*(rider?.39+.24*w:1)*sqrt(unit((1-w)*5));
                var root=c.add(x.scale(f*width)).add(d.scale(.38-.82*w*w+(breaking?t*.15:0)));
                Vec3 at=curl(root,d,v,h);
                Vec3 prev=curl(root,d,max(0,v-1./rows),h);
                if(i>0&&j>0)u.face(lower,prev,at,old,color,.63);
                if(j==rows&&i%2==0){
                    double q=(i*.618+t*.14)%1;
                    var spray=at.add(d.scale(q*.92)).add(0,.43*w*sin(q*PI),0);
                    var velocity=d.scale(.46).add(0,.48*w*cos(q*PI),0);
                    u.streak(spray,spray.subtract(velocity),.025,0xe1ffff);
                    u.sprite("sea_foam_puff_4f",root.add(0,.11,0),.32,0xc7fbff,.78,i);
                }
                old=at;lower=prev;path.add(at);
            }
            if(j>1&&j%2==0)u.line(.24,0x04cadf,.58);
            if(j==rows||j==rows-2)u.line(j==rows?.23:.09,0xe5ffff,.94);
        }
        for(int sign=-1;sign<=1;sign+=2){
            var edge=c.add(x.scale(sign*1.8));
            var path=Ultra.path;path.clear();
            for(int i=0;i<=12;i++){
                double f=i/12.;
                path.add(u.floor(c,edge.subtract(d.scale(f*min(9,t*.88))).add(x.scale(sign*f*1.12))).add(0,.12*sin(f*PI),0));
            }
            u.line(.37,0x34caf6,.76);u.line(.092,0xeaffff,.94);
            u.sprite("mist_spray",edge,.84,0xe1ffff,.83,sign+1);
        }
    }

    private static Vec3 curl(Vec3 root,Vec3 d,double v,double height){
        return root.add(d.scale(-1.52*pow(1-v,2)+.77*pow(v,4))).add(0,.06+height*sin(v*2.16),0);
    }

    private static Vec3 mirror(Vec3 c,double radius,int i,double t){
        double h=i*PI/6+t*.012;
        double growth=ease((t-.35*(i%4))/7),fall=ease((t-59)/9);
        return c.add(radial(h).scale(radius*(.68+.32*growth+.13*fall)))
            .add(0,(1.03+1.62*(i%2)+.17*sin(i+t*.12))*growth*(1-fall),0);
    }

    private static void mirrors(MasterFx a,Vec3 c,double radius){
        Ultra u=a.u;
        double t=a.t,open=ease(t/8)*(1-ease((t-59)/9));
        int pulse=max(0,min(4,(int)((t-10)/12)));
        double beat=t-10-12*pulse;
        open*=1-.28*ease((t-54)/4)*unit((61-t)/3);
        for(int i=0;i<12;i++){
            Vec3 m=mirror(c,radius,i,t);
            double angle=i*PI/6+t*.012;
            Vec3 tangent=radial(angle+PI/2);
            // Tilted, bevelled panes with narrow silver highlights and different heights.
            var span=tangent.scale(.48*open).add(0,.19*sin(i*4+t*.09)*open,0);
            var rise=UP.scale((.95+.26*(i%2))*open).subtract(radial(angle).scale((.32+.2*(i%2))*open));
            var tip=m.add(rise);var base=m.subtract(rise);
            var left=m.subtract(span);var right=m.add(span);
            var ridge=m.add(radial(angle).scale(-.17*open));
            u.face(base,left,tip,ridge,0x7045bc,.82);
            u.face(base,ridge,tip,right,0x8dddff,.75);
            Vec3[] corners={tip,right,base,left};
            for(int e=0;e<4;e++){
                var v=corners[e];var w=corners[(e+1)%4];
                u.face(v,w,w.lerp(m,.19),v.lerp(m,.19),0x21142f,.96);
                u.face(v,w,w.lerp(m,.078),v.lerp(m,.078),0xffca61,.99);
                u.face(v.lerp(m,.19),w.lerp(m,.19),w.lerp(m,.22),v.lerp(m,.22),0xffeda2,.99);
            }
            if(t>=58){
                a.stroke(tip,base,tangent.scale(.16),.063,0xffffff);
                a.stroke(left,right,UP.scale(.16),.045,0xd9faff);
            }
            for(int j=0;j<(u.q==0?2:4);j++){
                double q=(j*.618+i*.41+t*.034)%1;
                var chip=m.add(tangent.scale(sin(q*PI*2)*.91)).add(0,(q-.5)*3.2,0);
                var spin=radial(angle+q*PI*2);
                chip=chip.add(spin.scale(.28)).add(0,-1.7*ease((t-59)/8),0);
                a.shard(chip,chip.add(spin.scale(.15*open)).add(0,.27*open,0),.065*open,0xafffff);
            }
        }
        if(beat<0)return;
        double power=.27+.73*pow(1-unit(beat/12),2.2);
        if(pulse==4){
            power=1-ease(beat/6);
            u.wave(c,radius,beat*2,0xf1b9ff);u.wave(c,radius*.85,(beat-1)*2,0xffe1a1);
        }
        if(power<=.01)return;
        int index=pulse*2;
        for(int j=0;j<(pulse==4?12:u.q==0?4:6);j++){
            var start=mirror(c,radius,index%12,t);
            index+=pulse==4?1:j%2==0?5:9;
            var end=pulse==4?c.add(0,.74,0):mirror(c,radius,index%12,t);
            var normal=c.subtract(start).normalize();
            var bend=UP.scale(-.14);
            a.stroke(start,end,bend,.28*power,j%2==0?0xee72ff:0x58eaff);
            var half=end.subtract(start).normalize().cross(UP).scale(.042*power);
            u.face(start.subtract(half),start.add(half),end.add(half),end.subtract(half),0xfffcff,.87*power);
            double q=unit(beat/5);
            if(q<1){
                u.sprite("light_star",start,.61,0xfff1bd,1-q,j);
                var vel=normal.add(radial(j*2.4).scale(.37)).add(0,.45-q,0);
                var spark=start.add(vel.scale(q*1.55));
                u.streak(spark,spark.subtract(vel.scale(.42)),.03,0xc9ffff);
            }
        }
        if(beat<5)u.spill(c,radius,0xcf8cff,.24*(1-beat/5));
    }

    private static void storm(MasterFx a,Vec3 c,double clearance,double radius){
        Ultra u=a.u;
        double t=a.t,drop=pow(unit((t-14)/16),2.4);
        double r=min(2.96,clearance*.29)*(.13+.87*ease(t/13))*(1-.30*ease((t-22)/4));
        Vec3 p=c.add(0,(clearance-r)*(1-drop)+r*drop,0);
        if(t<30){
            u.spill(c,radius,0x4961ff,.22);
            u.band(c.add(0,.08,0),radius,.09,0,0,0x98eeff,.78);
            u.shell(p,r*.45,r*.45,0xfaffff,0x8beaff,.99);
            u.shell(p,r,r,0x391581,0x837aff,.32);
            u.band(p,r*1.17,.071,.51,t*.16,0x7c94ff,.85);
            u.band(p,r*1.26,.065,-.76,-t*.13,0x88ecff,.88);
            for(int i=0;i<(u.q==2?12:8);i++){
                var ray=radial(i*PI*2/(u.q==2?12:8));
                var pin=c.add(ray.scale(radius));
                var start=p.add(ray.scale(r*.87));
                var mid=start.lerp(pin,.52).add(ray.scale(.5+.45*sin(i*4+floor(t/2))));
                a.stroke(start,mid,ray.scale(-.39),.09,0x8ba6ff);
                a.stroke(mid,pin,ray.scale(.29),.072,0xb48bff);
            }
            if(t>13){
                a.stroke(c,p,Vec3.ZERO,.43,0x8471ff);
                a.stroke(c,p,Vec3.ZERO,.11,0xe0ffff);
                a.twist(p,.72*r,.17,clearance-(p.y-c.y),1.1,t*.2,.24,0xae9fff);
            }
            for(int i=0;i<(u.q==0?3:6);i++){
                var path=Ultra.path;
                path.clear();
                double h=i*PI/3+t*.093;
                for(int j=0;j<=12;j++){
                    double v=j*PI/12;
                    double angle=h+.44*sin(v*3+t*.23)+.13*sin(j*4+i+floor(t/3));
                    path.add(p.add(radial(angle).scale(r*1.085*sin(v))).add(0,r*cos(v),0));
                }
                u.line(.24,0x5849ff,.94);u.line(.067,0xbfffff,.98);
                for(int j=1;j<path.size();j++){
                    var v=path.get(j-1);var w=path.get(j);
                    Vec3 edge=w.subtract(v).cross(v.subtract(p)).normalize().scale(.044);
                    u.face(v.subtract(edge),v.add(edge),w.add(edge),w.subtract(edge),0x9ffaff,.98);
                }
                if(i%2==0&&t<29){
                    var edge=p.add(radial(h).scale(r));
                    a.fork(edge,edge.add(radial(h).scale(1.72)).add(0,-1.52,0),.16,i);
                    u.sprite("electric_arc_4f",edge,.77,0xbdefff,.97,i);
                }
            }
            if(t>24)a.fork(p.add(0,-r,0),c,.14,7);
        }else{
            double dt=t-30;
            u.spill(c,radius,0x84caff,.37);
            if(dt<8){
                var top=c.add(0,clearance,0);
                a.stroke(c,top,Vec3.ZERO,.94,0x6c50ff);
                a.stroke(c,top,Vec3.ZERO,.27,0xeaffff);
            }
            RelicCrests.scars(u,c,radius,dt,0x5334bb,0x73efff);
            if(dt<9){
                u.shell(c.add(0,.23,0),radius*ease((dt+2)/10),2.15*(1-dt/10),0x4341bf,0xa3faff,.39);
                a.fork(c.add(0,min(clearance,7),0),c,.30,12);
            }
            u.wave(c,radius,dt*1.6,0x77eaff);
            u.wave(c,radius,dt-2,0x6b61ff);
            for(int i=0;i<(u.q==0?4:8);i++){
                var edge=u.floor(c,c.add(radial(i*2.4).scale(radius*ease((dt+2)/7))));
                a.fork(c.add(0,min(clearance*.73,4.2)*(1-ease(dt/13)),0),edge,.16,i);
                var ray=edge.subtract(c).multiply(1,0,1).normalize();
                a.fork(c.add(0,.22,0),edge.add(0,.21,0),.14,i);
                u.streak(edge.add(0,.19,0),edge.subtract(ray.scale(.87)),.035,a.core);
            }
        }
    }
}
