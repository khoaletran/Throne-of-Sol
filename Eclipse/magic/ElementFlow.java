package sol.magic;

import net.minecraft.world.phys.Vec3;
import static java.lang.Math.*;
import static sol.magic.MagicScene.*;
import static sol.magic.Sculpt.*;

/** Secondary geometry. All anchors are interpolated client samples of the existing payload. */
final class ElementFlow {
    private final MasterFx a;
    private final Ultra u;
    private final double t,life,phase,release;
    final double tail;
    private final int hot,body,shade;
    ElementFlow(MasterFx a){
        this.a=a;u=a.u;t=u.t;life=max(1,u.s.life());phase=unit(t/life);
        release=snap(t/8);tail=ease((life-t)/min(9,life*.35));
        var dye=Accents.dye(a.school);
        boolean inverted=switch(a.school){case "cat_khong_gian","trong_luc","bong_toi"->true;default->false;};
        int glow=inverted?dye.edge():dye.core();
        int cold=a.school.equals("kiem_linh")?0x47618a:inverted?dye.core():dye.edge();
        double cool=ease((phase-.65)/.35);
        hot=mix(glow,dye.skin(),cool);
        body=mix(mix(glow,dye.skin(),.45+.55*ease(phase/.2)),cold,cool*.85);
        shade=mix(cold,0x08060e,.48);
    }

    // A continuous folded strip. The outer edge rolls away from the camera-facing plane.
    void fold(Vec3 start,Vec3 end,Vec3 bend,double width,double turn,double alpha){
        if(alpha<.03||width<.008||start.distanceToSqr(end)<.001)return;
        if(FxOptions.detail(FxOptions.Layer.TRAIL,u.q)==0)return;
        int steps=u.lod<.5?6:u.q==2?12:9;
        width*=u.micro?1:1.21;
        if(Ultra.left()<steps*4)return;
        Vec3 axis=end.subtract(start).normalize(),x=basis(axis),y=axis.cross(x);
        Vec3 last=null,back=null,crest=null,ridge=null,lit=null;
        double erosion=ease((phase-.65)/.35);
        for(int i=0;i<=steps;i++){
            double f=i/(double)steps;
            double w=width*pow(max(0,sin(PI*f)),.76)*(1-erosion*(.63+.33*sin(f*13+t*.16)));
            Vec3 p=start.lerp(end,f).add(bend.scale(4*f*(1-f)));
            Vec3 d=polar(x,y,turn*(f-.5)+.43),n=axis.cross(d);
            Vec3 b=p.subtract(d.scale(w)),c=p.add(d.scale(w*.74)),r=p.add(n.scale(.63*w)).add(d.scale(.24*w));
            Vec3 light=c.add(d.scale(w*.22)).add(n.scale(w*.08));
            if(i>0){
                double glint=pow(max(0,cos(6.28*f-t*.44)),5);
                u.face(back,b,r,ridge,mix(shade,body,.33+.32*glint),.78*alpha);
                u.face(ridge,r,c,crest,mix(body,hot,.32+.54*glint),.94*alpha);
                u.face(crest,c,p,last,body,.77*alpha);
                u.face(crest,c,light,lit,hot,alpha);
            }
            last=p;back=b;crest=c;ridge=r;lit=light;
        }
    }

    void jet(Vec3 p,Vec3 vel,double size,int count){
        if(vel.lengthSqr()<.0001)return;
        Vec3 axis=vel.normalize(),x=basis(axis),y=axis.cross(x);
        for(int i=0;i<count;i++){
            double k=2.4*i+t*.105;
            Vec3 ray=polar(x,y,k),root=p.add(ray.scale(size*.41));
            Vec3 out=root.subtract(axis.scale(size*(1.87+.38*i))).add(ray.scale(size*(.69+.16*i)));
            fold(root,out,polar(x,y,k+1.25).scale(size*.46),size*.19,2.2,tail);
            u.streak(root.add(ray.scale(.11)),root.subtract(axis.scale(size*.86)),size*.075,hot);
        }
    }

    void field(Vec3 center,double radius,double height,int count,double clock){
        if(radius<.1)return;
        for(int i=0;i<count;i++){
            double k=i*2*PI/count+clock;
            double rise=ease((t-i%3*2)/8)*tail;
            Vec3 ray=radial(k),side=radial(k+PI/2);
            Vec3 base=center.add(ray.scale(radius*(.85+.11*cos(k*3))));
            Vec3 tip=base.add(0,rise*height*(.79+.19*sin(i*17+t*.08)),0);
            fold(base,tip.add(side.scale(.22*height)),ray.scale(-height*.19),.165*height,1.26,.82);
        }
    }

    void special(String key,String event,Vec3 o,Vec3 b,Vec3 axis,Vec3 feet,double r,double scale){
        var side=basis(axis);
        double k=release*tail;
        switch(key){
            case "cu_hoa","dai_hinh" -> {
                double h=scale*(key.equals("cu_hoa")?1.48:2.12);
                if(t<31)field(feet,.84*scale,h,4,t*.027);
                if(key.equals("dai_hinh")&&t<33)for(int j=-1;j<=1;j+=2){
                    Vec3 arm=feet.add(new Vec3(j*1.3*scale,2.47*scale,0));
                    fold(arm,arm.add(j*1.35*scale,-1.67*scale,0),UP.scale(.56),.47*scale,j*2.4,k);
                }
            }
            case "chup_troi","luan_thanh","phong_dai_binh_khi" -> {
                if(event.equals("wave")||event.equals("throw"))jet(o.lerp(b,phase),axis,1.16*scale,3);
                else if(event.equals("slam")||event.equals("stomp"))Afterglow.surface(a,o,axis,4,t);
                else if(key.equals("luan_thanh"))jet(feet.add(0,scale,0),axis,.74*scale,3);
            }
            case "dan_hach" -> {var at=o.lerp(b,phase);jet(at,axis,.47,3);Afterglow.bounce(a,at,1.65,k);}
            case "vo_kim" -> {
                if(event.equals("burst"))jet(o,UP,.83,4);
                else field(o.add(0,-.62,0),1.13,1.36,3,t*.09);
            }
            case "thoat_ap" -> {if(event.equals("vent"))for(int j=-1;j<=1;j+=2)jet(o.add(side.scale(j*.36)),side.scale(-j),.83,3);}
            case "quang_xa" -> {
                if(!event.equals("pillar_hit"))return;
                for(int i=0;i<4;i++){
                    double angle=i*PI/2+t*.027;
                    Vec3 v=radial(angle);
                    Vec3 root=o.add(v.scale(4.6)).add(0,.23,0);
                    Vec3 head=o.add(v.scale(3.61)).add(0,26*ease(t/7),0);
                    fold(root,head,radial(angle+PI/2).scale(2.25),.39,2.61,k);
                    double n=(t*.057+i*.25)%1;
                    u.streak(root.lerp(head,n),root.lerp(head,max(0,n-.063)),.13,hot);
                }
            }
            case "tam_bao" -> {
                if(!event.equals("wave")||t>52)return;
                double rise=ease(t/12);
                for(int i=0;i<7;i++){
                    double angle=i*2*PI/7+t*.023;
                    Vec3 v=radial(angle);
                    Vec3 stem=o.add(v.scale(5.62*rise)).add(0,6*rise,0);
                    Vec3 brim=o.add(v.scale(20.59*rise)).add(0,33*rise,0);
                    fold(stem,brim,v.scale(-5.84).add(0,4.22,0),.96,3.31,k*ease((52-t)/19));
                }
                if(t<26)u.band(o.add(0,2.21+9*ease(t/26),0),28*snap(t/42),.46,.031,t*.12,hot,.64*ease((26-t)/12));
            }
            case "khai_kiem" -> {if(event.startsWith("summon"))fold(o,o.add(0,2.12*k,0),side.scale(.19),.083,1.31,k);}
            case "phi_kiem" -> {if(event.equals("sword_ride"))jet(feet,axis,.62,3);}
            case "buoc_theo_luoi","kiem_do" -> {
                Vec3 p=o.lerp(b,snap(phase));
                for(int j=-1;j<=1;j+=2)fold(o,p,side.scale(.51*j),key.equals("kiem_do")?.14:.071,1.23,tail);
            }
            case "kiem_tran" -> {
                if(event.equals("descent")){
                    Vec3 point=o.add(0,24*(1-phase*phase*phase),0);
                    for(int i=0;i<5;i++){
                        Vec3 ray=radial(i*1.25664+t*.064);
                        var foot=point.add(ray.scale(1.57)).add(0,-2.12,0);
                        var top=point.add(ray.scale(6.51)).add(0,17,0);
                        fold(foot,top,ray.scale(3.1),.52,2.48,release);
                        a.stroke(top,foot,ray.scale(3.31),.133,hot);
                    }
                    for(int j=-1;j<=1;j+=2){
                        Vec3 d=radial(.51+j*PI*.5);
                        fold(point.add(d.scale(.72)),point.add(d.scale(2.65)).add(0,12,0),d.scale(1.92),.42,1.71,k);
                    }
                    Afterglow.bounce(a,o,4.7,ease((t-life+9)/9));
                }else if(event.equals("giant_impact"))jet(o,UP.reverse(),2.16,6);
            }
        }
    }

    void natural(String key,Vec3 o,Vec3 b,Vec3 f,Vec3 feet,double r,boolean first){
        if(t>=life||key.equals("rung_thuc")||key.equals("doat_anh"))return;
        Vec3 axis=b.subtract(o).normalize(),side=basis(f);
        if(axis.lengthSqr()<.01)axis=f;
        Vec3 p=o.lerp(b,phase);
        double k=release*tail;
        switch(key){
            case "hoa_dan","hoa_cau" -> {
                var head=SolLayers.firePoint(key,o,b,t,phase);
                jet(head,head.subtract(SolLayers.firePoint(key,o,b,max(0,t-1),unit((t-1)/life))),key.equals("hoa_dan")?.28:.81,3);
            }
            case "hoa_quyen","thach_quyen" -> {
                boolean rock=key.equals("thach_quyen");
                for(int j=-1;j<=1;j+=2)
                    fold(o.add(side.scale(j*.21)),o.lerp(b,snap(phase)).add(side.scale(j*.71)),side.scale(j*.46).add(0,rock?-.52:.46,0),rock?.28:.21,j*1.88,k);
            }
            case "hoa_bo","truot_bang","thiem_bo","lan_bong","vo_suon","dot_kich_khe","quay_ve","hoan_linh","bo_xuong" -> {
                Vec3 head=o.lerp(b,snap(phase));
                double arc=switch(key){case "bo_xuong"->1.3;case "lan_bong","truot_bang"->-.17;case "hoan_linh"->.91;default->.26;};
                for(int j=-1;j<=1;j+=2){
                    Vec3 offset=side.scale(j*(key.equals("vo_suon")?.42:.21));
                    fold(o.add(offset),head.add(offset),offset.add(0,arc,0),key.equals("lan_bong")?.24:.089,j*1.75,tail*.84);
                }
            }
            case "dien_cham","lien_loi","loi_giang" -> {
                var head=key.equals("dien_cham")?p:b;
                if(key.equals("loi_giang"))jet(head,UP.reverse(),.61,4);
                else jet(head,axis,key.equals("lien_loi")?.39:.17,2);
            }
            case "thien_loi" -> {
                // Detached leader branches terminate above the floor. Actual hits use server endpoints.
                Vec3 source=b.add(0,17,0);
                for(int i=0;i<3;i++){
                    Vec3 ray=radial(i*2.094+.37);
                    Vec3 elbow=source.add(ray.scale(4.73)).add(0,-4.73,0);
                    Vec3 tip=elbow.add(ray.scale(2.16+1.31*sin(i+t*.17))).add(0,-6.41,0);
                    a.fork(source,elbow,.28,i);
                    a.fork(elbow,tip,.19,i+3);
                    a.fork(elbow,elbow.add(radial(i*2.094+1.54).scale(3.63)).add(0,-3,0),.096,i);
                }
                for(int i=0;i<4;i++){
                    Vec3 ray=radial(i*1.57+.21);
                    Vec3 cloud=b.add(ray.scale(3.6)).add(0,16,0);
                    a.fork(cloud,cloud.add(ray.scale(4.2)).add(0,-4.5-1.42*sin(t*.28+i),0),.18,i);
                }
            }
            case "roi_trieu","manh_suong","xuyen_quang","doi_luong","truy_dau","mat_san" -> jet(key.equals("xuyen_quang")?o.lerp(b,snap(t/5)):p,axis,key.equals("roi_trieu")?.41:.26,2);
            case "hoi_luu","trieu_dao","mat_xoay","bao_cheo" -> {
                boolean gale=key.equals("bao_cheo"),flat=key.equals("hoi_luu");
                double h=gale?11:flat?.66:key.equals("trieu_dao")?5:3;
                for(int j=0;j<3;j++){
                    double angle=j*2.094+t*(flat?-.19:.14);
                    Vec3 rim=b.add(radial(angle).scale(r*.87));
                    Vec3 core=b.add(radial(angle+1.8).scale(r*.22));
                    fold(flat?rim:core,(flat?core:rim).add(0,h*k,0),radial(angle+.84).scale(r*.56),gale?.64:.21,3.3,k);
                }
            }
            case "mang_nuoc","phong_bo","vo_go","bam_dat","hop_linh" -> {
                if(first)return;
                int count=key.equals("bam_dat")?4:2;
                double h=key.equals("hop_linh")?1.65:key.equals("vo_go")?1.26:.58;
                field(feet,.67,h,count,t*.06);
            }
            case "song_rut" -> {
                for(int sign=-1;sign<=1;sign+=2){
                    if(t>=73)continue;
                    var crest=o.add(side.scale(sign*26*(1-unit(t/72)))).add(0,(15.5+1.5*sin(t*.18))*k,0);
                    for(int j=-2;j<=2;j++){
                        var peak=crest.add(f.scale(j*3.2)).add(0,.42*sin(t*.31+j),0);
                        var end=peak.subtract(side.scale(sign*(5.25+.47*cos(j+t*.26)))).add(0,-2.15,0);
                        fold(peak,end,UP.scale(2.13),.84,2.38,k);
                        a.stroke(peak,end,UP.scale(2.42),.26,hot);
                    }
                    for(int i=-1;i<=1;i++)fold(crest.add(f.scale(5*i)),crest.add(f.scale(5*i+4.9)).subtract(side.scale(2*sign)).add(0,-2,0),UP.scale(2),.63,1.23,k);
                }
            }
            case "muc_dem","bong_moi","nhat_thuc" -> {
                boolean night=key.equals("nhat_thuc");
                int count=night?7:3;
                double h=night?4.2:key.equals("bong_moi")?1.75:.57;
                for(int i=0;i<count;i++){
                    double angle=i*2*PI/count-t*.053;
                    Vec3 at=b.add(radial(angle).scale(r*.85));
                    fold(at,at.add(radial(angle+2.6).scale(h*.71)).add(0,h*k,0),radial(angle+.7).scale(h*.52),h*.18,2.67,k);
                }
            }
            case "tia_som","tach_quang","man_quang","hoi_tu" -> {
                if(key.equals("hoi_tu")){
                    var sky=b.add(0,NaturalPowersServer.LIGHT_HEIGHT,0);
                    for(int j=0;j<6;j++){
                        var ray=radial(j*PI/3+t*.023);
                        fold(sky.add(ray.scale(2)),sky.add(ray.scale(7)).add(0,-3,0),UP.scale(1.47),.47,1.17,k);
                    }
                }else if(key.equals("tia_som"))jet(o.lerp(b,snap(t/4)),axis,.22,2);
                else field(key.equals("tach_quang")?o:b,.67,1.19,3,t*.044);
            }
            case "han_phong","luoi_gio","don_gio","vuot_nang","xe_moi" -> {
                if(!first&&t<12){
                    var mid=key.equals("luoi_gio")?p:o.add(f.scale(1.13));
                    for(int i=-1;i<=1;i+=2)fold(mid,mid.add(side.scale(i*1.34)).subtract(f.scale(.66)),UP.scale(i*.47),.147,i*1.45,k);
                }
            }
            case "bang_toai","dem_trang" -> field(b,r*.88,key.equals("dem_trang")?3.4:1.36,7,.23);
            case "hat_gai","re_neo","ghep_canh" -> {
                if(key.equals("hat_gai"))field(b,.48,.54,3,.22);
                else for(int i=-1;i<=1;i+=2)fold(o,b,side.scale(.51*i).add(0,.61,0),.146,i*4,k);
            }
            case "tru_bazan","dia_thanh","doi_chan","ap_dao" -> {
                if(t<24)Afterglow.surface(a,u.floor(b,b),axis,3,t);
                if(key.equals("dia_thanh"))field(b,r*.67,3.62,6,.36);
            }
            case "dau_gio","tre_nhip","khoanh_ngung","nhip_kep" -> {
                if(key.equals("nhip_kep")){
                    for(int i=0;i<6;i++){
                        Vec3 ray=radial(i*PI/3-t*.03);
                        Vec3 anchor=b.add(ray.scale(12.3)).add(0,17.8,0);
                        Vec3 end=b.add(ray.scale(8.4)).add(0,7+sin(t*.11+i)*1.28,0);
                        fold(anchor,end,ray.cross(UP).scale(2.38),.36,1.29,.86*k);
                        a.shard(end.add(0,.83,0),end.add(0,-1.27,0),.36,0xe0c87a);
                    }
                }
                double span=key.equals("nhip_kep")?4.3:key.equals("khoanh_ngung")?r*.77:1.03;
                Vec3 c=b.add(0,span,0);
                for(int i=0;i<3;i++){
                    double angle=-min(t,key.equals("khoanh_ngung")?9:160)*.146+.24*i;
                    Vec3 spoke=polar(side,UP,angle);
                    fold(c,c.add(spoke.scale(span)),f.scale(.15*i),.081*span,.73,k*(1-.29*i));
                }
            }
            case "nhay_buoc","dau_neo","anh_tra","tam_diem_lien_tram" -> {
                if(key.equals("tam_diem_lien_tram")){
                    for(int i=0;i<3;i++){
                        Vec3 v=polar(side,UP,i*2.094+.19);
                        fold(b.add(v.scale(3.72)),b.subtract(v.scale(2.71)),f.scale(.47),.19,2.6,k);
                    }
                }else field(b,.99,1.27,3,-t*.061);
            }
            case "du_than","song_kich","gia_the","tam_anh","bach_anh" -> {
                if(key.equals("du_than"))jet(o.add(0,.34,0),UP,.32,4);
                else if(!first)for(int j=-1;j<=1;j+=2){
                    var at=feet.add(side.scale(j*(key.equals("bach_anh")?2.65:1.03)*k));
                    fold(at,at.add(0,1.68,0),side.scale(.39*j),.146,j*3,k);
                }
            }
            case "xa_to","keo_chi","luoi_to","dan_cheo","thien_la" -> {
                if(key.equals("thien_la")){
                    double radius=SupernaturalPowersServer.silkRadius(r,t);
                    double height=SupernaturalPowersServer.silkHeight(radius,t);
                    for(int i=0;i<12;i++){
                        double angle=i*PI/6;
                        var ray=radial(angle);
                        Vec3 edge=b.add(ray.scale(radius));
                        double ground=SupernaturalPowersServer.silkFloor(net.minecraft.client.Minecraft.getInstance().level,b,edge.x,edge.z);
                        Vec3 root=new Vec3(edge.x,ground,edge.z);
                        for(int j=0;j<3;j++){
                            double v=(j+1)*PI/6;
                            Vec3 node=b.add(ray.scale(radius*cos(v))).add(0,ground-b.y+(b.y+height-ground)*sin(v),0);
                            fold(root,node,ray.scale(.22),.095,1.13,k);
                            if(j==0)u.sprite("earth_dust_4f",root.add(0,.26,0),.48,0xbdb2a4,.46,i);
                            u.sprite("wire_glint",root.lerp(node,(t*.046+i*.32)%1),.46,hot,.93,i);
                            root=node;
                        }
                    }
                }else{
                    var end=key.equals("xa_to")?p:b;
                    double fwd=(t*.095)%1;
                    var gleam=o.lerp(end,fwd);
                    u.streak(gleam,gleam.lerp(o,.17),.066,hot);
                }
            }
            case "goi_linh","giu_chot","che_chu" -> {
                if(key.equals("giu_chot"))jet(b,axis,.39,3);
                else if(!first)field(b,.91,1.75,3,t*.04);
            }
            case "lang_hoa","su_hoa","ung_hoa" -> {
                if(!first&&t<16)for(int j=-1;j<=1;j+=2){
                    Vec3 root=feet.add(side.scale(.43*j));
                    double extent=key.equals("ung_hoa")?3.26:1.42;
                    fold(root,root.add(side.scale(j*extent*k)).add(0,1.87,0),f.scale(.8),.26,2.71,k*ease((16-t)/6));
                }
            }
            case "thon_nhat" -> {
                var c=feet.add(f.scale(1.93)).add(0,2.57,0);
                for(int j=-1;j<=1;j+=2)fold(c.add(side.scale(2.66*j)),c.add(0,3.14,0),side.scale(1.27*j),.47,1.87*j,k);
            }
            case "uy_gam","kim_su_chan_the" -> {
                if(key.equals("uy_gam"))jet(o.add(f.scale(2.15)),f,.63,5);
                else for(int i=0;i<9;i++){
                    var ray=radial(i*.698);
                    var root=feet.add(ray.scale(1.72)).add(0,1.43,0);
                    fold(root,root.add(ray.scale(2.35)).add(0,-1.32,0),UP.scale(.79),.29,1.86,k);
                }
            }
        }
    }
}
