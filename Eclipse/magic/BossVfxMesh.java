package sol.magic;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.*;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import sol.BossArt.Cast;
import static java.lang.Math.*;

/**
 * AAA volumetric 3D Boss VFX primitives, weapon-bone swept trails, fake ground point-lights,
 * god-ray shafts, projected ground decals, phase transition eruptions, and persistent body aura.
 * Visuals only — zero server writes, zero gameplay timing changes.
 */
final class BossVfxMesh {
    static final ResourceLocation VFX_ATLAS = ResourceLocation.parse("solrpg:textures/boss/vfx_aaa_atlas.png");
    private static final float ROW_H = 1f / 8f;

    private static final class TrailSample {
        double bx, by, bz, tx, ty, tz;
        long time;
    }

    private static final class TrailRing {
        final TrailSample[] samples = new TrailSample[8];
        int head;
        int count;
        long lastTime = -1;
        TrailRing() {
            for (int i = 0; i < samples.length; i++) samples[i] = new TrailSample();
        }
        void push(Vec3 base, Vec3 tip, long now) {
            if (now == lastTime) return;
            lastTime = now;
            TrailSample s = samples[head];
            s.bx = base.x; s.by = base.y; s.bz = base.z;
            s.tx = tip.x; s.ty = tip.y; s.tz = tip.z;
            s.time = now;
            head = (head + 1) & 7;
            if (count < 8) count++;
        }
        TrailSample getOldestFirst(int idx) {
            int start = (head - count) & 7;
            return samples[(start + idx) & 7];
        }
    }

    private static final class PhaseBurst {
        String model;
        double x, y, z, range;
        long start;
    }

    private static final Map<UUID, TrailRing> TRAILS = new HashMap<>();
    private static final Map<UUID, Integer> LAST_PHASE = new HashMap<>();
    private static final Map<UUID, Long> LAST_AURA_TICK = new HashMap<>();
    private static final List<PhaseBurst> PHASE_BURSTS = new ArrayList<>();

    private BossVfxMesh() {}

    static void clear() {
        TRAILS.clear();
        LAST_PHASE.clear();
        LAST_AURA_TICK.clear();
        PHASE_BURSTS.clear();
    }

    static void retain(Set<UUID> active) {
        TRAILS.keySet().retainAll(active);
        LAST_PHASE.keySet().retainAll(active);
        LAST_AURA_TICK.keySet().retainAll(active);
    }

    /** Shader-safe additive buffer: eyes() when shaders OFF, entityTranslucentEmissive() when Iris ON. */
    static VertexConsumer additive(MultiBufferSource buf) {
        return buf.getBuffer(SolBlockModel.shaders()
            ? RenderType.entityTranslucentEmissive(VFX_ATLAS)
            : RenderType.eyes(VFX_ATLAS));
    }

    static float v0(int stripRow) { return Math.clamp(stripRow, 0, 7) * ROW_H + 0.002f; }
    static float v1(int stripRow) { return (Math.clamp(stripRow, 0, 7) + 1) * ROW_H - 0.002f; }

    /** Maps each of the 20 bosses to its signature texture strip in vfx_aaa_atlas.png (0..7). */
    static int stripRow(String model) {
        return switch (model) {
            case "sol_aureon", "aethon", "ares_varkhan", "mars_war_boar", "saturn_ember_guard" -> 1; // Plasma fire
            case "jovian", "jupiter_cyclops" -> 2; // Electric arc
            case "nereion", "neptune_black_tide_guard" -> 3; // Abyssal water & foam
            case "ourion", "uranus_dawnless_stag" -> 4; // Frost crystal & aurora
            case "vespera", "venus_breath_counter" -> 5; // Cellular shatter / poison dissolve
            case "mercurios", "mercury_door_keeper", "kronar", "anulus" -> 6; // Runic / astrolabe dial
            case "gaia", "typhon", "earth_root_guard" -> 7; // Organic root / spore
            default -> 0; // Soft gradient core
        };
    }

    private static void emitQuad(VertexConsumer vc, Matrix4f m,
                                 float x0, float y0, float z0, float x1, float y1, float z1,
                                 float x2, float y2, float z2, float x3, float y3, float z3,
                                 float u0, float va, float u1, float vb, int argb) {
        vc.addVertex(m, x0, y0, z0).setColor(argb).setUv(u0, va).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
        vc.addVertex(m, x1, y1, z1).setColor(argb).setUv(u0, vb).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
        vc.addVertex(m, x2, y2, z2).setColor(argb).setUv(u1, vb).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
        vc.addVertex(m, x3, y3, z3).setColor(argb).setUv(u1, va).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
    }

    private static int pack(int rgb, float alpha) {
        int a = Math.clamp(Math.round(alpha * 255f), 0, 255);
        return (a << 24) | (rgb & 0x00FFFFFF);
    }

    /** Wave 2: Tapered 6-sided volumetric tube with inner bright core & scrolling UV (never looks flat!). */
    static void hexTube(VertexConsumer vc, PoseStack ps, double length, double cy, double rStart, double rEnd,
                        int rgb, int coreRgb, float alpha, int row, float uvScroll, int segs) {
        if (length <= 0.1 || alpha <= 0.02f) return;
        float va = v0(row), vb = v1(row);
        int col = pack(rgb, alpha * SolBlockModel.emissiveScale());
        int cCol = pack(coreRgb, Math.min(1f, alpha * 1.15f * SolBlockModel.emissiveScale()));
        Matrix4f m = ps.last().pose();
        float r0 = (float) rStart, r1 = (float) rEnd, z1 = (float) length, y = (float) cy;
        for (int i = 0; i < segs; i++) {
            double a0 = 2 * PI * i / segs, a1 = 2 * PI * (i + 1) / segs;
            float cx0 = (float) cos(a0), sx0 = (float) sin(a0);
            float cx1 = (float) cos(a1), sx1 = (float) sin(a1);
            float u0 = uvScroll, u1 = uvScroll + 2.5f;
            emitQuad(vc, m,
                cx0 * r0, y + sx0 * r0, 0,
                cx1 * r0, y + sx1 * r0, 0,
                cx1 * r1, y + sx1 * r1, z1,
                cx0 * r1, y + sx0 * r1, z1,
                u0, va, u1, vb, col);
            if (r0 > 0.12f) {
                float ir0 = r0 * 0.36f, ir1 = r1 * 0.36f;
                emitQuad(vc, m,
                    cx0 * ir0, y + sx0 * ir0, 0,
                    cx1 * ir0, y + sx1 * ir0, 0,
                    cx1 * ir1, y + sx1 * ir1, z1,
                    cx0 * ir1, y + sx0 * ir1, z1,
                    u0, v0(0), u1, v1(0), cCol);
            }
        }
    }

    /** Wave 2: 3D beveled diamond-section crescent slash (sharp leading edge + tapered tail). */
    static void beveledCrescent(VertexConsumer vc, PoseStack ps, double radius, double arcDeg, double thickness,
                                double cy, double tiltDeg, int rgb, int coreRgb, float alpha, int row, float uvScroll, int segs) {
        if (radius <= 0.2 || alpha <= 0.02f) return;
        float va = v0(row), vb = v1(row);
        int colOuter = pack(rgb, alpha * 0.85f * SolBlockModel.emissiveScale());
        int colEdge = pack(coreRgb, Math.min(1f, alpha * 1.1f * SolBlockModel.emissiveScale()));
        double sweep = toRadians(arcDeg), tilt = toRadians(tiltDeg);
        double ct = cos(tilt), st = sin(tilt);
        Matrix4f m = ps.last().pose();
        float pOx = 0, pOy = 0, pOz = 0, pIx = 0, pIy = 0, pIz = 0, pTx = 0, pTy = 0, pTz = 0, pBy = 0;
        for (int i = 0; i <= segs; i++) {
            double f = i / (double) segs;
            double th = (f - 0.5) * sweep;
            double taper = sin(f * PI);
            double rOut = radius + thickness * 0.65 * taper;
            double rIn = Math.max(0.15, radius - thickness * 1.05 * taper);
            double rMid = (rOut + rIn) * 0.5;
            double h = thickness * 0.48 * taper;
            float ox = (float) (sin(th) * rOut), oz = (float) (cos(th) * rOut);
            float ix = (float) (sin(th) * rIn), iz = (float) (cos(th) * rIn);
            float mx = (float) (sin(th) * rMid), mz = (float) (cos(th) * rMid);
            float oy = (float) (cy + ox * st), iy = (float) (cy + ix * st);
            float ty = (float) (cy + mx * st + h * ct), by = (float) (cy + mx * st - h * ct);
            if (i > 0) {
                float u0 = uvScroll + (i - 1) / (float) segs;
                float u1 = uvScroll + (float) f;
                // Upper outer bevel (bright cutting edge)
                emitQuad(vc, m, pOx, pOy, pOz, pTx, pTy, pTz, mx, ty, mz, ox, oy, oz, u0, v0(0), u1, v1(0), colEdge);
                // Lower outer bevel
                emitQuad(vc, m, pOx, pOy, pOz, pTx, pBy, pTz, mx, by, mz, ox, oy, oz, u0, va, u1, vb, colOuter);
                // Upper inner bevel
                emitQuad(vc, m, pTx, pTy, pTz, pIx, pIy, pIz, ix, iy, iz, mx, ty, mz, u0, va, u1, vb, colOuter);
                // Lower inner bevel
                emitQuad(vc, m, pTx, pBy, pTz, pIx, pIy, pIz, ix, iy, iz, mx, by, mz, u0, va, u1, vb, colOuter);
            }
            pOx = ox; pOy = oy; pOz = oz;
            pIx = ix; pIy = iy; pIz = iz;
            pTx = mx; pTy = ty; pTz = mz;
            pBy = by;
        }
    }

    /** Wave 2 & 3: Layered 3D shockwave hemisphere dome with scrolling energy bands. */
    static void shockDome(VertexConsumer vc, PoseStack ps, double cx, double cy, double cz,
                          double radius, double height, int rgb, int coreRgb, float alpha,
                          int row, float uvScroll, int rings, int segs) {
        if (radius <= 0.2 || height <= 0.1 || alpha <= 0.02f) return;
        float va = v0(row), vb = v1(row);
        Matrix4f m = ps.last().pose();
        for (int ri = 0; ri < rings; ri++) {
            double f0 = ri / (double) rings, f1 = (ri + 1) / (double) rings;
            double e0 = f0 * PI * 0.5, e1 = f1 * PI * 0.5;
            float r0 = (float) (radius * cos(e0)), r1 = (float) (radius * cos(e1));
            float y0 = (float) (cy + height * sin(e0)), y1 = (float) (cy + height * sin(e1));
            float aBand = alpha * (float) (1.0 - f0 * 0.55) * SolBlockModel.emissiveScale();
            int col = pack(ri == 0 ? coreRgb : rgb, aBand);
            for (int si = 0; si < segs; si++) {
                double a0 = 2 * PI * si / segs, a1 = 2 * PI * (si + 1) / segs;
                float u0 = uvScroll + si / (float) segs * 2f;
                float u1 = uvScroll + (si + 1) / (float) segs * 2f;
                emitQuad(vc, m,
                    (float) cx + (float) cos(a0) * r0, y0, (float) cz + (float) sin(a0) * r0,
                    (float) cx + (float) cos(a1) * r0, y0, (float) cz + (float) sin(a1) * r0,
                    (float) cx + (float) cos(a1) * r1, y1, (float) cz + (float) sin(a1) * r1,
                    (float) cx + (float) cos(a0) * r1, y1, (float) cz + (float) sin(a0) * r1,
                    u0, va, u1, vb, col);
            }
        }
    }

    /** Wave 2: Records real V11 weapon bone base & tip positions each tick for swept trails. */
    static void recordWeaponBone(UUID id, Vec3 basePos, Vec3 tipPos, long now) {
        if (basePos.distanceToSqr(tipPos) < 0.01) return;
        TRAILS.computeIfAbsent(id, k -> new TrailRing()).push(basePos, tipPos, now);
    }

    /** Wave 2: Draws smooth 3D swept weapon trail glued to the real V11 weapon/claw/wing bone. */
    static void drawWeaponTrail(MultiBufferSource buf, PoseStack ps, UUID id, String model,
                                boolean support, int phase, Vec3 eye, long now) {
        if (SpellMotion.quality() == 0 || FxOptions.Layer.TRAIL.value == 0) return;
        TrailRing ring = TRAILS.get(id);
        if (ring == null || ring.count < 2) return;
        TrailSample newest = ring.getOldestFirst(ring.count - 1);
        if (now - newest.time > 8) return;
        Vec3 latestTip = new Vec3(newest.tx, newest.ty, newest.tz);
        if (eye.distanceToSqr(latestTip) > 48 * 48) return;
        float sight = SolBlockModel.sightlineFade(latestTip, 1.0);
        int row = stripRow(model);
        int sheath = BossLayers.sheathRgb(model, support);
        int core = BossLayers.coreRgb(model, support);
        float va = v0(row), vb = v1(row);
        VertexConsumer vc = additive(buf);
        Matrix4f m = ps.last().pose();
        float alphaBase = (SolMagicClient.reducedFlash ? 0.36f : (phase >= 2 ? 0.72f : 0.56f)) * sight * SolBlockModel.emissiveScale();
        if (alphaBase <= 0.03f) return;
        for (int i = 1; i < ring.count; i++) {
            TrailSample a = ring.getOldestFirst(i - 1);
            TrailSample b = ring.getOldestFirst(i);
            float f0 = (i - 1) / (float) (ring.count - 1);
            float f1 = i / (float) (ring.count - 1);
            int col = pack(sheath, alphaBase * f1);
            emitQuad(vc, m,
                (float) a.bx, (float) a.by, (float) a.bz,
                (float) a.tx, (float) a.ty, (float) a.tz,
                (float) b.tx, (float) b.ty, (float) b.tz,
                (float) b.bx, (float) b.by, (float) b.bz,
                f0, va, f1, vb, col);
            // Bright cutting-edge ribbon along tip (last 25% of blade length)
            int cCol = pack(core, Math.min(1f, alphaBase * 1.25f * f1));
            float aIx = (float) (a.tx + (a.bx - a.tx) * 0.25), aIy = (float) (a.ty + (a.by - a.ty) * 0.25), aIz = (float) (a.tz + (a.bz - a.tz) * 0.25);
            float bIx = (float) (b.tx + (b.bx - b.tx) * 0.25), bIy = (float) (b.ty + (b.by - b.ty) * 0.25), bIz = (float) (b.tz + (b.bz - b.tz) * 0.25);
            emitQuad(vc, m, aIx, aIy, aIz, (float) a.tx, (float) a.ty, (float) a.tz,
                (float) b.tx, (float) b.ty, (float) b.tz, bIx, bIy, bIz, f0, v0(0), f1, v1(0), cCol);
        }
    }

    /** Wave 3: Fake shader-independent radial ground point-light pool (8-segment fan, soft circular falloff). */
    static void groundLightPool(MultiBufferSource buf, PoseStack ps, double x, double y, double z,
                                double radius, int rgb, float alpha) {
        if (FxOptions.Layer.GLOW.value == 0 || radius <= 0.2 || alpha <= 0.02f) return;
        float a = alpha * (SolMagicClient.reducedFlash ? 0.35f : 0.62f) * SolBlockModel.emissiveScale();
        if (a <= 0.02f) return;
        int colCenter = pack(rgb, a);
        int colEdge = rgb & 0x00FFFFFF; // alpha 0 at outer edge
        VertexConsumer vc = additive(buf);
        Matrix4f m = ps.last().pose();
        float r = (float) radius, fy = (float) y + 0.035f, fx = (float) x, fz = (float) z;
        float va = v0(0), vMid = (v0(0) + v1(0)) * 0.5f;
        int segs = 12;
        for (int i = 0; i < segs; i++) {
            double a0 = 2 * PI * i / segs, a1 = 2 * PI * (i + 1) / segs;
            float x0 = fx + (float) cos(a0) * r, z0 = fz + (float) sin(a0) * r;
            float x1 = fx + (float) cos(a1) * r, z1 = fz + (float) sin(a1) * r;
            vc.addVertex(m, fx, fy, fz).setColor(colCenter).setUv(0.5f, vMid).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
            vc.addVertex(m, x0, fy, z0).setColor(colEdge).setUv(0f, va).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
            vc.addVertex(m, x1, fy, z1).setColor(colEdge).setUv(1f, va).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
            vc.addVertex(m, fx, fy, fz).setColor(colCenter).setUv(0.5f, vMid).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
        }
    }

    /** Wave 3: Crossed vertical god-ray light shaft fading smoothly upward. */
    static void godRayShaft(VertexConsumer vc, PoseStack ps, double x, double y, double z,
                            double radius, double height, int rgb, float alpha) {
        if (radius <= 0.1 || height <= 0.5 || alpha <= 0.02f) return;
        float sight = SolBlockModel.sightlineFade(new Vec3(x, y + height * 0.4, z), Math.max(1.0, radius));
        float aBot = alpha * sight * (SolMagicClient.reducedFlash ? 0.38f : 0.68f) * SolBlockModel.emissiveScale();
        if (aBot <= 0.02f) return;
        int cBot = pack(rgb, aBot);
        int cTop = pack(rgb, 0.02f);
        Matrix4f m = ps.last().pose();
        float fx = (float) x, fy = (float) y, fz = (float) z, h = (float) height, r = (float) radius;
        float va = v0(0), vb = v1(0);
        for (int p = 0; p < 2; p++) {
            float dx = p == 0 ? r : 0f, dz = p == 0 ? 0f : r;
            vc.addVertex(m, fx - dx, fy, fz - dz).setColor(cBot).setUv(0f, va).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
            vc.addVertex(m, fx + dx, fy, fz + dz).setColor(cBot).setUv(0f, vb).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
            vc.addVertex(m, fx + dx * 0.65f, fy + h, fz + dz * 0.65f).setColor(cTop).setUv(1f, vb).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
            vc.addVertex(m, fx - dx * 0.65f, fy + h, fz - dz * 0.65f).setColor(cTop).setUv(1f, va).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
        }
    }

    /** Wave 3: Projects eroding residual scorch/frost/foam decals directly onto terrain-conforming Tile quads. */
    static void projectedResidualTile(VertexConsumer vc, PoseStack ps, float x, float y, float z,
                                      float half, int rgb, float alpha, int row, float erode) {
        float a = alpha * (1f - erode) * (1f - erode) * 0.45f;
        if (a <= 0.03f) return;
        float l = x - half, r = x + half, n = z - half, s = z + half;
        float uOff = erode * 0.35f;
        emitQuad(vc, ps.last().pose(), l, y, n, l, y, s, r, y, s, r, y, n,
            uOff, v0(row), uOff + 0.25f, v1(row), pack(rgb, a));
    }

    /** Wave 3: Detects boss phase 1->2 / 2->3 transitions and triggers dramatic eruption + edge vignette. */
    static void onPhaseCheck(Cast c, Vec3 camera, long now) {
        Integer prev = LAST_PHASE.put(c.uuid(), c.phase());
        if (prev == null || c.phase() <= prev) return;
        if (camera.distanceToSqr(c.x(), c.y(), c.z()) > 64 * 64) return;
        PhaseBurst pb = new PhaseBurst();
        pb.model = c.model();
        pb.x = c.x(); pb.y = c.y(); pb.z = c.z();
        pb.range = Math.max(1.2, c.range());
        pb.start = now;
        PHASE_BURSTS.add(pb);
        int rgb = BossLayers.sheathRgb(c.model(), false);
        String sprite = BossEffects.floorSprite(BossEffects.element(c.model()));
        SolVfxEngine.spawnSpiralPull(new Vec3(c.x(), c.y() + 1.4, c.z()), rgb, 16, 4.5, 3.2);
        SolVfxEngine.spawnBossFloorShock(new Vec3(c.x(), c.y() + 0.1, c.z()), 5.5, rgb, sprite, 18);
        BossCinemaFx.triggerPhasePulse(rgb, 28);
        BossCinemaFx.impulseBlast(new Vec3(c.x(), c.y(), c.z()), c.phase() >= 3 ? 1.15f : 0.8f);
    }

    /** Wave 3: Renders active Phase 2/3 transition shock domes, god-rays, and high atmospheric halo. */
    static void renderPhaseEffects(MultiBufferSource buf, PoseStack ps, Vec3 camera, long now, float pt) {
        if (PHASE_BURSTS.isEmpty()) return;
        VertexConsumer vc = additive(buf);
        Iterator<PhaseBurst> it = PHASE_BURSTS.iterator();
        while (it.hasNext()) {
            PhaseBurst pb = it.next();
            float age = (now - pb.start) + pt;
            if (age >= 32f) { it.remove(); continue; }
            float u = Math.clamp(age / 32f, 0f, 1f);
            float e = 1f - (1f - u) * (1f - u) * (1f - u);
            float fade = 1f - u;
            int row = stripRow(pb.model);
            int rgb = BossLayers.sheathRgb(pb.model, false);
            int core = BossLayers.coreRgb(pb.model, false);
            double r = 2.0 + 9.5 * pb.range * e;
            double h = 1.4 + 4.8 * pb.range * e;
            shockDome(vc, ps, pb.x, pb.y + 0.05, pb.z, r, h, rgb, core, fade * 0.65f, row, age * 0.04f, 4, SpellMotion.quality() == 0 ? 12 : 20);
            godRayShaft(vc, ps, pb.x, pb.y, pb.z, 1.4 + 1.8 * fade, 18.0 * pb.range, core, fade * 0.72f);
        }
    }

    /** Wave 3: Subtle persistent elemental body aura for Phase 2/3 bosses (disabled on Low / reducedFlash). */
    static void tickBodyAura(Cast c, Vec3 pos, Vec3 camera, long now) {
        if (c.phase() < 2 || SpellMotion.quality() == 0 || SolMagicClient.reducedFlash || FxOptions.Layer.SPARK.value == 0) return;
        if (camera.distanceToSqr(pos) > 36 * 36) return;
        Long last = LAST_AURA_TICK.get(c.uuid());
        if (last != null && now - last < (c.phase() >= 3 ? 4 : 6)) return;
        LAST_AURA_TICK.put(c.uuid(), now);
        int rgb = BossLayers.sheathRgb(c.model(), false);
        double ang = (now * 0.7 + c.uuid().hashCode()) % (Math.PI * 2.0);
        Vec3 p = pos.add(Math.cos(ang) * 0.9 * c.range(), 0.7 + (now % 5) * 0.25 * c.range(), Math.sin(ang) * 0.9 * c.range());
        SolVfxEngine.spawnStretchedBurst(p, new Vec3(0, 1, 0), rgb, 1, 0.12f, 0.35f);
    }
}
