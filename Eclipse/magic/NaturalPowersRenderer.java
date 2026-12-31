package sol.magic;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

/**
 * Shader-independent 3D volumetric renderer for all 9 Natural Powers (Batch 1).
 */
public final class NaturalPowersRenderer {

    private static final int FULL_BRIGHT = LightTexture.FULL_BRIGHT;

    static final class ActiveFx {
        final SolMagicNet.NaturalVfxPayload d;
        final int color;
        final String school;
        final String shape;
        int age = 0;
        final long seed;
        SolMagicRegistry.Placement placement=SolMagicRegistry.Placement.CUSTOM;
        float yaw; int life;
        ActiveFx(SolMagicRegistry.PowerSpec power,long seed) {
            this.seed=seed;
            d=null;
            shape=power.slug();
            school=shape;
            color=power.themeColor();
        }
        ActiveFx(SolMagicNet.NaturalVfxPayload d) {
            this.seed=d.seed();
            this.d = d;
            Vec3 forward=new Vec3(d.tx()-d.ox(),0,d.tz()-d.oz());
            var lvl=Minecraft.getInstance().level;
            var entity=lvl!=null?lvl.getEntity(d.caster()):null;
            yaw=forward.horizontalDistance()>.05?MagicScene.yaw(forward):entity!=null?-entity.getYRot():MagicScene.yaw(new Vec3(d.fx(),0,d.fz()));
            life=Math.max(d.durationTicks(),d.skillIndex()==5?104:d.skillIndex()==4?40:22);
            var ps = SolMagicRegistry.power(d.powerId());
            this.school=ps.slug();
            placement=ps.skills().get(d.skillIndex()-1).placement();
            this.shape = ps.skills().get(d.skillIndex()-1).slug();
            if(shape.equals("hoi_tu")||shape.equals("man_quang"))life=d.durationTicks();
            if(shape.equals("giu_chot")||shape.equals("luoi_to"))life=4;
            if(shape.equals("hat_gai")||shape.equals("re_neo")||BeastPowersServer.POWER_IDS.contains(d.powerId())&&d.skillIndex()==5)life=d.durationTicks();
            if(placement==SolMagicRegistry.Placement.ANCHOR||placement==SolMagicRegistry.Placement.BEAM||shape.equals("dau_gio")||shape.equals("tre_nhip")||shape.equals("keo_chi")||shape.equals("dan_cheo")||shape.equals("tam_diem_lien_tram"))life=d.durationTicks();
            if(shape.equals("bam_dat")||shape.equals("ghep_canh"))life=d.durationTicks();
            if(shape.equals("dem_trang"))life=180;
            if(shape.equals("thien_la"))life=200;
            if(shape.equals("nhip_kep")||shape.equals("rung_thuc")||shape.equals("nhat_thuc"))life=160;
            if(shape.equals("dia_thanh"))life=120;
            if(shape.equals("thien_bang_ngu_bao"))life+=6;
            this.color = ps != null ? ps.themeColor() : 0xFFE6A0;
        }
    }

    private static final List<ActiveFx> ACTIVE = new ArrayList<>();

    public static void addCast(SolMagicNet.NaturalVfxPayload msg) {
        var power=SolMagicRegistry.power(msg.powerId());
        if(power==null || msg.skillIndex()<1 || msg.skillIndex()>power.skills().size()) return;
        if(msg.powerId().equals("sol_moc")&&msg.skillIndex()==1){
            ACTIVE.removeIf(x->x.shape.equals("hat_gai")&&x.d.caster()==msg.caster()&&x.d.castId()==msg.castId());
            if(msg.durationTicks()<=1)return;
        }
        if(ACTIVE.size()>=40)ACTIVE.remove(0);
        if(msg.powerId().equals("sol_bang")&&msg.skillIndex()==4&&msg.ox()==msg.tx()&&msg.oz()==msg.tz()){
            ACTIVE.add(new ActiveFx(msg));
            return;
        }
        if(msg.durationTicks()==0){
            ACTIVE.removeIf(x->x.d.caster()==msg.caster()&&x.d.powerId().equals(msg.powerId())&&x.d.skillIndex()==msg.skillIndex());
            return;
        }
        String skill=power.skills().get(msg.skillIndex()-1).slug();
        if(skill.equals("giu_chot")||skill.equals("luoi_to")){
            ACTIVE.removeIf(x->x.d.caster()==msg.caster()&&x.shape.equals(skill));
            MagicAudio.play(msg.powerId(),msg.skillIndex(),msg.ox(),msg.oy(),msg.oz());
        }
        if(skill.equals("hop_linh")||skill.equals("che_chu")||skill.equals("dau_neo")||skill.equals("quay_ve")||skill.equals("keo_chi"))ACTIVE.removeIf(x->x.d.caster()==msg.caster()&&x.shape.equals(skill));
        ACTIVE.add(new ActiveFx(msg));
    }

    static void reset(){ MarkRenderer.clear();ACTIVE.clear(); }

    public static void clientTick() {
        MarkRenderer.tick();
        ACTIVE.removeIf(fx -> {
            var d=fx.d;
            int age=++fx.age;
            if(fx.shape.equals("hat_gai"))return age>fx.life;
            if(fx.shape.equals("hop_linh")||fx.shape.equals("bam_dat"))return age>d.durationTicks();
            if(fx.shape.equals("keo_chi") && d.durationTicks()==80){
                var level=Minecraft.getInstance().level;
                if(level==null || level.getEntity(d.castId())==null || level.getEntity(d.caster())==null)return true;
            }
            if(fx.placement==SolMagicRegistry.Placement.ANCHOR && d.durationTicks()>16)return age>fx.life;
            if(fx.shape.equals("man_quang")&&d.durationTicks()==NaturalPowersServer.SWORD_LIFE){
                if(age==NaturalPowersServer.SWORD_FLIGHT){
                    Vec3 at=new Vec3(d.tx(),d.ty()+.16,d.tz());
                    SolVfxEngine.spawnSchoolParticles(d.powerId(),at,1.5,8,true);
                    if(!SolMagicClient.reducedFlash)SolVfxEngine.spawnImpactFlash(at,1.2f,0xffd65b);
                }
                return age>fx.life;
            }
            if(fx.shape.equals("hoi_tu")){
                Vec3 center=new Vec3(d.tx(),d.ty(),d.tz());
                int pulse=age-NaturalPowersServer.LIGHT_DROP;
                if(pulse==-4)Afterglow.focus(center,4);
                if(pulse==0){
                    Afterglow.add(center,center.add(0,12,0),fx.school,d.caster(),5,0);
                    SolVfxEngine.shakeNear(center,1.35f,8,28);
                    SolVfxEngine.spawnImpactFlash(center,2.6f,0xffdd84);
                }
                if(pulse>=0&&pulse<36&&pulse%6==0)SolVfxEngine.spawnSchoolParticles(d.powerId(),center,4.5,9,true);
                return age>fx.life;
            }
            if(fx.placement==SolMagicRegistry.Placement.BEAM && d.powerId().equals("sol_anh_sang")){
                if(age==2)SolVfxEngine.spawnSchoolParticles(d.powerId(),new Vec3(d.tx(),d.ty(),d.tz()),.45,3,false);
                return age>fx.life;
            }
            if(Ultra.pilot(fx.shape)){
                var center=new Vec3(d.tx(),d.ty(),d.tz());
                if(fx.shape.equals("nhat_viem")){
                    if(age==52)Afterglow.focus(center,4);
                    if(age==52)MagicAudio.cue("silence_drop",center,1);
                    if(age==56)SolVfxEngine.shakeNear(center,2.4f,12,36);
                }
                if(age==fx.life-8)MagicAudio.layer("tail",fx.school,center,.36f);
                return age>fx.life;
            }
            // A cage shares the field's snow and shatter particles.
            if(fx.shape.equals("bang_toai")&&d.rHit()<2)return age>28;
            if(age<=d.durationTicks()||fx.shape.equals("song_rut")&&age<=90)SolLayers.tick(fx.shape,new Vec3(d.ox(),d.oy(),d.oz()),new Vec3(d.tx(),d.ty(),d.tz()),new Vec3(d.fx(),0,d.fz()),age,d.durationTicks());
            int impact=switch(fx.shape){
                case "song_rut" -> 72;
                case "nhat_viem" -> 56;
                case "dem_trang" -> 18;
                case "bang_toai" -> 28;
                case "loi_giang","dien_cham","tia_som","xuyen_quang" -> 2;
                case "hoa_dan","hoa_cau" -> d.durationTicks();
                case "hat_gai","muc_dem","manh_suong","thach_quyen","xa_to","doi_chan","tru_bazan","ap_dao","bo_xuong" -> d.durationTicks()*2/3;
                default -> -1;
            };
            if(d.skillIndex()==5&&impact>4&&age==impact-4)Afterglow.focus(new Vec3(d.tx(),d.ty(),d.tz()),4);
            if(age==impact){
                Afterglow.add(new Vec3(d.tx(),d.ty(),d.tz()),new Vec3(d.ox(),d.oy(),d.oz()),fx.school,d.caster(),d.skillIndex(),0);
                var from=new Vec3(d.ox(),d.oy(),d.oz());
                var to=new Vec3(d.tx(),d.ty(),d.tz());
                if(from.distanceToSqr(to)<.01)from=to.add(0,1,0);
                SpellMotion.contact(from,to,d.powerId().substring(4),fx.color,d.skillIndex());
            }
            var hit=new Vec3(d.tx(),d.ty(),d.tz());
            var orig=new Vec3(d.ox(),d.oy(),d.oz());
            if(age==1){
                String cue=switch(fx.shape){case "thien_loi"->"thunder_barrage";case "song_rut"->"tsunami_roar";case "dem_trang"->"ice_shatter_domain";default->null;};
                if(cue!=null)MagicAudio.cue(cue,orig,1);
                SolVfxEngine.spawnSchoolParticles(d.powerId(),orig,1.2,d.skillIndex()==5?18:8,true);
                if(Set.of("hoa_bo","thiem_bo","lan_bong","nhay_buoc","vo_suon","ap_dao","don_gio","truot_bang","phong_bo","keo_chi").contains(fx.shape)){
                    SolVfxEngine.spawnDashTrail(d.powerId(),orig,hit);
                }
            }
            if(age<=d.durationTicks()&&age%2==0&&fx.placement!=SolMagicRegistry.Placement.CAGE){
                double u=Math.min(1.0,age/(double)Math.max(1,d.durationTicks()));
                Vec3 samplePos=switch(fx.placement){
                    case GROUND, SPACE, CAGE, ANCHOR -> hit;
                    case BODY -> orig;
                    default -> SolLayers.firePoint(fx.shape,orig,hit,age,u);
                };
                SolVfxEngine.spawnSchoolParticles(d.powerId(),samplePos,d.skillIndex()==5?Math.min(8.0,d.rHit()*0.5):1.5,d.skillIndex()==5?6:3,false);
            }
            if(age==impact){
                SolVfxEngine.spawnSchoolParticles(d.powerId(),hit,Math.min(6.0,Math.max(1.5,d.rHit()*0.45)),d.skillIndex()==5?28:14,true);
                SolVfxEngine.spawnImpactFlash(hit,d.skillIndex()==5?4.5f:2.2f,fx.color);
            }
            if(age==impact&&(fx.shape.equals("bang_toai")||fx.shape.equals("dem_trang"))){
                SolVfxEngine.shakeNear(hit,fx.shape.equals("bang_toai")?1:1.8f,12,32);
                SolVfxEngine.spawnElementBurst("sol_bang",hit,24);
            }
            if(age==2&&fx.shape.equals("loi_giang")&&d.rHit()==3.5f&&d.castId()%2==0){
                SolVfxEngine.spawnImpactDebris(hit,6,.62f);
                SolVfxEngine.shakeNear(hit,1.6f,8,28);
            }
            if(age==52&&fx.shape.equals("nhat_viem"))MagicAudio.cue("silence_drop",hit,1);
            if(age==impact&&Set.of("song_rut","tru_bazan","nhat_viem","hoa_cau","doi_chan","ap_dao","bo_xuong").contains(fx.shape)){
                boolean bigBeast=(fx.shape.equals("ap_dao")||fx.shape.equals("bo_xuong"))&&d.rVis()>=6f;
                SolVfxEngine.spawnImpactDebris(hit,fx.shape.equals("nhat_viem")?20:bigBeast?16:14,bigBeast?1.15f:1);
                SolVfxEngine.shakeNear(hit,fx.shape.equals("nhat_viem")?2.4f:fx.shape.equals("song_rut")?2.1f:bigBeast?1.8f:1.5f,12,36);
            }
            if(age==fx.life-8)MagicAudio.layer("tail",fx.school,hit,.36f);
            return age>fx.life;
        });
    }

    static void preview(PoseStack ps,Vec3 cam,SolMagicNet.NaturalVfxPayload packet,int tick){
        var sample=new ActiveFx(packet);
        sample.age=tick;
        ACTIVE.add(sample);
        try{render(ps,cam,0);}finally{ACTIVE.remove(sample);}
    }
    public static void render(PoseStack ps, Vec3 cam, float partialTick) {
        if (ACTIVE.isEmpty()&&MarkRenderer.empty()) return;
        Minecraft mc = Minecraft.getInstance();
        MultiBufferSource.BufferSource buf = SolBlockModel.spellBuffers();


        ps.pushPose();
        ps.translate(-cam.x, -cam.y, -cam.z);
        MarkRenderer.render(ps,buf,cam,partialTick);


        for (ActiveFx fx : ACTIVE) {
            var d = fx.d;
            float t = fx.age + partialTick;
            float u = Math.min(1f, t / fx.life);

            Vec3 o = new Vec3(d.ox(), d.oy(), d.oz());
            Vec3 tgt = new Vec3(d.tx(), d.ty(), d.tz());
            Vec3 fwd = new Vec3(d.fx(), 0, d.fz());
            Vec3 right = new Vec3(-fwd.z, 0, fwd.x);

            if(u>=1 || Math.min(o.distanceToSqr(cam),tgt.distanceToSqr(cam))>128*128) continue;
            // Hybrid F1 rule: only move body shields to peripheral glint; keep Nhật Viêm visible!
            if(Fields.first()&&switch(fx.shape){
                case "mang_nuoc","lan_bong","vo_go","hop_linh" ->
                    d.caster()==mc.player.getId()||Math.min(o.distanceToSqr(cam),tgt.distanceToSqr(cam))<16;
                default -> false;
            }){
                Fields.peripheral(new MagicScene(ps,buf,1,t,fx.life),d.caster(),Accents.dye(d.powerId().substring(4)).skin());
                continue;
            }
            if(mc.level.getEntity(d.caster()) instanceof net.minecraft.client.player.AbstractClientPlayer caster){
                if(caster.isInvisibleTo(mc.player))continue;
                if(fx.shape.equals("hop_linh")){
                    if(!caster.isAlive()||caster==mc.player&&mc.options.getCameraType().isFirstPerson())continue;
                    var feet=caster.getPosition(partialTick);
                    Accents.natural(new MagicScene(ps,buf,Math.min(1,(1-u)*5),t,fx.life),fx.shape,d,feet,feet,fwd);
                    ps.pushPose();
                    ps.translate(feet.x,feet.y+.08-(caster.isCrouching()?.2:0),feet.z);
                    ps.mulPose(com.mojang.math.Axis.YP.rotationDegrees(-net.minecraft.util.Mth.rotLerp(partialTick,caster.yBodyRotO,caster.yBodyRot)));
                    ps.translate(0,0,.56+caster.getAttackAnim(partialTick)*.25);
                    float hAge=caster.tickCount+partialTick;
                    var s5=SpiritAnimState.resolveMerged(caster,hAge);
                    SolBlockModel.renderClip("than_giap_hop_linh",ps,buf,.48f,0,0,0,.96f,net.minecraft.client.renderer.LightTexture.FULL_BRIGHT,true,s5.clip(),s5.age());
                    if(SpellMotion.quality()>0&&!SolMagicClient.reducedFlash){
                        float hPulse=.26f+.10f*(float)Math.sin(hAge*.22);
                        SolBlockModel.renderClip("than_giap_hop_linh",ps,buf,.48f*1.055f,0,0,0,hPulse,net.minecraft.client.renderer.LightTexture.FULL_BRIGHT,true,s5.clip(),s5.age());
                        if(s5.attacking()&&SpiritAnimState.nearContact(s5.clip(),s5.age())){
                            SolBlockModel.renderClip("than_giap_hop_linh",ps,buf,.48f*1.03f,0,0,0,.28f,net.minecraft.client.renderer.LightTexture.FULL_BRIGHT,true,s5.clip(),Math.max(0f,s5.age()-2f));
                        }
                        var wisps=new SolLayers(buf,ps.last().pose());
                        for(int sgn:new int[]{-1,1}){
                            var wPts=new java.util.ArrayList<Vec3>();
                            for(int i=0;i<=8;i++){
                                double wu=i/8.0;
                                wPts.add(new Vec3(sgn*(.58+wu*.16+.06*Math.sin(hAge*.18+wu*4)),1.25+wu*1.15,-.10-wu*.18));
                            }
                            wisps.strip(wPts,.052,0x67f2fd,.62,true);
                        }
                    }
                    ps.popPose();
                    continue;
                }
                if(fx.shape.equals("lan_bong"))tgt=caster.getPosition(partialTick);
                if(fx.shape.equals("don_gio"))o=caster.getPosition(partialTick);
                if(fx.shape.equals("keo_chi")&&d.durationTicks()==80){
                    var target=mc.level.getEntity(d.castId());
                    if(target==null||!target.isAlive()||target.isInvisibleTo(mc.player))continue;
                    o=caster.getEyePosition(partialTick).add(0,-.23,0);
                    tgt=target.getPosition(partialTick).add(0,target.getBbHeight()*.5,0);
                }
                if(fx.placement==SolMagicRegistry.Placement.BODY&&!(fx.shape.equals("bam_dat")&&d.durationTicks()==14)){
                    o=tgt=caster.getPosition(partialTick).add(0,fx.shape.equals("bam_dat")?.05:1,0);
                }
            }
            if(fx.shape.equals("hop_linh"))continue;
            var scene=new MagicScene(ps,buf,Math.min(1,(1-u)*5),t,fx.life);
            Accents.natural(scene,fx.shape,d,o,tgt,fwd);
            if(fx.shape.equals("hat_gai")){
                if(d.durationTicks()==48){
                    double step=Math.min(9,t);
                    Vec3 velocity=tgt.subtract(o);
                    var seed=o.add(velocity.scale(step)).add(0,-.0112*step*(step-1)-Math.max(0,t-9)*1.96,0);
                    scene.model("hat_gai_moc_3d",seed,1.2,fx.yaw,t*10);
                }else if(d.durationTicks()==160){
                    scene.model("hat_gai_moc_3d",tgt.add(0,.16+.035*Math.sin(t*.16),0),1.2,t*.6f,0);
                    scene.ring(tgt.add(0,.045,0),.22+.65*(1-u),false);
                }else{
                    for(int j=0;j<7;j++){
                        Vec3 tip=tgt.add(MagicScene.radial(j*2.4).scale(j*.39));
                        scene.grounded("choi_gai_cam_dat",tip,2.4*MagicScene.unit(t/10.0),j*51);
                    }
                    scene.ring(tgt.add(0,.09,0),3*MagicScene.unit(t/8),false);
                }
                continue;
            }
            if(Ultra.natural(fx.shape,new MagicScene(ps,buf,MagicScene.unit((fx.life-t)/6),t,fx.life),d,o,tgt,fx.yaw))continue;
            scene.natural(fx.shape,d,o,tgt,fwd,t,u,fx.yaw);
            if(fx.shape.equals("quay_ve")||fx.shape.equals("thiem_bo")||fx.shape.equals("nhay_buoc")||fx.shape.equals("dot_kich_khe"))
                SpellMotion.projections(ps,buf,d,o,tgt,fwd,t,u);
            var detail=SkillLayers.open(scene,d.caster(),fx.color,tgt);
            if(detail!=null)detail.natural(fx.shape,d,o,tgt,new Vec3(-fwd.z,0,fwd.x));
        }
        buf.endBatch();
        ps.popPose();
    }

    static void quad(VertexConsumer vc, Matrix4f m, float x0, float y0, float z0, float x1, float y1, float z1, float x2, float y2, float z2, float x3, float y3, float z3, float u0, float v0, float u1, float v1, float r, float g, float b, float a) {
        vc.addVertex(m, x0, y0, z0).setColor(r, g, b, a).setUv(u0, v0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULL_BRIGHT).setNormal(0, 1, 0);
        vc.addVertex(m, x1, y1, z1).setColor(r, g, b, a).setUv(u1, v0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULL_BRIGHT).setNormal(0, 1, 0);
        vc.addVertex(m, x2, y2, z2).setColor(r, g, b, a).setUv(u1, v1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULL_BRIGHT).setNormal(0, 1, 0);
        vc.addVertex(m, x3, y3, z3).setColor(r, g, b, a).setUv(u0, v1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULL_BRIGHT).setNormal(0, 1, 0);
    }
}
