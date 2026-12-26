package sol.magic;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/**
 * Shader-independent 3D VFX renderer, corner HUD state, and optional debug hitbox overlay
 * for the 7 SOL Magic V3 powers. Uses VANILLA Minecraft block textures directly so visuals
 * stay visually unified with Minecraft and any active resource pack.
 */
public final class V3PowersRenderer {
    // Vanilla Minecraft block textures (automatically synced with game & resource packs)
    private static final ResourceLocation TEX_TUFF = SolLayers.texture("cu_the",true);
    private static final ResourceLocation TEX_COBBLE = SolLayers.texture("cu_the",true);
    private static final ResourceLocation TEX_QUARTZ = SolLayers.texture("cu_the",true);
    private static final ResourceLocation TEX_PACKED_ICE = SolLayers.texture("cu_the",true);
    private static final ResourceLocation TEX_BLUE_ICE = SolLayers.texture("cu_the",true);
    private static final ResourceLocation TEX_TINTED_GLASS = SolLayers.texture("cu_the",true);
    private static final ResourceLocation TEX_BASALT = SolLayers.texture("cu_the",true);
    private static final ResourceLocation TEX_IRON = SolLayers.texture("cu_the",true);
    private static final ResourceLocation TEX_DEEPSLATE = SolLayers.texture("cu_the",true);
    private static final ResourceLocation TEX_ICE = SolLayers.texture("cu_the",true);
    private static final ResourceLocation TEX_COPPER = SolLayers.texture("cu_the",true);
    private static final ResourceLocation TEX_OX_COPPER = SolLayers.texture("cu_the",true);
    private static final ResourceLocation TEX_ANVIL = SolLayers.texture("cu_the",true);
    private static final ResourceLocation TEX_OAK = SolLayers.texture("cu_the",true);
    private static final ResourceLocation TEX_GLASS = SolLayers.texture("cu_the",true);
    private static final ResourceLocation TEX_AMETHYST = SolLayers.texture("cu_the",true);
    private static final ResourceLocation TEX_CALCITE = SolLayers.texture("cu_the",true);
    private static final ResourceLocation TEX_EMERALD = SolLayers.texture("cu_the",true);
    private static final ResourceLocation TEX_EXP_COPPER = SolLayers.texture("cu_the",true);
    private static final ResourceLocation TEX_RED_BRICK = SolLayers.texture("cu_the",true);

    private static final class ActiveCast {
        final SolMagicNet.V3VfxPayload msg;
        int age = 0;
        ActiveCast(SolMagicNet.V3VfxPayload msg) { this.msg = msg; }
    }

    private static final List<ActiveCast> CASTS = new ArrayList<>();
    private static SolMagicNet.V3HudStatePayload hud = new SolMagicNet.V3HudStatePayload("WOOD", "", 0, 0, 0f, 0f, false);

    public static void addCast(SolMagicNet.V3VfxPayload msg) {
        if(msg.powerId().equals("sol_cu_the") && msg.skillIndex()==1)
            CASTS.removeIf(c->c.msg.caster()==msg.caster() && c.msg.powerId().equals(msg.powerId()) && c.msg.skillIndex()==1);
        if(msg.extra().equals("stomp")||msg.extra().equals("roll")||msg.extra().equals("slam"))
            SolVfxEngine.spawnImpactDebris(new Vec3(msg.ox(),msg.oy(),msg.oz()),msg.extra().equals("stomp")?24:10,1);
        if(msg.extra().equals("burst")){
            CASTS.removeIf(c->c.msg.caster()==msg.caster()&&c.msg.powerId().equals("sol_hat_nhan")&&c.msg.extra().equals("reactor"));
        }
        if(msg.extra().equals("vent")){
            CASTS.removeIf(c->c.msg.caster()==msg.caster()&&c.msg.powerId().equals("sol_hat_nhan")&&c.msg.extra().equals("shell"));
        }
        if(msg.extra().equals("shell_break")){
            CASTS.removeIf(c->c.msg.caster()==msg.caster()&&c.msg.extra().equals("shell"));
            SolVfxEngine.spawnElementBurst("sol_bang",new Vec3(msg.ox(),msg.oy(),msg.oz()),14);
            return;
        }
        if(msg.powerId().equals("sol_hat_nhan") && msg.skillIndex()==4 && msg.phase()==2)
            MagicAudio.play(msg.powerId(),5,msg.ox(),msg.oy(),msg.oz());
        if ("cancel".equals(msg.extra())) {
            CASTS.removeIf(c -> c.msg.caster() == msg.caster() && c.msg.powerId().equals(msg.powerId()) && c.msg.skillIndex() == msg.skillIndex());
            return;
        }
        if(msg.powerId().equals("sol_kiem_linh")){
            if(msg.extra().equals("giant_impact"))CASTS.removeIf(c->c.msg.caster()==msg.caster()&&c.msg.extra().equals("descent"));
            if(msg.extra().equals("sword_ride"))CASTS.removeIf(c->c.msg.caster()==msg.caster()&&c.msg.extra().equals("sword_ride"));
        }
        CASTS.add(new ActiveCast(msg));
        if (CASTS.size() > 64) CASTS.remove(0);
    }

    public static void updateHud(SolMagicNet.V3HudStatePayload msg) {
        hud = msg;
    }

    public static void reset() {
        CASTS.clear();
        hud = new SolMagicNet.V3HudStatePayload("WOOD", "", 0, 0, 0f, 0f, false);
    }

    public static void clientTick() {
        Iterator<ActiveCast> it = CASTS.iterator();
        while (it.hasNext()) {
            ActiveCast c = it.next();
            c.age++;
            var m=c.msg;
            if(m.powerId().equals("sol_hat_nhan")&&m.skillIndex()==4&&m.phase()==0){
                var center=new Vec3(m.ox(),m.oy(),m.oz());
                if(c.age%3==0&&c.age<12)SolVfxEngine.spawnSwirlMotes(center,0xa8ecff,3,true);
                if(c.age==10)MagicAudio.cue("silence_drop",center,1);
            }
            if (m.powerId().equals("sol_kiem_linh") && m.skillIndex() == 4 && m.extra().equals("giant_impact") && c.age == 1) {
                Vec3 hitPos = new Vec3(m.ox(), m.oy(), m.oz());
                MagicAudio.cue("giant_sword_plunge",hitPos,1);
                SolLayers.hit(hitPos);
                SolVfxEngine.spawnImpactDebris(hitPos, 18, 1.35f);
                SolVfxEngine.shakeNear(hitPos, 2.0f, 16, 42.0);
                SolVfxEngine.spawnElementBurst("sol_kiem_linh", hitPos, 14);
            } else if (m.powerId().equals("sol_hat_nhan") && c.age == 1 && (m.skillIndex() == 4 && m.phase() == 2 || m.skillIndex() == 3 && m.phase() > 0)) {
                Vec3 hitPos = new Vec3(m.ox(), m.oy(), m.oz());
                SolLayers.hit(hitPos);
                SolVfxEngine.spawnNuclearBlast(hitPos, m.rHit(), m.skillIndex() == 4);
            }
            if (m.powerId().equals("sol_hat_nhan") && m.skillIndex() == 4 && m.phase() == 2 && c.age <= 36 && c.age % 3 == 0) {
                Vec3 center = new Vec3(m.ox(), m.oy(), m.oz());
                double ringR = m.rHit() * (c.age / 36.0);
                for (int i = 0; i < 6; i++) {
                    double a = i * (Math.PI / 3.0) + c.age * 0.12;
                    SolVfxEngine.spawnSprite("c4_smoke_puff_4f", center.add(Math.cos(a) * 3.5, 10 + (c.age % 5), Math.sin(a) * 3.5),
                        new Vec3(Math.cos(a) * 0.12, 0.05, Math.sin(a) * 0.12), 2.8f, 5.0f, 26, -0.002, false);
                    SolVfxEngine.spawnSprite("flame_lick_4f", center.add(Math.cos(a) * 2.5, 11, Math.sin(a) * 2.5),
                        new Vec3(Math.cos(a) * 0.1, 0.07, Math.sin(a) * 0.1), 2.2f, 3.6f, 20, -0.003, true);
                    SolVfxEngine.spawnSprite("heavy_dust_4f", center.add(Math.cos(a) * ringR, 0.4, Math.sin(a) * ringR),
                        new Vec3(Math.cos(a) * 0.18, 0.03, Math.sin(a) * 0.18), 2.0f, 3.8f, 22, 0.002, false);
                    SolVfxEngine.spawnSprite("silver_ash", center.add(Math.cos(a) * ringR, 0.8, Math.sin(a) * ringR),
                        new Vec3(Math.cos(a) * 0.14, 0.06, Math.sin(a) * 0.14), 0.25f, 0.06f, 28, 0.005, false);
                }
            }
            if (c.age >= Math.max(1, c.msg.durationTicks())+(m.extra().equals("charge")&&m.powerId().equals("sol_hat_nhan")&&m.skillIndex()==4?6:0)+(m.powerId().equals("sol_kiem_linh")&&m.skillIndex()==4?14:0)) it.remove();
        }
    }

    public static void render(PoseStack ps, Vec3 cam, float pt) {
        if (CASTS.isEmpty()) return;
        boolean lowFx=SpellMotion.quality()==0||SolMagicClient.reducedFlash;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);

        ps.pushPose();
        ps.translate(-cam.x, -cam.y, -cam.z);
        Matrix4f mat = ps.last().pose();

        for (ActiveCast c : CASTS) {
            SolMagicNet.V3VfxPayload m = c.msg;
            float t = Math.clamp((c.age + pt) / Math.max(1f, m.durationTicks()), 0f, 1f);
            float fade = 1f - t;
            float alphaMul = lowFx ? 0.65f : 1.0f;

            switch (m.powerId()) {
                case "sol_cu_the" -> renderCuThe(mat, m, t, fade, alphaMul, lowFx);
                case "sol_hat_nhan" -> renderHatNhan(mat, m, t, fade, alphaMul, lowFx);
                case "sol_kiem_linh" -> renderKiemLinh(mat, m, t, fade, alphaMul, lowFx);
                case "sol_tu_cuc" -> renderTuCuc(mat, m, t, fade, alphaMul, lowFx);
                case "sol_di_chat" -> renderDiChat(mat, m, t, fade, alphaMul, lowFx);
                case "sol_luat_an" -> renderLuatAn(mat, m, t, fade, alphaMul, lowFx);
                case "sol_doi_no" -> renderDoiNo(mat, m, t, fade, alphaMul, lowFx);
                default -> {}
            }

            if (hud.debugOverlay() && m.rHit() > 0.1f) {
                drawRing(mat, TEX_CALCITE, m.ox(), m.oy() + 0.08, m.oz(), m.rHit(), 0.08f, 32, 1.0f, 0.3f, 0.3f, 0.85f, 0.0f);
            }
        }

        var buffers=SolBlockModel.spellBuffers();
        for(var cast:CASTS){
            var m=cast.msg;
            float t=Math.clamp((cast.age+pt)/Math.max(1,m.durationTicks()),0,1);
            var scene=new MagicScene(ps,buffers,Math.min(1,(1-t)*5),cast.age+pt,m.durationTicks());
            var o=new Vec3(m.ox(),m.oy(),m.oz());
            var end=new Vec3(m.tx(),m.ty(),m.tz());
            var dir=end.subtract(o);
            if(!m.powerId().equals("sol_kiem_linh"))SkillLayers.special(scene,m,o,end,pt);
            if(m.powerId().equals("sol_hat_nhan")){
                if(m.skillIndex()==4 && m.extra().equals("charge")){
                    var warning=new MagicScene(ps,buffers,.87f);
                    // Outer damage extends to rVis, inner full damage to rHit.
                    for(double radius:new double[]{m.rHit(),m.rVis()}){
                        double r=radius*128/120;
                        warning.decal("nuclear_charge_limit",o.add(0,.09,0),new Vec3(r,0,0),new Vec3(0,0,r));
                    }
                }
                if(m.extra().equals("vent")){
                    var owner=Minecraft.getInstance().level.getEntity(m.caster());
                    float heading=owner==null?0:-owner.getYRot();
                    for(int sign:new int[]{-1,1})scene.model("van_xa_ap",o.add(MagicScene.radial(Math.toRadians(heading+90)).scale(.54*sign)),.74,heading+sign*30,0);
                }
                if(m.skillIndex()==0)scene.model("dan_hach_3d",o.lerp(end,t),1,MagicScene.yaw(dir),MagicScene.pitch(dir));
                if(m.skillIndex()==1){
                    boolean bursting=m.extra().equals("burst");
                    ps.pushPose();ps.translate(o.x,o.y,o.z);
                    SolBlockModel.renderClip("lo_phan_ung_hat_nhan",ps,buffers,bursting?2.2f:1.2f,t*20f,0,0,Math.min(1,(1-t)*5),net.minecraft.client.renderer.LightTexture.FULL_BRIGHT,true,bursting?"burst":"loop",cast.age+pt);
                    ps.popPose();
                    if(!bursting)scene.ring(o.add(0,-1.0,0),6.0,false);
                }
                if(m.skillIndex()==3){
                    if(m.extra().equals("pillar")){
                        scene.ring(o,m.rHit()*t,false);
                    }else{
                        ps.pushPose();ps.translate(o.x,o.y,o.z);
                        String clip=cast.age<7?"spawn":"loop";
                        SolBlockModel.renderClip("cot_phan_hach_3d",ps,buffers,2.0f,0,0,0,Math.min(1,(1-t)*5),net.minecraft.client.renderer.LightTexture.FULL_BRIGHT,true,clip,cast.age+pt);
                        ps.popPose();
                        scene.ring(o,m.rHit()*MagicScene.unit(t*4),false);
                    }
                }
                if(m.skillIndex()==4&&m.phase()==0){
                    SolVfxEngine.drawTelegraphRing(buffers,mat,o,m.rHit(),0x9ED8FF,t,0.90f);
                    SolVfxEngine.drawTelegraphRing(buffers,mat,o,m.rVis(),0x60C0F0,t*0.5f,0.35f);
                }
                if(m.skillIndex()==4&&m.phase()==2){
                    float ex=MagicScene.unit(t*120/24);
                    if(cast.age<8){
                        float gAge=cast.age+pt;
                        SolVfxEngine.drawGroundGlow(buffers,mat,o,22.0f*MagicScene.unit(gAge/4f),0xE8FAFF,Math.max(0f,1f-gAge/8f));
                    }
                    ps.pushPose();ps.translate(o.x,o.y,o.z);
                    String clip=cast.age<12?"spawn":"loop";
                    float animT=cast.age<12?(cast.age+pt):(cast.age-12+pt);
                    SolBlockModel.renderClip("nam_hat_nhan_3d",ps,buffers,3.2f,0,0,0,Math.min(1,(1-t)*5),net.minecraft.client.renderer.LightTexture.FULL_BRIGHT,true,clip,animT);
                    ps.popPose();
                    if(t<0.35f){
                        scene.ring(o,m.rHit()*ex,false);
                        scene.ring(o.add(0,.2,0),m.rVis()*MagicScene.unit(t*120/48),false);
                        scene.model("song_chan_dong_3d",o,m.rHit()*ex/5.0,0,0);
                        scene.ring(o.add(0,t*24.0,0),m.rHit()*ex,false);
                    }
                    scene.cracks(o.add(0,.08,0),m.rHit()*0.9);
                }
            }
            if(m.powerId().equals("sol_kiem_linh")){
                var fx=new SolLayers(buffers,ps.last().pose());
                float fade=Math.min(1f,(1f-t)*3.0f);
                Vec3 flatDir=new Vec3(dir.x,0,dir.z);
                if(flatDir.lengthSqr()<1e-4)flatDir=new Vec3(0,0,1);else flatDir=flatDir.normalize();
                Vec3 right=flatDir.cross(new Vec3(0,1,0)).normalize();
                if(m.extra().equals("summon_katana")||m.extra().equals("summon")){
                    float r=0.55f+1.15f*MagicScene.unit(t*1.9f);
                    scene.ring(o.add(0,-.85,0),r,false);
                    fx.strip(java.util.List.of(o.add(0,-.9,0),o.add(0,.4+1.6*t,0)),.10,0x8CE8FF,.85*fade,true);
                    fx.strip(java.util.List.of(o.add(0,-.9,0),o.add(0,.4+1.6*t,0)),.035,0xFFFFFF,fade,true);
                    continue;
                }
                if(m.extra().equals("summon_great")){
                    float r=1.85f*MagicScene.unit(t*2.2f);
                    scene.ring(o.add(0,-.88,0),r,false);
                    fx.strip(java.util.List.of(o.add(0,-.9,0),o.add(0,1.2+2.0*t,0)),.22,0x3BA4FF,.85*fade,true);
                    fx.strip(java.util.List.of(o.add(0,-.9,0),o.add(0,1.2+2.0*t,0)),.07,0xD8F3FF,fade,true);
                    for(int i=0;i<4;i++){
                        Vec3 rv=MagicScene.radial(i*Math.PI*.5+t*1.2);
                        fx.strip(java.util.List.of(o.add(0,-.85,0).add(rv.scale(.4)),o.add(0,-.65+.4*t,0).add(rv.scale(.4+1.4*t))),.05,0x8CE8FF,.8*fade,true);
                    }
                    continue;
                }
                if(m.extra().equals("sword_ride")){
                    var client=Minecraft.getInstance();
                    var owner=client.level==null?null:client.level.getEntity(m.caster());
                    if(owner==null||!owner.isAlive())continue;
                    int tier=m.rVis()>=1f&&m.rVis()<=3f?Math.round(m.rVis()):(owner instanceof net.minecraft.world.entity.LivingEntity le?sol.SolItems.kiemHonTier(le.getMainHandItem()):1);
                    // Local sword origin is the grip. Put the player's feet over the broad blade instead.
                    Vec3 facing=Vec3.directionFromRotation(0,owner.getYRot()).multiply(1,0,1).normalize();
                    Vec3 side=facing.cross(new Vec3(0,1,0)).normalize();
                    Vec3 feet=owner.getPosition(pt).add(0,-.065,0).subtract(facing.scale(.50+.10*tier));
                    ps.pushPose();ps.translate(feet.x,feet.y,feet.z);
                    SolBlockModel.render("kiem_hon_greatsword_c"+tier,ps,buffers,1.15f,-owner.getYRot(),90f,0,1,15728880,false);ps.popPose();
                    // Dual wind ribbons streaming behind the flying greatsword.
                    double trailLen=2.4+0.5*tier;
                    for(int s=-1;s<=1;s+=2){
                        Vec3 tip=feet.add(side.scale(s*0.32)).subtract(facing.scale(0.8));
                        Vec3 mid=tip.subtract(facing.scale(trailLen*0.5)).add(0,Math.sin(t*12+s)*0.08,0);
                        Vec3 tail=tip.subtract(facing.scale(trailLen));
                        fx.strip(java.util.List.of(tip,mid,tail),.065,0x8CE8FF,.62,true);
                        fx.strip(java.util.List.of(tip,mid,tail),.022,0xFFFFFF,.85,true);
                    }
                    continue;
                }
                if(m.extra().equals("giant_impact")){
                    scene.cracks(o.add(0,.1,0),8);
                    ps.pushPose();ps.translate(o.x,o.y,o.z);
                    SolBlockModel.render("kiem_hon_colossal",ps,buffers,.43f,28,0,0,Math.min(1f,(1f-t)*6),15728880,false);
                    ps.popPose();
                    if(cast.age<18){
                        ps.pushPose();ps.translate(o.x,o.y,o.z);ps.scale(.54f,1,.54f);
                        SolBlockModel.render("kiem_hon_colossal_impact",ps,buffers,1f,0,0,0,Math.min(.85f,(18-cast.age)/8f),15728880,true);
                        ps.popPose();
                    }
                    if(cast.age<14){
                        scene.ring(o.add(0,.09,0),14*MagicScene.unit(cast.age/12f),false);
                        scene.ring(o.add(0,.22,0),8.5*MagicScene.unit(cast.age/10f),false);
                    }
                    for(int i=0;i<6;i++){
                        double ang=i*Math.PI/3+t*0.8;
                        Vec3 base=o.add(MagicScene.radial(ang).scale(4.8+0.8*t));
                        double yBase=0.5+t*4.5+(i%2)*1.2;
                        fx.strip(java.util.List.of(base.add(0,yBase,0),base.add(0,yBase+2.4,0)),.09,0x8CE8FF,.72*fade,true);
                    }
                    continue;
                }
                if(m.extra().equals("great_combo_1")){
                    Vec3 at=o.lerp(end,Math.min(1,t*2.2));
                    scene.slash("sword_cyan",at,right,4.2,90);
                    scene.slash("cut_white",at.add(flatDir.scale(0.18)),right,3.0,90);
                    fx.strip(java.util.List.of(o.add(0,-.55,0),at.add(0,-.55,0)),.22,0x3BA4FF,.78*fade,true);
                    fx.strip(java.util.List.of(o.add(0,-.55,0),at.add(0,-.55,0)),.07,0xD8F3FF,fade,true);
                    continue;
                }
                if(m.extra().equals("great_combo_2")){
                    Vec3 at=o.lerp(end,Math.min(1,t*2.0));
                    double baseYaw=Math.atan2(flatDir.x,flatDir.z);
                    double arcSweep=Math.toRadians(60);
                    java.util.List<Vec3> arc=new java.util.ArrayList<>(9);
                    for(int i=0;i<=8;i++){
                        double ang=baseYaw-arcSweep+(arcSweep*2)*(i/8.0);
                        arc.add(o.add(Math.sin(ang)*4.5,0.2,Math.cos(ang)*4.5));
                    }
                    fx.strip(arc,.45,0x3BA4FF,.75*fade,true);
                    fx.strip(arc,.14,0xFFFFFF,fade,true);
                    scene.slash("sword_cyan",at,right,4.8,0);
                    continue;
                }
                if(m.extra().equals("great_combo_3")){
                    Vec3 impact=end.add(0,-.7,0);
                    scene.slash("sword_cyan",end.add(0,.6*(1-Math.min(1,t*3)),0),right,4.4,90);
                    scene.cracks(impact,3.6);
                    scene.ring(impact,3.4*MagicScene.unit(t*2.8),false);
                    scene.ring(impact.add(0,.14,0),2.2*MagicScene.unit(t*3.2),false);
                    continue;
                }
                if(m.extra().equals("great_wave")){
                    float travel=MagicScene.unit(t*2.0f);
                    Vec3 wavePos=o.lerp(end,travel);
                    scene.slash("sword_cyan",wavePos,right,4.2,0);
                    scene.slash("cut_white",wavePos.add(flatDir.scale(0.2)),right,3.0,0);
                    for(int s=-1;s<=1;s+=2){
                        Vec3 wakeStart=o.add(right.scale(s*1.3)).add(0,-.7,0);
                        Vec3 wakeEnd=wavePos.add(right.scale(s*1.3)).add(0,-.7,0);
                        fx.strip(java.util.List.of(wakeStart,wakeEnd),.22,0x3BA4FF,.7*fade,true);
                        fx.strip(java.util.List.of(wakeStart,wakeEnd),.07,0xD8F3FF,.9*fade,true);
                    }
                    continue;
                }
                if(m.extra().equals("katana_focus")){
                    scene.ring(o.add(0,.08,0),1.05f,false);
                    for(int i=0;i<3;i++){
                        double ang=i*2*Math.PI/3+t*6.5;
                        Vec3 orbPos=o.add(Math.sin(ang)*1.1,1.0+Math.sin(ang*2)*0.12,Math.cos(ang)*1.1);
                        Vec3 prevPos=o.add(Math.sin(ang-0.5)*1.1,1.0+Math.sin((ang-0.5)*2)*0.12,Math.cos(ang-0.5)*1.1);
                        fx.strip(java.util.List.of(prevPos,orbPos),.06,0x8CE8FF,.8*fade,true);
                        fx.disk(orbPos,.18,ang,4,0xFFFFFF,fade);
                    }
                    continue;
                }
                if(m.extra().startsWith("katana_echo")){
                    Vec3 side=new Vec3(-dir.z,0,dir.x);
                    if(side.lengthSqr()<1e-4)side=new Vec3(1,0,0);else side=side.normalize();
                    int tilt=m.extra().endsWith("_1")?38:m.extra().endsWith("_2")?-38:86;
                    double angle=Math.toRadians(tilt);
                    var axis=side.scale(Math.cos(angle)).add(0,Math.sin(angle),0);
                    double span=(tilt==86?3.6:2.65)*MagicScene.unit(t*5);
                    scene.slash("sword_cyan",o,side,span,tilt);
                    var streak=java.util.List.of(o.subtract(axis.scale(span)),o.add(dir.scale(.36)),o.add(axis.scale(span)));
                    fx.strip(streak,.24,0x38bcff,.82*fade,true);
                    fx.strip(streak,.072,0xffffff,fade,true);
                    continue;
                }
                if(m.extra().equals("katana_draw")){
                    scene.ring(o.add(0,-.3,0),1.6f*(1f-0.65f*t),false);
                    fx.strip(java.util.List.of(o,end),.04,0x8CE8FF,0.55f*(0.5f+0.5f*t),false);
                    continue;
                }
                if(m.extra().equals("iaijutsu_draw")){
                    float heading=MagicScene.yaw(dir);
                    scene.model("bao_kiem_tram_tam",o.add(MagicScene.radial(Math.toRadians(heading+90)).scale(.48)).add(0,-.71,0),.78,heading,-16);
                    scene.ring(o.subtract(0,0.3,0),2.2f*(1f-t*0.5f),false);
                    SolVfxEngine.drawRibbon(buffers,ps.last().pose(),SolVfxEngine.RIBBON_SLASH_RED,java.util.List.of(o,end),0.14f*(1f-t*0.3f),0xff3b5c,Math.min(1f,(1f-t)*3f),0);
                    continue;
                }
                if(m.extra().equals("heart_slash")){
                    float travel=MagicScene.unit(t*2.4f);
                    Vec3 wavePos=o.lerp(end,travel);
                    scene.slash("sword_cyan",wavePos,right,4.0,90);
                    scene.slash("cut_white",wavePos.add(dir.scale(0.15)),right,3.2,90);
                    // Space-tearing cyan-white core ribbon + perpendicular cross-glint
                    fx.strip(java.util.List.of(o,end),.24,0x5CE1FF,.75*fade,true);
                    fx.strip(java.util.List.of(o,end),.08,0xFFFFFF,fade,true);
                    fx.strip(java.util.List.of(wavePos.subtract(right.scale(1.1)),wavePos.add(right.scale(1.1))),.06,0xFFFFFF,.85*fade,true);
                    continue;
                }
                if(m.extra().equals("edge")){
                    fx.strip(java.util.List.of(o,end),.18,0x5CE1FF,.8*fade,true);
                    fx.strip(java.util.List.of(o,end),.06,0xFFFFFF,fade,true);
                    scene.slash("sword_cyan",o.lerp(end,0.35),right,2.6,28);
                    scene.slash("cut_white",o.lerp(end,0.72),right,2.6,-28);
                    scene.ring(end.add(0,-.8,0),1.4*MagicScene.unit(t*2.6),false);
                    continue;
                }
                if(m.extra().equals("descent")){
                    fx.strip(java.util.List.of(o,o.add(0,40,0)),.28,0x5CE1FF,.38,false);
                    double drop=Math.clamp(t,0,1);
                    double yNow=24*(1-drop*drop*drop);
                    ps.pushPose();ps.translate(o.x,o.y+yNow,o.z);
                    SolBlockModel.render("kiem_hon_colossal",ps,buffers,.43f,28,0,0,1,15728880,false);
                    ps.popPose();
                    scene.ring(o.add(0,.13,0),6*MagicScene.unit(t*4),false);
                    for(int i=0;i<6;i++){
                        Vec3 axis=MagicScene.radial(i*Math.PI/3+t*4);
                        Vec3 tip=o.add(0,yNow,0);
                        fx.strip(java.util.List.of(tip,tip.add(axis.scale(1.8)).add(0,5,0),tip.add(axis.scale(.7)).add(0,17,0)),.16,0x91efff,.85,true);
                    }
                    if(yNow<26)scene.ring(o.add(0,24,0),4.5*MagicScene.unit((26-yNow)/10),false);
                    if(yNow<12)scene.ring(o.add(0,10,0),6.2*MagicScene.unit((12-yNow)/10),false);
                    continue;
                }
            }
            if(m.powerId().equals("sol_cu_the"))switch(m.extra()){
                case "wave"->{
                    ps.pushPose();ps.translate(o.x,o.y,o.z);
                    ps.mulPose(com.mojang.math.Axis.YP.rotationDegrees(MagicScene.yaw(dir)));
                    ps.mulPose(com.mojang.math.Axis.XP.rotationDegrees(MagicScene.pitch(dir)));
                    ps.scale(m.rHit()/2,m.rHit()/2,(float)dir.length()*.1f*Math.min(1,t*3));
                    scene.model("song_ba_quoc_3d",Vec3.ZERO,1,0,0);ps.popPose();
                }
                case "roll"->{
                    var owner=Minecraft.getInstance().level.getEntity(m.caster());
                    var at=owner==null?o.lerp(end,t):owner.getPosition(pt);
                    scene.model("xung_phong_thiet_giap",at,m.rHit()/1.5,MagicScene.yaw(dir),0);
                    scene.model("bui_chan_khong_lo",at,.65,t*40,0);
                }
                case "stomp"->{scene.model("cu_dam_dia_chan",o,1.45,0,0);scene.cracks(o,12*Math.min(1,t*2));}
                case "steam"->scene.model("xa_hoi_dot_dai_hinh",o,1.55,0,0);
                case "catch","grip","throw","slam" -> renderHand(scene,m,o,pt);
                default->scene.model("bui_chan_khong_lo",o,m.extra().equals("step")?.45:1,t*24,0);
            }
            solid(mat,new SpellMaterials(buffers,mat,Math.min(1,(1-t)*6)),m,t);
        }
        buffers.endBatch();
        ps.popPose();
        RenderSystem.depthMask(true);
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }

    private static void renderHand(MagicScene scene,SolMagicNet.V3VfxPayload m,Vec3 o,float pt){
        var mc=Minecraft.getInstance();
        var owner=mc.level.getEntity(m.caster());
        float age=scene.age();
        Vec3 dir=new Vec3(m.fx(),m.fy(),m.fz()).normalize();
        if(m.extra().equals("slam")){
            // Server already resolved the slam. Anchor the wrist behind the contact point.
            float fall=MagicScene.unit(age/5);
            Vec3 wrist=o.subtract(dir.scale(.94)).add(MagicScene.radial(Math.toRadians(MagicScene.yaw(dir)-90)).scale(.83)).add(0,1.12+1.4*(1-fall*fall),0);
            scene.clip("ban_tay_cu_the",wrist,1.24f,MagicScene.yaw(dir)+39,20,0,
                age<4?"grab":"impact",age<4?age:Math.min(5,age-4));
            scene.model("song_chan_dong_3d",o,1,0,0);
            return;
        }
        if(owner==null || !owner.isAlive() || owner.isInvisibleTo(mc.player))return;
        boolean throwing=m.extra().equals("throw"),grip=m.extra().equals("grip");
        if(!throwing)dir=owner.getViewVector(pt);
        boolean local=owner==mc.getCameraEntity()&&mc.options.getCameraType().isFirstPerson();
        float size=local?.44f:.61f;
        float yaw=dir.horizontalDistance()<.01?-owner.getYRot():MagicScene.yaw(dir);
        Vec3 right=MagicScene.radial(Math.toRadians(yaw-90));
        Vec3 center=throwing?o:owner.getEyePosition(pt).add(dir.scale(1.2));
        Vec3 wrist=center.subtract(dir.scale(size)).add(right.scale(local?.52:.32)).add(0,local?-.18:.17,0);
        String clip=throwing?"release":grip?(age<4?"grab":"hold"):(age<4?"spawn":"loop");
        scene.clip("ban_tay_cu_the",wrist,size,yaw+(local?38:27),MagicScene.pitch(dir)-10,-24,clip,
            throwing?Math.min(age,3):age<4?age:age-4);
    }

    private static void solid(Matrix4f matrix,SpellMaterials b,SolMagicNet.V3VfxPayload m,float t){
        Vec3 o=new Vec3(m.ox(),m.oy(),m.oz()),end=new Vec3(m.tx(),m.ty(),m.tz());
        Vec3 up=new Vec3(0,1,0),dir=end.subtract(o).normalize();
        int slot=m.skillIndex(),n=SpellMotion.budget(22);
        switch(m.powerId()){
            case "sol_cu_the" -> { }
            case "sol_hat_nhan" -> {
                var mc = Minecraft.getInstance();
                var bufs = SolBlockModel.spellBuffers();
                PoseStack pose = new PoseStack();
                pose.last().pose().set(matrix);
                if (slot == 2) {
                    if (m.extra().equals("vent")) {
                        pose.translate(o.x, o.y, o.z);
                        SolBlockModel.renderClip("song_chan_dong_3d", pose, bufs, 1.8f * (0.4f + t), 0, 0, 0, Math.min(0.95f, (1f - t) * 4f), 15728880, true, "loop", t * 20);
                        return;
                    }
                    // Vỏ Kìm: U-shaped shield modeled at Y=0.45..1.30b with ±40° front opening along +Z
                    if (mc.options.getCameraType().isFirstPerson() && mc.player != null && mc.player.getId() == m.caster()) return;
                    net.minecraft.world.entity.Entity ce = mc.level != null ? mc.level.getEntity(m.caster()) : null;
                    float bodyYaw = (ce instanceof net.minecraft.world.entity.LivingEntity le) ? -le.yBodyRot : 0f;
                    var body=ce==null?o:ce.getPosition(mc.getTimer().getGameTimeDeltaPartialTick(false));
                    pose.translate(body.x,body.y,body.z);
                    SolBlockModel.render("vo_kim", pose, bufs, 1.0f, bodyYaw, 0f, 0f, Math.min(0.95f, (1f - t) * 4f), 15728880, true);
                    return;
                }
                if (slot != 4 || m.phase() == 3 || m.phase() == 2) return;
                // Compressing core during Tam Bao charge (phase 0)
                float coreSize = 3.5f - 3.0f * t;
                pose.translate(o.x, o.y + 1.8, o.z);
                SolBlockModel.render("tam_bao_core", pose, bufs, coreSize / Math.max(0.1f, SolBlockModel.heightOf("tam_bao_core", 2.0f)), t * 60f, 0f, 0f, Math.min(1f, (1f - t) * 4f), 15728880, true);
                
            }
            case "sol_luat_an" -> {
                if(slot!=4||m.phase()!=0)return;
                for(int j=0;j<3;j++){
                    Vec3 f=SpellMaterials.ray((j+.5)*Math.PI*2/3),side=f.cross(up).scale(2.2);
                    Vec3 foot=o.add(f.scale(m.rHit()-.5));
                    String tile=j==2?"emerald_block":j==0?"gold_block":"redstone_block";
                    for(int k:new int[]{1,-1}){
                        Vec3 a=foot.add(side.scale(k));
                        b.timber(tile,a,a.add(0,5,0),.25,.28,0,0xffffff,1);
                        if(j!=2)b.timber("calcite",a,a.add(0,4.8,0).subtract(side.scale(2*k)),.13,.13,0,0xffffff,1);
                    }
                    b.timber(tile,foot.add(0,5,0).subtract(side),foot.add(0,5,0).add(side),.3,.3,0,0xffffff,1);
                }
            }
            case "sol_tu_cuc","sol_di_chat","sol_doi_no" -> {
                boolean debt=m.powerId().equals("sol_doi_no");
                String tile=debt?"gold_block":m.powerId().equals("sol_tu_cuc")?"iron_block":
                    m.extra().contains("GLASS")?"blue_stained_glass":m.extra().contains("IRON")?"iron_block":"oak_log";
                for(int i=0;i<n;i++){
                    double q=(i*.618+2*t)%1;
                    Vec3 v=SpellMaterials.ray(i*2.4+t*4);
                    Vec3 pos=o.lerp(end,q).add(v.scale(Math.max(.46,m.rHit()*.43)*Math.sin(Math.PI*q))).add(0,q*1.45,0);
                    b.timber(tile,pos,pos.add(debt?up.scale(.28):v.scale(.43)),.09,.085,q*5,0xffffff,.94f);
                }
            }
        }
    }

    private static void renderCuThe(Matrix4f mat, SolMagicNet.V3VfxPayload m, float t, float fade, float am, boolean lowFx) {
        if (m.skillIndex() == 0 || m.skillIndex() == 4) {
            float r = m.rHit() * (0.6f + 0.4f * t);
            drawRing(mat, TEX_TUFF, m.ox(), m.oy() + 0.06, m.oz(), r, 0.35f, 24, 0.72f, 0.65f, 0.56f, 0.85f * fade * am, 0f);
            if (!lowFx) {
                drawRing(mat, TEX_COBBLE, m.ox(), m.oy() + 0.12, m.oz(), r * 1.12f, 0.2f, 18, 0.55f, 0.5f, 0.44f, 0.55f * fade, 0f);
            }
        } else if (m.skillIndex() == 1) {
            return; // Hand animation replaces the generic stone ring.
        } else if (m.skillIndex() == 2) {
            drawBeamQuad(mat, TEX_COBBLE, m.ox(), m.oy() + 0.4, m.oz(), m.tx(), m.ty() + 0.4, m.tz(), 0.7f, 0.75f, 0.68f, 0.6f, 0.75f * fade * am);
        } else {
            drawRing(mat, TEX_TUFF, m.ox(), m.oy() + 0.1, m.oz(), Math.max(1.2f, m.rHit() * 0.6f), 0.25f, 18, 0.8f, 0.74f, 0.66f, 0.75f * fade * am, 0f);
        }
    }

    private static void renderHatNhan(Matrix4f mat, SolMagicNet.V3VfxPayload m, float t, float fade, float am, boolean lowFx) {
        if (m.skillIndex() == 0) {
            drawBeamQuad(mat, SolLayers.texture("hat_nhan",true), m.ox(), m.oy(), m.oz(), m.tx(), m.ty(), m.tz(), 0.22f, 0.82f, 0.94f, 1.0f, 0.9f * fade * am);
            drawRing(mat, SolLayers.texture("hat_nhan",true), m.tx(), m.ty(), m.tz(), 0.5f + t * 1.5f, 0.25f, 16, 0.98f, 0.98f, 0.95f, 0.85f * fade * am, 0f);
        } else if (m.skillIndex() == 1) {
            drawRing(mat, SolLayers.texture("hat_nhan",true), m.ox(), m.oy() - 0.1, m.oz(), 1.05f, 0.55f, 12, 0.45f, 0.6f, 0.75f, 0.55f * fade * am, 0f);
        } else if (m.skillIndex() == 2) {
            drawBeamQuad(mat, SolLayers.texture("hat_nhan",true), m.ox(), m.oy(), m.oz(), m.tx(), m.ty(), m.tz(), 0.9f, 0.75f, 0.9f, 1.0f, 0.65f * fade * am);
        } else if (m.skillIndex() == 3) {
            ResourceLocation tex = m.phase() == 0 ? SolLayers.texture("hat_nhan",true) : SolLayers.texture("hat_nhan",true);
            float r = m.phase() == 0 ? m.rHit() : m.rHit() * (0.25f + 0.75f * t);
            drawRing(mat, tex, m.ox(), m.oy() + 0.06, m.oz(), r, m.phase() == 0 ? 0.2f : 0.45f, 28, 0.75f, 0.92f, 1.0f, 0.85f * fade * am, 0f);
        } else if (m.skillIndex() == 4) {
            // Tâm Bạo: feet-fixed R20 cold-blue ice ring + ivory quartz core + basalt ash rim
            if (m.phase() == 0) {
                drawRing(mat, SolLayers.texture("hat_nhan",true), m.ox(), m.oy() + 0.05, m.oz(), m.rHit(), 0.3f, 48, 0.62f, 0.86f, 1.0f, 0.9f * am, 0f);
                drawRing(mat, SolLayers.texture("hat_nhan",true), m.ox(), m.oy() + 0.12, m.oz(), Math.max(0.8f, m.rHit() * (1f - t)), 0.3f, 32, 1.0f, 0.98f, 0.92f, 0.85f * am, 0f);
            } else if (m.phase() == 2) {
                float r = m.rHit() * (0.1f + 0.9f * t);
                drawRing(mat, SolLayers.texture("hat_nhan",true), m.ox(), m.oy() + 0.08, m.oz(), r, 0.9f, 48, 0.7f, 0.9f, 1.0f, 0.95f * fade * am, 0f);
                drawRing(mat, SolLayers.texture("hat_nhan",true), m.ox(), m.oy() + 0.2, m.oz(), Math.max(1.2f, r * 0.45f), 0.7f, 32, 1.0f, 0.98f, 0.94f, 0.9f * fade * am, 0f);
                if (!lowFx) {
                    drawRing(mat, SolLayers.texture("hat_nhan",true), m.ox(), m.oy() + 0.04, m.oz(), r + 1.2f, 0.5f, 36, 0.72f, 0.75f, 0.8f, 0.45f * fade, 0f);
                }
            }
        }
    }

    private static void renderKiemLinh(Matrix4f mat, SolMagicNet.V3VfxPayload m, float t, float fade, float am, boolean lowFx) {
        if(m.skillIndex()==4&&m.extra().equals("descent"))drawRing(mat,SolLayers.texture("kiem_linh",true),m.ox(),m.oy()+.07,m.oz(),m.rHit(),.23f,48,.45f,1,.75f,.9f,0);
    }

    private static void renderTuCuc(Matrix4f mat, SolMagicNet.V3VfxPayload m, float t, float fade, float am, boolean lowFx) {
        boolean isB = m.extra().endsWith("3");
        ResourceLocation poleTex = isB ? TEX_OX_COPPER : TEX_COPPER;
        if (m.skillIndex() == 2) {
            drawRing(mat, TEX_ANVIL, m.ox(), m.oy(), m.oz(), 1.25f, 0.2f, 16, 0.85f, 0.88f, 0.92f, 0.8f * fade * am, 0f);
        } else if (m.skillIndex() == 4 && m.phase() == 0) {
            drawBeamQuad(mat, TEX_COPPER, m.ox(), m.oy() + 0.05, m.oz(), m.ox(), m.oy() + 2.4, m.oz(), 0.3f, 0.95f, 0.65f, 0.42f, 0.9f * am);
            drawBeamQuad(mat, TEX_OX_COPPER, m.tx(), m.ty() + 0.05, m.tz(), m.tx(), m.ty() + 2.4, m.tz(), 0.3f, 0.5f, 0.76f, 0.72f, 0.9f * am);
        } else {
            drawBeamQuad(mat, poleTex, m.ox(), m.oy(), m.oz(), m.tx(), m.ty(), m.tz(), 0.22f, isB ? 0.52f : 0.95f, isB ? 0.78f : 0.65f, isB ? 0.72f : 0.42f, 0.88f * fade * am);
        }
    }

    private static void renderDiChat(Matrix4f mat, SolMagicNet.V3VfxPayload m, float t, float fade, float am, boolean lowFx) {
        ResourceLocation tex = m.extra().contains("IRON") ? TEX_IRON : m.extra().contains("GLASS") ? TEX_GLASS : TEX_OAK;
        float r = m.skillIndex() == 4 ? m.rHit() * (0.25f + 0.75f * t) : Math.max(1.2f, m.rHit() * 0.65f);
        drawRing(mat, tex, m.ox(), m.oy() + 0.08, m.oz(), r, 0.3f, 20, 0.92f, 0.92f, 0.9f, 0.8f * fade * am, 0f);
    }

    private static void renderLuatAn(Matrix4f mat, SolMagicNet.V3VfxPayload m, float t, float fade, float am, boolean lowFx) {
        if (m.skillIndex() == 4 && m.phase() == 0) {
            // Bàn Luật Ba Cửa: purple amethyst arena + emerald always-safe gate arc
            drawRing(mat, TEX_AMETHYST, m.ox(), m.oy() + 0.04, m.oz(), m.rHit(), 0.28f, 48, 0.72f, 0.6f, 0.95f, 0.8f * am, 0f);
            drawArc(mat, TEX_EMERALD, m.ox(), m.oy() + 0.07, m.oz(), m.rHit(), 0.38f, Math.PI * 4.0 / 3.0, Math.PI * 2.0, 16, 0.6f, 1.0f, 0.72f, 0.9f * am);
        } else if (m.extra().contains("CROSS")) {
            drawBeamQuad(mat, TEX_CALCITE, m.ox() - m.fx() * 3.0, m.oy() + 0.06, m.oz() - m.fz() * 3.0,
                m.ox() + m.fx() * 3.0, m.oy() + 0.06, m.oz() + m.fz() * 3.0, 0.22f, 0.95f, 0.92f, 0.84f, 0.9f * fade * am);
        } else {
            drawRing(mat, TEX_CALCITE, m.ox(), m.oy() + 0.06, m.oz(), m.rHit(), 0.22f, 28, 0.92f, 0.86f, 0.98f, 0.85f * fade * am, 0f);
            if (!lowFx) {
                drawRing(mat, TEX_AMETHYST, m.ox(), m.oy() + 0.04, m.oz(), m.rHit() * 0.92f, 0.14f, 24, 0.62f, 0.45f, 0.9f, 0.6f * fade, 0f);
            }
        }
    }

    private static void renderDoiNo(Matrix4f mat, SolMagicNet.V3VfxPayload m, float t, float fade, float am, boolean lowFx) {
        if (m.skillIndex() == 4) {
            float r = m.phase() == 0 ? m.rHit() : m.rHit() * (0.2f + 0.8f * t);
            drawRing(mat, m.phase() == 0 ? TEX_EXP_COPPER : TEX_RED_BRICK, m.ox(), m.oy() + 0.07, m.oz(), r, 0.45f, 40, 0.92f, 0.55f, 0.38f, 0.9f * fade * am, 0f);
        } else {
            drawRing(mat, TEX_EXP_COPPER, m.ox(), m.oy() + 0.12, m.oz(), Math.max(1.1f, m.rHit() * 0.7f), 0.25f, 18, 0.9f, 0.5f, 0.35f, 0.85f * fade * am, 0f);
        }
    }

    public static void renderHud(GuiGraphics gg, float pt) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;
        String pid = SolMagicClientState.powerId();
        int x = 10, y = gg.guiHeight() - 56;
        if ("sol_di_chat".equals(pid)) {
            gg.drawString(mc.font, "§7Mẫu: §f" + hud.diChatSample() + (hud.diChatCoat().isEmpty() ? "" : " §e| Vỏ: " + hud.diChatCoat()), x, y, 0xFFFFFF);
        } else if ("sol_luat_an".equals(pid) && (hud.sealReadyCount() > 0 || hud.sealTriggeredCount() > 0)) {
            gg.drawString(mc.font, "§dLuật Ấn §7chờ:" + hud.sealReadyCount() + " §fđã kích:" + hud.sealTriggeredCount(), x, y, 0xFFFFFF);
        }
        if (hud.debtTotal() > 0.01f) {
            gg.drawString(mc.font, String.format("§cNợ: %.1f §7(kế: %.1f)", hud.debtTotal(), hud.debtNextTick()), x, y - 11, 0xFFFFFF);
        }
        if (hud.debugOverlay()) {
            gg.drawString(mc.font, "§e[V3 Debug Hitbox ON]", x, y - 22, 0xFFFF55);
        }
    }

    // ─── Primitive builders (vanilla texture UV mapping) ───
    private static void drawRing(Matrix4f mat, ResourceLocation tex, double cx, double cy, double cz, float radius, float width, int segs, float r, float g, float b, float a, float unused) {
        drawArc(mat, tex, cx, cy, cz, radius, width, 0, Math.PI * 2.0, segs, r, g, b, a);
    }

    private static void drawArc(Matrix4f mat, ResourceLocation tex, double cx, double cy, double cz, float radius, float width, double a0, double a1, int segs, float r, float g, float b, float a) {
        if (a <= 0.02f || radius <= 0.01f) return;
        RenderSystem.setShaderTexture(0, tex);
        float r0 = Math.max(0.05f, radius - width * 0.5f);
        float r1 = radius + width * 0.5f;
        BufferBuilder buf = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        for (int i = 0; i < segs; i++) {
            double t0 = a0 + (a1 - a0) * (i / (double) segs);
            double t1 = a0 + (a1 - a0) * ((i + 1) / (double) segs);
            float c0 = (float) Math.cos(t0), s0 = (float) Math.sin(t0);
            float c1 = (float) Math.cos(t1), s1 = (float) Math.sin(t1);
            buf.addVertex(mat, (float) (cx + c0 * r0), (float) cy, (float) (cz + s0 * r0)).setUv(0f, 0f).setColor(r, g, b, a);
            buf.addVertex(mat, (float) (cx + c0 * r1), (float) cy, (float) (cz + s0 * r1)).setUv(0f, width).setColor(r, g, b, a);
            buf.addVertex(mat, (float) (cx + c1 * r1), (float) cy, (float) (cz + s1 * r1)).setUv((float)(radius*Math.abs(t1-t0)), width).setColor(r, g, b, a);
            buf.addVertex(mat, (float) (cx + c1 * r0), (float) cy, (float) (cz + s1 * r0)).setUv((float)(radius*Math.abs(t1-t0)), 0f).setColor(r, g, b, a);
        }
        BufferUploader.drawWithShader(buf.buildOrThrow());
    }

    private static void drawBeamQuad(Matrix4f mat, ResourceLocation tex, double x0, double y0, double z0, double x1, double y1, double z1, float halfW, float r, float g, float b, float a) {
        if (a <= 0.02f) return;
        RenderSystem.setShaderTexture(0, tex);
        Vec3 dir = new Vec3(x1 - x0, y1 - y0, z1 - z0);
        if (dir.lengthSqr() < 1e-4) return;
        Vec3 side = dir.cross(new Vec3(0, 1, 0));
        if (side.lengthSqr() < 1e-4) side = dir.cross(new Vec3(1, 0, 0));
        side = side.normalize().scale(halfW);
        BufferBuilder buf = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        buf.addVertex(mat, (float) (x0 - side.x), (float) (y0 - side.y), (float) (z0 - side.z)).setUv(0f, 0f).setColor(r, g, b, a);
        buf.addVertex(mat, (float) (x0 + side.x), (float) (y0 + side.y), (float) (z0 + side.z)).setUv(0f, 2*halfW).setColor(r, g, b, a);
        buf.addVertex(mat, (float) (x1 + side.x), (float) (y1 + side.y), (float) (z1 + side.z)).setUv((float)dir.length(), 2*halfW).setColor(r, g, b, a);
        buf.addVertex(mat, (float) (x1 - side.x), (float) (y1 - side.y), (float) (z1 - side.z)).setUv((float)dir.length(), 0f).setColor(r, g, b, a);
        BufferUploader.drawWithShader(buf.buildOrThrow());
    }
}
