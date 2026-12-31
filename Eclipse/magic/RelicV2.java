package sol.magic;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import static java.lang.Math.*;
import static sol.magic.MagicScene.*;
import static sol.magic.Sculpt.ease;

/** The packet owns endpoints and lifetime. All echoes are render-only. */
final class RelicV2 {
    private static String charging;
    private static long since;
    static void reset(){charging=null;}
    static void charge(String item,long now){
        if(!java.util.Objects.equals(charging,item)||now<since){charging=item;since=now;}
    }

    static float chargeProgress(long now){
        if(charging==null)return -1f;
        int wind=switch(charging){
            case "nereion_abyss_trident" -> 10;
            case "sol_eclipse_blade" -> 16;
            case "ourion_star_grimoire" -> 20;
            default -> 0;
        };
        if(wind<=0)return -1f;
        return (float)Math.clamp((now-since)/(double)wind,0.0,1.0);
    }

    static void held(PoseStack ps,MultiBufferSource buf,Player who,String item,float pt,long now){
        var mc=Minecraft.getInstance();
        boolean self=who==mc.player, first=self&&mc.options.getCameraType().isFirstPerson();
        int split=item.indexOf('_');
        if(split<1)return;
        String type=item.substring(0,split);
        String family=switch(type){
            case "mercurios","vespera" -> "anh_sang";
            case "jovian" -> "loi";
            case "ourion" -> "bang";
            case "gaia" -> "moc";
            case "kronar" -> "khe_gio";
            case "nereion" -> "thuy";
            case "ares","sol" -> "hoa";
            case "guardian" -> item.contains("storm")?"loi":item.contains("tide")?"thuy":item.contains("venom")?"moc":"anh_sang";
            default -> null;
        };
        if(family==null)return;
        Vec3 o=who.getPosition(pt), d=radial(toRadians(-who.getViewYRot(pt))), x=d.cross(UP);
        float age=who.tickCount+pt;
        var u=Ultra.open(new MagicScene(ps,buf,1,age,age+20),o,4,who.getId());
        if(u==null)return;
        var a=new MasterFx(u,family);
        double sign=who.getMainArm()==net.minecraft.world.entity.HumanoidArm.RIGHT?1:-1;
        if(!item.equals(sol.SolItems.bossGearId(who.getMainHandItem())))sign=-sign;
        Vec3 hand=o.add(x.scale(.43*sign)).add(d.scale(.32)).add(0,who.isCrouching()?.61:.87,0);
        String mote=switch(type){
            case "ares" -> "ember_spark"; case "mercurios" -> "light_star";
            case "kronar" -> "chrono_sand"; case "nereion" -> "water_droplet";
            case "sol" -> "steel_spark"; case "gaia" -> "leaf_flutter_4f";
            case "ourion" -> "frost_crystal"; case "vespera" -> "prism_mote";
            default -> "electric_arc_4f";
        };
        int wind=self&&item.equals(charging)?switch(type){
            case "nereion" -> 10; case "sol" -> 16; case "ourion" -> 20; default -> 0;
        }:0;
        u.relic=true;
        if(wind>0){
            double k=ease((now-since+pt)/wind);
            for(int i=0;i<(u.q==0?4:10);i++){
                double f=(i*.618+age*.067)%1;
                var pos=hand.add(radial(age*.18+i*2.4+f*f*3).scale((1-f)*(.4+k))).add(0,-.48*(1-f),0);
                u.sprite(mote,pos,.08+.09*k,a.core,.88,i);
            }
        }else if(!first&&u.q>0){
            u.sprite(mote,hand.add(radial(age*.083).scale(.2)).add(0,.15*sin(age*.12),0),.105,a.skin,.72,1);
        }
        if(!who.swinging||who.swingingArm==null||item.endsWith("grimoire")||!item.equals(sol.SolItems.bossGearId(who.getItemInHand(who.swingingArm))))return;
        double f=who.getAttackAnim(pt);
        Vec3 c=o.add(0,.94,0), tip=c.add(d.scale(.68+1.65*sin(PI*f)));
        switch(type){
            case "ares" -> {a.stroke(hand,tip,x.scale(.1),.12,0xff4226);a.shard(tip,tip.add(d.scale(.64)),.14,0xffcc78);}
            case "mercurios" -> a.rim(c,d,x.add(0,.33,0).normalize(),1.43,.11,-1.62+f,2.1,0xffb533,.93);
            case "kronar" -> {a.crescent(c,d,1.86,139,-28,.24,f);if(f>.32)a.crescent(c,d,1.56,124,24,.11,1-f);}
            case "nereion" -> {for(int i=-1;i<=1;i++)a.stroke(hand,tip.add(x.scale(i*.36)),x.scale(i*.15),.093,0x42dfff);}
            case "sol" -> {a.crescent(c,d,1.93,146,47,.33,f);a.crescent(c,d,1.75,128,47,.12,f);}
            case "guardian" -> {
                if(!item.equals("guardian_tide_shield")){
                    a.crescent(c,d,1.62,126,item.contains("venom")?18:32,.20,f);
                    a.stroke(hand,tip,UP.scale(.14),.075,a.core);
                }
            }
        }
        if(!first)RelicLayers.swing(a,type,c,d,x,f);
        if(!first)u.sprite(mote,tip,.26,a.core,.85,2);
    }

    static void cast(MasterFx a,String id,BossGearClient.ActiveFx fx,Vec3 p,float heading){
        Ultra u=a.u;
        double t=a.t, f=unit(t/fx.duration()), open=ease(t/6)*ease((fx.duration()-t)/4);
        Vec3 o=fx.start(), b=fx.end(), d=radial(toRadians(heading)), x=d.cross(UP);
        int n=u.q>0?12:6;
        switch(id){
            case "mercurios_disc_v" -> {
                RelicCrests.suns(a,o,b,p,d,x,heading,open);
            }
            case "vespera_guard_pair","vespera_shattered_glass","vespera_reflected_beam" -> {
                boolean beam=id.endsWith("beam"), burst=id.endsWith("glass");
                Vec3 center=beam?b:o;
                if(!burst)for(int i=-2;i<=2;i++){
                    if(i==0)continue;
                    var mirror=center.add(x.scale(i*.86*open)).add(d.scale((beam?-.33:.46)*i*i)).add(0,.92-.31*abs(i),0);
                    if(!beam||fx.scale()>1)a.ghost("manh_guong_gia_the",mirror.add(0,-.73,0),2.02*open,heading+49-i*22,"loop",.76);
                    if(beam)a.stroke(mirror,center,UP.scale(.48),.155,0xff9ede);
                    u.sprite("prism_mote",mirror,.22,0xffbcea,.92,i+2);
                }
                for(int i=0;i<n;i++){
                    double h=i*2*PI/n+t*.055;
                    Vec3 ray=x.scale(cos(h)).add(UP.scale(sin(h)));
                    var at=center.add(ray.scale(burst?3.3*ease(f):.87*open)).add(d.scale(sin(i)*.55));
                    if(burst)a.shard(at,at.add(ray.scale(.61)),.12,0xffb5de);
                    else if(beam)u.streak(at,at.subtract(d.scale(.72)),.024,0xffbcfb);
                    u.sprite("prism_mote",at,.21,0xffe3fa,.92,i);
                }
            }
            case "ares_warbanner_spear_v" -> {
                RelicCrests.armory(a,o,d,x,heading);
            }
            case "jovian_world_rod","jovian_lightning_wall" -> {
                boolean wall=id.endsWith("wall");
                Vec3 top=o.add(0,4.62,0);
                if(!wall){
                    a.ghost("may_giong_thien_loi",top,1.49*open,heading,"loop",.89);
                    a.fork(top,o.add(0,1.52,0),.21,(int)t/3);
                }else for(int i=0;i<3;i++){
                    Vec3 h=UP.scale(.4+i*.92);
                    a.fork(o.add(h),b.add(h),.108,i+(int)t/4);
                    var bolt=o.lerp(b,(t*.058+i*.33)%1);
                    a.fork(bolt.add(0,2.42,0),bolt,.083,i);
                    u.sprite("volt_spark",bolt,.42,a.core,.94,i);
                }
            }
            case "jovian_quick_bolt" -> {
                a.fork(o,p,.18,2);
                a.stroke(o,p,UP.scale(.26),.09,0xceffff);
                u.sprite("electric_arc_4f",p,.57,0xe4fdff,.98,1);
                for(int i=-1;i<=1;i+=2)a.fork(o.lerp(p,.52),p.add(x.scale(i*.92)).add(0,.36*i,0),.066,i+2);
            }
            case "ourion_constellation_links" -> {
                for(int j=0;j<5;j++){
                    var star=o.lerp(b,j*.25).add(0,.54*sin(PI*j*.25),0);
                    u.sprite("light_star",star,j%2==0?.49:.25,a.core,.97,j);
                    if(j>0)a.stroke(o.lerp(b,(j-1)*.25).add(0,.54*sin(PI*(j-1)*.25),0),star,Vec3.ZERO,.09,a.skin);
                    if(j%2==0)a.shard(star.add(0,-.28,0),star.add(0,.34,0),.11,a.skin);
                }
            }
            case "ourion_frost_shard","ourion_ice_meteor" -> {
                boolean meteor=id.endsWith("meteor");
                Vec3 axis=o.subtract(b).normalize();
                for(int i=0;i<n;i++){
                    double h=i*2*PI/n+t*.16;
                    var offset=x.scale(cos(h)).add((meteor?d:UP).scale(sin(h)));
                    var v=p.add(offset.scale(meteor?1.35:.37)).add(axis.scale(.18+i*.14));
                    u.sprite("frost_crystal",v,meteor?.32:.15,a.core,.93,i);
                    u.streak(v,v.add(axis.scale(meteor?1.57:.58)),.032,a.skin);
                }
                if(!meteor){
                    a.shard(p.add(axis.scale(.9)),p.subtract(axis.scale(.42)),.24,0x70dfff);
                    a.stroke(p.add(axis.scale(3.2)),p,UP.scale(.21),.18,0x99f6ff);
                }
                if(meteor){
                    RelicCrests.comet(a,p,b);
                    if(t<16)u.spill(b,3.2,a.skin,.43);
                    else for(int i=0;i<5;i++){
                        var foot=u.floor(b,b.add(radial(i*PI*.4).scale(2.22)));
                        double growth=ease((t-18-i*.75)/3);
                        if(i==0)a.ghost("gai_bang_cum",b,1.66*ease((t-16)/2),0,"loop",.91);
                        a.ghost("gai_bang_cum",foot,(2.4+i%2)*growth,i*72,"loop",.96);
                        u.sprite("cold_mist",foot.add(0,.42,0),.86,a.core,.91,i);
                    }
                }
            }
            case "gaia_root_lash" -> {
                for(int i=-1;i<=1;i++)a.ghost("nhanh_gai_quat_3d",o.add(d.scale(.91)).add(x.scale(i*.56)).add(0,-.85,0),1.59*open,heading+i*35,"impact",.87);
            }
            case "gaia_thorn_seed" -> {
                var axis=b.subtract(o).normalize();
                a.stroke(p.subtract(axis.scale(2.64)),p,UP.scale(.24),.21,0xc3ff46);
                u.sprite("heal_pollen",p,.45,0xfff899,.94,1);
                for(int j=-1;j<=1;j+=2)a.petal(p,axis.scale(-1).add(x.scale(.46*j)),1.21,.28,.67);
                for(int i=0;i<6;i++){
                    double h=t*.52+i;
                    var v=p.add(x.scale(.31*cos(h))).add(0,.31*sin(h),0).subtract(d.scale(i*.32));
                    u.sprite("leaf_flutter_4f",v,.24,0xadf859,.95,i);
                }
                if(t>6)a.ghost("choi_gai_cam_dat",b.add(0,-.82,0),1.84*ease((t-6)/3),heading,"loop",.95);
            }
            case "gaia_resin_circle" -> {
                RelicCrests.tree(a,o);
            }

        }
        RelicLayers.draw(a,id,o,b,p,d,x,f,open);
    }
}
