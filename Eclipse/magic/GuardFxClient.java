package sol.magic;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import sol.GuardFxRules;

/**
 * Client-only 3-state non-glaring Guard / Parry / Guard-Break renderer.
 * Uses RenderType.entityTranslucent (not emissive) with muted/warm tones so Photon/Iris bloom never flares.
 */
final class GuardFxClient {
    private GuardFxClient() {}

    private static final ResourceLocation WHITE = ResourceLocation.withDefaultNamespace("textures/block/white_concrete.png");
    private static final int MAX_SPARKS = 96;

    private record GuardCue(
        int defenderId, byte kind, boolean bossHit,
        Vec3 pos, Vec3 normal, Vec3 u, Vec3 v,
        long birthTick, int totalLife, int shapeLife
    ) {}

    private static final class GuardSpark {
        final int defenderId;
        double x, y, z, vx, vy, vz;
        final double gravity, drag;
        final float width;
        final int rgb, life;
        int age;

        GuardSpark(int defenderId, double x, double y, double z, double vx, double vy, double vz,
                   double gravity, double drag, float width, int rgb, int life) {
            this.defenderId = defenderId;
            this.x = x; this.y = y; this.z = z;
            this.vx = vx; this.vy = vy; this.vz = vz;
            this.gravity = gravity; this.drag = drag;
            this.width = width; this.rgb = rgb; this.life = life;
        }
    }

    private static final ArrayDeque<GuardCue> CUES = new ArrayDeque<>();
    private static final List<GuardSpark> SPARKS = new ArrayList<>();
    private static final Random RNG = new Random();
    private static long parryFovBirth = -100L;

    static void reset() {
        CUES.clear();
        SPARKS.clear();
        parryFovBirth = -100L;
    }

    static void accept(SolMagicNet.GuardFxPayload msg) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;
        Vec3 pos = new Vec3(msg.x(), msg.y(), msg.z());
        if (mc.player.position().distanceToSqr(pos) > GuardFxRules.BROADCAST_RANGE * GuardFxRules.BROADCAST_RANGE) return;

        Vec3 rawNormal = new Vec3(msg.nx(), msg.ny(), msg.nz());
        Vec3 normal = rawNormal.lengthSqr() > 1e-4 ? rawNormal.normalize() : new Vec3(0.0, 0.0, 1.0);
        Vec3 u = Sculpt.basis(normal);
        Vec3 vRaw = normal.cross(u);
        Vec3 v = vRaw.lengthSqr() > 1e-4 ? vRaw.normalize() : new Vec3(0.0, 1.0, 0.0);

        byte kind = msg.kind();
        long now = mc.level.getGameTime();
        while (CUES.size() >= GuardFxRules.MAX_ACTIVE) CUES.removeFirst();
        CUES.addLast(new GuardCue(msg.defenderId(), kind, msg.bossHit(), pos, normal, u, v,
            now, GuardFxRules.totalLife(kind), GuardFxRules.shapeLife(kind)));

        if (FxOptions.Layer.SPARK.value != 0) {
            int count = GuardFxRules.sparkCount(kind, SpellMotion.quality(), SolMagicClient.reducedFlash);
            int cMain = GuardFxRules.secondaryColor(kind);
            int cAlt = GuardFxRules.sparkAltColor(kind);
            for (int i = 0; i < count; i++) {
                while (SPARKS.size() >= MAX_SPARKS) SPARKS.removeFirst();
                double ang;
                double speed;
                double gravity;
                double drag;
                int life;
                float width;
                double fwd;
                if (kind == GuardFxRules.PARRY) {
                    ang = (Math.PI * 2.0 * i) / count + (RNG.nextDouble() - 0.5) * 0.35;
                    speed = 0.22 + RNG.nextDouble() * 0.16;
                    gravity = -0.040;
                    drag = 0.90;
                    life = 6 + RNG.nextInt(4);
                    width = 0.020f;
                    fwd = 0.04;
                } else if (kind == GuardFxRules.BREAK) {
                    ang = (Math.PI * 2.0 * i) / count + (RNG.nextDouble() - 0.5) * 0.55;
                    speed = 0.14 + RNG.nextDouble() * 0.12;
                    gravity = -0.050;
                    drag = 0.91;
                    life = 7 + RNG.nextInt(4);
                    width = 0.022f;
                    fwd = 0.03;
                } else {
                    // Fan sideways and downward so passive blocks stay compact and out of the crosshair.
                    double span = Math.PI * 1.15;
                    ang = -Math.PI * 0.5 + (i / (double) Math.max(1, count - 1) - 0.5) * span + (RNG.nextDouble() - 0.5) * 0.25;
                    speed = 0.11 + RNG.nextDouble() * 0.09;
                    gravity = -0.045;
                    drag = 0.90;
                    life = 5 + RNG.nextInt(3);
                    width = 0.017f;
                    fwd = 0.02;
                }
                Vec3 dir = u.scale(Math.cos(ang)).add(v.scale(Math.sin(ang)));
                if (kind == GuardFxRules.BLOCK && dir.y > 0.25) {
                    dir = new Vec3(dir.x, -Math.abs(dir.y) * 0.65, dir.z);
                }
                Vec3 vel = dir.normalize().scale(speed).add(normal.scale(fwd));
                SPARKS.add(new GuardSpark(msg.defenderId(), pos.x, pos.y, pos.z, vel.x, vel.y, vel.z,
                    gravity, drag, width, (i & 1) == 0 ? cMain : cAlt, life));
            }
        }

        if (msg.defenderId() == mc.player.getId()) {
            SolVfxEngine.shakeNear(pos, GuardFxRules.shakeAmp(kind), GuardFxRules.shakeTicks(kind), 6.0);
            if (kind == GuardFxRules.PARRY && !SolMagicClient.reducedFlash && SpellMotion.quality() > 0 && SpellMotion.zoomEnabled()) {
                parryFovBirth = now;
            }
        }
    }

    static double fovOffset(double clock) {
        if (parryFovBirth < 0L) return 0.0;
        double age = clock - parryFovBirth;
        if (age >= 4.0) return 0.0;
        return GuardFxRules.parryFovDelta(age);
    }

    static void clientTick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            reset();
            return;
        }
        long now = mc.level.getGameTime();
        CUES.removeIf(c -> now - c.birthTick >= c.totalLife || now < c.birthTick);
        Iterator<GuardSpark> it = SPARKS.iterator();
        while (it.hasNext()) {
            GuardSpark sp = it.next();
            sp.x += sp.vx;
            sp.y += sp.vy;
            sp.z += sp.vz;
            sp.vy += sp.gravity;
            sp.vx *= sp.drag;
            sp.vz *= sp.drag;
            if (++sp.age >= sp.life) it.remove();
        }
    }

    static void renderWorld(PoseStack ps, Vec3 cam, float pt) {
        if (CUES.isEmpty() && SPARKS.isEmpty()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;
        long now = mc.level.getGameTime();
        boolean firstPerson = mc.options != null && mc.options.getCameraType().isFirstPerson();
        int selfId = mc.player.getId();

        MultiBufferSource.BufferSource buf = SolBlockModel.spellBuffers();
        ps.pushPose();
        ps.translate(-cam.x, -cam.y, -cam.z);
        Matrix4f mat = ps.last().pose();
        VertexConsumer vc = buf.getBuffer(RenderType.entityTranslucent(WHITE));

        for (GuardCue cue : CUES) {
            float age = (now - cue.birthTick) + pt;
            if (age < 0f || age >= cue.shapeLife) continue;
            float f = Math.clamp(age / cue.shapeLife, 0f, 1f);
            float easeOut = 1f - (1f - f) * (1f - f) * (1f - f);
            float fade = (1f - f) * (1f - f);
            boolean selfFp = cue.defenderId == selfId && firstPerson;
            Vec3 center = selfFp ? cue.pos.add(0.0, -0.10, 0.0) : cue.pos;
            float clarity = selfFp ? 0.78f * Ultra.clarity(center, GuardFxRules.endRadius(cue.kind)) : 1.0f;
            float alpha = GuardFxRules.baseAlpha(cue.kind) * fade * clarity * (SolMagicClient.reducedFlash ? 0.65f : 1.0f);
            if (alpha <= 0.01f) continue;

            float r = GuardFxRules.startRadius(cue.kind) + (GuardFxRules.endRadius(cue.kind) - GuardFxRules.startRadius(cue.kind)) * easeOut;
            float w = GuardFxRules.lineWidth(cue.kind) * (1f - 0.35f * f);
            int rgb = GuardFxRules.primaryColor(cue.kind);

            if (cue.kind == GuardFxRules.PARRY) {
                drawArc(vc, mat, center, cue.normal, cue.u, cue.v, r, w, 0.0, Math.PI * 2.0, 24, rgb, alpha);
                if (age < 2.6f) {
                    float xf = 1f - age / 2.6f;
                    float xLen = 0.28f * (0.45f + 0.55f * xf);
                    float xW = 0.022f * xf;
                    float xAlpha = alpha * 0.95f;
                    int xRgb = GuardFxRules.secondaryColor(cue.kind);
                    Vec3 d1 = cue.u.add(cue.v).normalize();
                    Vec3 d2 = cue.u.subtract(cue.v).normalize();
                    drawSlashBar(vc, mat, center, cue.normal, d1, d2, xLen, xW, xRgb, xAlpha);
                    drawSlashBar(vc, mat, center, cue.normal, d2, d1, xLen, xW, xRgb, xAlpha);
                }
            } else if (cue.kind == GuardFxRules.BREAK) {
                for (int s = 0; s < 4; s++) {
                    double baseAng = s * (Math.PI * 0.5) + 0.26;
                    double startAng = baseAng;
                    double endAng = baseAng + 1.05;
                    double midAng = (startAng + endAng) * 0.5;
                    Vec3 dir = cue.u.scale(Math.cos(midAng)).add(cue.v.scale(Math.sin(midAng)));
                    Vec3 shardCenter = center.add(dir.scale(0.08 * easeOut)).add(0.0, -0.06 * f * f, 0.0);
                    drawArc(vc, mat, shardCenter, cue.normal, cue.u, cue.v, r, w, startAng, endAng, 6, rgb, alpha);
                }
            } else {
                drawArc(vc, mat, center, cue.normal, cue.u, cue.v, r, w, -0.95, 0.95, 10, rgb, alpha);
            }
        }

        for (GuardSpark sp : SPARKS) {
            float progress = Math.clamp((sp.age + pt) / sp.life, 0f, 1f);
            double px = sp.x + sp.vx * pt;
            double py = sp.y + sp.vy * pt;
            double pz = sp.z + sp.vz * pt;
            if (cam.distanceToSqr(px, py, pz) > GuardFxRules.BROADCAST_RANGE * GuardFxRules.BROADCAST_RANGE) continue;
            Vec3 vel = new Vec3(sp.vx, sp.vy, sp.vz);
            double spd = vel.length();
            if (spd < 1e-4) continue;
            Vec3 vDir = vel.scale(1.0 / spd);
            Vec3 toCam = new Vec3(cam.x - px, cam.y - py, cam.z - pz);
            Vec3 side = vDir.cross(toCam);
            if (side.lengthSqr() < 1e-5) side = vDir.cross(new Vec3(0.0, 1.0, 0.0));
            if (side.lengthSqr() < 1e-5) side = new Vec3(1.0, 0.0, 0.0);
            side = side.normalize();

            boolean selfFp = sp.defenderId == selfId && firstPerson;
            float fade = (1f - progress) * (1f - progress);
            float alpha = fade * 0.85f * (selfFp ? 0.82f : 1.0f) * (SolMagicClient.reducedFlash ? 0.65f : 1.0f);
            int aHead = Math.clamp(Math.round(alpha * 255f), 0, 255);
            if (aHead <= 4) continue;
            int colHead = (aHead << 24) | (sp.rgb & 0x00FFFFFF);
            int colTail = (Math.max(4, aHead / 4) << 24) | (sp.rgb & 0x00FFFFFF);

            float len = (float) Math.clamp(0.08 + spd * 0.42, 0.08, 0.34);
            float hx = (float) (vDir.x * len * 0.5), hy = (float) (vDir.y * len * 0.5), hz = (float) (vDir.z * len * 0.5);
            float sx = (float) (side.x * sp.width), sy = (float) (side.y * sp.width), sz = (float) (side.z * sp.width);
            float x0 = (float) px - hx, y0 = (float) py - hy, z0 = (float) pz - hz;
            float x1 = (float) px + hx, y1 = (float) py + hy, z1 = (float) pz + hz;
            vc.addVertex(mat, x0 - sx * 0.35f, y0 - sy * 0.35f, z0 - sz * 0.35f).setColor(colTail).setUv(0.5f, 0.5f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
            vc.addVertex(mat, x0 + sx * 0.35f, y0 + sy * 0.35f, z0 + sz * 0.35f).setColor(colTail).setUv(0.5f, 0.5f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
            vc.addVertex(mat, x1 + sx, y1 + sy, z1 + sz).setColor(colHead).setUv(0.5f, 0.5f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
            vc.addVertex(mat, x1 - sx, y1 - sy, z1 - sz).setColor(colHead).setUv(0.5f, 0.5f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
        }

        ps.popPose();
        buf.endBatch();
    }

    private static void drawArc(VertexConsumer vc, Matrix4f mat, Vec3 center, Vec3 normal, Vec3 u, Vec3 v,
                                float radius, float width, double startAng, double endAng, int segments, int rgb, float alpha) {
        int a = Math.clamp(Math.round(alpha * 255f), 0, 255);
        if (a <= 3) return;
        int col = (a << 24) | (rgb & 0x00FFFFFF);
        float inner = Math.max(0.02f, radius - width * 0.5f);
        float outer = radius + width * 0.5f;
        float nx = (float) normal.x, ny = (float) normal.y, nz = (float) normal.z;

        double prevCos = Math.cos(startAng), prevSin = Math.sin(startAng);
        for (int i = 1; i <= segments; i++) {
            double ang = startAng + (endAng - startAng) * (i / (double) segments);
            double curCos = Math.cos(ang), curSin = Math.sin(ang);

            Vec3 d0 = u.scale(prevCos).add(v.scale(prevSin));
            Vec3 d1 = u.scale(curCos).add(v.scale(curSin));
            Vec3 i0 = center.add(d0.scale(inner));
            Vec3 o0 = center.add(d0.scale(outer));
            Vec3 o1 = center.add(d1.scale(outer));
            Vec3 i1 = center.add(d1.scale(inner));

            emitDoubleQuad(vc, mat, i0, o0, o1, i1, col, nx, ny, nz);
            prevCos = curCos;
            prevSin = curSin;
        }
    }

    private static void drawSlashBar(VertexConsumer vc, Matrix4f mat, Vec3 center, Vec3 normal, Vec3 axis, Vec3 perp,
                                     float halfLen, float halfWidth, int rgb, float alpha) {
        int a = Math.clamp(Math.round(alpha * 255f), 0, 255);
        if (a <= 3) return;
        int col = (a << 24) | (rgb & 0x00FFFFFF);
        Vec3 tip0 = center.subtract(axis.scale(halfLen));
        Vec3 midA = center.add(perp.scale(halfWidth));
        Vec3 tip1 = center.add(axis.scale(halfLen));
        Vec3 midB = center.subtract(perp.scale(halfWidth));
        emitDoubleQuad(vc, mat, tip0, midA, tip1, midB, col, (float) normal.x, (float) normal.y, (float) normal.z);
    }

    private static void emitDoubleQuad(VertexConsumer vc, Matrix4f mat, Vec3 p0, Vec3 p1, Vec3 p2, Vec3 p3,
                                       int col, float nx, float ny, float nz) {
        vc.addVertex(mat, (float) p0.x, (float) p0.y, (float) p0.z).setColor(col).setUv(0.5f, 0.5f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(nx, ny, nz);
        vc.addVertex(mat, (float) p1.x, (float) p1.y, (float) p1.z).setColor(col).setUv(0.5f, 0.5f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(nx, ny, nz);
        vc.addVertex(mat, (float) p2.x, (float) p2.y, (float) p2.z).setColor(col).setUv(0.5f, 0.5f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(nx, ny, nz);
        vc.addVertex(mat, (float) p3.x, (float) p3.y, (float) p3.z).setColor(col).setUv(0.5f, 0.5f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(nx, ny, nz);

        vc.addVertex(mat, (float) p3.x, (float) p3.y, (float) p3.z).setColor(col).setUv(0.5f, 0.5f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(-nx, -ny, -nz);
        vc.addVertex(mat, (float) p2.x, (float) p2.y, (float) p2.z).setColor(col).setUv(0.5f, 0.5f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(-nx, -ny, -nz);
        vc.addVertex(mat, (float) p1.x, (float) p1.y, (float) p1.z).setColor(col).setUv(0.5f, 0.5f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(-nx, -ny, -nz);
        vc.addVertex(mat, (float) p0.x, (float) p0.y, (float) p0.z).setColor(col).setUv(0.5f, 0.5f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(-nx, -ny, -nz);
    }
}
