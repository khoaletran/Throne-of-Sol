package sol.magic;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import java.util.List;

record MagicScene(PoseStack ps, MultiBufferSource buf, float alpha, float age, float life) {
    MagicScene(PoseStack ps,MultiBufferSource buf,float alpha){this(ps,buf,alpha,0,0);}
    private void draw(String id,float scale,float yaw,float pitch){
        float intro=Math.min(8,life*.22f),outro=Math.min(10,life*.25f);
        boolean spawn=age<intro,impact=life>0&&age>life-outro;
        String action=spawn?"spawn":impact?"impact":"loop";
        float time=age;
        var mesh=SolBlockModel.get(id);
        if(mesh==null)return;
        var clip=mesh.clips==null?null:mesh.clips.get(action);
        if(clip!=null){
            if(spawn)time=clip.ticks*age/intro;
            if(impact)time=clip.ticks*(age-life+outro)/outro;
        }
        SolBlockModel.renderClip(id,ps,buf,scale,yaw,pitch,0,alpha,LightTexture.FULL_BRIGHT,true,action,time);
    }
    static final Vec3 UP=new Vec3(0,1,0);
    static float yaw(Vec3 v){return (float)Math.toDegrees(Math.atan2(v.x,v.z));}
    static float pitch(Vec3 v){return (float)Math.toDegrees(Math.atan2(-v.y,v.horizontalDistance()));}
    static float unit(double v){return (float)Math.clamp(v,0,1);}
    static Vec3 radial(double a){return new Vec3(Math.sin(a),0,Math.cos(a));}
    static double groundY(Vec3 ref, double x, double z) {
        var lvl = Minecraft.getInstance().level;
        if (lvl == null) return ref.y;
        int bx = (int) Math.floor(x), bz = (int) Math.floor(z), by = (int) Math.floor(ref.y);
        for (int dy = 6; dy >= -6; dy--) {
            var pos = new net.minecraft.core.BlockPos(bx, by + dy, bz);
            var st = lvl.getBlockState(pos);
            boolean solidOrWater = !st.isAir() && (st.blocksMotion() || !st.getFluidState().isEmpty());
            if (solidOrWater) return pos.getY() + 1.0;
        }
        return ref.y;
    }

    void model(String id,Vec3 pos,double size,float yaw,float pitch){
        ps.pushPose();
        ps.translate(pos.x,pos.y,pos.z);
        draw(id,(float)size,yaw,pitch);
        ps.popPose();
    }
    void grounded(String id,Vec3 pos,double h,float yaw){
        var mesh=SolBlockModel.get(id);
        if(mesh==null||h<=.001)return;
        double py=pos.lengthSqr()>1e-6?groundY(pos,pos.x,pos.z):pos.y;
        float scale=(float)h/mesh.height;
        ps.pushPose();
        ps.translate(pos.x,py-mesh.minY*scale,pos.z);
        draw(id,scale,yaw,0);
        ps.popPose();
    }
    void orb(String id,Vec3 pos,double height,float yaw){
        model(id,pos,height/SolBlockModel.heightOf(id,1),yaw,0);
    }
    void decal(String id,Vec3 c,Vec3 u,Vec3 v){
        boolean slash=id.startsWith("slash_");
        String path="solrpg:textures/solmagic/"+(slash?"slashes/":"ribbons/")+id;
        Vec3 a=c.subtract(u).subtract(v),b=c.add(u).subtract(v),d=c.add(u).add(v),e=c.subtract(u).add(v);
        for(int i=0;i<(slash?2:1);i++){
            var tex=ResourceLocation.parse(path+(i==0?".png":"_emissive.png"));
            var vc=buf.getBuffer(i==0?RenderType.entityTranslucent(tex):RenderType.eyes(tex));
            float k=i==0?1:alpha;
            NaturalPowersRenderer.quad(vc,ps.last().pose(),(float)a.x,(float)a.y,(float)a.z,(float)b.x,(float)b.y,(float)b.z,
                (float)d.x,(float)d.y,(float)d.z,(float)e.x,(float)e.y,(float)e.z,0,1,1,0,k,k,k,alpha);
        }
    }
    void ring(Vec3 c,double r,boolean purple){
        decal(purple?"gravity_ring_purple":"shockwave_ring",c.add(0,.06,0),new Vec3(r,0,0),new Vec3(0,0,r));
    }
    void slash(String id,Vec3 c,Vec3 side,double r,double angle){
        double x=r*Math.cos(Math.toRadians(angle)),y=r*Math.sin(Math.toRadians(angle));
        decal("slash_"+id,c,side.scale(x).add(0,y,0),side.scale(-y*.32).add(0,x*.32,0));
    }
    void cracks(Vec3 c,double r){
        for(int i=0;i<8;i++){
            var v=radial(i*Math.PI/4).scale(r);
            SolVfxEngine.drawRibbon(buf,ps.last().pose(),SolVfxEngine.RIBBON_CRACK_DASHED,
                List.of(c,c.add(v.scale(.56)).add(radial(i).scale(.6)),c.add(v)),.13f,0xffdfbf,alpha,0);
        }
    }
    static boolean charge(PoseStack ps,MultiBufferSource buf,String key,Vec3 o,Vec3 hand,Vec3 mark,Vec3 dir,float f,float t){
        var scene=new MagicScene(ps,buf,.94f,t,0);
        double scale=ChargeSystem.scale(f);
        if(key.equals("nhat_viem")){
            scene.orb("viem_de",o.add(0,14+4*f,0),8+12*f,0);
            return true;
        }
        if(key.equals("tach_quang")){
            scene.orb("lang_kinh_quang",hand,.4+f,t);return true;
        }
        if(key.equals("xuyen_quang")){
            Vec3 shoulder=hand.add(dir.cross(UP).normalize().scale(.6));
            scene.model("quang_kiem",shoulder,(2.2+2.8*f)/SolBlockModel.heightOf("quang_kiem",2),yaw(dir),pitch(dir)+90);
            return true;
        }
        if(key.equals("thien_thach_giang")){
            scene.model("vong_trong_luc_fujitora",o,scale*.43,t,0);
            GravityRenderer.rocks(scene,o,t,20,5,unit(t/24));return true;
        }
        if(key.equals("phong_bo")){
            scene.model("vong_gio_ban_cau_3d",o,1,yaw(dir),0);return true;
        }
        if(key.equals("man_quang")){
            for(int i=0;i<15;i++){
                var start=o.add(radial(i*2.4).scale(5)).add(0,11,0);
                var v=mark.add(radial(i*2.4).scale(1.5)).subtract(start);
                scene.model("quang_kiem",start.add(v.scale(unit((t-i*1.5)/22))),1.2,yaw(v),pitch(v)+90);
            }
            return true;
        }
        if(key.equals("hoi_tu")){
            for(int i=0;i<3;i++)scene.model("vong_hao_quang_hoi_tu",mark.add(0,20+i*.7,0),(1+i*.35)*(1.6-.8*unit(t/44)),t*(i%2==0?1:-1),0);
            if(t>=44)scene.grounded("quang_tru_hoi_tu",mark,20,0);
            return true;
        }
        if(key.equals("han_phong")){
            scene.model("non_han_phong_3d",hand,1,yaw(dir),pitch(dir));return true;
        }
        scene.ring(o, 1.0 + 1.6 * f, false);
        return true;
    }

    void natural(String k,SolMagicNet.NaturalVfxPayload d,Vec3 o,Vec3 end,Vec3 f,float t,float u,float yaw){
        Vec3 side=new Vec3(-f.z,0,f.x),v=end.subtract(o);
        float rawRise=unit(t/8);
        float rise=1f-(1f-rawRise)*(1f-rawRise)*(1f-rawRise);
        float fly=unit(t/Math.max(1,d.durationTicks()));
        Vec3 pos=o.lerp(end,fly);
        switch(k){
            case "hoa_dan","hoa_cau","nhat_viem"->{
                boolean sun=k.equals("nhat_viem");
                int impact=sun?56:d.durationTicks();
                if(t<impact){
                    pos=SolLayers.firePoint(k,o,end,t,fly);
                    double h=k.equals("hoa_dan")?.68:d.rVis();
                    // Keep the reticle visible if a short cast carries the sun through the camera.
                    double distance=Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().distanceTo(pos);
                    var ball=new MagicScene(ps,buf,alpha*unit((distance/h-.52)*4),t,0);
                    ball.model(sun?"viem_de":"hoa_cau",pos,h/SolBlockModel.heightOf(sun?"viem_de":"hoa_cau",1),yaw,sun?0:pitch(v));
                    if(t>2&&distance>h*.85)ball.decal("fire_flame_ribbon",pos.subtract(v.normalize().scale(h*.6)),v.normalize().scale(h*.7),side.scale(h*.28));
                }else{
                    double r=d.rHit()*unit((t-impact)/14);
                    ring(end,r,false);
                    ring(end.add(0,.12,0),r*1.18,false);
                    cracks(end,r*0.85);
                    model("song_chan_dong_3d",end,r/5,0,0);
                    if(sun&&t<83){
                        if(t>64)model("song_chan_dong_3d",end.add(0,.32,0),3*unit((t-64)/16),22,0);
                        double baseR=Math.max(8.0,d.rHit()*0.55);
                        for(int i=0;i<7;i++){
                            double ang=i*2.39996+(i%3)*.18;
                            double rad=baseR+(i%3)*2.5;
                            Vec3 at=end.add(radial(ang).scale(rad));
                            at=new Vec3(at.x,groundY(end,at.x,at.z),at.z);
                            grounded("cot_lua_bung_3d",at,(11+(i%4)*2.5)*unit((t-56)/8)*unit((83-t)/9),i*41);
                        }
                    }
                }
            }
            case "hoa_quyen","hoa_bo"->{
                model(k.equals("hoa_bo")?"tuong_lua_manh":"quyen_hoa_3d",pos,1,yaw,pitch(v));
                decal("fire_flame_ribbon",o.lerp(pos,.5),pos.subtract(o).scale(.5),UP);
            }
            case "dien_cham","thiem_bo","lien_loi","loi_giang"->{
                if(k.equals("loi_giang"))grounded("cot_set_giang_3d",end,16,yaw);
                else model("tia_set_zig_zag_3d",pos,1,yaw,pitch(v));
                SolVfxEngine.drawRibbon(buf,ps.last().pose(),SolVfxEngine.RIBBON_LIGHTNING,List.of(o,o.lerp(end,.36).add(side.scale(.32)),o.lerp(end,.6).add(0,.2,0),end),.065f,0xaceaff,alpha,0);
            }
            case "thien_loi"->{
                double r=Math.max(15.0,d.rHit());
                ring(end,r*rise,false);
                model("may_giong_thien_loi",end.add(0,18,0),3.2,t*.25f,0);
                for(int i=0;i<4;i++){
                    Vec3 off=radial(i*Math.PI/2+.4).scale(r*0.65);
                    model("may_giong_thien_loi",end.add(off).add(0,19+(i%2)*2.5,0),2.4,-t*.18f+i*40,0);
                }
            }
            case "song_rut"->{
                float advance=unit(t/72.0);
                if(t<76)for(int sign:new int[]{-1,1}){
                    Vec3 at=o.add(side.scale(sign*26.0*(1.0-advance)));
                    at=new Vec3(at.x,groundY(o,at.x,at.z),at.z);
                    Vec3 camera=Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
                    double gap=Math.abs(camera.subtract(at).dot(side));
                    float clarity=camera.distanceToSqr(at)>121?1:unit((gap-3)/3);
                    new MagicScene(ps,buf,alpha*clarity,t,76).grounded("song_than_3_tang",at,(15.5+1.5*Math.sin(t*.18))*rise*unit((76-t)/8),yaw+sign*90);
                    decal("water_wave_ribbon",at.add(0,.18,0),f.scale(9.0),side.scale(1.8));
                }
                if(t>=72){
                    ring(o,18*unit((t-72)/18),false);
                    ring(o.add(0,.15,0),12*unit((t-72)/14),false);
                }
            }
            case "roi_trieu","hoi_luu","trieu_dao"->{
                if(k.equals("roi_trieu"))model("roi_nuoc_cong_3d",pos,1,yaw,pitch(v));
                else if(k.equals("hoi_luu"))model("xoay_nuoc_long_3d",end,1,t,0);
                else grounded("cot_xoay_trieu_dao",end,7*rise,t);
                decal("water_wave_ribbon",o.lerp(end,.5),v.scale(.5),UP.scale(.48));
            }
            case "mang_nuoc","vo_go","hop_linh"->{
                var mc=Minecraft.getInstance();var e=mc.level.getEntity(d.caster());
                if(e==mc.player&&mc.options.getCameraType().isFirstPerson())return;
                float bodyYaw=e instanceof net.minecraft.world.entity.LivingEntity le?-le.yBodyRot:yaw;
                if(k.equals("hop_linh")){
                    ps.pushPose();
                    ps.translate(o.x,o.y-0.95,o.z);
                    SolBlockModel.renderClip("than_giap_hop_linh",ps,buf,1.0f,bodyYaw,0,0,0.92f,LightTexture.FULL_BRIGHT,true,"loop",t);
                    ps.popPose();
                    return;
                }
                Vec3 anchor=o.add(0,-0.95,0);
                model(k.equals("vo_go")?"giap_vo_go_u":"mang_nuoc_bao_ve",anchor,1f,bodyYaw,0);
            }
            case "che_chu"->{
                ring(end,Math.max(4.0,d.rHit())*rise,false);
                model("khien_linh_che_chu",end.add(0,1.2,0),1.4f,t*1.2f,0);
            }
            case "muc_dem","bong_moi","lan_bong","nhat_thuc"->{
                boolean big=k.equals("nhat_thuc");
                double gy=groundY(end,end.x,end.z);
                model("dam_lay_bong",new Vec3(end.x,gy+.05,end.z),big?3.6:1,t*.5f,0);
                if(big){
                    double maxR=Math.max(16.0,d.rHit());
                    ring(new Vec3(end.x,gy,end.z),maxR*rise,true);
                    model("ho_den_xoay_3d",new Vec3(end.x,gy+6.5,end.z),2.2,t,0);
                    for(int i=0;i<9;i++){
                        double hash=Math.sin(i*19.19+d.seed()*0.001)*43758.5453;
                        double frac=hash-Math.floor(hash);
                        double ang=i*2.39996+(frac-0.5)*0.4;
                        double rad=maxR*(0.48+0.52*frac);
                        Vec3 at=end.add(radial(ang).scale(rad));
                        at=new Vec3(at.x,groundY(end,at.x,at.z),at.z);
                        grounded("gai_bong_toi",at,(4.0+(i%3)*1.8)*rise,i*53);
                    }
                }
            }
            case "doat_anh"->grounded("ban_tay_bong_keo",end,3*rise,yaw);
            case "tach_quang"->{
                model("lang_kinh_quang",o.add(f.scale(1.5)),1,t,0);
                int n=d.rHit()==1?0:(int)d.rVis();
                for(int i=-n;i<=n;i++){
                    Vec3 beam=v.yRot(i*.13f);
                    SolVfxEngine.drawRibbon(buf,ps.last().pose(),SolVfxEngine.RIBBON_SLASH_WHITE,List.of(o,o.add(beam)),.065f,0xffe789,alpha,0);
                }
            }
            case "man_quang"->model("lang_kinh_quang",end,1,yaw,0);
            case "hoi_tu"->grounded("quang_tru_hoi_tu",end,20,yaw);
            case "han_phong"->model("non_han_phong_3d",o,1,yaw,pitch(v));
            case "phong_bo"->model("vong_gio_ban_cau_3d",pos,1,yaw,0);
            case "tia_som","xuyen_quang","manh_suong","hat_gai","thach_quyen","xa_to","keo_chi","ghep_canh","mat_san"->{
                String id=switch(k){case "tia_som"->"tia_quang_ben_3d";case "xuyen_quang"->"quang_kiem";
                    case "manh_suong"->"manh_bang_dao_3d";case "hat_gai"->"hat_gai_moc_3d";
                    case "thach_quyen"->"quyen_thach_3d";case "ghep_canh"->"nhanh_gai_quat_3d";
                    case "mat_san"->"long_vu_roc";default->"mui_kim_xa_to";};
                model(id,pos,1,yaw,pitch(v)+(id.equals("quang_kiem")||id.equals("long_vu_roc")?90:0));
                if(k.equals("xa_to")||k.equals("keo_chi")){
                    SolVfxEngine.drawRibbon(buf,ps.last().pose(),SolVfxEngine.RIBBON_SLASH_WHITE,List.of(o,k.equals("keo_chi")?end:pos),0.045f,0xF0F4FF,alpha,0);
                }
            }
            case "bang_toai"->{
                if(t<28)new MagicScene(ps,buf,.96f).grounded("khoi_bang_giam",end,2.4*rise,yaw);
                else ring(end,unit((t-28)/10)*2,false);
            }
            case "dem_trang","dia_thanh","rung_thuc"->{
                boolean ice=k.equals("dem_trang"),wood=k.equals("rung_thuc");
                if(wood)grounded("hoa_rung_thuc",end.add(f.scale(2.5)),4.2*rise,t);
                int count=ice?12:wood?9:10;
                double maxR=ice?Math.max(15.0,d.rHit()):wood?Math.max(14.0,d.rHit()):Math.max(13.0,d.rHit());
                double minFrac=wood?0.50:0.48;
                ring(end,maxR*rise,false);
                if(!ice&&!wood)cracks(end,maxR*0.75*rise);
                for(int i=0;i<count;i++){
                    double hash=Math.sin(i*12.9898+d.seed()*0.001)*43758.5453;
                    double frac=hash-Math.floor(hash);
                    double ang=i*2.39996+(frac-0.5)*0.45;
                    double rad=maxR*(minFrac+(1.0-minFrac)*((i%3==0?0.35:i%3==1?0.68:0.95)*0.7+frac*0.3));
                    var at=end.add(radial(ang).scale(rad));
                    double gy=groundY(end,at.x,at.z);
                    double h=(wood?(3.2+frac*2.8):(3.8+frac*6.2))*unit((t-(i%8)*0.8)/9);
                    grounded(ice?"gai_bang_cum":wood?"re_moc_troi":"cot_da_bazan",new Vec3(at.x,gy-.6*h*(1-rise),at.z),h,(float)(frac*360.0));
                    if(ice&&i%4==0&&t<26)model("giao_bang_luc_giac",new Vec3(at.x,gy+7*(1-unit((t-14)/12)),at.z),1,(float)(frac*360.0),180);
                }
            }
            case "luoi_gio","doi_luong"->{model("luoi_gio_cong",pos,1,yaw,pitch(v));slash("wind_jade",pos,side,2,25);}
            case "mat_xoay","bao_cheo"->{
                double gy=groundY(end,end.x,end.z);
                if(k.equals("bao_cheo")){
                    double outerR=Math.max(15.0,d.rHit());
                    ring(new Vec3(end.x,gy,end.z),outerR*rise,false);
                    ring(new Vec3(end.x,gy+.2,end.z),outerR*0.6*rise,false);
                    model("mat_xoay_vong",new Vec3(end.x,gy+.2,end.z),7.0*rise/SolBlockModel.heightOf("mat_xoay_vong",6),t*2.4f,0);
                    model("mat_xoay_vong",new Vec3(end.x,gy+5.0,end.z),9.0*rise/SolBlockModel.heightOf("mat_xoay_vong",6),-t*3.0f,0);
                    model("mat_xoay_vong",new Vec3(end.x,gy+10.5,end.z),11.0*rise/SolBlockModel.heightOf("mat_xoay_vong",6),t*3.6f,0);
                    for(int i=0;i<14;i++){
                        float angle=i*(360f/14f)+t*2.8f;
                        double r=outerR*(0.52+(i%3)*0.22);
                        var point=new Vec3(end.x,gy+1.5+(i/13.0)*12.0,end.z).add(radial(Math.toRadians(angle)).scale(r));
                        model("luoi_gio_cong",point,1.8,angle+90,0);
                    }
                    for(int i=0;i<6;i++){
                        float a=i*60f+t*2.2f;
                        Vec3 sp=new Vec3(end.x,gy+2.5+(i%3)*3.2,end.z).add(radial(Math.toRadians(a)).scale(outerR*0.7));
                        slash("wind_jade",sp,radial(Math.toRadians(a+90)),3.8,i%2==0?22:-22);
                    }
                }else{
                    grounded("mat_xoay_vong",end,6,t*1.5f);
                }
            }
            case "re_neo","tru_bazan"->grounded(k.equals("re_neo")?"re_moc_troi":"cot_da_bazan",end,4*rise,yaw);
            case "bam_dat"->model("vong_bam_dat_3d",o,1,t*.5f,0);
            case "doi_chan"->{cracks(end,d.rHit()*rise);model("ranh_nut_dat_3d",end,1,yaw,0);}
            case "dau_gio"->{model("kim_dong_ho_tia_3d",pos,1,yaw,pitch(v));model("cau_thoi_gian_dau_gio",end,1,t,0);}
            case "tre_nhip"->model("vong_thoi_gian_julius",pos,1.1f,t*4f,pitch(v));
            case "khoanh_ngung"->{
                double r=Math.max(6.0,d.rHit());
                ring(end,r*rise,false);
                model("cau_thoi_gian_dau_gio",end.add(0,2.5,0),r*0.32,t*1.5f,0);
                model("vong_thoi_gian_julius",end.add(0,2.5,0),r*0.24,-t*2.0f,0);
            }
            case "nhip_kep"->{
                ps.pushPose();
                ps.translate(end.x,end.y+18.0,end.z);
                SolBlockModel.renderClip("dai_dong_ho_thien_the",ps,buf,3.5f,0,0,0,alpha,LightTexture.FULL_BRIGHT,true,"rewind",t%48f);
                ps.popPose();
                ring(end,21.0*rise,false);
            }
            case "nhay_buoc","dot_kich_khe","tam_diem_lien_tram"->{
                grounded("khe_xe_dich_chuyen_3d",o,2.4,yaw);
                grounded("khe_xe_dich_chuyen_3d",end,2.4,yaw);
                if(k.equals("tam_diem_lien_tram"))for(int i=-1;i<=1;i++)slash("cut_white",end.add(0,1,0),side,3.8,i*35);
            }
            case "hoan_linh"->{
                ps.pushPose();
                ps.translate(o.x,o.y,o.z);
                SolBlockModel.renderClip("dai_kich_ho_linh",ps,buf,2.2f,yaw,0,0,alpha,LightTexture.FULL_BRIGHT,true,"slash",Math.min(12f,t));
                ps.popPose();
                slash("sword_cyan",o.lerp(end,0.5),side,8.0,0);
            }
            case "dau_neo"->grounded("dau_neo_dich_chuyen",end,2*rise,yaw);
            case "anh_tra"->model("vong_ep_roi_anh_tra",end,1,t,t<6?0:180);
            case "quay_ve","gia_the"->{if(o.distanceToSqr(end)>1)grounded("phan_than_du_than",o,1.8,yaw);}
            case "du_than","song_kich","tam_anh","bach_anh"->ring(o,2.85*rise,false);
            case "lang_hoa","su_hoa"->ring(o,3*rise,false);
            case "goi_linh"->model("hao_quang_hop_linh",end,.85,t,0);
            case "giu_chot"->{
                float beatPhase=(t%6f)/6f;
                float thrust=0.75f*unit(Math.sin(beatPhase*Math.PI));
                // Dim trailing afterimage (background fists)
                ps.pushPose();
                ps.translate(o.x+f.x*0.75,o.y,o.z+f.z*0.75);
                SolBlockModel.renderClip("linh_quyen_barrage",ps,buf,1.08f,yaw,pitch(v),0,alpha*0.32f,LightTexture.FULL_BRIGHT,true,"loop",Math.max(0f,t-3f));
                ps.popPose();
                // Bright active leading punch pair surging forward
                ps.pushPose();
                ps.translate(o.x+f.x*(1.35+thrust),o.y,o.z+f.z*(1.35+thrust));
                SolBlockModel.renderClip("linh_quyen_barrage",ps,buf,1.42f,yaw,pitch(v),0,alpha,LightTexture.FULL_BRIGHT,true,"loop",t);
                ps.popPose();
                if(beatPhase>0.35f&&beatPhase<0.65f){
                    ring(o.add(f.scale(2.1+thrust)),0.85+0.45*beatPhase,false);
                }
            }
            case "truot_bang"->ring(o,1.5,false);
            case "luoi_to"->{
                double wr=Math.max(4.0,d.rHit());
                model("cum_to_dan_cheo_3d",end,Math.max(1.0,wr*0.35),yaw,0);
                ring(end,wr*rise,false);
                double gy=groundY(end,end.x,end.z)+0.18;
                for(int i=0;i<8;i++){
                    double a0=Math.toRadians(i*45.0);
                    double a1=a0+Math.PI*0.75;
                    Vec3 p0=new Vec3(end.x+Math.cos(a0)*wr*rise,gy,end.z+Math.sin(a0)*wr*rise);
                    Vec3 p1=new Vec3(end.x+Math.cos(a1)*wr*rise,gy+(i%2==0?1.6:0.3),end.z+Math.sin(a1)*wr*rise);
                    Vec3 mid=p0.lerp(p1,0.5).add(0,(i%2==0?2.2:0.9)*rise,0);
                    SolVfxEngine.drawRibbon(buf,ps.last().pose(),SolVfxEngine.RIBBON_SLASH_WHITE,List.of(p0,mid,p1),0.055f,0xF0F4FF,alpha*0.9f,0);
                }
            }
            case "khe_gay"->{
                Vec3 normal=v.cross(Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().subtract(o));
                normal=normal.lengthSqr()>1e-6?normal.normalize():new Vec3(0,1,0);
                Vec3 mid=o.lerp(end,.5);
                decal("slash_cut_red",mid,v.scale(.5),normal.scale(1.15));
                decal("slash_cut_white",mid.add(0,.01,0),v.scale(.5),normal.scale(.55));
                SolVfxEngine.drawRibbon(buf,ps.last().pose(),SolVfxEngine.RIBBON_SLASH_WHITE,List.of(o,end),0.09f,0xFFFFFF,alpha,0);
                for(double frac:new double[]{0.30,0.70}){
                    Vec3 p=o.lerp(end,frac);
                    Vec3 cDir=normal.scale(1.4).add(v.normalize().scale(0.8));
                    SolVfxEngine.drawRibbon(buf,ps.last().pose(),SolVfxEngine.RIBBON_SLASH_WHITE,List.of(p.subtract(cDir),p,p.add(cDir)),0.05f,0xFFD8D8,alpha*0.9f,0);
                }
            }
            case "dan_cheo"->{ // Thập Lục Thần Giáo (16 Holy Bullets converging on end)
                for(int i=0;i<16;i++){
                    double ang=(i/16.0)*Math.PI*2.0;
                    double rad=3.5+(i%2)*1.6;
                    Vec3 launch=o.add(side.scale(Math.cos(ang)*rad)).add(0,2.5+Math.sin(ang)*rad*0.7,0);
                    double prog=unit((t-i*0.5)/16.0);
                    Vec3 sp=launch.lerp(end,prog);
                    Vec3 sv=end.subtract(launch);
                    ps.pushPose();
                    ps.translate(sp.x,sp.y,sp.z);
                    SolBlockModel.renderClip("thap_luc_giao_to",ps,buf,0.85f,yaw(sv),pitch(sv),0,alpha,LightTexture.FULL_BRIGHT,true,"loop",t+i*2);
                    ps.popPose();
                    if(prog>0.05)SolVfxEngine.drawRibbon(buf,ps.last().pose(),SolVfxEngine.RIBBON_SLASH_WHITE,List.of(launch,sp),0.045f,i%2==0?0xFF6B8B:0xFFAE52,alpha*0.75f,0);
                }
            }
            case "thien_la"->{
                double maxR=Math.max(16.0,d.rHit());
                double r=Math.max(4.0,maxR-(maxR-4.0)*unit(t/220.0));
                double crownY=end.y+Math.max(18.0,r*1.12)*rise;
                // 18 physical silk ribs (every 20 deg)
                for(int i=0;i<18;i++){
                    double ang=Math.toRadians(i*20.0);
                    double footX=end.x+Math.sin(ang)*r;
                    double footZ=end.z+Math.cos(ang)*r;
                    double footY=groundY(end,footX,footZ)-0.6;
                    double ribH=Math.max(4.0,crownY-footY);
                    ps.pushPose();
                    ps.translate(end.x,footY,end.z);
                    ps.mulPose(com.mojang.math.Axis.YP.rotationDegrees(i*20f));
                    ps.scale(1.25f,(float)(ribH/7.5955),(float)(r/6.2));
                    model("long_chim_to",Vec3.ZERO,1,0,0);
                    ps.popPose();
                }
                // 36 dense vertical glowing silk strands arching to the crown (every 10 deg)
                for(int i=0;i<36;i++){
                    double ang=Math.toRadians(i*10.0);
                    double cos=Math.cos(ang), sin=Math.sin(ang);
                    double footX=end.x+sin*r;
                    double footZ=end.z+cos*r;
                    double footY=groundY(end,footX,footZ);
                    List<Vec3> pts=new java.util.ArrayList<>(9);
                    for(int s=0;s<=8;s++){
                        double arcF=s/8.0;
                        double rr=r*Math.cos(arcF*Math.PI*0.5);
                        double yy=footY+(crownY-footY)*Math.sin(arcF*Math.PI*0.5);
                        pts.add(new Vec3(end.x+sin*rr,yy,end.z+cos*rr));
                    }
                    SolVfxEngine.drawRibbon(buf,ps.last().pose(),SolVfxEngine.RIBBON_SLASH_WHITE,pts,0.065f,(i%2==0)?0xEEF4FF:0xFFD6E0,alpha*0.88f,0);
                }
                // 4 horizontal tension silk rings tightening the dome
                for(double hFrac:new double[]{0.18,0.42,0.66,0.88}){
                    double rr=r*Math.cos(hFrac*Math.PI*0.5);
                    double yy=end.y+(crownY-end.y)*Math.sin(hFrac*Math.PI*0.5);
                    List<Vec3> ringPts=new java.util.ArrayList<>(37);
                    for(int i=0;i<=36;i++){
                        double ang=Math.toRadians(i*10.0);
                        ringPts.add(new Vec3(end.x+Math.sin(ang)*rr,yy,end.z+Math.cos(ang)*rr));
                    }
                    SolVfxEngine.drawRibbon(buf,ps.last().pose(),SolVfxEngine.RIBBON_SLASH_WHITE,ringPts,0.075f,0xEEF4FF,alpha*0.9f,0);
                }
            }
            case "truy_dau"->model("dau_nanh_truy_dau",end,Math.max(1.0,d.rVis()*0.45),yaw,0);
            case "vo_suon","xe_moi","vuot_nang"->{
                boolean big=d.rVis()>=5.5f;
                double sz=Math.max(2.2,d.rVis()*0.55);
                if(big){
                    ring(pos,d.rVis()*0.65*rise,false);
                    for(int i=-1;i<=1;i++)slash(k.equals("vuot_nang")?"claw_gold":"claw_ice",pos,side,sz,i*32);
                }else for(int sign:new int[]{-1,1})slash(k.equals("vuot_nang")?"claw_gold":"claw_ice",pos,side,sz,sign*35);
            }
            case "uy_gam"->{
                model("vong_gam_nemea",o,Math.max(1.2,d.rVis()*0.25),t,0);
                ring(o,d.rVis()*rise,false);
                slash("claw_gold",pos,side,Math.max(3.0,d.rVis()*0.45),28);
            }
            case "bo_xuong"->{
                double sc=d.rVis()>=6f?1.8:1.0;
                model("bao_long_vu_3d",end,sc,yaw,0);
                model("song_chan_dong_3d",end,rise*sc,yaw,0);
                if(d.rVis()>=6f){ring(end,d.rVis()*rise,false);cracks(end,d.rVis()*0.75);}
            }
            case "ap_dao"->{
                double sc=d.rVis()>=6f?1.8:1.0;
                model("bui_chan_khong_lo",end,sc,yaw,0);
                if(d.rVis()>=6f){ring(end,d.rVis()*rise,false);cracks(end,d.rVis()*0.75);}
            }
            case "don_gio"->model("canh_gio_chan_3d",o,Math.max(1.2,d.rVis()*0.35),yaw,0);
            case "ung_hoa"->model("bao_long_vu_3d",o,1,t,0);
            default->ring(end,Math.max(.5,d.rHit())*rise,false);
        }
    }
}
