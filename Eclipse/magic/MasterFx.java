package sol.magic;

import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import static java.lang.Math.*;
import static sol.magic.MagicScene.*;

final class MasterFx extends Sculpt {
    MasterFx(Ultra u,String key){super(u,key);}

    void cast(String key,SolMagicNet.NaturalVfxPayload d,Vec3 o,Vec3 b,Vec3 f){
        var mc=Minecraft.getInstance();
        var owner=mc.level.getEntity(d.caster());
        boolean first=owner==mc.player&&mc.options.getCameraType().isFirstPerson();
        double life=max(1,d.durationTicks()),left=life-t,v=unit(t/life),open=ease(t/7)*ease(left/5);
        double r=max(.47,d.rHit()),speed=o.distanceTo(b)/life;
        Vec3 side=basis(f),axis=b.subtract(o).normalize(),p=o.lerp(b,v),feet=owner==null?o:owner.position();
        new ElementFlow(this).natural(key,o,b,f,feet,r,first);
        switch(key){
            case "hoa_dan","hoa_cau" -> {
                boolean big=key.equals("hoa_cau");
                var head=SolLayers.firePoint(key,o,b,t,v);
                var tangent=head.subtract(SolLayers.firePoint(key,o,b,max(0,t-1),unit((t-1)/life))).normalize();
                Afterglow.bounce(this,head,big?2.16:1.08,1);
                wake(o,head,tangent,big?.41:.13,speed,left);
                if(big&&left<=5)plasma(head,.86*squeeze(left)+r*snap(-left/11),.92+r*snap(-left/11),ease((left+11)/8));
            }
            case "hoa_quyen" -> {crescent(o,f,2.6,58,-14,.42,t/12);fault(o.lerp(b,.31),2.15,t/16,3);}
            case "hoa_bo" -> wake(o,p,axis,.19,1.45,left);
            case "dien_cham" -> fork(o,p,.046,17);
            case "loi_giang" -> {Afterglow.bounce(this,b,3,open);fork(b.add(0,11,0),b,.116,1);fault(b,r,t/15,5);}
            case "thiem_bo" -> fork(o,b,.08,5);
            case "lien_loi" -> fork(o,b,.135,3);
            case "thien_loi" -> {for(int j=0;j<3;j++){var at=b.add(radial(t*.021+2.094*j).scale(r*.66));fork(at.add(0,17,0),b.add(0,23,0),.17,j);}}
            case "roi_trieu" -> wake(o,p,axis,.17,speed,left);
            case "hoi_luu" -> {wavelet(b,r*open,.72,.86);spiral(b,r,-.48,.08,8);}
            case "mang_nuoc" -> {if(!first)wavelet(feet,.79,1.26,.78);}
            case "trieu_dao" -> {wavelet(b,r,1.17,.96);spiral(b,r*.83,4,.04,13);}
            case "song_rut" -> {for(int j:new int[]{-1,1}){var crest=o.add(side.scale(j*26*(1-unit(t/72))));wavelet(crest,6,8*open,.65);}if(t>=72)flashField(o,r,(t-72)/17);}
            case "muc_dem" -> {
                rim(b.add(0,.08,0),radial(0),radial(PI/2),r*open,.19,0,2*PI,0x08060e,.77);
                wavelet(b,r*open,.23,.71);
            }
            case "bong_moi" -> {for(int i=-2;i<=2;i++){var claw=b.add(side.scale(.17*i));stroke(claw,claw.add(0,(1.6-.21*abs(i))*open,0),f.scale(-.34),.129,core);}}
            case "lan_bong" -> wake(o,p,axis,.37,1.1,left);
            case "doat_anh" -> spiral(b,r,1.41,.08,11);
            case "nhat_thuc" -> {
                spiral(b,r,2.3,.036,16);
                var eclipse=b.add(0,11,0);
                if(u.fx.eye.distanceToSqr(eclipse)>64){
                    u.shell(eclipse,3.28*open,3.28*open,core,skin,.94);
                    rim(eclipse,side,UP,3.41*open,.38,t*.054,5.45,edge,.98);
                    u.band(eclipse,4.41*open,.27,.56,t*.02,edge,.64);
                }
            }
            case "tia_som" -> pillar(o,o.lerp(b,snap(t/4)),.23,left);
            case "tach_quang" -> {for(int j=-1;j<=1;j++)shard(o,o.add(side.scale(.46*j)).add(0,open*(1-.25*abs(j)),0),.14,edge);}
            case "xuyen_quang" -> wake(o,o.lerp(b,snap(t/5)),axis,.17,1.5,left);
            case "man_quang" -> {if(d.durationTicks()!=NaturalPowersServer.SWORD_LIFE)ward(b,f,1.23,open,6);else crescent(o,f,1.72,137,61,.37,t/12);}
            case "hoi_tu" -> {
                // Inside the impact only the peripheral shafts remain. Do not put the
                // camera inside the transparent core of a two-sided cylinder.
                Afterglow.bounce(this,b,4.1,open);
                double gap=u.fx.eye.subtract(b).horizontalDistance();
                if(gap>3.15){
                    double drop=ease(t/NaturalPowersServer.LIGHT_DROP);
                    var sky=b.add(0,NaturalPowersServer.LIGHT_HEIGHT,0);
                    pillar(sky,sky.lerp(b,drop),1.56*ease((gap-3.15)/2),left);
                }
            }
            case "manh_suong" -> wake(o,p,axis,.097,speed,left);
            case "han_phong" -> crescent(o,f,2.11,91,19,.27,t/14);
            case "truot_bang" -> {for(int j=-1;j<=1;j+=2)wake(o,p.add(side.scale(.24*j)),axis,.089,1.18,left);}
            case "bang_toai" -> {flashField(b,r,t/12);fault(b,r,t/19,7);}
            case "dem_trang","dia_thanh" -> {
                boolean ice=key.equals("dem_trang");
                for(int j=0;j<9;j++){
                    double h=ease((t-1-j*1.6)/9)*ease(left/10)*(1.42+.61*sin(j*4+t*.047));
                    var ray=radial(j*2.399);
                    var start=b.add(ray.scale(r*(.76+.14*sin(j))));
                    start=u.floor(start,start);
                    if(h>.05)shard(start,start.add(ray.scale(h*(ice?.56:.12))).add(0,h*(ice?1.35:1),0),h*(ice?.18:.39),skin);
                }
            }
            case "luoi_gio" -> crescent(p.subtract(f),f,1.36,139,-29,.22,.21+.63*v);
            case "doi_luong" -> wake(o,p,axis,.27,speed,left);
            case "phong_bo" -> {if(!first)wavelet(feet,.64,.84,.56);}
            case "mat_xoay" -> spiral(b,r,3.2,.09,13);
            case "bao_cheo" -> {for(int j=-1;j<=1;j+=2)twist(b,r*.34,r*.87,12*open,1.22,t*.17+j*1.57,.37,skin);spiral(b,r,10,.05,21);}
            case "hat_gai" -> {for(int i=0;i<4;i++)petal(b,radial(i*PI/2).add(0,.39,0),.66*open,.16,.23);}
            case "re_neo" -> {if(o.distanceToSqr(b)<256)twist(b,.52,.17,1.74*open,.87,t*.047,.099,skin);}
            case "vo_go" -> {if(!first)ward(feet.add(0,.83,0),UP,.73,open,5);}
            case "ghep_canh" -> {for(int j=-1;j<=1;j+=2)stroke(o,b,side.scale(j*.51).add(0,.64,0),.096,skin);}
            case "thach_quyen" -> {fault(o.add(f),2.55,t/18,4);crescent(o,f,1.82,61,73,.42,t/13);}
            case "tru_bazan" -> {flashField(b,r,t/12);fault(b,r,t/21,6);}
            case "bam_dat" -> {if(!first)fault(feet,.93,t/19,4);}
            case "doi_chan" -> {flashField(b,r,t/14);fault(b,r,t/23,9);}
            case "dau_gio" -> dial(b.add(0,.75,0),side,.87*open,8);
            case "tre_nhip" -> {for(int j=0;j<3;j++)rim(b.add(side.scale(.19*j)),side,UP,.78-j*.09,.041,t*.1,PI*1.36,edge,.68-j*.15);}
            case "quay_ve" -> wake(o,b,axis,.23,1.4,left);
            case "khoanh_ngung" -> dial(b.add(0,r*.49,0),side,r*.49*open,12);
            case "nhip_kep" -> {for(int j=-1;j<=1;j+=2)dial(b.add(side.scale(j*r*.56)).add(0,4,0),side.scale(j),2.67*open,12);}
            case "nhay_buoc","dot_kich_khe","anh_tra" -> {
                boolean dash=key.equals("dot_kich_khe");
                rift(o,f,.93,ease(1-v),-.41);
                rift(b,f,dash?1.36:1.07,open,.19);
                if(dash)crescent(b,f,1.72,162,-42,.26,(t-3)/13);
                wake(o,o.lerp(b,snap(v)),axis,.22,1.24,left);
            }
            case "dau_neo" -> rift(b.add(0,.81,0),f,.78,open,.52);
            case "tam_diem_lien_tram" -> {for(int j=0;j<3;j++)crescent(b,f,2.73,211,32+j*57,.31,(t-4*j)/17);}
            case "du_than" -> plasma(o,.93*snap(t/9),1.27*snap(t/9),ease(1-t/13));
            case "song_kich" -> {for(int j=-1;j<=1;j+=2)crescent(p,f,1.41,119,36*j,.17,(t+j)/13);}
            case "gia_the" -> wake(o,b,axis,.29,1.3,8-t);
            case "tam_anh" -> {for(int j=0;j<3;j++)shard(b.add(radial(j*2.094).scale(2)),b.add(0,1,0),.061*open,skin);}
            case "bach_anh" -> {
                spiral(b,3.3,3.74,.071,13);
                if(!first&&u.q>0&&t<19&&owner instanceof net.minecraft.client.player.AbstractClientPlayer player){
                    for(int j=0;j<5;j++){
                        var at=feet.add(radial(j*1.2566).scale(2.9*snap(t/16)));
                        SpellMotion.echo(u.s.ps(),u.s.buf(),player,at,j*72,0,.16f,1,((int)(121*ease((19-t)/8))<<24)|0xb0c4de,false);
                    }
                }
            }
            case "xa_to" -> wake(o,p,axis,.047,speed,left);
            case "keo_chi" -> stroke(o,b,UP.scale(-.33*(1-snap(t/10))),.036,skin);
            case "luoi_to" -> {for(int j=-1;j<=1;j+=2)stroke(o,b,side.scale(j*.18*open),.024,skin);}
            case "dan_cheo" -> {for(int j=-1;j<=1;j+=2)stroke(o.add(side.scale(j)),b.subtract(side.scale(j)),UP.scale(.19*open),.076,core);}
            case "thien_la" -> { /* ElementFlow tracks the animated silk boundary. */ }
            case "goi_linh" -> {if(!first)spiral(b,1.21,2.32,.048,9);}
            case "giu_chot" -> crescent(b,f,1.72,103,-32,.24,t/10);
            case "che_chu" -> ward(b,f,1.32,open,7);
            case "hoan_linh" -> wake(o,p,axis,.21,1.17,left);
            case "hop_linh" -> {if(!first)ward(feet.add(0,1.24,0),UP,.78,open,6);}
            default -> animal(key,d,o,b,f,side,owner,first);
        }
    }

    void wavelet(Vec3 c,double r,double h,double sweep){
        for(int i=0;i<2;i++){
            var path=Ultra.path;path.clear();
            for(int j=0;j<=seg;j++){
                double f=j/(double)seg,k=t*.063+i*PI+f*PI*2*sweep;
                path.add(c.add(radial(k).scale(r)).add(0,.09+h*(.46+.31*sin(2*k-t*.07)),0));
            }
            u.line(.113,skin,.68);u.line(.031,core,.91);
        }
    }
    void ghost(String id,Vec3 c,double h,float yaw,String clip,double fade){
        var m=SolBlockModel.get(id);
        if(m==null||h<.05||fade<.035||u.models+m.quads.length>10800||!Ultra.visible(c,h+2))return;
        float scale=(float)(h/m.height);
        Ultra.models+=m.quads.length;
        float alpha=(float)min(.76,fade*u.a)*(u.filming?1:Ultra.clarity(c,h*.38));
        new MagicScene(u.s.ps(),u.s.buf(),alpha).clip(id,c.add(0,-m.minY*scale,0),scale,yaw,0,0,clip,(float)t);
    }
    void dial(Vec3 c,Vec3 x,double r,int marks){
        if(r<.1)return;
        double time=-t*.071;
        rim(c,x,UP,r,r*.049,0,PI*2,edge,.94);
        rim(c,x,UP,r*.79,r*.025,time,4.97,skin,.87);
        for(int i=0;i<marks;i++){
            Vec3 d=polar(x,UP,2*PI*i/marks);
            shard(c.add(d.scale(r*.95)),c.add(d.scale(r*(i%3==0?.69:.84))),r*.041,edge);
        }
        stroke(c,c.add(polar(x,UP,time).scale(r*.71)),Vec3.ZERO,.071*r,edge);
        stroke(c,c.add(polar(x,UP,time*.28+1.6).scale(r*.49)),Vec3.ZERO,.082*r,skin);
    }
    void fork(Vec3 a,Vec3 b,double width,int seed){
        Vec3 side=basis(b.subtract(a).normalize());
        var path=Ultra.path;path.clear();path.add(a);
        double clock=floor(t/3);
        for(int i=1;i<8;i++)path.add(a.lerp(b,i/8.).add(side.scale(width*3.8*sin(2.48*i+seed*8.2+clock))).add(0,width*sin(i+seed),0));
        path.add(b);
        u.line(width*2.1,edge,.87);u.line(width,skin,.97);u.line(width*.29,core,1);
        Vec3 split=path.get(4);
        if(u.lod>=.5)stroke(split,split.lerp(b,.45).add(side.scale(width*7)),side.scale(-width*3),width*.51,skin);
    }
    void animal(String key,SolMagicNet.NaturalVfxPayload d,Vec3 o,Vec3 b,Vec3 f,Vec3 side,net.minecraft.world.entity.Entity owner,boolean first){
        double life=max(1,d.durationTicks()),r=max(1,d.rHit()),phase=unit(t/life);
        float pt=(float)(t-floor(t));
        var socket=BeastModel.tip(owner,school,pt,switch(key){case "xe_moi"->13;case "vuot_nang"->16;case "don_gio"->14;default->4;},o);
        Vec3 feet=owner==null?o:owner.getPosition(pt);
        double scale=owner==null?1:owner.getBbHeight()/1.8;
        switch(key){
            case "truy_dau" -> {crescent(b,f,1.06,154,44,.23,unit(t/12));wake(socket,b,f,.134,.71,8-t);}
            case "vo_suon" -> wake(socket,socket.lerp(b,phase),f,.25,.84,life-t);
            case "xe_moi" -> {for(int j=-1;j<=1;j++)crescent(socket.add(0,j*.21,0),f,1.83*scale,142,39+j*3,.17,unit(t/13));}
            case "vuot_nang" -> crescent(socket,f,2.31*scale,176,-32,.62,unit(t/14));
            case "uy_gam" -> {for(int i=0;i<3;i++){double k=unit((t-i*3)/13);rim(socket.add(f.scale(r*k)),side,UP,1.94*k,.26*(1-k),0,2*PI,skin,1-k);}}
            case "ap_dao" -> {flashField(b,r,phase);fault(b,r,t/20,5);}
            case "mat_san" -> wake(socket,socket.lerp(b,phase),f,.14,.74,life-t);
            case "don_gio" -> {if(!first)crescent(socket,f,1.74,147,-41,.24,phase);}
            case "bo_xuong" -> wake(o,b,f,.4,1.1,8-t);
            case "lang_hoa","su_hoa","ung_hoa" -> {
                if(!first){
                    double open=ease(t/8);
                    if(socket==o)ghost(school,feet,scale*2.32*open,yaw(f),school.equals("fenrir")?"howl":school.equals("roc")?"wing_gust":"roar",.58*ease((18-t)/8));
                    flashField(feet,2.81,t/13);
                    for(int i=0;i<3;i++)shard(feet.add(radial(i*2.094+t*.14).scale(1.37)),feet.add(0,2.34*open,0),.14,skin);
                }
            }
            case "thon_nhat" -> {
                Vec3 c=feet.add(f.scale(1.93)).add(0,2.57,0);
                double k=1-ease((t-12)/5)*.76;
                for(int i=-4;i<=4;i++){
                    Vec3 base=c.add(side.scale(.64*i)).add(0,-k*(1.76-.052*i*i),0);
                    shard(base,base.add(0,abs(i)==3?1.18:.56,0),.233,skin);
                }
                rim(c,side,UP,3.35,.36,.2+t*.063,5.18,edge,.98);
                rim(c,side,UP,3.12,.133,.2+t*.063,5.18,core,.91);
            }
            case "kim_su_chan_the" -> {
                double dt=t>=32?t-32:t>=20?t-20:t-12;
                flashField(o,r,dt/9);fault(o,r,dt/12,6);
                if(!first)mane(feet.subtract(f.scale(.97)).add(0,2.24,0),side,3.31*(1+.07*sin(t*.43)));
            }
        }
    }
    void special(String key,SolMagicNet.V3VfxPayload m,Vec3 o,Vec3 b,Vec3 f,Vec3 feet,double scale){
        double life=max(1,m.durationTicks()),phase=unit(t/life),r=max(.52,m.rHit());
        String event=m.extra();
        Vec3 axis=new Vec3(m.fx(),m.fy(),m.fz()).normalize();
        if(axis.lengthSqr()<.02)axis=f;
        Vec3 side=basis(axis);
        new ElementFlow(this).special(key,event,o,b,axis,feet,r,scale);
        switch(key){
            case "cu_hoa" -> {flashField(feet,3*scale,t/14);fault(feet,2.48*scale,t/19,5);}
            case "chup_troi" -> {
                if(event.equals("throw"))wake(o,o.lerp(b,phase),axis,.48*scale,1.23,life-t);
                else if(event.equals("slam")){fault(o,r,t/21,8);flashField(o,r,t/13);}
                else if(event.equals("grip"))spiral(o,1.6*scale,1.4,.043,8);
            }
            case "luan_thanh" -> {if(event.equals("stomp"))flashField(o,r,t/14);else crescent(feet.add(0,scale,0),axis,1.34*scale,271,77,.28*scale,phase);}
            case "phong_dai_binh_khi" -> {
                if(event.equals("wave")){
                    Vec3 c=o.lerp(b,phase);
                    crescent(c.subtract(axis.scale(2.1)),axis,2.86*scale,153,32,.61*scale,.36+.42*phase);
                    wake(o,c,axis,.57*scale,1.34,life-t);
                }
            }
            case "dai_hinh" -> {
                double k=snap(t/14);
                for(int i=-1;i<=1;i+=2)stroke(feet.add(side.scale(i*2*scale)),feet.add(0,scale*4*k,0),side.scale(i*1.93*scale),.31*scale,core);
                flashField(feet,5.8*scale,t/16);
            }
            case "dan_hach" -> wake(o,o.lerp(b,phase),axis,.224,1.35,life-t);
            case "vo_kim" -> {
                if(event.equals("burst")){plasma(o,4.7*snap(phase),3.3,1-phase);flashField(o,r,t/12);}
                else {spiral(o.add(0,.91,0),r,1.25,.019,13);u.shell(o.add(0,1.1,0),.56,.56,core,skin,.36+.18*pulse);}
            }
            case "thoat_ap" -> {if(event.equals("vent"))flashField(o,r,t/10);else if(u.fx.eye.distanceToSqr(feet)>5)ward(feet.add(0,1.13,0),axis,.86,1,5);}
            case "quang_xa" -> {if(m.phase()==0)spiral(o,3.46,6,.067,12);else {
                Afterglow.surface(this,o,axis,4,t);
                Afterglow.bounce(this,o,6,ease(t/6)*ease((life-t)/9));
                double h=28*ease(t/7);
                for(int j=-1;j<=1;j+=2)
                    twist(o,4.91,3.55,h,j*1.08,t*.11+j*1.57,.132,skin);
                if(t<15)flashField(o,r,t/15);
            }}
            case "tam_bao" -> {
                if(m.phase()==0){
                    double k=squeeze(life-t);
                    if(life-t>2)spiral(o,7.5*k,4*k,.05,23);
                    rim(o.add(0,2.1,0),side,UP,2.51*k,.19,0,2*PI,0x08060e,.76);
                    plasma(o.add(0,2.1,0),2.35*squeeze(life-t),2.6*squeeze(life-t),.89);
                }else if(m.phase()==2){
                    Afterglow.climax(this,o,r,t);
                    Afterglow.surface(this,o,UP,5,t);
                    Afterglow.bounce(this,o,r,unit(1-t/22));
                    double h=42*ease(t/12);
                    if(t<54&&u.fx.eye.distanceToSqr(o)>42){
                        for(int j=0;j<3;j++){
                            double k=j*PI*2/3+t*.061;
                            twist(o,5*ease(t/12),10,h,.76,k,.24*ease((54-t)/16),skin);
                        }
                        u.band(o.add(0,h,0),21*ease(t/12),.24,.085,t*.031,core,.81*ease((54-t)/16));
                    }
                    flashField(o,r,t/16);
                }
            }
            case "khai_kiem" -> {if(event.startsWith("summon"))crescent(o,axis,1.46,152,event.contains("great")?68:27,.19,phase);}
            case "phi_kiem" -> {if(event.equals("sword_ride"))wake(feet.subtract(axis.scale(3)),feet,axis,.19,.97,life-t);else spiral(feet.add(0,.85,0),1.21,.78,.039,7);}
            case "buoc_theo_luoi" -> {
                double tilt=event.endsWith("2")?-41:event.endsWith("3")?81:26;
                crescent(o.lerp(b,phase),axis,clamp(r,1.66,3.3),167,tilt,.38,phase);
            }
            case "kiem_do" -> {
                if(event.equals("heart_slash")||event.equals("great_wave")){
                    crescent(o.lerp(b,phase).subtract(axis),axis,2.21,183,63,.42,phase);
                    if(event.equals("heart_slash")){
                        var top=o.lerp(b,snap(t/9));
                        if(t<10){
                            var path=Ultra.path;path.clear();
                            path.add(o);path.add(o.lerp(top,.5));path.add(top);
                            u.line(.31,0x08060e,.78);u.line(.17,edge,.84);u.line(.053,core,.99);
                        }
                        wake(o,top,axis,.32,1.36,9-t);
                    }
                }
            }
            case "kiem_tran" -> {
                if(event.equals("descent")){
                    Vec3 at=o.add(0,24*(1-phase*phase*phase),0);
                    for(int j=0;j<3;j++)rim(at.add(0,1.56+4.9*j,0),radial(0),radial(PI/2),2.63+j*.77,.19,t*.11+j,5.52,core,.86);
                    rim(o.add(0,25,0),radial(0),radial(PI/2),5.1,.32,-t*.097,5.92,skin,.84);
                    if(life-t<8)pillar(o.add(0,23,0),o,.94,life-t);
                }else if(event.equals("giant_impact")){
                    fault(o,14,t/23,9);
                    flashField(o,14,t/14);
                    for(int i=0;i<5;i++)crescent(o,radial(i*1.257),r*snap(t/17),61,19+i*7,.73,phase);
                }
            }
        }
    }
}
