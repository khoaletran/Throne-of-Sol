package sol.magic;

import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import static sol.magic.MagicScene.*;
import static java.lang.Math.*;

/** Player-only accents. All endpoints come from the cast or interpolated owner. */
class Accents {
    record Dye(int core,int skin,int edge){}
    static Dye dye(String school){
        return switch(school){
            case "katana_mercury" -> new Dye(0xf7fbff,0x7cb2ff,0x2b4c7e);
            case "katana_venus" -> new Dye(0xfff2fa,0xff6eb4,0x7a286b);
            case "katana_mars" -> new Dye(0xfff4b8,0xff5722,0x7a1208);
            case "katana_jupiter" -> new Dye(0xecfcff,0x58b8ff,0x8a4fff);
            case "katana_saturn" -> new Dye(0xe8ffff,0x45d9e8,0xd4a64a);
            case "katana_uranus" -> new Dye(0xf4ffff,0x5cc8ff,0x1d5a8a);
            case "katana_neptune" -> new Dye(0xecfcff,0x1687c8,0x051e36);
            case "katana_earth" -> new Dye(0xeeff99,0x2ecc71,0x4a321f);
            case "hoa" -> new Dye(0xFFF2B2,0xFF6A1A,0x7A1408);
            case "loi" -> new Dye(0xF2FBFF,0x5CC8FF,0x3B4BFF);
            case "thuy" -> new Dye(0xE6FAFF,0x2F84D6,0x0B345E);
            case "bong_toi" -> new Dye(0x12061F,0x6A3A9C,0xD699FF);
            case "anh_sang" -> new Dye(0xFFFFFF,0xFFE68A,0xC4F0FF);
            case "bang" -> new Dye(0xF0FCFF,0x8CDFFF,0x2B6EA8);
            case "gio" -> new Dye(0xF2FFFA,0xA8F0D8,0x3E8F7B);
            case "moc" -> new Dye(0xE8FF99,0x4EA84E,0x2B1E14);
            case "thach" -> new Dye(0xFFCE7A,0x9C866A,0x3D3226);
            case "cat_khong_gian" -> new Dye(0x08080D,0xF5F5FF,0xFF2E4C);
            case "trong_luc" -> new Dye(0x0E061A,0x7A5AD6,0xCFA8FF);
            case "khe_gio" -> new Dye(0xE6FFFF,0x4FE8E8,0xE0C87A);
            case "dich_chuyen" -> new Dye(0xE8D8FF,0x8A4FFF,0x4FE0E8);
            case "phan_than" -> new Dye(0xF0F6FF,0xB0C4DE,0xFF8844);
            case "to_tuyen" -> new Dye(0xFFFFFF,0xE6EAF2,0x9FB4CC);
            case "ho_linh" -> new Dye(0xE0FFF5,0x7EE8C0,0x287A6A);
            case "fenrir" -> new Dye(0xE6F7FF,0x5C9ECC,0x1D2B4A);
            case "nemea" -> new Dye(0xFFF3B0,0xD89B38,0x7A3A10);
            case "roc" -> new Dye(0xFFF099,0x58B8D8,0x204B7A);
            case "cu_the" -> new Dye(0xFFD49E,0x9E8E7C,0x4A3E33);
            case "hat_nhan" -> new Dye(0xE8FAFF,0x7AD8FF,0x1E4D8C);
            case "kiem_linh" -> new Dye(0xF2F8FF,0x8FA8C8,0xE63946);
            default -> new Dye(0xfff9ec,0xc6b5ec,0x796792);
        };
    }
    final Ultra u;
    final int core,skin,edge;
    final double t;
    Accents(Ultra u,String key){
        this.u=u;t=u.t;
        var d=dye(key);
        double f=u.s.life()>0?unit(t/u.s.life()):0;
        boolean dark=key.equals("trong_luc")||key.equals("bong_toi")||key.equals("cat_khong_gian");
        int cool=key.equals("kiem_linh")?0x475b7c:d.edge;
        double decay=unit((f-.65)/.35);
        core=dark?d.core:Sculpt.mix(d.core,d.skin,decay*.74);
        skin=Sculpt.mix(Sculpt.mix(d.skin,d.core,dark?0:.46*unit(1-f*5)),cool,decay*.74);
        edge=d.edge;
    }
    void stroke(Vec3 a,Vec3 b,Vec3 bend,double w,int col){
        if(a.distanceToSqr(b)<.0001)return;
        var path=Ultra.path;path.clear();
        int n=6+u.q*3;
        for(int i=0;i<=n;i++){
            double f=i/(double)n;
            path.add(a.lerp(b,f).add(bend.scale(4*f*(1-f))));
        }
        u.line(w,col,.83);
        if(u.lod>=.5)u.line(w*.27,core,.91);
    }
    void twist(Vec3 c,double start,double end,double height,double turns,double phase,double w,int col){
        var path=Ultra.path;path.clear();
        int n=u.n;
        for(int i=0;i<=n;i++){
            double f=i/(double)n;
            path.add(c.add(radial(phase+f*turns*PI*2).scale(start+(end-start)*f)).add(0,height*f,0));
        }
        u.line(w,col,.75);
        if(u.lod>=.5)u.line(w*.27,core,.92);
    }
    // A closed cut gemstone with a short bevel and a long tip.
    void shard(Vec3 base,Vec3 tip,double width,int col){
        var d=tip.subtract(base).normalize();
        if(d.lengthSqr()<.1)return;
        var x=d.cross(abs(d.y)>.97?new Vec3(1,0,0):UP).normalize().scale(width);
        var z=x.cross(d);
        var mid=base.lerp(tip,.29);
        Vec3 prev=mid.add(x);
        for(int j=1;j<=5;j++){
            double k=j*PI*.4;
            Vec3 p=mid.add(x.scale(cos(k))).add(z.scale(sin(k)));
            u.face(base,prev,p,base,edge,.72);
            u.face(prev,tip,tip,p,j==2?core:j==4?edge:col,.87);
            prev=p;
        }
    }
    void burst(Vec3 p,int n,double r,double h,double f,int color){
        if(f<=0||f>=1)return;
        for(int i=0;i<n;i++){
            Vec3 ray=radial(2*PI*i/n+.3);
            Vec3 at=p.add(ray.scale(r*f*(2-f))).add(0,h*f*(1-f)*(3+i%3),0);
            u.streak(at,at.subtract(ray.scale(r*.12*(1-f))).add(0,h*.13*(2*f-1),0),.035+r*.009,color);
        }
    }
    void model(String id,Vec3 c,double scale,Vec3 dir){
        if(u.q==0&&u.fx.eye.distanceToSqr(c)>1296)return;
        u.mesh(id,c,scale,yaw(dir),pitch(dir),t<5?"spawn":"loop",t);
    }
    void petal(Vec3 center,Vec3 ray,double length,double w,double h){
        u.leaf(center,center.add(ray.scale(length)),ray.cross(UP).normalize().scale(w),h,edge,skin,core);
    }
    static void natural(MagicScene s,String k,SolMagicNet.NaturalVfxPayload d,Vec3 o,Vec3 b,Vec3 f){
        if(Ultra.pilot(k))return;
        if(k.equals("rung_thuc")){
            var grove=Ultra.open(s,b,d.rVis()+2,d.caster());
            if(grove!=null)Fields.floor(grove,b,d.rHit(),"heal_pollen",0xe8ff99);
            return;
        }
        var u=Ultra.open(s,o.lerp(b,.5),max(d.rVis(),o.distanceTo(b)*.5)+4,d.caster());
        if(u==null)return;
        var a=new Accents(u,d.powerId().substring(4));
        var main=new MasterFx(u,d.powerId().substring(4));
        main.cast(k,d,o,b,f.normalize());
        if(u.lod<.5&&d.skillIndex()<4)return;
        a.cast(k,d,o,b,f.normalize());
        Fields.cast(main,k,o,b,f.normalize(),max(.35,d.rHit()));
    }
    private void cast(String skill,SolMagicNet.NaturalVfxPayload d,Vec3 o,Vec3 b,Vec3 f){
        double r=max(.35,d.rHit()),life=max(1,d.durationTicks()),v=unit(t/life),rise=unit(t/6);
        Vec3 side=new Vec3(-f.z,0,f.x),p=o.lerp(b,v),axis=b.subtract(o).normalize();
        var mc=Minecraft.getInstance();
        boolean self=mc.player!=null&&mc.player.getId()==d.caster()&&mc.options.getCameraType().isFirstPerson();
        switch(skill){
            case "hoa_dan" -> {
                var head=SolLayers.firePoint(skill,o,b,t,v);
                stroke(head,head.subtract(axis.scale(1.5*rise)),UP.scale(.17),.106,skin);
                burst(b,6,.84,.5,(t-life)/6,core);
            }
            case "hoa_quyen" -> {
                for(int i=0;i<4;i++){
                    var at=o.lerp(b,unit((t-i)/6));
                    var base=u.floor(at,at);
                    petal(base,f.add(0,1.2,0),.85*(1-v),.18,.3);
                }
            }
            case "hoa_bo" -> {
                for(int j=0;j<6;j++){
                    Vec3 at=o.lerp(b,(j+.5)/6.);
                    stroke(at,at.add(f.scale(.65)).add(0,.52+.2*sin(t*.5+j),0),UP.scale(.32),.1,skin);
                }
            }
            case "hoa_cau" -> {
                var c=SolLayers.firePoint(skill,o,b,t,v);
                if(t<life)twist(c.add(0,-.52,0),.75,.42,1.2,1.4,t*.18,.14,skin);
                else burst(b,10,r,1.3,(t-life)/10,skin);
            }
            case "dien_cham" -> shard(p.subtract(axis.scale(.8)),p,.08,skin);
            case "loi_giang" -> {
                for(int j=0;j<3;j++)stroke(b,b.add(radial(2.094*j).scale(r*rise)),side.scale(.37),.058,edge);
            }
            case "thiem_bo" -> {
                for(int j=0;j<2;j++)stroke(o.add(0,.3+j*.4,0),b,side.scale((j-.5)*sin(t)),.072,skin);
            }
            case "lien_loi" -> {
                Vec3 last=o;
                for(int i=1;i<=7;i++){
                    var node=o.lerp(b,i/7.).add(side.scale(i==7?0:.32*sin(i*2.1+floor(t/3))));
                    stroke(last,node,Vec3.ZERO,.069,skin);
                    if(i==3||i==5)shard(node,node.add(side.scale(i==3?.58:-.52)).add(0,.31,0),.064,core);
                    last=node;
                }
            }
            case "thien_loi" -> {
                // Cloud-to-cloud discharge only. Ground strikes still follow server targets.
                for(int j=0;j<3;j++){
                    Vec3 ray=radial(.4+j*PI/2);
                    Vec3 z=b.add(0,18,0);
                    for(int i=1;i<=6;i++){
                        Vec3 tip=b.add(ray.scale(max(r,15)*.65*i/6.)).add(0,18+sin(i*3.7+floor(t/4))*1.32,0);
                        stroke(z,tip,Vec3.ZERO,.18,skin);z=tip;
                    }
                }
            }
            case "roi_trieu" -> stroke(p.subtract(axis.scale(1.6)),p,axis.cross(side).scale(.34),.12,core);
            case "hoi_luu" -> twist(b.add(0,.13,0),r,.18,-.09,1.65,-t*.16,.17,skin);
            case "mang_nuoc" -> {if(!self)twist(o.add(0,-.8,0),.46,.64,1.58,.83,t*.09,.071,skin);}
            case "trieu_dao" -> twist(b,.2,r*.8,6*rise,2,t*.31,.23,skin);
            case "song_rut" -> {
                for(int sign=-1;sign<=1;sign+=2){
                    var crest=o.add(side.scale(sign*26*(1-unit(t/72)))).add(0,11*rise,0);
                    if(t<72)stroke(crest.subtract(f.scale(8)),crest.add(f.scale(8)),UP.scale(2),.42,core);
                }
                burst(o,18,8,7,(t-72)/17,core);
            }
            case "muc_dem" -> twist(b,.15,r*rise,.08,.72,-t*.04,.35,core);
            case "bong_moi" -> {for(int j=0;j<3;j++)petal(b,radial(j*2.094),r*.75,.22,.08);}
            case "lan_bong" -> stroke(b.add(0,.11,0),b.subtract(f.scale(1.7)),side.scale(.26*sin(t*.16)),.29,core);
            case "doat_anh" -> {model("mieng_hut_bong",b,.62,f);stroke(o,b,UP.scale(-.28*(1-v)),.06,skin);}
            case "nhat_thuc" -> {
                if(u.fx.eye.distanceToSqr(b)>49)model("mieng_hut_bong",b,1.8*rise,f);
                for(int i=0;i<3;i++)twist(b.add(0,.18,0),r,1,-.14,.57,t*.027+i*2.094,.29,skin);
            }
            case "tia_som" -> stroke(o,o.lerp(b,unit(t/3)),Vec3.ZERO,.067,skin);
            case "tach_quang" -> shard(o,o.add(0,.45*rise,0),.23,skin);
            case "xuyen_quang" -> shard(o.lerp(b,unit(t/3)).subtract(axis.scale(1.8)),o.lerp(b,unit(t/3)),.16,skin);
            case "man_quang" -> {
                if(d.durationTicks()!=NaturalPowersServer.SWORD_LIFE)
                    stroke(b.subtract(side),b.add(side),UP.scale(1.5),.096,edge);
            }
            case "hoi_tu" -> {
                double h=(1-(t%max(1,life/6))/max(1,life/6))*11;
                u.band(b.add(0,h,0),r*.68,.13,0,0,skin,.6);
            }
            case "manh_suong" -> shard(p.subtract(axis.scale(.64)),p,.09,skin);
            case "han_phong" -> {
                for(int i=-1;i<=1;i++)stroke(o,b.add(side.scale(i*.72)),UP.scale(.23*sin(t*.4+i)),.085,skin);
            }
            case "truot_bang" -> {
                for(int i=-1;i<=1;i+=2)stroke(o.add(side.scale(.17*i)),o.subtract(f.scale(1.5)).add(side.scale(.28*i)),Vec3.ZERO,.045,skin);
            }
            case "bang_toai" -> {
                if(t<28)for(int i=0;i<4;i++)shard(b.add(radial(i*1.57).scale(.46)),b.add(radial(i*1.57).scale(.8)).add(0,1.9*unit(t/20),0),.13,skin);
                else burst(b,14,r,1.4,(t-28)/10,core);
            }
            case "dem_trang" -> {
                for(int i=0;i<5;i++){
                    var base=b.add(radial(i*2.4).scale(r*.81));
                    shard(base,base.add(0,(2+i%3)*unit((t-i)/11),0),.41,skin);
                }
            }
            case "luoi_gio" -> stroke(p.add(side),p.subtract(side),axis.scale(.45),.098,skin);
            case "doi_luong" -> {if(t<11)model("canh_gio_chan_3d",p,.95*rise,f);}
            case "phong_bo" -> {
                for(int i=-1;i<=1;i+=2)stroke(p,p.subtract(f.scale(2)).add(side.scale(i*.42)),UP.scale(-.34),.065,skin);
            }
            case "mat_xoay" -> twist(b,r*.84,r*.18,3,.93,-t*.24,.14,core);
            case "bao_cheo" -> {
                int beat=(int)min(5,v*6);
                twist(b,beat<2?r:.45,beat>=4?r:r*.36,beat<2?1:6,1.4,t*(beat<3?.22:-.2),.22,skin);
            }
            case "hat_gai" -> {
                if(d.durationTicks()==160)petal(b,side.add(0,1,0),.37*rise,.09,.16);
                else if(d.durationTicks()!=48)burst(b,7,1.28,.38,t/11,skin);
            }
            case "re_neo" -> {if(o.distanceToSqr(b)<256)stroke(o,o.lerp(b,rise),UP.scale(.23),.074,skin);}
            case "vo_go" -> {if(!self)petal(b.add(0,-.68,0),side.add(0,2,0),.52,.12,.08);}
            case "ghep_canh" -> {
                for(int i=0;i<5;i++){
                    var ray=radial(i*PI*.4);
                    petal(b.add(ray.scale(r)),ray.reverse().add(0,.55,0),r*.7*sin(v*PI),.23,1);
                }
            }
            case "thach_quyen" -> burst(o,6,min(3,r),.72,v,skin);
            case "tru_bazan" -> burst(b,9,r,.96,t/12,edge);
            case "bam_dat" -> {if(!self)twist(o,.55,.43,.94,.7,t*.07,.055,core);}
            case "doi_chan" -> {
                var at=o.lerp(b,unit(t/12));
                shard(at,at.add(0,1.4,0).add(f.scale(.43)),.37,skin);
            }
            case "dia_thanh" -> burst(b,13,r,1.24,t%15/15,core);
            case "dau_gio" -> model("kim_dong_ho_tia_3d",b.add(0,.24,0),min(2,r*.42),radial(-t*.21));
            case "tre_nhip" -> {for(int i=0;i<3;i++){var at=b.add(side.scale((i-1)*.15));shard(at,at.add(0,.31+.09*i,0),.034,edge);}}
            case "quay_ve" -> twist(b,.88,.37,1.47,-1,-t*.14,.074,edge);
            case "khoanh_ngung" -> {for(int i=0;i<3;i++)u.band(b.add(0,r*.46,0),r*.64,.065,i*1.04,min(8,t)*.16,edge,.68);}
            case "nhip_kep" -> {
                var clock=b.add(0,6,0);
                for(int i=0;i<2;i++)stroke(clock,clock.add(radial(t*(i==0?-.09:.03)).scale(3+i)),Vec3.ZERO,.11,i==0?edge:skin);
            }
            case "nhay_buoc" -> {portal(o,.65,skin);portal(b,.81,edge);}
            case "dot_kich_khe" -> {portal(b,.59,skin);burst(b,8,1.5,1,(t-16)/5,edge);}
            case "dau_neo" -> {for(int i=0;i<3;i++)petal(b,radial(i*2.094),.7,.13,.13);}
            case "anh_tra" -> stroke(o,p,side.scale(sin(v*PI)),.13,skin);
            case "tam_diem_lien_tram" -> {
                if(t<7)stroke(o,b,side.scale(.21),.14,edge);
                else for(int i=0;i<3;i++)shard(b.add(radial(i*2.094).scale(.53)),b.add(0,1.24,0),.08,skin);
            }
            case "du_than" -> burst(o,5,1.2,.71,t/6,skin);
            case "song_kich" -> stroke(o,p,UP.scale(.2),.11,skin);
            case "gia_the" -> {portal(o,.63,skin);burst(o,7,1.75,.9,t/9,edge);}
            case "tam_anh" -> {for(int i=0;i<3;i++)portal(b.add(radial(2.094*i).scale(2)),.4,skin);}
            case "bach_anh" -> twist(b,2.4,.85,4*rise,1,t*.13,.19,skin);
            case "xa_to" -> stroke(o,p,UP.scale(-.048),.024,core);
            case "keo_chi" -> {if(t>5)shard(b,b.subtract(axis.scale(.41)),.098,skin);}
            case "luoi_to" -> stroke(o,b,Vec3.ZERO,.035,core);
            case "dan_cheo" -> {if(t>=12&&t<23)model("cum_to_dan_cheo_3d",b,.61,f);}
            case "thien_la" -> {
                double size=SupernaturalPowersServer.silkRadius(d.rHit(),(float)t);
                double h=SupernaturalPowersServer.silkHeight(size,(float)t);
                for(int i=0;i<6;i++){
                    double k=(t*.037+i/6.)%1*PI*.5;
                    Vec3 ray=radial(i*PI/3);
                    Vec3 at=b.add(ray.scale(size*cos(k))).add(0,h*sin(k),0);
                    u.streak(at,at.add(ray.scale(.33*sin(k))).add(0,-.36*cos(k),0),.073,core);
                }
            }
            case "goi_linh" -> twist(b,.75,.46,1.4,.68,t*.13,.08,skin);
            case "giu_chot" -> {if(!self)stroke(o,b,side.scale(.27*sin(t)),.13,skin);}
            case "che_chu" -> twist(b,r*.8,r*.78,.55,.41,t*.083,.106,core);
            case "hoan_linh" -> stroke(o.add(0,2,0),p,UP.scale(1.44),.17,skin);
            case "hop_linh" -> armor(o,side);
            case "truy_dau" -> {for(int j=-1;j<=1;j+=2)shard(b.add(side.scale(j*.23)).add(0,.7,0),b,.075,skin);}
            case "vo_suon" -> claws(o,p,side,.13);
            case "xe_moi" -> claws(o,p,side,.26);
            case "lang_hoa" -> {for(int j=-1;j<=1;j+=2)petal(o.add(0,1.56,0),side.scale(j).add(0,1,0),.58,.18,.22);}
            case "thon_nhat" -> jaws(o.add(0,1.3,0),side,2*rise);
            case "vuot_nang" -> stroke(p.subtract(side),p.add(side),f.scale(.74),.2,skin);
            case "uy_gam" -> mane(o.add(0,1.35,0),side,.96*rise);
            case "ap_dao" -> burst(o,10,r,.5,t/12,skin);
            case "su_hoa" -> mane(o.add(0,1.65,0),side,1.4*sin(PI*v));
            case "kim_su_chan_the" -> {mane(o.add(0,1.9,0),side,2.36*rise);double dt=t>=32?t-32:t>=20?t-20:t-12;burst(o,13,r,1.3,dt/10,core);}
            case "mat_san" -> stroke(p,p.subtract(axis.scale(1.13)),UP.scale(.08),.055,core);
            case "don_gio" -> {for(int j=-1;j<=1;j+=2)petal(o,side.scale(j).subtract(f),1.8,.17,.46);}
            case "bo_xuong" -> stroke(o,p,UP.scale(1.06),.143,skin);
            case "ung_hoa" -> wings(o.add(0,1.33,0),side,rise);
        }
    }
    void armor(Vec3 c,Vec3 side){
        for(int i=-1;i<=1;i+=2)petal(c.add(0,1.4,0),side.scale(i).add(0,.32,0),.8,.23,.28);
    }
    void claws(Vec3 a,Vec3 b,Vec3 side,double w){
        for(int j=-1;j<=1;j++)stroke(a.add(0,j*w,0),b.add(0,j*w,0),side.scale(.55+j*.08),.064,skin);
    }
    void jaws(Vec3 p,Vec3 side,double r){
        for(int i=-3;i<=3;i++){
            var base=p.add(side.scale(i*r*.24)).add(0,r*(1-.036*i*i),0);
            shard(base,base.add(0,-r*(abs(i)==2?.75:.36),0),.073*r,skin);
        }
    }
    void mane(Vec3 p,Vec3 side,double r){
        for(int i=0;i<15;i++){
            double k=i*PI*2/15+t*.015;
            Vec3 d=side.scale(cos(k)).add(0,sin(k),0);
            shard(p.add(d.scale(r*.5)),p.add(d.scale(r*(1+.16*(i%2)))),r*.16,skin);
        }
    }
    void wings(Vec3 p,Vec3 side,double r){
        for(int j=-1;j<=1;j+=2)for(int i=0;i<9;i++){
            double y=i<5?2.7-i*.36:-.35-(i-5)*.25;
            Vec3 tip=p.add(side.scale(j*r*(3.4-i*.19))).add(0,y*r,0);
            shard(p.add(side.scale(.24*j)),tip,.24*r,skin);
        }
    }
    void portal(Vec3 c,double r,int rgb){
        u.band(c.add(0,r,0),r,.086,PI*.5,t*.027,rgb,.81);
    }
    static void gravity(MagicScene s,SolMagicNet.GravityVfxPayload d,Vec3 c,float pt){
        var lvl=Minecraft.getInstance().level;
        if(lvl==null)return;
        var owner=lvl.getEntity(d.castId());
        if(d.skillIndex()==3){if(owner==null)return;c=owner.getPosition(pt);}
        var u=Ultra.open(s,c,d.rHit()+4,-1);
        if(u==null)return;
        var a=new MasterFx(u,"trong_luc");
        double r=d.rHit(),t=u.t;
        var flow=new ElementFlow(a);
        if(d.skillIndex()==1||d.skillIndex()==4){
            boolean pull=d.skillIndex()==1||t>=40;
            double h=pull?3.72:5.12;
            for(int i=0;i<4;i++){
                Vec3 at=c.add(radial(i*PI*.5+t*.055).scale(.69*r));
                Vec3 sky=at.add(0,h,0);
                flow.fold(pull?sky:at,pull?at:sky,radial(i*PI*.5+.72).scale(.61),.21,2.61,flow.tail);
            }
        }else if(d.skillIndex()==3)flow.jet(c,UP,.34,3);
        switch(d.skillIndex()){
            case 1 -> {a.flashField(c,r,(t-4)/12);a.fault(c,r*.88,t/21,6);for(int i=0;i<4;i++)a.twist(c.add(0,2.6,0),r*.8,r*.8,-2.52,.14,i*PI*.5+t*.034,.09,a.skin);}
            case 3 -> {a.twist(c.add(0,-.72,0),.92,.38,.74,1.13,t*.13,.08,a.edge);a.wavelet(c.add(0,-.46,0),.63,.38,.55);}
            case 4 -> {
                double y=t<40?6*sin(PI*unit(t/40)):0;
                if(t<40)a.spiral(c.add(0,y,0),r,-y,.032,17);else a.flashField(c,r,(t-40)/12);
                if(t<40)u.band(c.add(0,y,0),r*.71,.18,.2,t*.2,a.edge,.72);
                else a.burst(c,12,r,1,(t-40)/12,a.skin);
            }
        }
    }
    static void cut(MagicScene s,SolMagicNet.CutVfxPayload d){
        var c=new Vec3(d.ox(),d.oy(),d.oz());
        var f=new Vec3(d.fx(),d.fy(),d.fz()).normalize();
        var side=new Vec3(d.rx(),d.ry(),d.rz()).normalize();
        var u=Ultra.open(s,c,d.range()+d.visualWidth(),-1);
        if(u==null)return;
        var a=new MasterFx(u,"cat_khong_gian");
        double v=unit(u.t/max(1,d.durationTicks()));
        Vec3 p=c.add(f.scale(d.range()*v));
        var flow=new ElementFlow(a);
        if(d.skillIndex()==1){
            var span=side.scale(.5*d.visualWidth());
            flow.fold(c.subtract(span),c.add(span.scale(2*unit(u.t/2)-1)),f.scale(-.073),.16,-.8,flow.tail);
        }else if(d.skillIndex()==2){
            flow.fold(p,p.add(0,3,0),f.scale(.16),.15,1.4,flow.tail);
        }else if(d.skillIndex()==3){
            for(int j=-1;j<=1;j+=2)flow.fold(p,p.add(side.scale(d.visualWidth()*.48*j)),UP.scale(.24),.12,j*.71,flow.tail);
        }
        switch(d.skillIndex()){
            case 1 -> {
                var head=c.add(side.scale(d.visualWidth()*(unit(u.t/2)-.5)));
                var start=c.subtract(side.scale(d.visualWidth()*.5));
                a.stroke(start,head,f.scale(-.08),.094,a.skin);
                a.wake(start,head,side,.21,1,5-u.t);
                a.model("luoi_cat_cong_3d",head.add(0,-.4,0),.36*(1-v),side);
            }
            case 2 -> {
                a.crescent(p.subtract(f.scale(.9)),f,1.56,145,86,.23,.22+.61*v);
                a.model("tuong_rach_doc_3d",p.add(0,-.62,0),.28*(1-v),f);
                a.burst(p,6,1.45,.36,v,a.skin);
            }
            case 3 -> {a.crescent(p,f,2.11,148,21,.31,.16+.69*v);for(int j=-1;j<=1;j+=2)a.stroke(p,p.add(side.scale(j*d.visualWidth()*.48)).subtract(f.scale(.54)),UP.scale(.19),.11,a.edge);}
            case 4 -> { /* Per-drop shards use the payload in CutSpaceRenderer. */ }
        }
    }
    static void special(MagicScene s,SolMagicNet.V3VfxPayload m,Vec3 o,Vec3 b,float pt){
        var spec=SolMagicRegistry.power(m.powerId());
        if(spec==null||!spec.awakeningPool()||m.skillIndex()<0||m.skillIndex()>=5)return;
        var u=Ultra.open(s,o,m.rVis()+o.distanceTo(b)+3,m.caster());
        if(u==null)return;
        var a=new MasterFx(u,spec.slug());
        var lvl=Minecraft.getInstance().level;
        var e=lvl==null?null:lvl.getEntity(m.caster());
        Vec3 f=b.subtract(o).normalize();
        if(f.lengthSqr()<.01)f=e==null?radial(0):e.getViewVector(pt);
        Vec3 side=f.cross(UP).normalize(),feet=e==null?o:e.getPosition(pt);
        double v=unit(u.t/max(1,m.durationTicks())),r=max(.4,m.rHit()),scale=e==null?1:e.getBbHeight()/1.8;
        String key=spec.skills().get(m.skillIndex()).slug();
        a.special(key,m,o,b,f,feet,scale);
        switch(key){
            case "cu_hoa" -> a.burst(feet,9,2*scale,.56,v,a.skin);
            case "chup_troi" -> {
                if(m.extra().equals("throw"))a.stroke(o,o.lerp(b,v),UP.scale(.5),.14,a.skin);
                else a.burst(o,8,r,.41,u.t/8,a.core);
            }
            case "luan_thanh" -> {for(int j=-1;j<=1;j+=2)a.stroke(feet.add(0,scale,0),feet.add(side.scale(j*scale)).subtract(f.scale(2*scale)),UP.scale(.37),.14,a.skin);}
            case "phong_dai_binh_khi" -> {
                if(m.extra().equals("wave"))for(int j=-1;j<=1;j+=2)
                    a.stroke(o.add(side.scale(.32*j)),o.lerp(b,unit(v*3)).add(side.scale(r*.5*j)),UP.scale(.48),.19,a.core);
            }
            case "dai_hinh" -> a.twist(feet,1.3*scale,.8*scale,1.8*scale,.65,u.t*.17,.18,a.skin);
            case "dan_hach" -> a.shard(o.lerp(b,v).subtract(f.scale(1.7)),o.lerp(b,v),.13,a.skin);
            case "vo_kim" -> a.twist(o.add(0,.8,0),min(6,r),.36,-.64,1.35,-u.t*.15,.09,a.skin);
            case "thoat_ap" -> {
                if(m.extra().equals("vent"))for(int j=0;j<3;j++)u.wave(o,r,u.t-j*3,a.skin);
                else if(e!=Minecraft.getInstance().player||!Minecraft.getInstance().options.getCameraType().isFirstPerson())
                    u.shell(feet.add(0,1,0),.8,1.18,a.edge,a.skin,.16);
                else u.band(feet.add(0,.33,0),.86,.067,0,0,a.skin,.37);
            }
            case "quang_xa" -> {if(u.t<18)a.model("quang_xa_3d",o.add(0,.06,0),1.32,f.multiply(1,0,1));}
            case "tam_bao" -> {
                if(m.phase()==0)u.shell(o.add(0,1.8,0),1.8*(1-v),2*(1-v),a.skin,a.core,.4);
                if(m.phase()==2){
                    double dt=u.t;
                    double expand=1-pow(1-unit(dt/18),3);
                    if(dt<24)u.shell(o,r*expand,r*.67*expand,a.edge,a.skin,.52*(1-dt/24));
                    for(int j=0;j<3;j++)u.wave(o,r,dt-4*j,j==1?a.core:a.skin);
                }
            }
            case "khai_kiem" -> a.shard(o,o.add(0,m.extra().equals("summon_great")?2.7:1.54,0),.087,a.skin);
            case "phi_kiem" -> {
                if(m.extra().equals("sword_ride"))a.stroke(feet,feet.subtract(f.scale(2)),UP.scale(-.14),.1,a.skin);
                else a.twist(feet,.48,.43,1.53,1.34,u.t*.08,.05,a.core);
            }
            case "buoc_theo_luoi" -> a.stroke(o,o.lerp(b,unit(v*3)),m.extra().startsWith("great")?UP.scale(.8):side.scale(.32),.13,a.skin);
            case "kiem_do" -> {
                if(m.extra().equals("heart_slash"))a.stroke(o,b,Vec3.ZERO,.15,a.edge);
                if(m.extra().equals("great_wave"))a.stroke(b.subtract(side.scale(r)),b.add(side.scale(r)),f,.22,a.skin);
            }
            case "kiem_tran" -> {
                if(m.extra().equals("giant_impact"))a.burst(o,17,r,1.3,u.t/15,a.skin);
                if(m.extra().equals("descent"))a.stroke(o.add(0,24*(1-v*v*v),0),o.add(0,28,0),Vec3.ZERO,.22,a.core);
                Fields.cast(new MasterFx(u,m.powerId().substring(4)),"kiem_tran",o,b,f,r);
            }
        }
    }
    private record Pop(Vec3 pos,float size,long tick){}
    private static final ArrayDeque<Pop> pops=new ArrayDeque<>();
    static void katsu(Vec3 at,float scale){
        var lvl=Minecraft.getInstance().level;
        if(lvl==null)return;
        if(pops.size()>=8)pops.removeFirst();
        pops.add(new Pop(at,scale,lvl.getGameTime()));
    }
    static void reset(){pops.clear();hitAt=healAt=manaAt=-100;lastHP=lastMP=0;}
    static long hitAt=-100,healAt=-100,manaAt=-100;
    static float lastHP,lastMP;
    static void tick(Minecraft mc){
        float hp=mc.player.getHealth(),mp=SolMagicClientState.mana();
        if(lastHP>0&&hp>lastHP)healAt=mc.player.tickCount;
        if(lastMP>0&&mp>lastMP)manaAt=mc.player.tickCount;
        lastHP=hp;lastMP=mp;
        while(!pops.isEmpty()&&mc.level.getGameTime()-pops.peek().tick>=11)pops.removeFirst();
    }
    static void extras(MagicScene scene,float pt){
        var mc=Minecraft.getInstance();
        for(var pop:pops){
            float t=mc.level.getGameTime()-pop.tick+pt;
            var u=Ultra.open(new MagicScene(scene.ps(),scene.buf(),unit((11-t)/5),t,11),pop.pos,4,-1);
            if(u!=null)u.mesh("loi_no_deidara",pop.pos.add(0,pop.size,0),min(3,pop.size)*unit(t/3),t*6,0,"impact",t);
        }
        var spec=SolMagicClientState.currentPower();
        if(spec!=null&&SpellMotion.awakening(mc.player.getId())==null&&!FateRerollClientFx.spinning())
            passive(scene,spec,mc.player.getPosition(pt),pt,false);
    }
    // Ambient tells only. Do not infer server-only proc counts or display extra hits.
    static void passive(MagicScene scene,SolMagicRegistry.PowerSpec spec,Vec3 feet,float pt,boolean preview){
        var mc=Minecraft.getInstance();var p=mc.player;
        if(!spec.awakeningPool()||mc.options.particles().get()!=net.minecraft.client.ParticleStatus.ALL||SpellMotion.quality()==0||p.isInvisible()||p.isSpectator()||!p.isAlive())return;
        double age=preview?2.4:Math.floorMod(p.tickCount,44)+pt;
        if(!preview){
            double event=p.tickCount+pt-Math.max(hitAt,Math.max(healAt,manaAt));
            if(event<6)age=event;
        }
        if(age>=6)return;
        float strength=.40f*(float)sin(PI*age/6);
        var u=Ultra.open(new MagicScene(scene.ps(),scene.buf(),strength,(float)age,6),feet,2,p.getId());
        if(u==null||u.q==0)return;
        u.micro=true;
        var a=new Accents(u,spec.slug());
        double t=p.tickCount+pt,phase=t*.11;
        Vec3 f=Vec3.directionFromRotation(0,p.yBodyRot),side=f.cross(UP);
        Vec3 heel=feet.add(0,.16,0),back=feet.subtract(f.scale(.22)).add(side.scale(.52)).add(0,1.27,0);
        boolean hit=t-hitAt<8,run=p.getDeltaMovement().horizontalDistance()>.09;
        // A moving glint only accompanies an active cue, so idle states stay empty.
        int before=Ultra.quads;
        switch(spec.slug()){
            case "hoa" -> {if(preview||hit)a.petal(back,UP.add(side.scale(.35)),.32,.06,.05);}
            case "loi" -> {if(preview||run||hit)a.stroke(back,back.add(side.scale(.41)),UP.scale(.13*sin(phase*5)),.027,a.skin);}
            case "thuy" -> {if(preview||p.isInWater())a.twist(back,.21,.08,.48,.6,phase,.042,a.core);}
            case "bong_toi" -> {if(preview||mc.level.getMaxLocalRawBrightness(p.blockPosition())<8)a.twist(heel,.49,.14,-.07,.83,phase,.077,a.core);}
            case "anh_sang" -> {if(preview||p.getAbsorptionAmount()>0)a.shard(back,back.add(.16,.24,0),.085,a.skin);}
            case "bang" -> {if(preview||hit)a.shard(back,back.add(0,-.38,0),.069,a.skin);}
            case "gio" -> {if(preview||run)a.stroke(heel,heel.subtract(f.scale(.66)),UP.scale(.125),.04,a.skin);}
            case "moc" -> {if(preview||t-healAt<14)a.petal(back,side.add(0,1,0),.24,.077,.14);}
            case "thach" -> {if(preview||p.onGround())a.shard(heel,heel.add(side.scale(.31)),.053,a.skin);}
            case "cat_khong_gian" -> {if(preview||hit)a.stroke(back,back.add(side.scale(.42)).add(0,.18,0),Vec3.ZERO,.029,a.skin);}
            case "trong_luc" -> {if(preview||p.onGround())u.band(heel,.38,.03,.22,phase,a.skin,.51);}
            case "khe_gio" -> {if(preview||hit)a.stroke(back,back.add(radial(-phase*3).scale(.33)),Vec3.ZERO,.05,a.edge);}
            case "dich_chuyen" -> {if(preview||run)a.portal(heel.subtract(f.scale(.28)),.124,a.edge);}
            case "phan_than" -> {if(preview||t-manaAt<6)a.stroke(back.add(side.scale(.37)),back,UP.scale(.13),.05,a.skin);}
            case "to_tuyen" -> {if(preview||hit)a.stroke(back.add(0,.35,0),back.add(0,-.21,0),side.scale(.14),.029,a.core);}
            case "ho_linh" -> {if(preview||p.getAbsorptionAmount()>0)a.petal(back,side.add(0,.32,0),.33,.1,.14);}
            case "fenrir" -> {if(preview||p.isSprinting())a.claws(heel,heel.subtract(f.scale(.55)),side.scale(.2),.05);}
            case "nemea" -> {if(preview||p.getAbsorptionAmount()>0)a.mane(back,side,.23);}
            case "roc" -> {if(preview||p.getDeltaMovement().y<-.11)a.petal(back,side.add(0,-1,0),.36,.08,.06);}
            case "cu_the" -> {if(preview||p.getScale()>1.1&&p.swinging)a.burst(heel,6,.7,.18,phase%1,a.skin);}
            case "hat_nhan" -> {if(preview||hit)a.twist(back,.18,.08,.41,1.23,phase,.035,a.skin);}
            case "kiem_linh" -> {if(preview||p.swinging)a.shard(back,back.add(0,.52,0),.044,a.core);}
        }
        if(Ultra.quads>before){
            var p0=switch(spec.slug()){
                case "trong_luc","thach","fenrir","gio","cu_the","bong_toi","dich_chuyen"->heel;
                default -> back;
            };
            // One brief travelling edge on the existing passive, no orbit at eye level.
            Vec3 drift=side.scale(.32*(age/6-.5)).add(0,.21*age/6,0);
            switch(spec.slug()){
                case "loi","kiem_linh","cat_khong_gian","to_tuyen" -> a.stroke(p0.add(side.scale(-.15)),p0.add(side.scale(.22)).add(0,.17,0),UP.scale(.06),.043,a.core);
                case "moc","thuy","ho_linh","roc","gio" -> a.petal(p0,side.add(0,.5,0),.22,.071,.13);
                case "thach","bang","nemea","fenrir","cu_the" -> a.shard(p0,p0.add(side.scale(.17)).add(0,.14,0),.082,a.skin);
                default -> a.shard(p0.add(0,-.061,0),p0.add(0,.17,0),.061,a.core);
            }
            if(!spec.slug().equals("cu_the"))u.streak(p0.add(drift),p0.add(drift.scale(.48)).add(0,-.11,0),.036,a.core);
        }
    }
}
