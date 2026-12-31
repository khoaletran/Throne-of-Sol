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
 * High-impact 3D volumetric V8 renderer for Cắt Không Gian (shader-independent).
 * Uses crossed 3D blade planes, opaque dark cores, bright rim halos, 4-point star flares,
 * spatial fracture shards, crimson domain tint, and 16 ground fissure veins.
 */
public final class CutSpaceRenderer {
    private static final ResourceLocation TEX_WHITE_CORE = ResourceLocation.parse("solrpg:textures/solmagic/sharp/white_lip_black_core.png");
    private static final ResourceLocation TEX_RED_CORE = ResourceLocation.parse("solrpg:textures/solmagic/sharp/red_lip_black_core.png");
    private static final ResourceLocation TEX_WORLD_WHITE = ResourceLocation.parse("solrpg:textures/solmagic/sharp/world_white_core.png");
    private static final ResourceLocation TEX_SPEED_FADE = ResourceLocation.parse("solrpg:textures/solmagic/sharp/white_speed_fade.png");
    private static final ResourceLocation TEX_DARK_WAKE = ResourceLocation.parse("solrpg:textures/solmagic/cut_v8/dark_wake.png");
    private static final ResourceLocation TEX_DOMAIN_RING = ResourceLocation.parse("solrpg:textures/solmagic/cut_v8/domain_boundary.png");
    private static final ResourceLocation TEX_GROUND_MARK = ResourceLocation.parse("solrpg:textures/solmagic/cut_v8/ground_drop_mark.png");
    private static final ResourceLocation TEX_COLD_SPARK = ResourceLocation.parse("solrpg:textures/solmagic/cut_v8/impact_cold_spark_atlas.png");
    private static final ResourceLocation TEX_RED_SPARK = ResourceLocation.parse("solrpg:textures/solmagic/cut_v8/impact_red_spark_atlas.png");
    private static final ResourceLocation TEX_STONE_ATLAS = ResourceLocation.parse("solrpg:textures/solmagic/cut_v8/impact_stone_atlas.png");
    private static final ResourceLocation TEX_DUST_ATLAS = ResourceLocation.parse("solrpg:textures/solmagic/cut_v8/cut_dust_atlas.png");
    private static final ResourceLocation TEX_FAINT_SPARK = TEX_WORLD_WHITE;

    private static final int FULL_BRIGHT = LightTexture.FULL_BRIGHT;
    private static final double PARTICLE_CULL_DIST_SQ = 56.0 * 56.0;

    private record DropFx(double x, double startY, double endY, double z, int fireTick) {}

    private static final class ActiveFx {
        final SolMagicNet.CutVfxPayload data;
        final List<DropFx> drops = new ArrayList<>();
        int age = 0;
        boolean stopping = false;
        int stopFade = 0;

        ActiveFx(SolMagicNet.CutVfxPayload data) {
            this.data = data;
            if (data.skillIndex() == 4 && data.extraData() != null && !data.extraData().isEmpty()) {
                for (String part : data.extraData().split(";")) {
                    String[] tok = part.split(",");
                    if (tok.length == 5) {
                        try {
                            drops.add(new DropFx(
                                Double.parseDouble(tok[0]),
                                Double.parseDouble(tok[1]),
                                Double.parseDouble(tok[2]),
                                Double.parseDouble(tok[3]),
                                Integer.parseInt(tok[4])
                            ));
                        } catch (NumberFormatException ignored) {}
                    }
                }
            }
        }
    }

    private static final class SpriteParticle {
        final ResourceLocation atlas;
        final int tile;
        double x, y, z, vx, vy, vz;
        float size;
        int age = 0;
        final int maxAge;
        final boolean gravity;

        SpriteParticle(ResourceLocation atlas, int tile, double x, double y, double z,
                       double vx, double vy, double vz, float size, int maxAge, boolean gravity) {
            this.atlas = atlas; this.tile = tile;
            this.x = x; this.y = y; this.z = z;
            this.vx = vx; this.vy = vy; this.vz = vz;
            this.size = size; this.maxAge = maxAge; this.gravity = gravity;
        }
    }

    private record Contact(Vec3 point, int born, float angle) {}
    private static final List<Contact> contacts = new ArrayList<>();
    private static int clock;
    private static final List<ActiveFx> ACTIVE_FX = new ArrayList<>();
    private static final List<SpriteParticle> PARTICLES = new ArrayList<>();
    private static final Random RNG = new Random();

    public static void addCast(SolMagicNet.CutVfxPayload msg) {

        ACTIVE_FX.add(new ActiveFx(msg));
    }

    public static void stopCast(int castId) {
        for (ActiveFx fx : ACTIVE_FX) {
            if (fx.data.castId() == castId) fx.stopping = true;
        }
    }

    public static void spawnHitParticles(SolMagicNet.CutHitFxPayload msg) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        if (mc.player.distanceToSqr(msg.x(), msg.y(), msg.z()) > PARTICLE_CULL_DIST_SQ) return;

        if(msg.kind()==SolMagicNet.CutHitFxPayload.KIND_COLD_SPARK){
            if(contacts.size()>=32)contacts.remove(0);
            contacts.add(new Contact(new Vec3(msg.x(),msg.y(),msg.z()),clock,RNG.nextFloat()*3));
        }
        int count = (msg.kind() == SolMagicNet.CutHitFxPayload.KIND_STONE_DUST) ? 14 : 10;
        for (int i = 0; i < count; i++) {
            double sp = 0.10 + RNG.nextDouble() * 0.22;
            double vx = msg.nx() * sp + (RNG.nextDouble() - 0.5) * 0.20;
            double vy = Math.abs(msg.ny()) * sp + 0.05 + RNG.nextDouble() * 0.14;
            double vz = msg.nz() * sp + (RNG.nextDouble() - 0.5) * 0.20;
            int tile = RNG.nextInt(4);
            ResourceLocation atlas = switch (msg.kind()) {
                case SolMagicNet.CutHitFxPayload.KIND_COLD_SPARK -> TEX_COLD_SPARK;
                case SolMagicNet.CutHitFxPayload.KIND_RED_SPARK -> TEX_RED_SPARK;
                default -> (i % 2 == 0) ? TEX_STONE_ATLAS : TEX_DUST_ATLAS;
            };
            float size = (atlas == TEX_DUST_ATLAS) ? 0.55f : 0.28f;
            PARTICLES.add(new SpriteParticle(atlas, tile, msg.x(), msg.y(), msg.z(), vx, vy, vz, size, 16 + RNG.nextInt(12), atlas == TEX_STONE_ATLAS));
        }
    }

    static void reset(){contacts.clear();ACTIVE_FX.clear();PARTICLES.clear();}
    public static void clientTick() {
        clock++;
        contacts.removeIf(c->clock-c.born>=7);
        Iterator<ActiveFx> it = ACTIVE_FX.iterator();
        while (it.hasNext()) {
            ActiveFx fx = it.next();
            fx.age++;
            if (fx.age % 2 == 1 && !fx.stopping) {
                var d = fx.data;
                Vec3 c = new Vec3(d.ox(), d.oy(), d.oz());
                if (d.skillIndex() >= 2 && d.skillIndex() <= 3 && fx.age <= d.durationTicks()) {
                    double travel = d.range() * fx.age / d.durationTicks();
                    SolVfxEngine.spawnSchoolParticles("sol_cat_khong_gian", c.add(d.fx()*travel, 0, d.fz()*travel), 1.4, 3, false);
                }
            }
            if (fx.stopping) {
                fx.stopFade++;
                if (fx.stopFade >= 14) it.remove();
            } else if (fx.age > fx.data.durationTicks() + 12) {
                it.remove();
            }
        }
        Iterator<SpriteParticle> pit = PARTICLES.iterator();
        while (pit.hasNext()) {
            SpriteParticle p = pit.next();
            p.age++;
            if (p.age >= p.maxAge) { pit.remove(); continue; }
            p.x += p.vx; p.y += p.vy; p.z += p.vz;
            if (p.gravity) p.vy -= 0.02;
            p.vx *= 0.91; p.vz *= 0.91;
        }
    }

    static void preview(PoseStack ps,Vec3 cam,SolMagicNet.CutVfxPayload packet,int tick){
        var sample=new ActiveFx(packet);
        sample.age=tick;
        ACTIVE_FX.add(sample);
        try{render(ps,cam,0);}finally{ACTIVE_FX.remove(sample);}
    }
    public static void render(PoseStack ps, Vec3 cam, float partialTick) {
        if (ACTIVE_FX.isEmpty() && PARTICLES.isEmpty() && contacts.isEmpty()) return;
        Minecraft mc = Minecraft.getInstance();
        MultiBufferSource.BufferSource buffers = SolBlockModel.spellBuffers();
        Quaternionf camRot = mc.gameRenderer.getMainCamera().rotation();
        float flashScale = SolMagicClient.reducedFlash ? 0.60f : 1.0f;

        ps.pushPose();
        ps.translate(-cam.x, -cam.y, -cam.z);
        Matrix4f mat = ps.last().pose();

        for (ActiveFx fx : ACTIVE_FX) {
            float t = fx.age + partialTick;
            float stopMul = fx.stopping ? Math.max(0f, 1f - (fx.stopFade + partialTick) / 14f) : 1f;
            if (stopMul <= 0.01f) continue;
            if(fx.data.skillIndex()!=5)Accents.cut(new MagicScene(ps,buffers,stopMul*flashScale,t,fx.data.durationTicks()),fx.data);
            if(fx.data.skillIndex()!=5)SkillLayers.cut(new MagicScene(ps,buffers,stopMul*flashScale,t,fx.data.durationTicks()),fx.data);
            switch (fx.data.skillIndex()) {
                case 1 -> renderSkill1(buffers, ps, camRot, mat, fx.data, t, stopMul * flashScale);
                case 2 -> renderSkill2(buffers, ps, camRot, mat, fx.data, t, stopMul * flashScale);
                case 3 -> renderSkill3(buffers, ps, camRot, mat, fx.data, t, stopMul * flashScale);
                case 4 -> renderSkill4(buffers, ps, camRot, mat, fx, t, stopMul * flashScale);
                case 5 -> renderSkill5(buffers, ps, camRot, mat, fx.data, t, stopMul * flashScale);
            }
        }

        for(Contact hit:contacts){
            float age=clock-hit.born+partialTick;
            ps.pushPose();
            ps.translate(hit.point.x,hit.point.y,hit.point.z);
            ps.mulPose(camRot);
            for(int i=0;i<3;i++){
                float life=(age-i)/5;
                if(life<0||life>1)continue;
                double angle=hit.angle+i*1.17;
                Vec3 axis=new Vec3(Math.cos(angle),Math.sin(angle),0);
                Vec3 across=new Vec3(-axis.y,axis.x,0);
                drawRibbon(buffers,i==1?TEX_RED_CORE:TEX_WORLD_WHITE,ps.last().pose(),
                    across.scale((i-1)*.22).add(0,0,.38),axis.scale(.48+life*.55),across.scale(.10*(1-life)),
                    flashScale*(1-life),1,1,1);
            }
            ps.popPose();
        }
        renderParticles(buffers, ps, camRot);
        buffers.endBatch();
        ps.popPose();
    }

    static void guide(MultiBufferSource buf, PoseStack ps, Vec3 cam, Vec3 a, Vec3 b) {
        Vec3 delta=b.subtract(a), mid=a.lerp(b,.5);
        Vec3 side=delta.cross(cam.subtract(mid)).normalize();
        var rot=Minecraft.getInstance().gameRenderer.getMainCamera().rotation();
        float size=(float)Math.max(.12,cam.distanceTo(mid)*.025);
        drawStarGlint(buf,ps,rot,a,size,1,1,.42f,.45f);
        if(delta.lengthSqr()<.04)return;
        drawRibbon(buf,TEX_WORLD_WHITE,ps.last().pose(),mid,delta.scale(.5),side.scale(size*.16),.96f,1,1,1);
        drawStarGlint(buf,ps,rot,b,size,1,1,1,1);
    }

    static void tint(net.minecraft.client.gui.GuiGraphics g,float pt){
        var player=Minecraft.getInstance().player;
        if(player==null)return;
        float amount=0;
        for(var fx:ACTIVE_FX){
            var d=fx.data;
            if(d.skillIndex()!=5)continue;
            double dist=Math.hypot(player.getX()-d.ox(),player.getZ()-d.oz());
            float edge=(float)Math.clamp((d.range()-dist)/3,0,1);
            float fade=fx.stopping?1-(fx.stopFade+pt)/14:Math.min(1,(fx.age+pt)/7);
            amount=Math.max(amount,edge*fade);
        }
        if(amount<=0)return;
        g.pose().pushPose();
        g.pose().translate(0,0,-100);
        int a=(int)(amount*(SolMagicClient.reducedFlash?52:138));
        g.fillGradient(0,0,g.guiWidth(),g.guiHeight(),(a<<24)|0x420008,((a/5)<<24)|0x7a0010);
        g.pose().popPose();
    }

    private static void renderSkill1(MultiBufferSource buf, PoseStack ps, Quaternionf camRot, Matrix4f mat,
                                     SolMagicNet.CutVfxPayload d, float t, float alphaMul) {
        float fade=Math.max(0,1-t/d.durationTicks());
        if(fade<=0)return;
        Vec3 mid=new Vec3(d.ox(),d.oy(),d.oz()), axis=new Vec3(d.rx(),d.ry(),d.rz()).normalize();
        Vec3 normal=axis.cross(Math.abs(axis.y)>.95?new Vec3(1,0,0):new Vec3(0,1,0)).normalize();
        Vec3 side=axis.cross(normal);
        Vec3 length=axis.scale(d.visualWidth()*.5);
        double w=.055+Math.min(.45,d.visualWidth()*.12)*fade;
        float sweep=Math.min(1,t/2);
        drawStarGlint(buf,ps,camRot,mid.add(length.scale(sweep*2-1)),.84f*fade,fade*alphaMul,1,1,1);
        drawVolumetricSlash(buf,TEX_WHITE_CORE,mat,mid,length,side.scale(w),normal.scale(w),fade*alphaMul,1,1,1);
        drawStarGlint(buf,ps,camRot,mid.add(length),.65f*fade,fade*alphaMul,1,.24f,.31f);
    }

    private static void renderSkill2(MultiBufferSource buf, PoseStack ps, Quaternionf camRot, Matrix4f mat,
                                     SolMagicNet.CutVfxPayload d, float t, float alphaMul) {
        float dur = d.durationTicks();
        if (t > dur + 11f) return;
        float progress = Math.min(1f, t / dur);
        float alpha = (t <= dur ? 1f : Math.max(0f, 1f - (t - dur) / 11f)) * alphaMul;

        Vec3 fwd = new Vec3(d.fx(), d.fy(), d.fz());
        if (fwd.lengthSqr() > 1e-6) fwd = fwd.normalize();
        Vec3 right = new Vec3(d.rx(), d.ry(), d.rz());
        if (right.lengthSqr() > 1e-6) right = right.normalize();
        Vec3 up = right.cross(fwd);
        if (up.lengthSqr() > 1e-6) up = up.normalize(); else up = new Vec3(0, 1, 0);
        Vec3 center = new Vec3(d.ox(), d.oy(), d.oz()).add(fwd.scale(progress * d.range()));

        double ang = Math.toRadians(28.0);
        float cs = (float) Math.cos(ang), sn = (float) Math.sin(ang);
        float halfLen = d.visualWidth() * 0.5f / cs;

        Vec3 axisA = right.scale(cs).add(up.scale(sn));
        Vec3 perpA = right.scale(-sn).add(up.scale(cs));
        Vec3 axisB = right.scale(cs).add(up.scale(-sn));
        Vec3 perpB = right.scale(sn).add(up.scale(cs));

        // Red-lipped black-core 3D volumetric blade
        drawVolumetricSlash(buf, TEX_RED_CORE, mat, center, axisA.scale(halfLen), perpA.scale(0.42), fwd.scale(0.55), alpha, 1f, 0.28f, 0.28f);

        // Crimson trailing wind curtain behind blade A
        drawRibbon(buf, TEX_SPEED_FADE, mat, center.subtract(fwd.scale(0.75)), axisA.scale(halfLen * 0.95), perpA.scale(.85), alpha * 0.21f, 1f, 0.16f, 0.16f);
        // Silver-white 3D volumetric blade (1-tick visual stagger, identical horizontal trajectory)
        float alphaB = alpha * Math.clamp((t-.6f)/1.4f,0,1);
        drawVolumetricSlash(buf, TEX_WHITE_CORE, mat, center.add(fwd.scale(0.12)), axisB.scale(halfLen * 0.96), perpB.scale(0.36), fwd.scale(0.5), alphaB, 0.95f, 0.97f, 1f);

        // White-hot 4-point intersection star flare!
        drawStarGlint(buf, ps, camRot, center.subtract(fwd.scale(0.15)), 2.2f, alpha * Math.max(0, 1-t/5), 1f, 0.85f, 0.85f);
        // Subtle dark ground scar directly underneath
        drawRibbon(buf, TEX_DARK_WAKE, mat, center.subtract(up.scale(1.05)), right.scale(3.6), fwd.scale(0.55), alpha * 0.45f, 0.8f, 0.1f, 0.1f);
    }

    private static void renderSkill3(MultiBufferSource buf, PoseStack ps, Quaternionf camRot, Matrix4f mat,
                                     SolMagicNet.CutVfxPayload d, float t, float alphaMul) {
        float dur = d.durationTicks();
        if (t > dur + 12f) return;
        float progress = Math.min(1f, t / dur);
        float alpha = (t <= dur ? 1f : Math.max(0f, 1f - (t - dur) / 12f)) * alphaMul;

        Vec3 fwd = new Vec3(d.fx(), d.fy(), d.fz());
        if (fwd.lengthSqr() > 1e-6) fwd = fwd.normalize();
        Vec3 right = new Vec3(d.rx(), d.ry(), d.rz());
        if (right.lengthSqr() > 1e-6) right = right.normalize();
        Vec3 up = right.cross(fwd);
        if (up.lengthSqr() > 1e-6) up = up.normalize(); else up = new Vec3(0, 1, 0);
        Vec3 center = new Vec3(d.ox(), d.oy(), d.oz()).add(fwd.scale(progress * d.range()));

        // A single bright fissure. A shallow bow gives the moving edge depth from the side.
        double span=d.visualWidth()*.5;
        float envelope=Math.min(1,Math.max(0,(dur+5-t)/5));
        float light=alphaMul*envelope;
        float burst=Math.max(0,1-t/5);
        double thickness=(.105+.16*burst)*envelope;
        Vec3 vertical=up;
        if(light>.01f){
            VertexConsumer vc=buf.getBuffer(RenderType.entityTranslucentEmissive(TEX_WORLD_WHITE));
            int segments=SolMagicClient.reducedFlash?32:64;
            Vec3 prev=null;
            double prevW=0;
            for(int i=0;i<=segments;i++){
                double x=2.0*i/segments-1, taper=1-x*x;
                double wave=Math.sin(i*4.7+d.seed()%97+t*.18)*.025;
                Vec3 edge=center.add(right.scale(x*span)).add(up.scale(wave*taper))
                    .subtract(fwd.scale(Math.min(progress*d.range(),1.6)*x*x));
                double width=thickness*taper*(1+.18*Math.sin(i*7.5));
                if(prev!=null){
                    // Contiguous strips avoid repeated, stretched sprite tips along the cut.
                    strip(vc,mat,prev,edge,vertical,prevW,width,-1,1,1,1,1,light);
                    for(int sign:new int[]{-1,1}){
                        strip(vc,mat,prev,edge,vertical,prevW,width,sign,sign*1.42,.70f,.86f,1,light);
                        strip(vc,mat,prev,edge,vertical,prevW,width,sign*1.42,sign*1.95,.021f,.016f,.048f,light);
                        strip(vc,mat,prev,edge,vertical,prevW,width,sign*1.95,sign*3.8,.76f,.88f,1,light*.24f);
                    }
                    strip(vc,mat,prev,edge,fwd,prevW,width,-4,0,.89f,.96f,1,light*.78f);
                }
                prev=edge;
                prevW=width;
            }
            drawStarGlint(buf,ps,camRot,center.subtract(fwd.scale(.15)),1.8f+burst*2,light,1,1,1);
        }
        // Thin pressure arcs peel away from the leading edge, leaving the center readable.
        Random rng=new Random(d.seed());
        int count=SolMagicClient.reducedFlash?8:18;
        for(int i=0;i<count;i++){
            double x=rng.nextDouble()*2-1, life=(rng.nextDouble()+t/8)%1;
            double sign=(i&1)==0?-1:1;
            Vec3 pos=center.add(right.scale(x*span*.85)).add(0,sign*(.23+life*life*1.35),0)
                .subtract(fwd.scale(Math.min(progress*d.range(),.2+life*3.2)));
            Vec3 axis=right.scale(1+rng.nextDouble()*3).add(0,sign*x*.32,0);
            drawRibbon(buf,TEX_WORLD_WHITE,mat,pos,axis,vertical.scale(.06),light*(float)(1-life),1,1,1);
        }
        // Debris stays where the front passed and falls under gravity.
        SpellMaterials debris=new SpellMaterials(buf,mat,alphaMul);
        for(int i=0;i<count*2;i++){
            double u=rng.nextDouble(), age=t-u*dur;
            double x=(rng.nextDouble()-.5)*d.gameplayWidth();
            double speed=.24+rng.nextDouble()*.25;
            if(age<0||age>12)continue;
            Vec3 chip=center.subtract(fwd.scale((progress-u)*d.range()))
                .add(right.scale(x*(1+age*.018))).add(0,-1.14+age*(speed-.036*age),0);
            float opacity=(float)(1-age/12);
            debris.block("stone",chip,.08+.13*(i%4)/3,age*.42+i,0xc1c6d0,opacity);
            drawRibbon(buf,TEX_SPEED_FADE,mat,chip.add(0,.08,0),right.scale(.38+age*.07),
                vertical.scale(.18+age*.035),.37f*opacity*alphaMul,.83f,.87f,.95f);
        }
    }

    private static void strip(VertexConsumer vc,Matrix4f mat,Vec3 a,Vec3 b,Vec3 normal,
                              double wa,double wb,double lo,double hi,float r,float g,float blue,float alpha){
        Vec3 p=a.add(normal.scale(wa*lo)), q=b.add(normal.scale(wb*lo));
        Vec3 u=b.add(normal.scale(wb*hi)), v=a.add(normal.scale(wa*hi));
        quad(vc,mat,(float)p.x,(float)p.y,(float)p.z,(float)q.x,(float)q.y,(float)q.z,
            (float)u.x,(float)u.y,(float)u.z,(float)v.x,(float)v.y,(float)v.z,
            .5f,.5f,.5f,.5f,r,g,blue,alpha);
    }

    private static void renderSkill4(MultiBufferSource buf, PoseStack ps, Quaternionf camRot, Matrix4f mat,
                                     ActiveFx fx, float t, float alphaMul) {
        int count=fx.drops.size();
        if(count<2)return;
        var d=fx.data;
        Vec3 center=new Vec3(d.ox(),d.oy()+1.4,d.oz());
        float finish=fx.drops.get(count-1).fireTick+3;
        float close=Math.clamp((t-finish)/8,0,1);
        if(close>=1)return;
        float alpha=alphaMul*(1-close);
        for(int i=0;i<count;i++){
            DropFx dp=fx.drops.get(i);
            Vec3 foot=new Vec3(dp.x,dp.endY+.06,dp.z);
            Vec3 pivot=foot.add(0,Math.min(1.25,(dp.startY-dp.endY)*.5),0);
            float dt=t-dp.fireTick;
            if(dt>=0&&dt<5){
                var accents=SkillLayers.open(new MagicScene(ps,buf,alpha,t,0),-1,0xff7c8e,foot);
                if(accents!=null)accents.cutDrop(foot,dt);
                var impact=Ultra.open(new MagicScene(ps,buf,alpha,dt,5),foot,3,-1);
                if(impact!=null){
                    var cut=new MasterFx(impact,"cat_khong_gian");
                    cut.burst(foot,4,1.23,1.85,(dt+.5)/5.5,0xff2e4c);
                    new ElementFlow(cut).fold(pivot,foot,new Vec3(.12,0,.1),.146,1.74,1-dt/5);
                    if(i<4)Afterglow.surface(cut,foot,new Vec3(0,-1,0),4,dt);
                }
            }
            if(dt<0)drawRibbon(buf,TEX_GROUND_MARK,mat,foot,new Vec3(1.6,0,0),new Vec3(0,0,1.6),
                alpha*.8f,1,.18f,.23f);
            // Each warning node connects across the web at two different heights.
            for(int j=0;j<2;j++){
                DropFx other=fx.drops.get((i+count/2+j)%count);
                Vec3 far=new Vec3(other.x,Math.min(other.startY,other.endY+1+j*3+i%3),other.z);
                Vec3 a=pivot.lerp(center,close*close);
                Vec3 b=far.lerp(center,close*close);
                Vec3 half=b.subtract(a).scale(.5*Math.min(1,t/7));
                Vec3 side=half.normalize().cross(new Vec3(0,1,0)).normalize();
                drawRibbon(buf,TEX_WORLD_WHITE,mat,a.add(half),half,side.add(0,1,0).scale(.085+.06*close),
                    alpha*.95f,1,.89f,.92f);
            }
            if(dt<0){
                drawStarGlint(buf,ps,camRot,pivot,.3f+.42f*Math.max(0,1+dt/6),alpha,1,.14f,.19f);
                continue;
            }
            if(dt>9)continue;
            float f=1-dt/9;
            double angle=i*2.4;
            Vec3 dir=new Vec3(Math.cos(angle),i%2==0?.52:-.52,Math.sin(angle)).normalize();
            Vec3 side=new Vec3(-Math.sin(angle),0,Math.cos(angle));
            drawVolumetricSlash(buf,i%3==1?TEX_WHITE_CORE:TEX_RED_CORE,mat,pivot,dir.scale(3.8),
                side.scale(.35*f),dir.cross(side).scale(.35*f),alpha*f,1,.18f,.24f);
            drawStarGlint(buf,ps,camRot,pivot,1.7f*f,alpha*f,1,.77f,.78f);
        }
        if(close>0)drawStarGlint(buf,ps,camRot,center,4*close,alpha,1,.85f,.9f);
    }

    static void renderSkill5(MultiBufferSource buf, PoseStack ps, Quaternionf camRot, Matrix4f mat,
                                     SolMagicNet.CutVfxPayload d, float t, float alphaMul) {
        Vec3 center = new Vec3(d.ox(), d.oy(), d.oz());
        float hitR = d.range();


        var u=Ultra.open(new MagicScene(ps,buf,alphaMul,t,d.durationTicks()),center,hitR,-1);
        if(u==null)return;
        u.domain(center,hitR,d.durationTicks()-t,d.seed());
        if(t<9){
            for(int i=0;i<4;i++){
                double angle=i*Math.PI/2+.6;
                Vec3 radial=new Vec3(Math.cos(angle),0,Math.sin(angle));
                Vec3 side=new Vec3(-radial.z,0,radial.x);
                drawVolumetricSlash(buf,TEX_RED_CORE,mat,center.add(radial.scale(1.4+t*.72)).add(0,1.6,0),
                    side.scale(2+t*.35).add(0,i%2==0?2:-2,0),radial.scale(.34),new Vec3(0,.38,0),
                    alphaMul*(1-t/9),1,.12f,.16f);
            }
        }
        // 2. 16 crimson ground fissure veins — staggered rhythmic pulse so only 2–3 flash bright at a time
        for (int i = 0; i < 16; i++) {
            double ang = (Math.PI * 2.0 * i / 16.0) + Math.sin(i * 3.7) * 0.18;
            Vec3 dir = new Vec3(Math.cos(ang), 0, Math.sin(ang));
            Vec3 side = new Vec3(-dir.z, 0, dir.x);
            Vec3 pMid = center.add(dir.scale(hitR * 0.48)).add(0, 0.08, 0);
            float rawPulse = Math.max(0f, net.minecraft.util.Mth.sin(t * 0.42f - i * 0.85f));
            float peak = rawPulse * rawPulse * rawPulse * rawPulse;
            float vAlpha = (0.28f + 0.68f * peak) * alphaMul;
            float vR = 0.65f + 0.35f * peak;
            float vG = 0.08f + 0.72f * peak;
            float vB = 0.10f + 0.70f * peak;
            drawRibbon(buf, TEX_RED_CORE, mat, pMid, dir.scale(hitR * 0.46), side.scale(0.28 + 0.14 * peak), vAlpha, vR, vG, vB);
        }

        Vec3 look=new Vec3(Minecraft.getInstance().gameRenderer.getMainCamera().getLookVector());
        boolean inside=u.fx.eye.distanceTo(center)<hitR;
        for(int i=0;i<CutSpaceServer.LANES;i++){
            float clock=t-4-i%10;
            if(clock<0)continue;
            int cycle=(int)(clock/10);
            float life=(clock%10)/10;
            float reach=Math.min(1,life*5),fade=Math.min(1,(1-life)*2);
            float cutAlpha=alphaMul*reach*fade*(SolMagicClient.reducedFlash?.5f:1f);
            var line=CutSpaceServer.stroke(center,d.seed(),i,cycle);
            Vec3 pos=line.start().lerp(line.end(),.5);
            Vec3 dir=line.end().subtract(line.start()).normalize();
            Vec3 side=dir.cross(new Vec3(0,1,0)).normalize(),cross=dir.cross(side).normalize();
            float halfLen=(float)line.start().distanceTo(line.end())*.5f;
            boolean fine=i%3==2;
            boolean silver = i % 3 == 0 || fine;
            ResourceLocation tex = fine && silver ? TEX_WORLD_WHITE : silver ? TEX_WHITE_CORE : TEX_RED_CORE;
            float thick = CutSpaceServer.strokeWidth(i) * fade;
            Vec3 mid = pos.add(dir.scale(halfLen * (reach-1)));
            // Fade only the part crossing the view ray. Keep the server endpoints intact.
            double span=halfLen*reach;
            int pieces=inside?Math.max(1,(int)Math.ceil(span/.64)):1;
            for(int part=0;part<pieces;part++){
                Vec3 at=mid.add(dir.scale(span*((2.*part+1)/pieces-1)));
                float opacity=cutAlpha;
                if(inside){
                    Vec3 rel=at.subtract(u.fx.eye);
                    double depth=rel.dot(look);
                    double off=rel.subtract(look.scale(depth)).length();
                    opacity*=MagicScene.unit((off-.28-Math.max(0,depth)*.054)/1.35);
                    opacity*=Ultra.sightlineFade(u.fx.eye,u.eye,at,3,1);
                }
                if(!inside&&!fine&&opacity>.05){
                    var axis=dir.scale(span);
                    Vec3 normal=dir.cross(u.fx.eye.subtract(at)).normalize();
                    Vec3 width=normal.scale(.113*fade);
                    Vec3 offset=u.fx.eye.subtract(at).normalize().scale(.026);
                    Vec3 lip=normal.scale(.208*fade);
                    u.face(at.subtract(axis),at.add(lip),at.add(axis),at.subtract(lip),silver?0xf5f5ff:0xff2e4c,opacity*.96);
                    at=at.add(offset);
                    u.face(at.subtract(axis),at.add(width),at.add(axis),at.subtract(width),0x08080d,opacity);
                }
                drawVolumetricSlash(buf,tex,mat,at,dir.scale(span/pieces),
                    side.scale(thick),cross.scale(thick),opacity,1f,silver?.96f:.2f,silver?.96f:.2f);
            }
            if (!inside && !fine && life < .6f) {
                Vec3 head = mid.add(dir.scale(halfLen * reach * .42));
                drawStarGlint(buf, ps, camRot, head, 1.65f + (i%4)*.2f, cutAlpha * (1-life/.6f),
                    1f, silver ? .95f : .45f, silver ? .95f : .45f);
            }
        }
    }

    private static void drawVolumetricSlash(MultiBufferSource buf, ResourceLocation tex, Matrix4f mat,
                                            Vec3 center, Vec3 axisLen, Vec3 axisW, Vec3 axisCross,
                                            float alpha, float r, float g, float b) {
        if (alpha <= 0.01f) return;
        // Core plane 1 + crossed plane 2 (prevents paper-thin silhouette from any angle)
        drawRibbon(buf, tex, mat, center, axisLen, axisW, alpha, 1f, 1f, 1f);
        drawRibbon(buf, tex, mat, center, axisLen, axisCross.scale(0.85), alpha * 0.92f, 1f, 1f, 1f);
        // Subtle glowing rim halo outside core
        drawRibbon(buf, TEX_SPEED_FADE, mat, center, axisLen.scale(1.06), axisW.scale(1.65), alpha * 0.35f, r, g, b);
    }

    private static void drawStarGlint(MultiBufferSource buf, PoseStack ps, Quaternionf camRot,
                                      Vec3 pos, float size, float alpha, float r, float g, float b) {
        if (alpha <= 0.02f) return;
        ps.pushPose();
        ps.translate(pos.x, pos.y, pos.z);
        ps.mulPose(camRot);
        ps.mulPose(new Quaternionf().rotateZ((float)Math.sin(pos.x + pos.z) * .65f));
        Matrix4f m = ps.last().pose();
        VertexConsumer vc = buf.getBuffer(RenderType.entityTranslucent(TEX_FAINT_SPARK));
        // Four tapered rays, sampling the bright center texel of the silver blade.
        float l=size*.5f, inner=size*.066f;
        for(int i=0;i<4;i++){
            float x=i==0?1:i==2?-1:0, y=i==1?1:i==3?-1:0;
            float reach=x==0?l*.74f:l;
            quad(vc,m,0,0,0,(x+y)*inner,(y-x)*inner,0,x*reach,y*reach,0,
                (x-y)*inner,(y+x)*inner,0,.5f,.5f,.5f,.5f,r,g,b,alpha);
        }
        ps.popPose();
    }

    private static void renderParticles(MultiBufferSource buf, PoseStack ps, Quaternionf camRot) {
        for (SpriteParticle p : PARTICLES) {
            float alpha = Math.max(0f, 1f - (float) p.age / p.maxAge);
            float u0 = p.tile * 0.25f, u1 = u0 + 0.25f;
            ps.pushPose();
            ps.translate(p.x, p.y, p.z);
            ps.mulPose(camRot);
            Matrix4f m = ps.last().pose();
            VertexConsumer vc = buf.getBuffer(RenderType.entityTranslucent(p.atlas));
            float s = p.size * 0.5f;
            quad(vc, m, -s, -s, 0, s, -s, 0, s, s, 0, -s, s, 0, u0, 1f, u1, 0f, 1f, 1f, 1f, alpha);
            ps.popPose();
        }
    }

    private static void drawRibbon(MultiBufferSource buf, ResourceLocation tex, Matrix4f mat,
                                   Vec3 center, Vec3 axisU, Vec3 axisV, float alpha, float r, float g, float b) {
        if (alpha <= 0.01f) return;
        VertexConsumer vc = buf.getBuffer(RenderType.entityTranslucent(tex));
        Vec3 p0 = center.subtract(axisU).subtract(axisV);
        Vec3 p1 = center.add(axisU).subtract(axisV);
        Vec3 p2 = center.add(axisU).add(axisV);
        Vec3 p3 = center.subtract(axisU).add(axisV);
        quad(vc, mat,
            (float) p0.x, (float) p0.y, (float) p0.z,
            (float) p1.x, (float) p1.y, (float) p1.z,
            (float) p2.x, (float) p2.y, (float) p2.z,
            (float) p3.x, (float) p3.y, (float) p3.z,
            0f, 1f, 1f, 0f, r, g, b, alpha
        );
    }

    private static void quad(VertexConsumer vc, Matrix4f m,
                             float x0, float y0, float z0,
                             float x1, float y1, float z1,
                             float x2, float y2, float z2,
                             float x3, float y3, float z3,
                             float u0, float v0, float u1, float v1,
                             float r, float g, float b, float a) {
        vc.addVertex(m, x0, y0, z0).setColor(r, g, b, a).setUv(u0, v0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULL_BRIGHT).setNormal(0, 1, 0);
        vc.addVertex(m, x1, y1, z1).setColor(r, g, b, a).setUv(u1, v0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULL_BRIGHT).setNormal(0, 1, 0);
        vc.addVertex(m, x2, y2, z2).setColor(r, g, b, a).setUv(u1, v1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULL_BRIGHT).setNormal(0, 1, 0);
        vc.addVertex(m, x3, y3, z3).setColor(r, g, b, a).setUv(u0, v1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULL_BRIGHT).setNormal(0, 1, 0);
    }
}
