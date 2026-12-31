package sol.magic;

import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import static java.lang.Math.*;
import static sol.magic.MagicScene.*;

/** Analytic trajectories, sampled from cast time so pausing never accumulates particles. */
final class Fields {
    static String motes(String school){
        return switch(school){
            case "hoa" -> "flame_lick_4f";
            case "loi" -> "electric_arc_4f";
            case "thuy" -> "sea_foam_puff_4f";
            case "bong_toi" -> "shadow_wisp";
            case "anh_sang" -> "light_star";
            case "bang" -> "frost_crystal";
            case "gio" -> "wind_streak";
            case "moc" -> "leaf_flutter_4f";
            case "thach" -> "earth_dust_4f";
            case "trong_luc" -> "gravity_mote_purple";
            case "khe_gio" -> "chrono_sand";
            case "dich_chuyen" -> "blink_spark";
            case "cat_khong_gian" -> "rift_shard";
            case "phan_than" -> "c4_smoke_puff_4f";
            case "to_tuyen" -> "silk_fiber";
            case "ho_linh" -> "spirit_orb";
            case "fenrir" -> "fenrir_moon_mote";
            case "nemea" -> "nemea_gold_mote";
            case "roc" -> "roc_storm_mote";
            case "cu_the" -> "heavy_dust_4f";
            case "hat_nhan" -> "silver_ash";
            case "kiem_linh" -> "steel_spark";
            default -> "aura_mote";
        };
    }
    static boolean first(){
        return Minecraft.getInstance().options.getCameraType().isFirstPerson()&&!AwakenFilm.detached();
    }
    // Sample the real solar footprint below or beyond the protected view.
    static void solarEdge(Ultra u,Vec3 center,double radius){
        var mc=Minecraft.getInstance();
        var camera=mc.gameRenderer.getMainCamera();
        double half=tan(toRadians(mc.options.fov().get()*.5));
        double aspect=mc.getWindow().getWidth()/(double)max(1,mc.getWindow().getHeight());
        Vec3 look=new Vec3(camera.getLookVector()),right=new Vec3(camera.getLeftVector()),up=new Vec3(camera.getUpVector());
        double dt=u.t-56;
        for(int i=0;i<36;i++){
            Vec3 ray=radial(i*PI/18);
            double f=(u.t*.062+.618*i)%1;
            Vec3 p=dt<0?center.add(ray.scale(radius*.82)).add(0,.18,0):
                center.add(ray.scale(radius*(.83+.16*f))).add(0,.48+7*f,0);
            Vec3 d=p.subtract(camera.getPosition());
            double z=d.dot(look);
            if(z<4)continue;
            double gap=max(abs(d.dot(right))-.82*aspect*half*z,abs(d.dot(up))-.78*half*z);
            if(gap>.3)u.sprite(dt<0?"ember_spark":"flame_lick_4f",p,min(gap*.54,1.24),0xff8529,.86*unit((33-dt)/12),i);
        }
    }
    static void peripheral(MagicScene scene,int caster,int tint){
        var camera=Minecraft.getInstance().gameRenderer.getMainCamera();
        var origin=camera.getPosition();
        var u=Ultra.open(scene,origin,3,caster);
        if(u==null)return;
        Vec3 side=new Vec3(camera.getLeftVector()),down=new Vec3(camera.getUpVector());
        for(int j=-1;j<=1;j+=2)for(int i=0;i<4;i++){
            double f=(u.t*.072+i*.25)%1;
            Vec3 p=origin.add(new Vec3(camera.getLookVector())).add(side.scale(j*(.91+.18*f))).subtract(down.scale(.54-.41*f));
            u.sprite("faint_spark",p,.038,tint,.12*sin(PI*f),i);
        }
    }
    static void floor(Ultra u,Vec3 center,double radius,String id,int tint){
        double r=max(.42,min(14,radius));
        if(!SolBlockModel.shaders())u.spill(u.floor(center,center),r*.68,tint,.18);
        int count=u.q==0?6:12;
        for(int i=0;i<count;i++){
            double f=(i*.618+u.t/(i%3==0?6:i%3==1?18:42))%1;
            Vec3 v=radial(i*2.4);
            Vec3 p=u.floor(center,center.add(v.scale(r*(.23+.76*(1-pow(.88,19*f)))))).add(0,.14+.44*sin(PI*f),0);
            u.sprite(id,p,min(.48,r*.17),tint,.87*sin(PI*f),i);
            if(i%3==0)u.streak(p,p.subtract(v.scale(.68-.36*f)),.022,tint);
        }
    }
    static void cast(MasterFx a,String key,Vec3 o,Vec3 b,Vec3 f,double r){
        Ultra u=a.u;
        double t=u.t;
        switch(key){
            case "song_rut" -> {
                Vec3 side=new Vec3(-f.z,0,f.x);
                for(int j=-1;j<=1;j+=2){
                    var base=o.add(side.scale(j*26*(1-unit(t/72))));
                    int n=u.q==0?12:24;
                    for(int i=0;i<n;i++){
                        double v=(i*.618+t*.063)%1;
                        var foot=base.add(f.scale(18*(i/(n-1.)-.5)));
                        var crest=foot.subtract(side.scale(j*(2+3*v))).add(0,(15.5+1.5*sin(t*.18))*unit(t/7)-3*v*v,0);
                        if(t<74)u.sprite("sea_foam_puff_4f",crest,1.44,0xf0fcff,.96,i);
                        u.sprite("mist_spray",foot.add(0,.45,0),1.13,0xd4efff,.83,i);
                        u.sprite("water_droplet",t<72?crest.add(0,1.8*sin(v*PI),0):foot.add(0,13*v,0),.48,0xbbeaff,1-v*.62,i);
                    }
                    if(t>=72)u.sprite("sea_foam_puff_4f",o.add(0,1+8*sin(PI*unit((t-72)/18)),0),3,0xe6faff,.93,j);
                }
            }
            case "hoi_tu","nhip_kep","quang_xa" -> {
                boolean time=key.equals("nhip_kep"),nuclear=key.equals("quang_xa");
                Vec3 p=nuclear?o:b;
                double h=time?18:nuclear?28:NaturalPowersServer.LIGHT_HEIGHT;
                // Keep only floating glyphs/motes and ground pollen here so IV2's 3D ElementFlow remains primary.
                for(int i=0;i<(u.q==0?10:20);i++){
                    double v=(i*.618+t*.025)%1;
                    var at=p.add(radial(i*2.4-t*.062).scale(2.1+i%4)).add(0,h*(time||nuclear?v:1-v),0);
                    u.sprite(time?i%2==0?"roman_glyph":"chrono_sand":nuclear?"silver_ash":i%2==0?"light_star":"prism_mote",at,time?.58:.43,i%2==0?a.core:a.edge,.94,i);
                }
                floor(u,p,6,nuclear?"silver_ash":time?"chrono_sand":"prism_mote",a.skin);
            }
            case "kiem_tran" -> {
                floor(u,o,r,"heavy_dust_4f",0xe0caaa);
                if(t>31||u.s.life()<30)for(int i=0;i<6;i++){
                    double v=(t+i*2)%16/16;
                    Vec3 ray=radial(i*2.4);
                    var p=u.floor(o,o.add(ray.scale(1+6*v))).add(0,.78*abs(sin(v*2*PI))*(v>.5?.3:1),0);
                    u.mesh("manh_vo_dat",p,.18,(float)(v*210),0,"loop",t);
                    u.streak(p,p.subtract(ray.scale(.86)),.025,0xeefaff);
                }
            }
            case "thien_la" -> { /* tether nodes emit their own glints */ }
            case "bam_dat","bong_moi","che_chu","dau_gio","dau_neo","dem_trang","ghep_canh","hat_gai","hop_linh","khoanh_ngung","man_quang","mang_nuoc","muc_dem","phong_bo","re_neo","tach_quang","tam_anh","tam_bao","thiem_bo","thien_loi","thoat_ap","thon_nhat","tre_nhip","vo_go" ->
                floor(u,a.school.equals("hat_nhan")?o:b,r,motes(a.school),a.skin);
        }
    }
}
