package sol.magic;

import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import static java.lang.Math.*;
import static sol.magic.MagicScene.*;

final class KatanaArts extends Sculpt {
    final Arsenal.Cut cast;
    final Vec3 o,d,x,f,tip,hand;
    final float pt;
    final boolean first;
    final MasterFx art;
    KatanaArts(Ultra u,Arsenal.Cut c){
        super(u,c.id());cast=c;art=new MasterFx(u,c.id());pt=(float)(t-floor(t));
        o=c.origin();d=c.dir();x=basis(d);f=d.multiply(1,0,1).normalize();
        var mc=Minecraft.getInstance();
        first=mc.player!=null&&mc.options!=null&&mc.player.getId()==c.owner()&&mc.options.getCameraType().isFirstPerson();
        hand=o.add(0,1,0).add(x.scale(.36));
        tip=KatanaCues.tip(c.owner(),hand.add(d.scale(1.17)));
    }
    void paint(){
        switch(school){
            case "katana_mercury"->dash();
            case "katana_venus"->fan();
            case "katana_mars"->magma();
            case "katana_jupiter"->chain();
            case "katana_saturn"->clock();
            case "katana_uranus"->ice();
            case "katana_earth"->roots();
        }
    }
    void gather(Vec3 center,double life,String id){
        if(t>=life)return;
        double k=1-t/life;
        for(int i=0;i<(u.q==0?4:8);i++){
            Vec3 v=radial(i*2.4+t*.86);
            u.sprite(id,center.add(v.scale(.62*k)).add(0,.41*k*sin(i+t),0),.14,skin,.88,i);
        }
    }
    void dash(){
        // One moving edge, a fading wake, no second strike at the endpoint.
        double k=snap((t+.2)/4),fade=unit((9-t)/6);
        Vec3 end=o.add(d.scale(7*k));
        Vec3 mid=end.add(0,1,0);
        crescent(mid.subtract(d.scale(2.2)),d,2.2,136,22,.41,(t+.25)/9.25);
        for(int j:new int[]{-1,1}){
            Ultra.path.clear();
            for(int i=0;i<=10;i++){
                double a=i/10.;
                Ultra.path.add(o.lerp(end,a).add(x.scale(j*(.32+.36*sin(PI*a)))).add(0,.93+j*.23*cos(4*a),0));
            }
            u.line(.083,skin,(first?.18:.71)*fade);
            if(u.q>0)u.line(.022,core,(first?.15:.88)*fade);
        }
        ground(o,end,.036,core,.51*fade);
    }
    void ground(Vec3 start,Vec3 end,double width,int color,double alpha){
        Ultra.path.clear();
        for(int i=0;i<=10;i++)Ultra.path.add(u.floor(o,start.lerp(end,i*.1)));
        u.line(width,color,alpha);
    }
    void fan(){
        gather(tip,3,"petal_drift");if(t<3)return;
        double k=snap((t-3)/5);
        Vec3 base=o.add(0,1,0);
        crescent(base,f,4.2,135,14,.69,(t-3)/17);
        for(int j=0;j<2;j++){
            Ultra.path.clear();
            for(int i=0;i<=seg;i++){
                double a=toRadians(135)*(k*i/seg-.5);
                Vec3 p=base.add(polar(f,x,a).scale(4.05-.28*j));
                Ultra.path.add(p.add(0,sin(a)*.94+.18*sin(6*a+t*.58+j*PI),0));
            }
            u.line(.094,skin,.72);
        }
        int count=u.q==0?12:u.q==1||SolBlockModel.shaders()?24:32;
        for(int i=0;i<count;i++){
            double angle=(i%2==0?1:-1)*(.18+sqrt((i*.618)%1));
            Vec3 ray=polar(f,x,angle);
            double h=unit((t-5-i%4)/11);
            Vec3 root=u.floor(o,o.add(ray.scale(4.2*k)));
            if(t<16)u.sprite("mist_spray",root.add(0,.14,0),.43,skin,.33,i);
            if(h<=0)continue;
            Vec3 p=root.add(ray.scale(2.28*h)).add(0,.26+sin(h*PI)*(1.22+.66*cos(i+t*.74)),0);
            if(i%(SolBlockModel.shaders()?6:3)==0)petal(p,ray,.31,.083,.09);
            else u.sprite("petal_drift",p,.28,skin,.93,i);
        }
    }
    void magma(){
        gather(tip,3,"ember_spark");if(t<3)return;
        double v=pow(unit((t-3)/7),2.2);
        Vec3 front=o.add(d.scale(7*v)),mid=front.add(0,1,0);
        if(t<20){
            crescent(mid.subtract(d.scale(2)),d,2.25,151,41,.91,(t-3)/17);
            for(int j=0;j<3;j++){
                Ultra.path.clear();
                for(int i=0;i<=15;i++){
                    double a=(i-7.5)*.143;
                    Ultra.path.add(mid.subtract(d.scale(2)).add(polar(d,polar(x,x.cross(d),.715),a).scale(1.64+.17*j+.08*sin(7*i+t))));
                }
                u.line(.046,j==1?core:edge,unit((19-t)/8));
            }
        }
        if(t<6)return;
        ground(o,front,.19,edge,.86);
        for(int i=1;i<=12;i++){
            double age=t-3-7*pow(i/12.,1/2.2);
            if(age<0||age>80)continue;
            Vec3 root=u.floor(o,o.add(d.scale(i*8./12)));
            Vec3 ray=x.scale((i%2==0?1:-1)*(.51+.29*cos(i)));
            Vec3 b=u.floor(o,root.add(ray).add(f.scale(.42)));
            Ultra.path.clear();Ultra.path.add(root);Ultra.path.add(root.add(ray.scale(.32)));
            Ultra.path.add(b.subtract(f.scale(.21)));Ultra.path.add(b.add(ray.scale(.44)));
            u.line(.083,skin,unit((80-age)/14));u.line(.02,core,unit((34-age)/20));
            if(t<24&&i%2==1)u.sprite("ash_wisp",b.add(0,age*.044,0),.42,0x392022,.57,i);
        }
        if(t<24){
            var p=u.floor(o,front);
            u.wave(p,2.7,t-7,skin);u.wave(p,3.2,t-10,core);
            debris(p,unit((t-9)/15),18,false);
        }
    }
    void debris(Vec3 p,double phase,int count,boolean ice){
        if(phase<=0||phase>=1)return;
        for(int i=0;i<(u.q==0?count/2:count);i++){
            Vec3 ray=radial(i*2.4);
            double b=phase/.68,h=b<1?4*b*(1-b):.3*sin((phase-.68)*PI/.32);
            Vec3 q=p.add(ray.scale((1.32+i%4*.52)*phase*(2-phase))).add(0,.04+h*(.48+i%5*.13),0);
            shard(q,q.add(ray.scale(.25)).add(0,.22*cos(i+phase*8),0),.073,ice?skin:edge);
            if(u.q>0&&phase>=.68&&phase<.84){
                u.streak(q.add(ray.scale(.35)),q,.022,core);u.streak(q.add(0,.28,0),q,.021,skin);
                if(i%3==0)u.sprite(ice?"cold_mist":"earth_dust_4f",q,.27,skin,.39,i);
            }
        }
    }
    void chain(){
        Vec3 from=tip;
        if(t<2||cast.hit().length==0)rim(from,x,UP,.51-.28*unit(t/2),.045,t,5.9,skin,.83);
        for(int i=0;i<cast.hit().length;i++){
            double dt=t-2-2*i;if(dt<0)break;
            Vec3 to=cast.target(i,pt);if(to==null)break;
            if(t<10||((int)t+i)%3!=0){
                art.fork(from,to,.16,i+(int)(t/2));
                for(int j=0;j<(u.q==0?0:1);j++){
                    Vec3 p=from.lerp(to,.26+.37*j);
                    stroke(p,p.add(radial(j*3+i+t*.08).scale(.88)).add(0,.43-j,0),x.scale(.17),.04,edge);
                }
            }
            rim(to,f,x,.75*snap(dt/4),.05,t,6.25,skin,.82);
            burst(to,6,1.05,.59,dt/8,core);
            u.spill(u.floor(o,to),.73,edge,.28);
            if(t>10)u.sprite("volt_spark",to.add(0,-.071*(t-10),0),.22,core,.7,i);
            from=to;
        }
    }
    void clock(){
        double k=snap(t/4)*ease((70-t)/5),r=6*k;
        double spin=t*.053-1.24*max(0,t-65);
        for(int j=0;j<2;j++){
            double ang=toRadians(j==0?16:-24),rot=j==0?spin:-spin*1.38;
            Vec3 a=radial(rot),b=a.cross(UP).scale(cos(ang)).add(0,sin(ang),0);
            Vec3 center=o.add(0,2.64+abs(r*sin(ang)),0);
            rim(center,a,b,r,.066,rot,2*PI,j==0?skin:edge,.72);
            for(int i=0;i<12;i++){
                Vec3 v=polar(a,b,i*PI/6+rot);
                shard(center.add(v.scale(r*.94)),center.add(v.scale(r)),.043,core);
            }
        }
        if(t<4)return;
        for(int i=0;i<12;i++){
            var p=u.floor(o,o.add(radial(i*PI/6).scale(r*.91)));
            u.sprite("roman_glyph",p.add(0,.13,0),.46,edge,.45,i);
            if(u.q>0)u.sprite("chrono_sand",p.add(radial(i+t*.027).scale(.42)).add(0,.37,0),.17,skin,.37,i);
        }
        for(int i=0;i<2;i++)ground(o,o.add(radial(i==0?floor(t/10)*PI/6:t*.009).scale(r*(i==0?.87:.59))),.075,i==0?skin:edge,.45);
        for(int i=0;i<cast.hit().length;i++){
            var e=Minecraft.getInstance().level.getEntity(cast.hit()[i]);if(e==null)continue;
            var p=e.getPosition(pt);double w=max(.12,e.getBbWidth()*.54);
            for(int sign:new int[]{-1,1}){
                Ultra.path.clear();
                for(int j=0;j<=6;j++)Ultra.path.add(p.add(x.scale(sign*w*(.84+.25*sin(j*.68)))).add(0,e.getBbHeight()*j/6,0).subtract(e.getDeltaMovement().scale(2)));
                u.line(.04,skin,.39);
            }
        }
    }
    void ice(){
        double flight=pow(unit((t-3)/8),2.2);
        for(int j=-2;j<=2;j++){
            Vec3 dir=polar(f,x,j*.154);
            Vec3 base=o.add(0,1.01,0).add(dir.scale(1.12));
            Vec3 end=o.add(dir.scale(8)).add(0,1,0);
            for(int i=0;i<cast.hit().length;i++){
                var p=cast.target(i,pt);if(p==null)continue;
                var v=p.subtract(o).multiply(1,0,1);
                if(v.normalize().dot(dir)>.997&&v.lengthSqr()<end.distanceToSqr(o))end=p;
            }
            double broken=t-11-abs(j);
            if(broken<0){
                Vec3 head=base.lerp(end,flight);
                Vec3 last=null;
                for(int i=0;i<=6;i++){
                    var p=head.add(polar(dir.cross(UP),UP,i*PI/3).scale(.18*ease(t/3)));
                    var point=head.add(dir.scale(.96));
                    if(last!=null)u.face(last,p,point,point,i%3==0?core:i%2==0?skin:edge,.92);
                    last=p;
                }
                stroke(base,head,UP.scale(.19),.086,skin);
            }else{
                Vec3 foot=u.floor(o,end);
                debris(foot,broken/11,12,true);
                u.sprite("cold_mist",foot.add(0,.32,0),.95,skin,.51,j+2);
                u.band(foot,.94,.078,0,j,core,.62);
            }
            int count=u.q==0?4:SolBlockModel.shaders()?5:7;
            for(int i=1;i<=count;i++){
                double a=i/(double)count,g=ease((t-3-8*pow(a,1/2.2)+1)/2)*ease((21-t+abs(j))/6);
                if(g<=.01)continue;
                Vec3 p=u.floor(o,base.lerp(end,a));
                shard(p,p.add(dir.scale(.39*g)).add(0,(.57+.42*a)*g,0),.15*g,skin);
            }
        }
    }
    void roots(){
        double k=ease((80-t)/5);
        ground(o,o.add(d.scale(8*snap(t/3))),.094,core,.66*k);
        if(t<3)return;
        for(int i=0;i<7;i++){
            double dt=t-3-i*1.5,g=snap(dt/4)*k;
            if(dt<=0)continue;
            Vec3 p=u.floor(o,o.add(d.scale(1+i*1.48)));
            if(first&&p.distanceToSqr(u.fx.eye)<8)continue;
            Vec3 dir=x.scale(i%2==0?1:-1);
            Vec3 top=p.add(dir.scale(.58*g)).add(0,g*(1.1+.38*cos(i)),0);
            art.ghost(i%2==0?"choi_gai_cam_dat":"re_moc_troi",p,g*(1.32+.29*sin(i)),i*71,"spawn",first?.16:.85);
            stroke(p,top,dir.scale(-.51),.108,core);
            if(dt<7)u.sprite("earth_dust_4f",p.add(0,dt*.088,0),.55,edge,.66,i);
        }
        if(t<63)for(int i=0;i<cast.hit().length;i++){
            var e=Minecraft.getInstance().level.getEntity(cast.hit()[i]);if(e==null)continue;
            rim(e.getPosition(pt).add(0,.18,0),f,x,e.getBbWidth()*.75,.067,t*.04,5.8,skin,.71);
        }
        var player=Minecraft.getInstance().level.getEntity(cast.owner());
        Vec3 foot=player==null?o:player.getPosition(pt);
        for(int i=0;i<3;i++){
            Vec3 v=radial(i*2*PI/3+t*.09);
            Vec3 a=foot.add(v.scale(.76+.36*(1-k))).add(0,.58+.52*(1-k),0);
            Vec3 b=a.add(v.cross(UP).scale(.64)).add(0,.19,0);
            Vec3 m=a.lerp(b,.5);
            double alpha=first?.085:.34;
            for(int j:new int[]{-1,1})u.face(a,m.add(0,j*.14,0),b,m.add(v.scale(.094)),j<0?skin:core,alpha);
            u.sprite("heal_pollen",a.add(0,-.45*((t*.05+i*.39)%1),0),.14,core,alpha,i);
        }
    }
}
