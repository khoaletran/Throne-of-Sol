package sol.magic;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import java.util.List;

record MagicScene(PoseStack ps, MultiBufferSource buf, float alpha, float age, float life) {
    MagicScene(PoseStack ps,MultiBufferSource buf,float alpha){this(ps,buf,alpha,0,0);}
    private void draw(String id,float scale,float yaw,float pitch){
        boolean organic=id.equals("hoa_rung_thuc")||id.equals("re_moc_troi")||id.equals("gai_bang_cum")
            ||id.equals("cot_da_bazan")||id.equals("nhanh_gai_quat_3d")||id.equals("choi_gai_cam_dat");
        float intro=organic?Math.min(24f,Math.max(12f,life*.30f)):Math.min(12f,life*.25f);
        float outro=organic?Math.min(18f,Math.max(10f,life*.25f)):Math.min(12f,life*.25f);
        if(life>0){intro=Math.min(intro,life*.5f);outro=Math.min(outro,life*.5f);}
        boolean spawn=age<intro,impact=life>0&&age>life-outro;
        String action=spawn?"spawn":impact?"impact":"loop";
        float time=organic&&!spawn&&!impact?age*.65f:age;
        var mesh=SolBlockModel.get(id);
        if(mesh==null)return;
        var clip=mesh.clips==null?null:mesh.clips.get(action);
        if(clip!=null){
            if(spawn)time=clip.ticks*age/Math.max(1f,intro);
            else if(impact)time=clip.ticks*(age-life+outro)/Math.max(1f,outro);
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

    void clip(String id,Vec3 pos,float size,float yaw,float pitch,float roll,String clip,float frame){
        ps.pushPose();
        ps.translate(pos.x,pos.y,pos.z);
        SolBlockModel.renderClip(id,ps,buf,size,yaw,pitch,roll,alpha,LightTexture.FULL_BRIGHT,true,clip,frame);
        ps.popPose();
    }
    void model(String id,Vec3 pos,double size,float yaw,float pitch){
        ps.pushPose();
        ps.translate(pos.x,pos.y,pos.z);
        draw(id,(float)size,yaw,pitch);
        ps.popPose();
    }
    void grounded(String id,Vec3 pos,double h,float yaw){
        onSurface(id,new Vec3(pos.x,groundY(pos,pos.x,pos.z),pos.z),h,yaw);
    }
    // Server anchors already include the collision or fluid surface height.
    // Searching above them again can snap the effect onto a roof.
    void onSurface(String id,Vec3 base,double height,float yaw){
        var mesh=SolBlockModel.get(id);
        if(mesh==null||height<=.001)return;
        float scale=(float)(height/mesh.height);
        model(id,base.add(0,-mesh.minY*scale,0),scale,yaw,0);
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
    void convergence(Vec3 mark,float time,float charge,float released,int quality){
        Vec3 sky=mark.add(0,NaturalPowersServer.LIGHT_HEIGHT,0);
        float drop=unit(released/NaturalPowersServer.LIGHT_DROP);
        float fade=unit((NaturalPowersServer.LIGHT_LIFE-released)/8);
        float elapsed=released-NaturalPowersServer.LIGHT_DROP;
        double pulse=elapsed<0?0:(elapsed%6)/6;
        var layer=new MagicScene(ps,buf,fade,time,0);
        for(int i=0;i<(quality==0?1:3);i++){
            double size=(1.6+i*1.1)*(1.65-.65*charge);
            layer.onSurface("vong_hao_quang_hoi_tu",sky.add(0,i*1.35,0),size*.74f,time*(i%2==0?2:-2));
        }
        Vec3 tip=sky.lerp(mark,drop);
        double distance=Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().subtract(mark).horizontalDistance();
        float visible=unit((distance-4)/4)*fade;
        if(drop>0 && visible>.01){
            ps.pushPose();
            ps.translate(tip.x,tip.y,tip.z);
            float width=(float)(2.3+.22*Math.cos(pulse*Math.PI*2))*unit(drop*2);
            ps.scale(width,drop*NaturalPowersServer.LIGHT_HEIGHT/SolBlockModel.heightOf("quang_tru_hoi_tu",5),width);
            new MagicScene(ps,buf,visible*.84f,time,0).draw("quang_tru_hoi_tu",1,time*2,0);
            ps.popPose();
        }
        var fx=new SolLayers(buf,ps.last().pose());
        var path=new java.util.ArrayList<Vec3>(33);
        fx.disk(sky,6,0,4,0xffcf47,.8*fade);
        fx.disk(tip,3.2,0,4,0xfff9cb,.9*visible);
        int count=quality==0?4:quality==1?8:12;
        for(int i=0;i<count;i++){
            double a=i*2*Math.PI/count;
            Vec3 edge=radial(a+time*.024);
            Vec3 foot=mark.add(edge.scale(4.5)).add(0,.12,0);
            double h=(time*.037+i*.618)%1;
            fx.disk(foot.add(0,4*h,0),.32*(1-h),a,6,0xffec83,fade);
            fx.disk(foot,.54,0,4,0xffcc53,.93*fade);
            Vec3 apex=sky.add(edge.scale(6.3));
            fx.disk(apex,.56,a,6,0xffee99,fade);
            path.clear();
            for(int j=0;j<=12;j++){
                double q=j/12.;
                if(released<0)path.add(apex.lerp(foot,q).add(radial(a+q*2+time*.07).scale(Math.sin(q*Math.PI)*1.65)));
                else path.add(sky.lerp(tip,q).add(radial(a+time*.045+q*.94).scale(4.4+.28*Math.sin(time*.38+q*7))));
            }
            fx.strip(path,released<0?.08:.28,i%3==0?0x9cecff:0xffb016,.83*fade,true);
            fx.strip(path,released<0?.028:.085,0xfffee9,fade,true);
            if(elapsed>=0){
                Vec3 base=mark.add(edge.scale(4.7));
                double rise=(1-h)*(2+4*charge);
                fx.strip(List.of(base,base.add(0,rise*.5,0),base.add(0,rise,0)),.13,0xffed98,fade,true);
            }
        }
        for(int i=0;i<2;i++){
            path.clear();
            double r=i==0?4.5:elapsed<0?3.6:4.5+3*pulse;
            for(int j=0;j<=32;j++)path.add(mark.add(radial(j*Math.PI/16).scale(r)).add(0,.12+i*.12,0));
            fx.strip(path,i==0?.15:.23,i==0?0xffce4b:0xfff5c2,fade*(i==0?1:1-pulse),false);
        }
    }

    // The unscaled sphere still determines the impact and the view for other players.
    static double sunRadius(int caster,Vec3 at,double r){
        var mc=Minecraft.getInstance();
        if(mc.player==null||mc.player.getId()!=caster||!mc.options.getCameraType().isFirstPerson())return r;
        return Math.min(r,mc.gameRenderer.getMainCamera().getPosition().distanceTo(at)*.37);
    }
    static boolean charge(PoseStack ps,MultiBufferSource buf,String key,Vec3 o,Vec3 hand,Vec3 mark,Vec3 dir,float f,float t,int caster){
        var scene=new MagicScene(ps,buf,.94f,t,0);
        double scale=ChargeSystem.scale(f);
        if(key.equals("nhat_viem")){
            Vec3 sun=o.add(0,14+4*f,0);
            double radius=sunRadius(caster,sun,4+6*f);
            scene.orb("viem_de",sun,2*radius,t*1.4f);
            var corona=SkillLayers.open(scene,caster,0xff891f,sun);
            if(corona!=null)corona.sun(sun,radius);
            for(int i=0;i<3;i++){
                double a=t*.13+i*2.094;
                var edge=radial(a);
                scene.decal("fire_flame_ribbon",o.add(edge.scale(1.6+f)).add(0,5+2*f,0),
                    UP.scale(4+2*f),radial(a+1.57).scale(.24+.32*f));
            }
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
            Vec3 go=new Vec3(o.x,groundY(o,o.x,o.z),o.z);
            double gs=scale*.43;
            var gmesh=SolBlockModel.get("vong_trong_luc_fujitora");
            double goff=gmesh!=null?-gmesh.minY*gs:0;
            scene.model("vong_trong_luc_fujitora",go.add(0,goff,0),gs,t,0);
            GravityRenderer.rocks(scene,go,t,20,5,unit(t/24));return true;
        }
        if(key.equals("phong_bo")){
            Vec3 cross=radial(Math.toRadians(yaw(dir)+90));
            var wind=new SolLayers(buf,ps.last().pose());
            for(int sign:new int[]{-1,1}){
                Vec3 wing=o.add(0,.84,0).add(cross.scale(.62*sign));
                wind.strip(List.of(wing,wing.subtract(dir.scale(.85)).add(cross.scale(sign*.18)),
                    wing.subtract(dir.scale(1.82)).add(0,.15*Math.sin(t*.33),0)),.105,0xaaffef,.82,true);
            }
            return true;
        }
        if(key.equals("truot_bang")){
            var side=dir.cross(UP).normalize().scale(.14);
            for(int foot=-1;foot<=1;foot+=2)
                scene.clip("luoi_bang_got",o.add(side.scale(foot)),.55f,yaw(dir),0,0,t<4?"spawn":"loop",t<4?t:t-4);
            scene.ring(o,1.5,false);return true;
        }
        if(key.equals("man_quang")){
            if(mark.y>=Minecraft.getInstance().level.getMinBuildHeight()){
                scene.ring(mark,NaturalPowersServer.RAIN_RADIUS,false);
                scene.ring(mark,.55+.1*Math.sin(t*.4),false);
            }
            return true;
        }
        if(key.equals("hoi_tu")){
            if(mark.y()>=Minecraft.getInstance().level.getMinBuildHeight())scene.convergence(mark,t,f,-1,FxOptions.source(caster));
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
                    var mc=Minecraft.getInstance();
                    double distance=mc.gameRenderer.getMainCamera().getPosition().distanceTo(pos);
                    // Limit apparent size only for the caster looking down the flight path.
                    if(sun)h=2*sunRadius(d.caster(),pos,h*.5);
                    else if(mc.options.getCameraType().isFirstPerson() && mc.player.getId()==d.caster())
                        h=Math.min(h,Math.max(.35,distance*.48));
                    if(h<.01)return;
                    var ball=new MagicScene(ps,buf,alpha*unit((distance/h-.52)*4),t,0);
                    if(k.equals("hoa_dan"))new MagicScene(ps,buf,ball.alpha,t,impact).model("hat_lua_phi_tien",pos,.83,yaw,pitch(v));
                    else ball.model(sun?"viem_de":"hoa_cau",pos,h/SolBlockModel.heightOf(sun?"viem_de":"hoa_cau",1),yaw,sun?0:pitch(v));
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
                if(k.equals("hoa_quyen"))onSurface("ranh_nut_dat_3d",pos,1,yaw);
                model(k.equals("hoa_bo")?"tuong_lua_manh":"quyen_hoa_3d",pos,1,yaw,pitch(v));
                decal("fire_flame_ribbon",o.lerp(pos,.5),pos.subtract(o).scale(.5),UP);
            }
            case "dien_cham","thiem_bo","lien_loi","loi_giang"->{
                if(k.equals("lien_loi") && d.rHit()<1)model("nut_phan_loi",end,.78,yaw,0);
                if(k.equals("thiem_bo")){
                    for(int sign:new int[]{-1,1})clip("vay_dien_thiem_bo",pos.add(side.scale(.48*sign)).add(0,.23,0),
                        .8f,yaw,0,sign*28,t<2?"spawn":"loop",t<2?t:t-2);
                }
                if(k.equals("loi_giang"))onSurface("cot_set_giang_3d",end,16,yaw);
                else model("tia_set_zig_zag_3d",pos,1,yaw,pitch(v));
                SolVfxEngine.drawRibbon(buf,ps.last().pose(),SolVfxEngine.RIBBON_LIGHTNING,List.of(o,o.lerp(end,.36).add(side.scale(.32)),o.lerp(end,.6).add(0,.2,0),end),.065f,0xaceaff,alpha,0);
            }
            case "thien_loi"->{
                double r=Math.max(15.0,d.rHit());
                ring(end,r*rise,false);
                model("may_giong_thien_loi",end.add(0,18,0),3.2,t*.25f,0);
                for(int i=0;i<(FxOptions.source(d.caster())==0?0:4);i++){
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
            case "hoi_luu"->onSurface("xoay_nuoc_long_3d",end,SolBlockModel.heightOf("xoay_nuoc_long_3d",1),t);
            case "trieu_dao"->onSurface("cot_xoay_trieu_dao",end,7*rise,t);
            case "roi_trieu"->{
                model("roi_nuoc_cong_3d",pos,1,yaw,pitch(v));
                decal("water_wave_ribbon",o.lerp(end,.5),v.scale(.5),UP.scale(.48));
            }
            case "mang_nuoc","vo_go"->{
                var mc=Minecraft.getInstance();var e=mc.level.getEntity(d.caster());
                if(e==mc.player&&mc.options.getCameraType().isFirstPerson())return;
                float bodyYaw=e instanceof net.minecraft.world.entity.LivingEntity le?-le.yBodyRot:yaw;
                Vec3 anchor=o.add(0,-0.95,0);
                model(k.equals("vo_go")?"giap_vo_go_u":"mang_nuoc_bao_ve",anchor,1f,bodyYaw,0);
            }
            case "che_chu"->{
                Vec3 base=end.add(0,.07,0);
                ring(base,d.rHit(),false);
                double r=1.1+.12*rise;
                model("tru_lenh_linh_tran",base.subtract(radial(Math.toRadians(yaw)).scale(.98)),.85,yaw,0);
                decal("ho_linh_anchor",base,new Vec3(r,0,0),new Vec3(0,0,r));
            }
            case "lan_bong"->model("nep_bong_lan",end,1,yaw,0);
            case "bong_moi"->{
                onSurface("dam_lay_bong",end,1.05,yaw);
                for(int sign:new int[]{-1,1})grounded("ban_tay_bong_keo",end.add(side.scale(sign*1.2)),2.5*rise,yaw+sign*90);
            }
            case "muc_dem","nhat_thuc"->{
                boolean big=k.equals("nhat_thuc");
                double gy=end.y;
                model("dam_lay_bong",new Vec3(end.x,gy+.05,end.z),big?3.6:1,t*.5f,0);
                if(big){
                    double maxR=Math.max(16.0,d.rHit());
                    ring(new Vec3(end.x,gy,end.z),maxR*rise,true);
                    onSurface("ho_den_xoay_3d",end,2.2*SolBlockModel.heightOf("ho_den_xoay_3d",1),t);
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
            case "hoi_tu"->convergence(end,t+32,1,t,FxOptions.source(d.caster()));
            case "tia_som","xuyen_quang","tach_quang"->{
                boolean prism=k.equals("tach_quang");
                Vec3 axis=v.normalize(), lateral=axis.cross(UP).normalize();
                if(lateral.lengthSqr()<.01)lateral=new Vec3(1,0,0);
                Vec3 up=lateral.cross(axis);
                double radius=prism?.38:d.rHit();
                int tint=prism?switch((int)d.rHit()){case 1,4->0x7beaff;case 2,5->0xff9cd5;default->0xffdd62;}:0xffeb92;
                Vec3 start=prism&&d.rHit()>0?o:o.add(axis.scale(Math.min(.85,v.length()*.3)));
                if(prism && d.rHit()==0){
                    model("lang_kinh_quang",end,1.15*unit(t/3),t*9,0);
                    for(int i=0;i<3;i++)slash("cut_white",end,lateral,unit(t/5)*1.6,t*4+i*60);
                }
                if(!prism){
                    Vec3 tip=o.lerp(end,unit(t/3));
                    if(k.equals("xuyen_quang"))model("quang_kiem",t>10?end:tip,1,yaw(v),pitch(v)+90);
                    else model("tia_quang_ben_3d",tip,1,yaw(v),pitch(v));
                }
                for(int i=0;i<3;i++){
                    double a=i*2.094+t*.20;
                    Vec3 off=lateral.scale(Math.cos(a)*radius).add(up.scale(Math.sin(a)*radius));
                    SolVfxEngine.drawRibbon(buf,ps.last().pose(),SolVfxEngine.RIBBON_SLASH_WHITE,
                        List.of(start,start.lerp(end,.46).add(off),end),.052f,tint,alpha,0);
                }
                SolVfxEngine.drawRibbon(buf,ps.last().pose(),SolVfxEngine.RIBBON_SLASH_WHITE,List.of(start,end),.09f,0xfff9e1,alpha,0);
            }
            case "man_quang"->{
                if(d.durationTicks()!=NaturalPowersServer.SWORD_LIFE){
                    model("lang_kinh_quang",end,1,yaw,0);
                    return;
                }
                float dt=t-NaturalPowersServer.SWORD_FLIGHT;
                float phase=unit(t/NaturalPowersServer.SWORD_FLIGHT);
                Vec3 axis=v.normalize(),tip=o.lerp(end,phase*phase);
                if(dt<3)clip("kiem_mua_quang",tip.subtract(axis.scale(1.9)),1.9f,yaw(v),pitch(v),0,
                    t<3?"spawn":dt<0?"loop":"impact",t<3?t:dt<0?t-3:dt);
                if(dt<1){
                    var glow=new SolLayers(buf,ps.last().pose());
                    Vec3 hilt=tip.subtract(axis.scale(2.2));
                    var trail=List.of(tip,hilt,hilt.subtract(axis.scale(1.5)),hilt.subtract(axis.scale(4.0)));
                    glow.strip(trail,.58,0xffb317,.83*alpha,true);
                    glow.strip(trail,.18,0xfff8cb,alpha,true);
                    glow.disk(hilt,1.3,0,4,0xffcc40,.82*alpha);
                    glow.disk(hilt,.56,0,4,0xfffcde,alpha);
                    glow.disk(tip,.44,0,4,0xfff594,alpha);
                }
                if(dt>=0){
                    double wave=unit(dt/7);
                    ring(end,d.rHit()*wave,false);
                    int rays=FxOptions.source(d.caster())==0?4:8;
                    for(int i=0;i<rays;i++){
                        Vec3 ray=radial(i*Math.PI*2/rays+d.seed()%7);
                        Vec3 a=end.add(ray.scale(.15+wave*1.7)).add(0,.1,0);
                        Vec3 b=a.add(ray.scale(1.7*(1-wave))).add(0,(i%2==0?2.4:1.1)*(1-wave),0);
                        if(wave<1)SolVfxEngine.drawRibbon(buf,ps.last().pose(),SolVfxEngine.RIBBON_SLASH_WHITE,List.of(a,b),.095f,0xffdb70,alpha,0);
                    }
                }
            }
            case "han_phong"->model("non_han_phong_3d",o,1,yaw,pitch(v));
            case "phong_bo"->model("vong_gio_ban_cau_3d",pos,1,yaw,0);
            case "keo_chi"->{
                float flight=Math.min(8,d.durationTicks()*.5f);
                Vec3 head=o.lerp(end,unit(t/flight));
                boolean latched=d.durationTicks()==80;
                String phase=t<3?"spawn":t<flight?"loop":t>life-4?"impact":!latched?"loop":t<flight+3?"latch":"hold";
                float frame=switch(phase){case "latch"->t-flight;case "hold"->t-flight-3;case "impact"->t-life+4;default->t;};
                clip("moc_to_ba_nganh",head,.68f,latched?yaw(v):yaw,pitch(v),0,phase,frame);
                Vec3 eye=head.subtract(v.normalize().scale(.34));
                if(head.distanceToSqr(o)>.16)SolVfxEngine.drawRibbon(buf,ps.last().pose(),SolVfxEngine.RIBBON_SLASH_WHITE,List.of(o,eye),.04f,0xF0F4FF,alpha,0);
            }
            case "manh_suong","thach_quyen","xa_to","mat_san"->{
                String id=switch(k){
                    case "manh_suong"->"manh_bang_dao_3d";
                    case "thach_quyen"->"quyen_thach_3d";
                    case "mat_san"->"long_vu_roc";default->"mui_kim_xa_to";};
                model(id,pos,1,yaw,pitch(v)+(id.equals("long_vu_roc")?90:0));
                if(k.equals("xa_to")){
                    SolVfxEngine.drawRibbon(buf,ps.last().pose(),SolVfxEngine.RIBBON_SLASH_WHITE,List.of(o,pos),0.045f,0xF0F4FF,alpha,0);
                }
            }
            case "bang_toai"->{
                if(d.rHit()<2){
                    if(t<28)new MagicScene(ps,buf,.96f).onSurface("khoi_bang_giam",end,2.4*rise,yaw);
                }else{
                    float burst=unit((t-28)/10);
                    ring(end,d.rHit()*(t<28?rise:burst),false);
                    if(t<28)ring(end,d.rHit()*(1-t/28),false);
                    int count=FxOptions.source(d.caster())==0?6:12;
                    for(int i=0;i<count;i++){
                        Vec3 ray=radial(i*2*Math.PI/count);
                        Vec3 at=end.add(ray.scale(d.rHit()*(.84+burst*.4))).add(0,burst*(1-burst)*6,0);
                        double size=(i%2==0?1.4:.86)*rise*(1-burst);
                        model("manh_bang_dao_3d",at.add(0,size*.53,0),size,yaw(ray),-74+burst*54);
                    }
                }
            }
            case "dem_trang","dia_thanh","rung_thuc"->{
                boolean ice=k.equals("dem_trang"),wood=k.equals("rung_thuc");
                if(wood){
                    float fp=unit(t/24.0);
                    float fe=1f-(1f-fp)*(1f-fp);
                    grounded("hoa_rung_thuc",end.add(f.scale(2.5)),4.2*fe,t*.35f);
                }
                int count=FxOptions.source(d.caster())==0?5:ice?12:wood?9:10;
                double maxR=ice?Math.max(15.0,d.rHit()):wood?Math.max(14.0,d.rHit()):Math.max(13.0,d.rHit());
                double minFrac=wood?0.50:0.48;
                ring(end,maxR*rise,false);
                if(!ice&&!wood){double phase=(t%15)/15.;cracks(end,maxR*unit(Math.min(phase*1.25,(1-phase)*5)));}
                for(int i=0;i<count;i++){
                    double hash=Math.sin(i*12.9898+d.seed()*0.001)*43758.5453;
                    double frac=hash-Math.floor(hash);
                    double ang=i*2.39996+(frac-0.5)*0.45;
                    double rad=maxR*(minFrac+(1.0-minFrac)*((i%3==0?0.35:i%3==1?0.68:0.95)*0.7+frac*0.3));
                    var at=end.add(radial(ang).scale(rad));
                    double gy=groundY(end,at.x,at.z);
                    double rt=wood?unit((t-(i%8)*2.2)/18.0):unit((t-(i%8)*0.8)/9);
                    double re=wood?(1.0-(1.0-rt)*(1.0-rt)):rt;
                    double h=(wood?(3.2+frac*2.8):(3.8+frac*6.2))*re;
                    grounded(ice?"gai_bang_cum":wood?"re_moc_troi":"cot_da_bazan",new Vec3(at.x,gy-.6*h*(1-rise),at.z),h,(float)(frac*360.0));
                    if(ice&&i%4==0&&t<26)model("giao_bang_luc_giac",new Vec3(at.x,gy+7*(1-unit((t-14)/12)),at.z),1,(float)(frac*360.0),180);
                }
            }
            case "doi_luong"->model("canh_be_luong",pos,1.45,yaw,pitch(v));
            case "luoi_gio"->{model("luoi_gio_cong",pos,1,yaw,pitch(v));slash("wind_jade",pos,side,2,25);}
            case "mat_xoay","bao_cheo"->{
                double gy=end.y;
                if(k.equals("bao_cheo")){
                    double outerR=Math.max(15.0,d.rHit());
                    ring(new Vec3(end.x,gy,end.z),outerR*rise,false);
                    ring(end,outerR*(t<100?1-unit((t%20)/20):unit((t-100)/20)),false);
                    double beat=.5+.5*Math.cos(t*Math.PI/10);
                    onSurface("mat_xoay_vong",end,7*rise,t*2.4f);
                    model("mat_xoay_vong",new Vec3(end.x,gy+5.0,end.z),9.0*rise/SolBlockModel.heightOf("mat_xoay_vong",6),-t*3.0f,0);
                    model("mat_xoay_vong",new Vec3(end.x,gy+10.5,end.z),11.0*rise/SolBlockModel.heightOf("mat_xoay_vong",6),t*3.6f,0);
                    int blades=FxOptions.source(d.caster())==0?5:10;
                    for(int i=0;i<blades;i++){
                        float angle=i*(360f/blades)+t*2.8f;
                        double r=outerR*(0.52+(i%3)*0.22);
                        var point=new Vec3(end.x,gy+1.5+beat+(i/(double)blades)*12.0,end.z).add(radial(Math.toRadians(angle)).scale(r));
                        model("luoi_gio_cong",point,1.8,angle+90,0);
                    }
                    for(int i=0;i<6;i++){
                        float a=i*60f+t*2.2f;
                        Vec3 sp=new Vec3(end.x,gy+2.5+(i%3)*3.2,end.z).add(radial(Math.toRadians(a)).scale(outerR*0.7));
                        slash("wind_jade",sp,radial(Math.toRadians(a+90)),3.8,i%2==0?22:-22);
                    }
                }else{
                    onSurface("mat_xoay_vong",end,6,t*1.5f);
                }
            }
            case "re_neo","tru_bazan"->{
                float pp=unit(t/16.0);
                float pe=1f-(1f-pp)*(1f-pp);
                onSurface(k.equals("re_neo")?"re_moc_troi":"cot_da_bazan",end,4*pe,yaw);
            }
            case "ghep_canh"->{
                float close=unit((t-6)/20.0),fade=unit((44-t)/10.0);
                ring(end,5*rise,false);
                for(int i=0;i<8;i++){
                    Vec3 ray=radial(i*Math.PI/4);
                    Vec3 at=end.add(ray.scale(4.6-3.6*close));
                    onSurface("re_moc_troi",at,(1.4+close)*rise*fade,yaw(ray));
                    model("nhanh_gai_quat_3d",at.add(0,1.25*rise,0),rise*fade,yaw(ray)+180,-50+close*60);
                }
                if(t>=14&&t<30){
                    double snap=Math.sin((t-14)*Math.PI/16.0);
                    for(int i=0;i<3;i++){
                        Vec3 dir=radial(i*Math.PI*2/3);
                        model("nhanh_gai_quat_3d",end.add(dir.scale(3*(1-snap))).add(0,4-3*snap,0),
                            2*fade,yaw(dir)+180,65);
                    }
                }
                if(t>=24)ring(end,5*unit((t-24)/10.0),false);
                if(t>=26)for(int i=0;i<12;i++)onSurface("re_moc_troi",end.add(radial(i*Math.PI/6).scale(3.7)),
                    2.5*Math.sin(Math.min(1,(t-26)/14.0)*Math.PI),i*30);
            }
            case "bam_dat"->{
                if(d.durationTicks()==14){
                    double wave=unit(t/13);
                    ring(end,d.rHit()*wave,false);
                    for(int i=0;i<8;i++)onSurface("cot_da_bazan",end.add(radial(i*Math.PI/4).scale(d.rHit()*wave)),
                        1.2*Math.sin(wave*Math.PI),i*45);
                }else model("vong_bam_dat_3d",o,1,t*1.5f,0);
            }
            case "doi_chan"->{
                for(int i=1;i<=Math.min(16,(int)t);i+=2){
                    Vec3 at=o.lerp(end,i/16.);
                    onSurface("ranh_nut_dat_3d",at,.85,yaw);
                    onSurface("phien_da_doi_chan",at,1.1*unit((t-i)/3.),yaw);
                }
            }
            case "thon_nhat"->{
                var caster=Minecraft.getInstance().level.getEntity(d.caster());
                Vec3 head=caster==null?o:caster.position();
                ring(o,7*unit((16-t)/8),false);
                model("ham_nanh_fenrir",head.add(0,1,0),2.4*rise,yaw,0);
                for(int j=-1;j<=1;j++)slash("cut_white",head.add(0,1.5+j*.6,0),side,4*rise,35);
            }
            case "kim_su_chan_the"->{
                cracks(o,12*rise);
                for(int i=0;i<3;i++){
                    float phase=unit((t-4-i*8)/12);
                    if(phase<=0||phase>=1)continue;
                    ring(o.add(0,.12+i*.14,0),(4+i*4)*phase,true);
                    for(int j=0;j<12;j++){
                        var point=o.add(radial(j*Math.PI/6+i*.27).scale((4+i*4)*phase));
                        grounded("cot_da_bazan",point,2.8*Math.sin(Math.PI*phase),j*30);
                    }
                }
            }
            case "thien_bang_ngu_bao"->{onSurface("mat_xoay_vong",end,5*rise,t*5);ring(end,10,false);
                var wind=new SolLayers(buf,ps.last().pose());
                for(int j=0;j<5;j++){
                    var path=new java.util.ArrayList<Vec3>();
                    for(int i=0;i<=20;i++){
                        double q=i/20.;
                        path.add(end.add(radial(t*.16+j*1.257+q*3).scale((2+q*8)*rise)).add(0,q*q*11,0));
                    }
                    wind.strip(path,.19,0x9af4ff,.8*alpha,true);
                }}
            case "dau_gio","tre_nhip"->{
                double r=d.rHit()*unit(t/3);
                ring(end,r,false);
                if(k.equals("dau_gio"))orb("cau_thoi_gian_dau_gio",end,r*1.35,t*2);
                ps.pushPose();
                ps.translate(end.x,end.y,end.z);
                ps.mulPose(Axis.YP.rotationDegrees(yaw));
                ps.mulPose(Axis.ZP.rotationDegrees(t*(k.equals("dau_gio")?3:-8)));
                float scale=(float)(r/2);
                model("vong_thoi_gian_julius",new Vec3(0,-2.055*scale,0),scale,0,0);
                ps.popPose();
            }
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
                if(k.equals("tam_diem_lien_tram"))model("neo_tam_diem",end,1.18,yaw,0);
                if(k.equals("tam_diem_lien_tram"))for(int i=-1;i<=1;i++)slash("cut_white",end.add(0,1,0),side,3.8,i*35);
            }
            case "hoan_linh"->{
                ps.pushPose();
                ps.translate(o.x,o.y,o.z);
                SolBlockModel.renderClip("dai_kich_ho_linh",ps,buf,2.2f,yaw,0,0,alpha,LightTexture.FULL_BRIGHT,true,"slash",Math.min(12f,t));
                ps.popPose();
                slash("sword_cyan",o.lerp(end,0.5),side,8.0,0);
            }
            case "dau_neo"->{
                if(d.durationTicks()==16){
                    ring(o,2*rise,true);ring(end,2*rise,true);
                }else{
                    onSurface("dau_neo_dich_chuyen",end,1.4*rise,yaw);
                    ring(end,.92+.08*Math.sin(t*.12),true);
                }
            }
            case "anh_tra"->model("vong_ep_roi_anh_tra",end,1,t,t<6?0:180);
            case "quay_ve"->{
                model("neo_dong_ho_cat",end.add(.58,.3,0),.8,yaw,0);
                Vec3 echo=d.durationTicks()==200?end:o;
                Vec3 eye=Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
                if(t<18 && eye.subtract(echo).horizontalDistance()>.65)grounded("phan_than_du_than",echo,1.8,yaw);
            }
            case "gia_the"->{
                model("manh_guong_gia_the",o,1,yaw,0);
                if(o.distanceToSqr(end)>.25)model("manh_guong_gia_the",end,1,yaw+180,0);
            }
            case "du_than","song_kich","tam_anh","bach_anh"->ring(o,2.85*rise,false);
            case "lang_hoa","su_hoa"->ring(o,3*rise,false);
            case "goi_linh"->model("hao_quang_hop_linh",end,.85,t,0);
            case "giu_chot"->{
                float beatPhase=unit(t/4);
                Vec3 axis=v.normalize();
                Vec3 across=axis.cross(UP).normalize();
                if(across.lengthSqr()<.01)across=new Vec3(1,0,0);
                Vec3 vertical=across.cross(axis);
                float thrust=0.75f*unit(Math.sin(beatPhase*Math.PI));
                for(int sign:new int[]{-1,1}){
                    Vec3 trail=o.add(axis.scale(.92+thrust)).add(across.scale(.39*sign));
                    decal("spirit_knuckle_wake",trail,axis.scale(.74),vertical.scale(.18));
                }
                if(SpellMotion.quality()>0 && !SolMagicClient.reducedFlash){
                ps.pushPose();
                ps.translate(o.x+axis.x*.75,o.y+axis.y*.75,o.z+axis.z*.75);
                SolBlockModel.renderClip("linh_quyen_barrage",ps,buf,1.08f,yaw,pitch(v),0,alpha*0.32f,LightTexture.FULL_BRIGHT,true,"loop",Math.max(0f,t-3f));
                ps.popPose();
                }
                // Bright active leading punch pair surging forward
                ps.pushPose();
                ps.translate(o.x+axis.x*(1.35+thrust),o.y+axis.y*(1.35+thrust),o.z+axis.z*(1.35+thrust));
                SolBlockModel.renderClip("linh_quyen_barrage",ps,buf,1.42f,yaw,pitch(v),0,alpha,LightTexture.FULL_BRIGHT,true,"loop",t);
                ps.popPose();
            }
            case "truot_bang"->ring(o,1.5,false);
            case "luoi_to"->{
                Vec3 head=o.lerp(end,unit(t/2));
                Vec3 tail=o.lerp(end,unit((t-1.35)/2));
                if(head.distanceToSqr(tail)>.001)
                    SolVfxEngine.drawRibbon(buf,ps.last().pose(),SolVfxEngine.RIBBON_SLASH_WHITE,
                        List.of(tail,tail.lerp(head,.5),head),.047f,0xEFF5FF,alpha,0);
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
            case "dan_cheo"->{
                if(t>=12)ring(end,d.rHit()*unit((t-12)/12),false);
                int count=FxOptions.source(d.caster())==0?2:3;
                for(int i=0;i<count;i++){
                    double ang=i*Math.PI*2/count;
                    double rad=3.5+(i%2)*1.6;
                    Vec3 launch=o.add(side.scale(Math.cos(ang)*rad)).add(0,2.5+Math.sin(ang)*rad*0.7,0);
                    double prog=unit((t-i*4)/12.0);
                    if(t>=16+i*4)continue;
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
                double r=SupernaturalPowersServer.silkRadius(d.rHit(),t);
                double crownY=end.y+SupernaturalPowersServer.silkHeight(r,t);
                // Camera-facing strips keep the entire contact surface visible, including from inside.
                var silk=new SolLayers(buf,ps.last().pose());
                int level=FxOptions.source(d.caster()),strands=level==0?24:36;
                double[] feet=new double[strands];
                List<Vec3> pts=new java.util.ArrayList<>(37);
                for(int i=0;i<strands;i++){
                    double ang=i*Math.PI*2/strands;
                    double cos=Math.cos(ang), sin=Math.sin(ang);
                    double footY=feet[i]=SupernaturalPowersServer.silkFloor(Minecraft.getInstance().level,end,end.x+sin*r,end.z+cos*r);
                    pts.clear();
                    for(int s=0;s<=8;s++){
                        double arcF=s/8.0;
                        double rr=r*Math.cos(arcF*Math.PI*0.5);
                        double yy=footY+(crownY-footY)*Math.sin(arcF*Math.PI*0.5);
                        pts.add(new Vec3(end.x+sin*rr,yy,end.z+cos*rr));
                    }
                    silk.strip(pts,.145,i%2==0?0xdefaff:0xffaacf,alpha*.91,false);
                }
                // 4 horizontal tension silk rings tightening the dome
                for(double hFrac:new double[]{0.18,0.42,0.66,0.88}){
                    double rr=r*Math.cos(hFrac*Math.PI*0.5);
                    double fraction=Math.sin(hFrac*Math.PI*.5);
                    pts.clear();
                    for(int i=0;i<=strands;i++){
                        double ang=i*Math.PI*2/strands;
                        double base=feet[i%strands],yy=base+(crownY-base)*fraction;
                        pts.add(new Vec3(end.x+Math.sin(ang)*rr,yy,end.z+Math.cos(ang)*rr));
                    }
                    silk.strip(pts,.14,0xe5efff,alpha*.95,false);
                }
            }
            case "truy_dau"->model("dau_nanh_truy_dau",end,Math.max(1.0,d.rVis()*0.45),yaw,0);
            case "xe_moi","vuot_nang"->{
                // The server sends a fixed cone axis. Move within that cone, even when aiming vertically.
                if(t>=d.durationTicks())break;
                boolean bite=k.equals("xe_moi");
                float reach=d.rHit(),size=reach>5?1.55f:1.03f;
                Vec3 axis=v.normalize();
                Vec3 lateral=radial(Math.toRadians(yaw+90));
                float swing=unit((t-1)/7);
                float arc=1-2*swing*swing*(3-2*swing);
                Vec3 at=o.add(axis.scale(reach*(.53+.13*Math.sin(swing*Math.PI))));
                if(!bite)at=at.add(lateral.scale(arc*reach*.28)).add(0,arc*.42,0);
                float intro=bite?3:4;
                String clip=t<intro?"spawn":t<5?"loop":"impact";
                float frame=t<intro?t:t<5?t-intro:Math.min(5,t-5);
                var scene=new MagicScene(ps,buf,alpha*unit((d.durationTicks()-t)/5));
                scene.clip(bite?"ham_nanh_fenrir":"vuot_su_tu_nemea",at,size,bite?yaw:yaw-125+arc*20,pitch(axis),
                    bite?0:arc*26,clip,frame);
                if(!bite && t>2 && t<9 && SpellMotion.quality()>0)
                    scene.slash("claw_gold",at.subtract(axis.scale(.43)),lateral,size*1.3,24);
            }
            case "vo_suon"->{
                boolean big=d.rVis()>=5.5f;
                double sz=Math.max(2.2,d.rVis()*0.55);
                if(big){
                    ring(pos,d.rVis()*0.65*rise,false);
                    for(int i=-1;i<=1;i++)slash("claw_ice",pos,side,sz,i*32);
                }else for(int sign:new int[]{-1,1})slash("claw_ice",pos,side,sz,sign*35);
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
                model("de_chan_nemea",new Vec3(end.x,groundY(end,end.x,end.z)+.03,end.z),sc,yaw,0);
                if(d.rVis()>=6f){ring(end,d.rVis()*rise,false);cracks(end,d.rVis()*0.75);}
            }
            case "don_gio"->{
                if(d.rVis()<5){
                    for(int sign:new int[]{-1,1})clip("long_nang_roc",o.add(side.scale(-sign*.62)).add(0,1.12,0),1,yaw,0,sign<0?180:0,
                        t<4?"spawn":t<13?"loop":"impact",t<4?t:t<13?t-4:t-13);
                }
                ring(o,2*rise,false);
            }
            case "ung_hoa"->model("bao_long_vu_3d",o,1,t,0);
            default->ring(end,Math.max(.5,d.rHit())*rise,false);
        }
    }
}
