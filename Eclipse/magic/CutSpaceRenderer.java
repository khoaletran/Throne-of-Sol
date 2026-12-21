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
 * spatial fracture shards, 2-layer crimson storm sky dome, and 16 ground fissure veins.
 */
public final class CutSpaceRenderer {
    private static final ResourceLocation TEX_WHITE_CORE = SolVfxEngine.RIBBON_SLASH_WHITE;
    private static final ResourceLocation TEX_RED_CORE = SolVfxEngine.RIBBON_SLASH_RED;
    private static final ResourceLocation TEX_WORLD_WHITE = ResourceLocation.parse("solrpg:textures/solmagic/sharp/world_white_core.png");
    private static final ResourceLocation TEX_SPEED_FADE = ResourceLocation.parse("solrpg:textures/solmagic/sharp/white_speed_fade.png");
    private static final ResourceLocation TEX_DARK_WAKE = SolLayers.texture("cat_khong_gian",true);
    private static final ResourceLocation TEX_DOMAIN_RING = SolLayers.texture("cat_khong_gian",true);
    private static final ResourceLocation TEX_GROUND_MARK = SolLayers.texture("cat_khong_gian",true);
    private static final ResourceLocation TEX_CLOUD_NOISE = SolLayers.texture("cat_khong_gian",true);
    private static final ResourceLocation TEX_COLD_SPARK = ResourceLocation.withDefaultNamespace("textures/particle/glow.png");
    private static final ResourceLocation TEX_RED_SPARK = ResourceLocation.withDefaultNamespace("textures/particle/glow.png");
    private static final ResourceLocation TEX_STONE_ATLAS = SolLayers.texture("cat_khong_gian",true);
    private static final ResourceLocation TEX_DUST_ATLAS = SolLayers.texture("cat_khong_gian",true);
    private static final ResourceLocation TEX_FAINT_SPARK = ResourceLocation.withDefaultNamespace("textures/particle/glow.png");

    private static final int FULL_BRIGHT = LightTexture.FULL_BRIGHT;
    private static final double PARTICLE_CULL_DIST_SQ = 56.0 * 56.0;

    private record DropFx(double x, double startY, double endY, double z, int fireTick) {}

    private static final class ActiveFx {
        final SolMagicNet.CutVfxPayload data;
        final NaturalPowersRenderer.ActiveFx atlas;
        final List<DropFx> drops = new ArrayList<>();
        int age = 0;
        boolean stopping = false;
        int stopFade = 0;

        ActiveFx(SolMagicNet.CutVfxPayload data) {
            this.data = data;
            atlas=new NaturalPowersRenderer.ActiveFx(SolMagicRegistry.power("sol_cat_khong_gian"),data.seed());
            if (data.skillIndex() == 4 && data.extraData() != null && !data.extraData().isEmpty()) {
                for (String part : data.extraData().split(";")) {
                    String[] tok = part.split(",");
                    if (tok.length == 5) {
                        drops.add(new DropFx(
                            Double.parseDouble(tok[0]),
                            Double.parseDouble(tok[1]),
                            Double.parseDouble(tok[2]),
                            Double.parseDouble(tok[3]),
                            Integer.parseInt(tok[4])
                        ));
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

    private static final List<ActiveFx> ACTIVE_FX = new ArrayList<>();
    private static final List<SpriteParticle> PARTICLES = new ArrayList<>();
    private static final Random RNG = new Random();

    public static void addCast(SolMagicNet.CutVfxPayload msg) {
        MagicAudio.play("sol_cat_khong_gian",msg.skillIndex(),msg.ox(),msg.oy(),msg.oz());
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

    static void reset(){ACTIVE_FX.clear();PARTICLES.clear();}
    public static void clientTick() {
        Iterator<ActiveFx> it = ACTIVE_FX.iterator();
        while (it.hasNext()) {
            ActiveFx fx = it.next();
            fx.age++;
            if (fx.age % 2 == 1 && !fx.stopping) {
                var d = fx.data;
                Vec3 c = new Vec3(d.ox(), d.oy(), d.oz());
                if (d.skillIndex() == 5) SolVfxEngine.spawnSchoolParticles("sol_cat_khong_gian", c, Math.min(12.0, d.visualWidth() * 0.5), 6, false);
                else SolVfxEngine.spawnSchoolParticles("sol_cat_khong_gian", c.add(d.fx() * fx.age * 0.8, 0, d.fz() * fx.age * 0.8), 1.4, 3, false);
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

    public static void render(PoseStack ps, Vec3 cam, float partialTick) {
        if (ACTIVE_FX.isEmpty() && PARTICLES.isEmpty()) return;
        Minecraft mc = Minecraft.getInstance();
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        Quaternionf camRot = mc.gameRenderer.getMainCamera().rotation();
        float flashScale = SolMagicClient.reducedFlash ? 0.60f : 1.0f;

        ps.pushPose();
        ps.translate(-cam.x, -cam.y, -cam.z);
        Matrix4f mat = ps.last().pose();

        for (ActiveFx fx : ACTIVE_FX) {
            float t = fx.age + partialTick;
            float stopMul = fx.stopping ? Math.max(0f, 1f - (fx.stopFade + partialTick) / 14f) : 1f;
            if (stopMul <= 0.01f) continue;
            if(!fx.stopping){
                var d=fx.data;
                Vec3 dir=new Vec3(d.fx(),d.fy(),d.fz()), c=new Vec3(d.ox(),d.oy(),d.oz());
                if(dir.lengthSqr()>1e-6) dir=dir.normalize();
                Vec3 rVec=new Vec3(d.rx(),d.ry(),d.rz());
                if(rVec.lengthSqr()>1e-6) rVec=rVec.normalize();
                if(d.skillIndex()<=3) c=c.add(dir.scale(d.range()*Math.min(1,t/Math.max(1,d.durationTicks()))));
                var scene=new MagicScene(ps,buffers,MagicScene.unit((d.durationTicks()+12-t)/12)*flashScale,t,d.durationTicks()+12);
                if(d.skillIndex()==2)scene.model("luoi_cat_cong_3d",c,1,MagicScene.yaw(dir),MagicScene.pitch(dir));
                if(d.skillIndex()==3)scene.model("tuong_rach_doc_3d",c,1,MagicScene.yaw(dir),MagicScene.pitch(dir));
                if(d.skillIndex()==1)scene.slash("cut_white",c,rVec,d.visualWidth()*.5,25);
            }
            switch (fx.data.skillIndex()) {
                case 1 -> renderSkill1(buffers, ps, camRot, mat, fx.data, t, stopMul * flashScale);
                case 2 -> renderSkill2(buffers, ps, camRot, mat, fx.data, t, stopMul * flashScale);
                case 3 -> renderSkill3(buffers, ps, camRot, mat, fx.data, t, stopMul * flashScale);
                case 4 -> renderSkill4(buffers, ps, camRot, mat, fx, t, stopMul * flashScale);
                case 5 -> renderSkill5(buffers, ps, camRot, mat, fx.data, t, stopMul * flashScale);
            }
        }

        renderParticles(buffers, ps, camRot);
        buffers.endBatch();
        ps.popPose();
    }

    private static void renderSkill1(MultiBufferSource buf, PoseStack ps, Quaternionf camRot, Matrix4f mat,
                                     SolMagicNet.CutVfxPayload d, float t, float alphaMul) {
        float dur = d.durationTicks();
        if (t > dur + 10f) return;
        float progress = Math.min(1f, t / dur);
        float alpha = (t <= dur ? 1f : Math.max(0f, 1f - (t - dur) / 10f)) * alphaMul;

        Vec3 fwd = new Vec3(d.fx(), d.fy(), d.fz());
        if (fwd.lengthSqr() > 1e-6) fwd = fwd.normalize();
        Vec3 right = new Vec3(d.rx(), d.ry(), d.rz());
        if (right.lengthSqr() > 1e-6) right = right.normalize();
        Vec3 up = right.cross(fwd);
        if (up.lengthSqr() > 1e-6) up = up.normalize(); else up = new Vec3(0, 1, 0);
        Vec3 center = new Vec3(d.ox(), d.oy(), d.oz()).add(fwd.scale(progress * d.range()));

        // Bold 3D crossed-plane horizontal silver-white black-core blade
        float halfLen = 2.7f;
        drawVolumetricSlash(buf, TEX_WHITE_CORE, mat, center, right.scale(halfLen), up.scale(0.34), fwd.scale(0.45), alpha, 1f, 1f, 1f);
        // Trailing vacuum speed fade & dark wake
        drawRibbon(buf, TEX_SPEED_FADE, mat, center.subtract(fwd.scale(0.65)), right.scale(halfLen * 0.92), fwd.scale(0.75), alpha * 0.72f, 0.92f, 0.96f, 1f);
        drawRibbon(buf, TEX_DARK_WAKE, mat, center.subtract(fwd.scale(1.1)), right.scale(halfLen * 0.88), up.scale(0.22), alpha * 0.55f, 1f, 1f, 1f);
        // Crisp 4-point center flash star
        drawStarGlint(buf, ps, camRot, center, 1.15f, alpha * 0.9f, 0.9f, 0.96f, 1f);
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
        float halfLen = 5.4f;

        Vec3 axisA = right.scale(cs).add(up.scale(sn));
        Vec3 perpA = right.scale(-sn).add(up.scale(cs));
        Vec3 axisB = right.scale(cs).add(up.scale(-sn));
        Vec3 perpB = right.scale(sn).add(up.scale(cs));

        // Crimson trailing wind curtain behind blade A
        drawRibbon(buf, TEX_SPEED_FADE, mat, center.subtract(fwd.scale(0.75)), axisA.scale(halfLen * 0.95), perpA.scale(1.15), alpha * 0.42f, 1f, 0.16f, 0.16f);
        // Red-lipped black-core 3D volumetric blade
        drawVolumetricSlash(buf, TEX_RED_CORE, mat, center, axisA.scale(halfLen), perpA.scale(0.42), fwd.scale(0.55), alpha, 1f, 0.28f, 0.28f);

        // Silver-white 3D volumetric blade (1-tick visual stagger, identical horizontal trajectory)
        float alphaB = (t >= 0.8f ? alpha : alpha * (t / 0.8f));
        drawVolumetricSlash(buf, TEX_WHITE_CORE, mat, center.add(fwd.scale(0.12)), axisB.scale(halfLen * 0.96), perpB.scale(0.36), fwd.scale(0.5), alphaB, 0.95f, 0.97f, 1f);

        // White-hot 4-point intersection star flare!
        drawStarGlint(buf, ps, camRot, center.add(fwd.scale(0.15)), 2.2f, alpha, 1f, 0.85f, 0.85f);
        // Subtle dark ground scar directly underneath
        drawRibbon(buf, TEX_DARK_WAKE, mat, new Vec3(center.x, d.oy() - 1.05, center.z), right.scale(3.6), fwd.scale(0.55), alpha * 0.45f, 0.8f, 0.1f, 0.1f);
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

        // Massive 44-block wide 3D horizontal white-silver dimensional tear
        float halfW = Math.max(22.0f, d.visualWidth() * 0.52f);
        drawVolumetricSlash(buf, TEX_WORLD_WHITE, mat, center, right.scale(halfW), up.scale(0.72), fwd.scale(1.1), alpha, 0.95f, 0.98f, 1f);
        // Billowing white air-compression fog/mist curtain behind the tear
        drawRibbon(buf, TEX_SPEED_FADE, mat, center.subtract(fwd.scale(1.1)), right.scale(halfW * 0.98), up.scale(2.1), alpha * 0.42f, 0.92f, 0.96f, 1f);
        drawRibbon(buf, TEX_SPEED_FADE, mat, center.subtract(fwd.scale(1.8)), right.scale(halfW * 0.94), fwd.scale(2.6), alpha * 0.48f, 1f, 1f, 1f);
        drawRibbon(buf, TEX_DARK_WAKE, mat, center.subtract(fwd.scale(2.4)), right.scale(halfW * 0.90), up.scale(0.42), alpha * 0.52f, 1f, 1f, 1f);

        // 28 hovering/streaking mini black-and-white spatial fracture shards (matches reference!)
        Random rng = new Random(d.seed() + 99L);
        int shards = SolMagicClient.reducedFlash ? 14 : 28;
        for (int i = 0; i < shards; i++) {
            double offR = (rng.nextDouble() - 0.5) * (halfW * 1.65);
            double offY = (rng.nextDouble() - 0.5) * 4.8;
            double offF = (rng.nextDouble() - 0.5) * 5.2;
            Vec3 sp = center.add(right.scale(offR)).add(up.scale(offY)).add(fwd.scale(offF));
            float len = 0.8f + rng.nextFloat() * 2.2f;
            float tilt = (rng.nextFloat() - 0.5f) * 0.28f;
            Vec3 dir = right.scale(len).add(up.scale(len * tilt));
            drawRibbon(buf, TEX_WHITE_CORE, mat, sp, dir, up.scale(0.11 + rng.nextFloat() * 0.08), alpha * 0.92f, 1f, 1f, 1f);
        }
    }

    private static void renderSkill4(MultiBufferSource buf, PoseStack ps, Quaternionf camRot, Matrix4f mat,
                                     ActiveFx fx, float t, float alphaMul) {
        for (int i = 0; i < fx.drops.size(); i++) {
            DropFx dp = fx.drops.get(i);
            float dt = t - dp.fireTick;
            if (dt < 0f) {
                float warn = Math.min(1f, t / Math.max(1f, dp.fireTick));
                Vec3 ground = new Vec3(dp.x, dp.endY + 0.06, dp.z);
                float r = 1.65f;
                drawRibbon(buf, TEX_GROUND_MARK, mat, ground, new Vec3(r, 0, 0), new Vec3(0, 0, r), (0.4f + 0.58f * warn) * alphaMul, 1f, 0.3f, 0.3f);
            } else if (dt < 16f) {
                float fade = Math.max(0f, 1f - dt / 16f) * alphaMul;
                Vec3 mid = new Vec3(dp.x, (dp.startY + dp.endY) * 0.5, dp.z);
                Vec3 halfVert = new Vec3(0, (dp.startY - dp.endY) * 0.52, 0);
                double ang = (i * 1.12);
                Vec3 side = new Vec3(Math.cos(ang), 0, Math.sin(ang));
                Vec3 cross = new Vec3(-Math.sin(ang), 0, Math.cos(ang));
                boolean isRed = (i % 2 != 0);
                ResourceLocation tex = isRed ? TEX_RED_CORE : TEX_WHITE_CORE;
                drawVolumetricSlash(buf, tex, mat, mid, halfVert, side.scale(0.48), cross.scale(0.48), fade,
                    isRed ? 1f : 0.95f, isRed ? 0.28f : 0.97f, isRed ? 0.28f : 1f);
                drawStarGlint(buf, ps, camRot, new Vec3(dp.x, dp.endY + 0.35, dp.z), 1.8f, fade,
                    isRed ? 1f : 0.92f, isRed ? 0.45f : 0.96f, isRed ? 0.45f : 1f);
                Vec3 ground = new Vec3(dp.x, dp.endY + 0.07, dp.z);
                drawRibbon(buf, TEX_DARK_WAKE, mat, ground, side.scale(1.6), cross.scale(0.42), fade * 0.7f, 0.85f, 0.15f, 0.15f);
            }
        }
    }

    private static void renderSkill5(MultiBufferSource buf, PoseStack ps, Quaternionf camRot, Matrix4f mat,
                                     SolMagicNet.CutVfxPayload d, float t, float alphaMul) {
        Vec3 center = new Vec3(d.ox(), d.oy(), d.oz());
        float hitR = d.range(); // 28.0 -> Ø56 gameplay ring
        float visR = d.visualWidth() * 0.5f; // 34.0 -> Ø68 outer ring

        // 1. Double-layered Ø56 circular perimeter ring
        int segs = 56;
        VertexConsumer ringVc = buf.getBuffer(RenderType.entityTranslucent(TEX_DOMAIN_RING));
        for (int i = 0; i < segs; i++) {
            double a0 = (Math.PI * 2.0 * i) / segs;
            double a1 = (Math.PI * 2.0 * (i + 1)) / segs;
            float x0 = (float) (center.x + Math.cos(a0) * hitR);
            float z0 = (float) (center.z + Math.sin(a0) * hitR);
            float x1 = (float) (center.x + Math.cos(a1) * hitR);
            float z1 = (float) (center.z + Math.sin(a1) * hitR);
            float y0 = (float) center.y + 0.12f;
            quad(ringVc, mat, x0, y0, z0, x1, y0, z1, x1, y0 + 1.25f, z1, x0, y0 + 1.25f, z0, 0, 0, 3.14f, 1.25f, 1f, 0.18f, 0.22f, 0.82f * alphaMul);
            // Inner floor band
            float ix0 = (float) (center.x + Math.cos(a0) * (hitR - 1.2f));
            float iz0 = (float) (center.z + Math.sin(a0) * (hitR - 1.2f));
            float ix1 = (float) (center.x + Math.cos(a1) * (hitR - 1.2f));
            float iz1 = (float) (center.z + Math.sin(a1) * (hitR - 1.2f));
            quad(ringVc, mat, ix0, y0, iz0, ix1, y0, iz1, x1, y0, z1, x0, y0, z0, 0, 0, 3.14f, 1.2f, 0.9f, 0.08f, 0.12f, 0.65f * alphaMul);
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

        // 3. 2-layer counter-rotating crimson-black storm sky dome (never covers HUD)
        VertexConsumer skyVc = buf.getBuffer(RenderType.entityTranslucent(TEX_CLOUD_NOISE));
        int skySegs = 28;
        float domeY = (float) center.y + 18.0f;
        float skyAlpha = (SolMagicClient.reducedFlash ? 0.22f : 0.42f) * alphaMul;
        double rot1 = t * 0.012;
        double rot2 = -t * 0.018;
        for (int i = 0; i < skySegs; i++) {
            double a0 = (Math.PI * 2.0 * i) / skySegs + rot1;
            double a1 = (Math.PI * 2.0 * (i + 1)) / skySegs + rot1;
            float x0 = (float) (center.x + Math.cos(a0) * visR);
            float z0 = (float) (center.z + Math.sin(a0) * visR);
            float x1 = (float) (center.x + Math.cos(a1) * visR);
            float z1 = (float) (center.z + Math.sin(a1) * visR);
            quad(skyVc, mat, (float) center.x, domeY + 6f, (float) center.z, x0, domeY, z0, x1, domeY, z1, (float) center.x, domeY + 6f, (float) center.z, 0, 0, visR, 7.6f, 0.52f, 0.05f, 0.08f, skyAlpha);

            double b0 = (Math.PI * 2.0 * i) / skySegs + rot2;
            double b1 = (Math.PI * 2.0 * (i + 1)) / skySegs + rot2;
            float bx0 = (float) (center.x + Math.cos(b0) * (visR * 0.92f));
            float bz0 = (float) (center.z + Math.sin(b0) * (visR * 0.92f));
            float bx1 = (float) (center.x + Math.cos(b1) * (visR * 0.92f));
            float bz1 = (float) (center.z + Math.sin(b1) * (visR * 0.92f));
            quad(skyVc, mat, (float) center.x, domeY + 3f, (float) center.z, bx0, domeY - 2f, bz0, bx1, domeY - 2f, bz1, (float) center.x, domeY + 3f, (float) center.z, 0, 0, visR, 7f, 0.78f, 0.14f, 0.10f, skyAlpha * 0.55f);
        }

        // 4. Continuous overlapping long (8-18 block) 3D volumetric criss-crossing slashes + star flares (no cage!)
        if (t < 4f) return;
        float ramp = Math.min(1f, (t - 4f) / 24f);
        long phase = (long) (t / 7f);
        float pulse = 1f - ((t % 7f) / 7f);
        float cutAlpha = (0.50f + 0.50f * pulse) * alphaMul;
        int baseCuts = SolMagicClient.reducedFlash ? 12 : 18;
        int maxCuts = SolMagicClient.reducedFlash ? 20 : 42;
        int cuts = baseCuts + Math.round((maxCuts - baseCuts) * ramp);
        Random rng = new Random(d.seed() + phase * 37L);
        for (int i = 0; i < cuts; i++) {
            double ang = rng.nextDouble() * Math.PI * 2.0;
            double rad = rng.nextDouble() * (hitR - 3.5);
            double cy = center.y + 0.8 + rng.nextDouble() * 11.0;
            Vec3 pos = new Vec3(center.x + Math.cos(ang) * rad, cy, center.z + Math.sin(ang) * rad);
            double yaw = rng.nextDouble() * Math.PI;
            double pitch = (rng.nextDouble() - 0.5) * Math.PI * 0.78;
            Vec3 dir = new Vec3(Math.cos(yaw) * Math.cos(pitch), Math.sin(pitch), Math.sin(yaw) * Math.cos(pitch));
            Vec3 side = dir.cross(new Vec3(0, 1, 0));
            if (side.lengthSqr() < 0.01) side = new Vec3(1, 0, 0);
            side = side.normalize();
            Vec3 cross = dir.cross(side).normalize();

            float halfLen = 4.0f + rng.nextFloat() * 5.0f; // 8-18 block long blades!
            boolean isWhite = (i % 3 == 0);
            ResourceLocation tex = isWhite ? TEX_WHITE_CORE : TEX_RED_CORE;
            float thick = isWhite ? 0.16f : 0.28f;
            drawVolumetricSlash(buf, tex, mat, pos, dir.scale(halfLen), side.scale(thick), cross.scale(thick), cutAlpha,
                isWhite ? 1f : 1f, isWhite ? 0.96f : 0.20f, isWhite ? 0.96f : 0.20f);
            if (i < (SolMagicClient.reducedFlash ? 4 : 8)) {
                drawStarGlint(buf, ps, camRot, pos, 1.55f + rng.nextFloat() * 0.7f, cutAlpha, 1f, isWhite ? 0.95f : 0.65f, isWhite ? 0.95f : 0.65f);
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
        Matrix4f m = ps.last().pose();
        VertexConsumer vc = buf.getBuffer(RenderType.entityTranslucent(TEX_FAINT_SPARK));
        float l = size * 0.5f, t = size * 0.09f;
        quad(vc, m, -l, -t, 0, l, -t, 0, l, t, 0, -l, t, 0, 0, 1, 1, 0, r, g, b, alpha);
        quad(vc, m, -t, -l, 0, t, -l, 0, t, l, 0, -t, l, 0, 0, 1, 1, 0, r, g, b, alpha);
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
