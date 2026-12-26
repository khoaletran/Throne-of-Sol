package sol.magic;

import java.util.ArrayList;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import static sol.magic.MagicScene.*;
import static sol.magic.FxOptions.Layer.*;

/** Additional visual detail only. Coordinates always come from an existing cast or its renderer. */
final class SkillLayers {
    private static int remaining;
    static void beginFrame(){remaining=switch(SpellMotion.quality()){case 0->1100;case 2->5400;default->2900;};}
    private static final double TAU=2*Math.PI;
    private final SolLayers fx;
    private final int detail,trail,particles,glow,echo,color;
    private final double t,alpha;
    private final ArrayList<Vec3> path=new ArrayList<>(33);
    private SkillLayers(MagicScene s,int level,int rgb){
        fx=new SolLayers(s.buf(),s.ps().last().pose());
        t=s.age(); alpha=s.alpha()*(SpellMotion.reduced()?.42:.9);
        detail=level;
        trail=FxOptions.detail(TRAIL,level);particles=FxOptions.detail(SPARK,level);
        glow=FxOptions.detail(GLOW,level);echo=FxOptions.detail(ECHO,level);
        color=rgb;
    }
    static SkillLayers open(MagicScene s,int id,int rgb,Vec3 at){
        if(remaining<12||s.alpha()<.02||TRAIL.value==0&&GLOW.value==0&&SPARK.value==0&&ECHO.value==0)return null;
        var mc=Minecraft.getInstance();
        double dist=mc.gameRenderer.getMainCamera().getPosition().distanceToSqr(at);
        if(dist>96*96)return null;
        int q=FxOptions.source(id);
        if(dist>48*48||SpellMotion.reduced())q=Math.min(q,1);
        if(dist>72*72||remaining<320)q=0;
        return new SkillLayers(s,q,rgb);
    }
    private void line(double w,int rgb,double opacity,boolean taper){
        if(trail==0||remaining<path.size()||path.size()<2)return;
        remaining-=path.size();
        fx.strip(path,w,rgb,alpha*opacity,taper);
        if(glow==3&&remaining>=path.size()){
            remaining-=path.size();
            fx.strip(path,w*.26,0xfffadb,alpha*opacity*.76,taper);
        }
    }
    private void star(Vec3 a,double size,int rgb,double opacity){
        if(glow==0||remaining<1||fx.eye.distanceToSqr(a)<size*size*2)return;
        remaining--;
        fx.disk(a,size,t*.06,4,rgb,alpha*opacity*glow/3);
    }
    private void spray(Vec3 center,double radius,double height,int rgb,double speed){
        if(particles==0||remaining<5)return;
        int count=particles==1?3:particles==2?7:14;
        for(int i=0;i<count&&remaining>0;i++){
            double k=t*speed+i*.618034,q=k-Math.floor(k);
            Vec3 p=center.add(radial(i*2.4+t*.035).scale(radius*(.27+.73*q))).add(0,height*q,0);
            if(fx.eye.distanceToSqr(p)<1.2)continue;
            remaining--;
            fx.disk(p,Math.clamp(radius*.047,.065,.25),i+t*.13,6,rgb,alpha*Math.sin(q*Math.PI));
        }
    }
    // Open spirals allow inward currents and vertical updrafts without moving a ground anchor.
    private void arc(Vec3 c,double start,double end,double dy,double angle,double sweep,int rgb,double width){
        if(trail==0||remaining<9)return;
        int n=trail==1?8:trail==2?14:24;
        path.clear();
        for(int i=0;i<=n;i++){
            double q=i/(double)n;
            path.add(c.add(radial(angle+sweep*q).scale(start+(end-start)*q)).add(0,dy*q,0));
        }
        line(width,rgb,.86,Math.abs(sweep)<TAU-.01||start!=end||dy!=0);
    }
    private void ring(Vec3 c,double r,int rgb){
        if(r>.035)arc(c.add(0,.09,0),r,r,0,0,TAU,rgb,Math.clamp(r*.032,.04,.32));
    }
    private void funnel(Vec3 c,double r,double h,boolean inward){
        int n=trail==3?3:trail;
        for(int i=0;i<n;i++)arc(c.add(0,.12,0),inward?r:r*.22,inward?r*.14:r,h,t*.12+i*TAU/n,5.9,color,Math.clamp(r*.047,.07,.33));
        spray(c,r*.75,h==0?.55:h,color,.044);
    }
    private void ray(Vec3 a,Vec3 b,double radius,int rgb,double twist){
        if(trail==0||a.distanceToSqr(b)<.001)return;
        Vec3 z=b.subtract(a).normalize(),x=z.cross(Math.abs(z.y)>.97?new Vec3(1,0,0):UP).normalize(),y=z.cross(x);
        int n=trail==1?6:trail==2?11:18;
        for(int j=0;j<(echo==3?2:1);j++){
            path.clear();
            for(int i=0;i<=n;i++){
                double q=i/(double)n,f=Math.sin(q*Math.PI)*radius,a0=t*.23+twist*q+j*Math.PI;
                path.add(a.lerp(b,q).add(x.scale(Math.cos(a0)*f)).add(y.scale(Math.sin(a0)*f)));
            }
            line(Math.clamp(radius*.24,.036,.36),rgb,.92,true);
        }
    }
    private void wake(Vec3 a,Vec3 p,double size){
        Vec3 back=a.subtract(p);
        double len=Math.min(back.length(),size*5);
        ray(p.add(back.normalize().scale(len)),p,size*.47,color,5);
        star(p,size*1.32,color,.64);
        if(echo>=2)for(int j=1;j<=echo;j++)star(p.add(back.normalize().scale(len*j*.21)),size/(1+j*.4),color,.5/j);
        spray(p,size,.62*size,color,.09);
    }
    private void impact(Vec3 p,double r,double f){
        ring(p,r*f,color);
        if(echo>=2)ring(p,r*Math.max(0,f-.18),color);
        if(f<1)spray(p,r*f,r*.23,color,.064);
    }
    private void bolt(Vec3 a,Vec3 b){
        if(trail==0)return;
        Vec3 dir=b.subtract(a);
        double scale=Math.min(1.25,dir.length()*.1);
        path.clear();
        for(int i=0;i<=12;i++){
            double q=i/12.,seed=i*17+Math.floor(t/3)*.72;
            path.add(a.lerp(b,q).add(radial(seed).scale(scale*Math.sin(q*Math.PI)*Math.sin(seed*7))));
        }
        line(.11,0x8fccff,.94,true);
        if(detail>0)for(int i=0;i<detail;i++){
            Vec3 tap=a.lerp(b,.36+i*.26);
            ray(tap,tap.add(radial(t*.12+i*3).scale(scale*1.8)).add(dir.scale(.16)),.34,0xc3eeff,12);
        }
        star(b,.87,0xaceaff,.9);
    }
    private void portal(Vec3 at,double r,double sign){
        if(trail==0)return;
        Vec3 side=fx.eye.subtract(at).cross(UP).normalize();
        if(side.lengthSqr()<.1)side=new Vec3(1,0,0);
        path.clear();
        for(int i=0;i<=22;i++){
            double a=t*.15*sign+i*.26;
            path.add(at.add(side.scale(Math.cos(a)*r*.64)).add(0,1+r*Math.sin(a),0));
        }
        line(.107,color,.89,true);
        spray(at,r,2,color,.057);
    }
    private void clock(Vec3 p,double r,double angle){
        Vec3 x=fx.eye.subtract(p).cross(UP).normalize();
        if(x.lengthSqr()<.01)x=new Vec3(1,0,0);
        for(int i=0;i<12;i++){
            double a=i*TAU/12;
            Vec3 tip=p.add(x.scale(r*Math.sin(a))).add(0,r*Math.cos(a),0);
            star(tip,(i%3==0?.16:.084)*r,0xffd970,.83);
        }
        Vec3 needle=x.scale(r*Math.sin(angle)).add(0,r*Math.cos(angle),0);
        path.clear();path.add(p);path.add(p.add(needle));line(.042*r,0xffea99,.9,false);
    }
    void sun(Vec3 c,double radius){
        star(c,2*radius,0xff7119,.73);
        for(int j=0;j<trail&&j<2;j++){
            path.clear();
            int n=detail==2?28:16;
            for(int i=0;i<=n;i++){
                double a=(j==0?1:-1)*t*.084+j*Math.PI+5.38*i/n;
                path.add(c.add(radial(a).scale(radius*(1.04+j*.14))).add(0,radius*.48*Math.sin(a)*(j==0?1:-1),0));
            }
            line(radius*.13,j==0?0xff590d:0xffaa18,.9,true);
        }
        spray(c.add(0,-radius*.48,0),radius*1.45,radius*1.65,0xffb426,.042);
    }
    void natural(String k,SolMagicNet.NaturalVfxPayload d,Vec3 a,Vec3 b,Vec3 side){
        double life=Math.max(1,d.durationTicks()),u=unit(t/life),rise=unit(t/8),r=Math.clamp(d.rHit(),.6,30);
        Vec3 p=a.lerp(b,u);
        switch(k){
            case "hoa_dan","hoa_cau","nhat_viem"->{
                boolean sun=k.equals("nhat_viem");
                double hit=sun?56:life,size=k.equals("hoa_dan")?.36:d.rVis()*.5;
                if(t<hit){
                    Vec3 head=SolLayers.firePoint(k,a,b,t,u);
                    if(sun)size=sunRadius(d.caster(),head,size);
                    if(sun||k.equals("hoa_cau"))sun(head,size);
                    if(!sun||t>16)wake(a,head,size*.87);
                }else{
                    double dt=t-hit;
                    if(dt<12||sun)impact(b,r,(dt%12)/12);
                    spray(b,Math.min(6,r),3,0xff9b20,.067);
                }
            }
            case "hoa_quyen"->{ray(a,p,.72,0xff8b12,4);spray(p,.97,.53,0xffbe37,.12);}
            case "hoa_bo"->{for(int i=1;i<=4;i++)spray(a.lerp(b,i*.2),.34,1.25,0xff7114,.043);}
            case "dien_cham","lien_loi","thiem_bo"->bolt(a,b);
            case "loi_giang"->{bolt(b.add(0,16,0),b);impact(b,r,rise);}
            case "thien_loi"->arc(b.add(0,18,0),r*.9,r*.4,1,-t*.06,-5,0x869dfd,.5);
            case "roi_trieu"->{ray(a,b,.62,0x32bbff,4);spray(p,.88,.64,0xb5faff,.074);}
            case "hoi_luu","bong_moi","keo_tam"->funnel(b,r,0,true);
            case "trieu_dao"->funnel(b,r,7*rise,false);
            case "mang_nuoc","vo_go","hop_linh"->{
                if(fx.eye.distanceToSqr(a)>1.7)arc(a.add(0,-.72,0),.68,.72,1.42,t*.12,5.5,color,.06);
            }
            case "song_rut"->{
                if(t<72)for(int sign:new int[]{-1,1}){
                    Vec3 crest=a.add(side.scale(sign*26*(1-t/72))).add(0,13*rise,0);
                    spray(crest,7,2,0xbef8ff,.074);
                }else impact(a,16,unit((t-72)/18));
            }
            case "muc_dem","lan_bong"->arc(b.add(0,.09,0),.12,k.equals("lan_bong")?.64:r,0,-t*.22,5.8,0x8956c9,.12);
            case "doat_anh"->funnel(b,1.5,2.25,true);
            case "nhat_thuc"->{funnel(b,r,0,true);if(detail==2)arc(b.add(0,11,0),5,5,0,t*.06,6.1,0xb175fd,.29);}
            case "tia_som","xuyen_quang","tach_quang","luoi_to"->{
                ray(a,b,k.equals("xuyen_quang")?.48:.14,k.equals("tach_quang")?0xffb8e3:color,8);
                star(b,.64,color,.92);
            }
            case "man_quang"->{if(d.durationTicks()!=NaturalPowersServer.SWORD_LIFE)spray(b,2.4,4.5,0xffeb84,-.05);}
            case "hoi_tu"->{if(t>=6&&t<42)star(b.add(0,1,0),3.6,0xffed8b,1-((t-6)%6)/6);}
            case "manh_suong","hat_gai","mat_san","luoi_gio","xa_to","thach_quyen"->{
                if(t<life)wake(a,p,k.equals("luoi_gio")?1.05:.55);
                else if(k.equals("hat_gai"))spray(b,.73,.9,0xb2ff6d,.04);
            }
            case "han_phong"->ray(a,b,1.1,0xbbf8ff,9);
            case "truot_bang","phong_bo","don_gio"->{
                for(int sign:new int[]{-1,1})arc(a,.38,1.18,k.equals("truot_bang")?.2:1.72,t*.25+sign*1.57,3.5,color,.094);
            }
            case "bang_toai"->{if(t<28)arc(b,1,.5,2.3,-t*.06,7,color,.09);else spray(b,2,1.3,color,.093);}
            case "dem_trang","dia_thanh","rung_thuc"->{
                double height=k.equals("dem_trang")?5:k.equals("rung_thuc")?3:1;
                for(int j=0;j<=detail;j++)arc(b.add(0,.15,0),r*.68,r*.96,height,j*TAU/(detail+1)+t*.028,2.4,color,.25);
                spray(b,r,height,color,.019);
            }
            case "doi_luong"->arc(p,.25,2.5,.64,t*.21,4.2,color,.18);
            case "mat_xoay"->funnel(b,r,8,false);
            case "bao_cheo"->{funnel(b,r,4,false);arc(b.add(0,4,0),r,r*.75,-3,-t*.12,-5.9,color,.25);}
            case "re_neo","tru_bazan"->funnel(b,1.44,3.4*rise,true);
            case "ghep_canh"->{ray(a,p,.6,color,3);spray(p,1.36,.74,color,.072);}
            case "bam_dat"->arc(a,.65,.8,.12,t*.08,5.5,color,.065);
            case "doi_chan"->{for(int i=0;i<3;i++)if(t>i*5&&t<i*5+10)ring(b,r*(t-i*5)/10,color);}
            case "dau_gio","tre_nhip"->clock(b,r*.72,k.equals("dau_gio")?u*TAU:-u*TAU);
            case "dau_neo","quay_ve"->{if(life>16)arc(b.add(0,.13,0),1,1,0,0,TAU*(1-u),color,.08);else{portal(a,1,-1);portal(b,1,1);}}
            case "khoanh_ngung"->{clock(b.add(0,2.5,0),r*.6,0);if(t>life-8)spray(b,r,4,color,.071);}
            case "nhip_kep"->clock(b.add(0,18,0),12,-t*.07);
            case "nhay_buoc","gia_the","dot_kich_khe"->{portal(a,1.1,-1);portal(b,1.1,1);if(k.equals("dot_kich_khe"))star(b,.9,color,u);}
            case "anh_tra"->ray(t<6?a:b,t<6?b:a,.44,color,3.2);
            case "tam_diem_lien_tram"->ray(b.add(radial(Math.floor(u*5)*2.4).scale(r)).add(0,2,0),b,.58,color,3);
            case "du_than","bach_anh","tam_anh","song_kich"->{
                double h=k.equals("bach_anh")?6:1.9;
                funnel(a,k.equals("tam_anh")?2.8:1.28,h,k.equals("du_than"));
            }
            case "keo_chi"->{star(b,.6,color,rise);if(t>8)ray(a,b,.09,color,14);}
            case "dan_cheo"->{if(t>=12&&t<28)impact(b,r,((t-12)%4)/4);}
            case "thien_la"->{
                double radius=SupernaturalPowersServer.silkRadius(d.rHit(),t),h=SupernaturalPowersServer.silkHeight(radius,t);
                for(int i=0;i<particles*4;i++){
                    double q=(t*.024+i*.618)%1*Math.PI*.5;
                    Vec3 axis=radial(i*Math.PI/6);
                    double dy=SupernaturalPowersServer.silkFloor(net.minecraft.client.Minecraft.getInstance().level,b,b.x+axis.x*radius,b.z+axis.z*radius)-b.y;
                    star(b.add(axis.scale(radius*Math.cos(q))).add(0,dy+(h-dy)*Math.sin(q),0),.34,0xffcced,.87);
                }
            }
            case "goi_linh","che_chu"->funnel(b,k.equals("goi_linh")?1.35:r,2,true);
            case "giu_chot","hoan_linh"->ray(a,b,k.equals("giu_chot")?.38:1.3,color,4);
            case "truy_dau"->arc(b,1,1,0,0,TAU*(1-u),color,.084);
            case "xe_moi","vuot_nang"->{if(t<life)spray(a.lerp(b,.62),1.2,.7,color,.114);}
            case "vo_suon"->wake(a,p,.86);
            case "lang_hoa","su_hoa","ung_hoa"->funnel(a,2.4,2.7,false);
            case "uy_gam"->{for(int j=0;j<3;j++)if(t>j*3&&t<j*3+10)ring(a,d.rVis()*(t-j*3)/10,color);}
            case "bo_xuong","ap_dao"->{if(k.equals("bo_xuong"))ray(a,b,.92,color,7);impact(b,d.rVis(),rise);}
        }
    }
    static void gravity(MagicScene s,SolMagicNet.GravityVfxPayload d,Vec3 at,int hit){
        var l=open(s,d.skillIndex()==3?d.castId():-1,0xbf8bff,at);
        if(l==null)return;
        double r=Math.max(.8,d.rHit()),t=s.age();
        switch(d.skillIndex()){
            case 1->l.arc(at.add(0,4*(1-unit(t/7)),0),r,r*.8,.1,t*.06,TAU,l.color,.17);
            case 2->l.funnel(at,r,0,true);
            case 3->l.arc(at.add(0,-.25,0),1.75,1.15,-.62,t*.12,5.3,l.color,.11);
            case 4->{if(t<40)l.funnel(at,r,6*unit(t/9)*unit((40-t)/7),t>=32);else l.impact(at,r,unit((t-40)/10));}
            case 5->{
                if(t<=24)l.funnel(at,r,1,true);
                else if(t<hit){
                    double q=(t-24)/Math.max(1,hit-24);
                    Vec3 v=new Vec3(-20,95,-15);
                    l.wake(at.add(v),at.add(v.scale(1-q*q)).add(0,(18+.6*(r-8))*.42,0),6);
                }else l.impact(at,r,unit((t-hit)/16));
            }
        }
    }
    static void cut(MagicScene s,SolMagicNet.CutVfxPayload d){
        Vec3 o=new Vec3(d.ox(),d.oy(),d.oz());
        var l=open(s,-1,0xff5871,o);
        if(l==null)return;
        Vec3 side=new Vec3(d.rx(),d.ry(),d.rz()).normalize().scale(d.visualWidth()*.5);
        double q=unit(s.age()/Math.max(1,d.durationTicks()));
        Vec3 head=o.add(new Vec3(d.fx(),d.fy(),d.fz()).normalize().scale(q*d.range()));
        switch(d.skillIndex()){
            case 1->l.ray(o.subtract(side),o.add(side),.16*(1-q),l.color,3);
            case 2->l.star(head,1.5,l.color,.94);
            case 3->{l.ray(head.subtract(side),head.add(side),.28,0xffbbb6,4);l.spray(head,2,.72,l.color,.09);}
            case 5->l.arc(o.add(0,.21,0),d.range(),d.range(),0,s.age()*.066,4.8,l.color,.29);
        }
    }
    void cutDrop(Vec3 foot,float age){
        if(age>=0&&age<5)spray(foot,.85,2.2,color,.16);
    }
    static void special(MagicScene scene,SolMagicNet.V3VfxPayload m,Vec3 a,Vec3 b,float pt){
        var spec=SolMagicRegistry.power(m.powerId());
        if(spec==null||!spec.awakeningPool()||m.extra().equals("cancel")||m.skillIndex()<0||m.skillIndex()>=spec.skills().size())return;
        var skill=spec.skills().get(m.skillIndex()).slug();
        var l=open(scene,m.caster(),spec.themeColor(),a);
        if(l==null)return;
        var owner=Minecraft.getInstance().level.getEntity(m.caster());
        Vec3 feet=owner==null?a:owner.getPosition(pt);
        double r=Math.max(.5,m.rHit()),u=unit(l.t/Math.max(1,m.durationTicks()));
        switch(skill){
            case "cu_hoa","dai_hinh"->{
                if(m.extra().equals("step"))l.impact(a,r,u);
                else l.funnel(feet,r,Math.min(9,r*1.45),true);
            }
            case "chup_troi"->{
                switch(m.extra()){
                    case "steam"->l.funnel(a,r,3,false);
                    case "slam"->l.impact(a,r,u);
                    case "throw"->l.wake(a,a.lerp(b,u),.82);
                    default->l.arc(a,.87,.53,.54,l.t*.22,5,l.color,.11);
                }
            }
            case "luan_thanh"->{
                if(m.extra().equals("stomp"))l.impact(a,r,unit(2*u));
                else l.spray(feet,r,1.55,0xd9bca5,.083);
            }
            case "phong_dai_binh_khi"->l.ray(a,a.lerp(b,unit(3*u)),r*.85,0xffcd84,12);
            case "dan_hach"->{l.ray(a,b,.22,0x5effb6,14);l.star(b,.82,0xcaff8b,1);}
            case "vo_kim"->{l.funnel(a,r,.6,true);l.star(a.add(0,.7,0),1.44,0xa4ffc4,.89);}
            case "thoat_ap"->{
                if(m.extra().equals("shell"))l.arc(feet,.8,.7,1.85,l.t*.14,6.2,l.color,.09);
                else l.impact(a,r,u);
            }
            case "quang_xa"->{
                if(m.phase()==0)l.ray(a.add(0,28,0),a.add(0,28*(1-u),0),1.7,0xc2ff94,10);
                else l.spray(a,r,7,0xc2ff94,.027);
            }
            case "tam_bao"->{
                if(m.phase()==0)l.funnel(a,r,1,true);
                else{
                    double h=unit(l.t/48);
                    l.arc(a.add(0,35*h,0),8*h,19*h,6*h,l.t*.03,6.2,0xffbe75,1.14);
                    l.spray(a,28,15,0xd0bbb0,.013);
                }
            }
            case "khai_kiem"->l.ray(a,b,.42,0xdbfcff,7);
            case "phi_kiem"->{l.ray(a,b,.34,0x8bdfff,3.4);l.star(b,.77,l.color,.86);}
            case "buoc_theo_luoi"->l.ray(a,b,.28,0xbdf6ff,6.2);
            case "kiem_do"->{
                if(m.extra().equals("iaijutsu_draw"))l.star(a,.65,l.color,u);
                else l.wake(a,a.lerp(b,unit(2.4*u)),1.2);
            }
            case "kiem_tran"->{
                if(l.t<48)l.arc(a.add(0,18,0),6,4,.6,l.t*.09,5.9,0x99ebff,.44);
                else l.impact(a,r,unit((l.t-48)/14));
            }
        }
    }
}
