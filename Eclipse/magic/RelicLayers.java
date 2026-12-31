package sol.magic;

import net.minecraft.world.phys.Vec3;
import static java.lang.Math.*;
import static sol.magic.MagicScene.*;
import static sol.magic.Sculpt.ease;

/** Secondary motion. Submitted last so the original models and timing cues win the budget. */
final class RelicLayers {
    private RelicLayers(){}

    static void swing(MasterFx a,String type,Vec3 base,Vec3 d,Vec3 x,double f){
        Ultra u=a.u;
        if(u.q==0||u.lod<.5||Ultra.left()<130||f<=.03||f>=.97)return;
        double force=sin(PI*f),reach=.68+1.65*force;
        for(int i=0;i<5;i++){
            double lag=i*.064,phase=unit(f-lag);
            double angle=(ease(phase)-.5)*2.43;
            Vec3 v=d.scale(cos(angle)).add(x.scale(sin(angle)));
            switch(type){
                case "ares" -> {
                    var tip=base.add(d.scale(reach+.44-i*.19)).add(x.scale(.21*sin(i*4+f*9)));
                    u.streak(tip,tip.subtract(d.scale(.68)),.034,0xffc055);
                }
                case "mercurios" -> u.sprite("light_star",base.add(v.scale(1.49)).add(0,.35*sin(angle),0),.18,0xffcb49,force,i);
                case "kronar" -> u.sprite("clock_flake",base.add(v.scale(1.95)).add(0,-.62*sin(angle),0),.23,0x73fff2,force,i);
                case "nereion" -> u.sprite("abyss_bubble_4f",base.add(d.scale(reach-i*.28)).add(x.scale(.35*cos(i*4))).add(0,lag,0),.2,0x69eaff,force,i);
                case "sol" -> {
                    var at=base.add(v.scale(1.89)).add(0,.98*sin(angle),0);
                    u.streak(at,at.subtract(v.scale(.53)),.035,0xffaf38);
                    u.sprite("ember_spark",at,.22,0xff6a25,force,i);
                }
            }
        }
    }

    static void draw(MasterFx a,String id,Vec3 o,Vec3 b,Vec3 p,Vec3 d,Vec3 x,double f,double open){
        Ultra u=a.u;
        if(u.lod<.5||Ultra.left()<220||open<.01)return;
        double t=a.t;
        int count=u.q==0?4:u.q==1?8:12;
        Vec3 axis=b.subtract(o).normalize();
        switch(id){
            case "vespera_reflected_beam" -> {
                Vec3 y=axis.cross(x).normalize();
                for(int j=-1;j<=1;j+=2){
                    var ray=x.scale(.72*j).add(y.scale(.43*j));
                    var split=o.lerp(b,.64).add(ray.scale(open));
                    a.stroke(o.lerp(b,.08),split,y.scale(.25*j),.17,j<0?0x7edfff:0xff70bc);
                    a.stroke(split,b,Vec3.ZERO,.14,0xffd8fa);
                    u.sprite("light_star",split,.41,0xfff3ef,.92,j+1);
                }
            }
            case "vespera_guard_pair","vespera_shattered_glass" -> {
                boolean split=id.endsWith("glass");
                for(int i=0;i<count;i++){
                    double h=i*PI*2/count+t*.072;
                    Vec3 ray=x.scale(cos(h)).add(UP.scale(sin(h)));
                    var mark=o.add(ray.scale(split?1.2+2.63*ease(f):1.44*open)).add(d.scale(.44*sin(3*h)));
                    u.sprite(i%2==0?"dark_glass_shard":"amethyst_shard",mark,.35,0xf6b7fa,.92,i);
                    if(split)u.streak(mark,mark.subtract(ray.scale(.84)),.029,0xffb6ea);
                }
            }
            case "ares_warbanner_spear_v" -> {
                double beat=t-10;
                for(int j=-1;j<=1;j+=2){
                    var finial=o.add(0,3.52,0);
                    var hem=finial.add(x.scale(2.4*j*open)).add(d.scale(.62)).add(0,-1.4+.37*sin(t*.31+j),0);
                    a.stroke(finial,hem,d.scale(.76).add(0,.68,0),.36,0xea2b14);
                    u.sprite("flame_lick_4f",hem,.63,0xff7127,.95,j+1);
                }
                if(t<10||beat>15)return;
                for(int i=0;i<count;i++){
                    double q=unit((beat-i%3)/12);
                    Vec3 v=radial(i*2.4);
                    var foot=u.floor(o,o.add(v.scale(.8+4.8*(1-pow(1-q,3)))));
                    u.sprite("heavy_dust_4f",foot.add(0,.43*sin(PI*q),0),.68,0xff9854,1-q,i);
                    u.streak(foot.add(0,.29,0),foot.subtract(v.scale(.84)),.034,0xff7432);
                }
            }
            case "jovian_world_rod","jovian_lightning_wall","jovian_quick_bolt" -> {
                if(id.endsWith("rod")){
                    a.twist(o,1.12,.39,2.27,1.36,t*.24,.14,0x7066ff);
                    u.spill(o,1.72,0x56baff,.25);
                }else if(id.endsWith("wall")){
                    for(int j=0;j<3;j++){
                        double q=(t*.041+j/3.)%1;
                        var foot=u.floor(o,o.lerp(b,q));
                        u.sprite("electric_arc_4f",foot.add(0,.37,0),.56,0x91e6ff,.97,j);
                        u.streak(foot.add(0,.97,0),foot,.031,0xbcffff);
                    }
                }else{
                    a.fork(p.add(0,.09,0),p.subtract(axis.scale(min(2.7,o.distanceTo(p)))).add(0,.47,0),.16,5);
                    u.sprite("volt_spark",p,.58,0xffffff,.94,3);
                }
            }
            case "ourion_frost_shard","ourion_constellation_links" -> {
                boolean link=id.endsWith("links");
                for(int j=1;j<5;j++){
                    double q=link?j*.2:(j*.21+t*.071)%1;
                    var v=o.lerp(link?b:p,q).add(0,sin(PI*q)*(link?.54:.21),0);
                    u.sprite("light_star",v,.26,0xafefff,.95,j);
                    if(link)a.stroke(v.add(0,-.37,0),v.add(0,.37,0),Vec3.ZERO,.086,0x85dfff);
                }
            }
            case "gaia_root_lash","gaia_thorn_seed" -> {
                boolean seed=id.endsWith("seed");
                Vec3 tip=seed?p:o.add(d.scale(3*ease(f*2))).add(0,-.62,0);
                Vec3 stem=seed?p.subtract(axis.scale(min(2.15,p.distanceTo(o)))):o;
                a.stroke(stem,tip,UP.scale(.42),.23,0xa6f044);
                for(int i=1;i<=4;i++){
                    var bud=stem.lerp(tip,i*.2).add(0,.32,0);
                    a.petal(bud,x.scale(i%2==0?1:-1),.53*open,.14,.29);
                    u.sprite("heal_pollen",bud,.26,0xffeb68,.89,i);
                }
            }

        }
    }
}
