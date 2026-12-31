package sol.magic;

import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.common.NeoForge;

/**
 * Wave 4 AAA Hit-Feel (client-only visuals — zero server timing changes):
 *  - Visual micro-hitstop (1-2 ticks pose freeze on heavy boss impacts)
 *  - Directional damped spring camera impulse (pitch slam, roll sweep, FOV blast)
 *  - Subtle 12% outer-edge vignette pulse on Phase 2/3 transitions (88% center completely clear)
 */
final class BossCinemaFx {
    private static boolean installed = false;
    private static final Map<UUID, Integer> HITSTOP = new HashMap<>();

    // Damped spring state for directional camera recoil
    private static float pitchDisp, pitchVel;
    private static float rollDisp, rollVel;
    private static float fovDisp, fovVel;

    // 12% outer-edge vignette pulse state
    private static int pulseRgb;
    private static int pulseAge;
    private static int pulseLen;

    private BossCinemaFx() {}

    static void install() {
        if (installed) return;
        installed = true;
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post ev) -> tick());
        NeoForge.EVENT_BUS.addListener((ViewportEvent.ComputeCameraAngles ev) -> {
            if (!activeCamera()) return;
            if (Math.abs(pitchDisp) > 0.005f) ev.setPitch(ev.getPitch() + pitchDisp);
            if (Math.abs(rollDisp) > 0.005f) ev.setRoll(ev.getRoll() + rollDisp);
        });
        NeoForge.EVENT_BUS.addListener((ViewportEvent.ComputeFov ev) -> {
            if (!activeCamera() || !SpellMotion.zooming()) return;
            if (Math.abs(fovDisp) > 0.01f) ev.setFOV(ev.getFOV() + fovDisp);
        });
        NeoForge.EVENT_BUS.addListener((RenderGuiEvent.Post ev) -> renderVignette(ev.getGuiGraphics()));
    }

    private static boolean activeCamera() {
        return SpellMotion.shaking() && !SolMagicClient.reducedFlash && SpellMotion.quality() > 0;
    }

    static void reset() {
        HITSTOP.clear();
        pitchDisp = pitchVel = 0f;
        rollDisp = rollVel = 0f;
        fovDisp = fovVel = 0f;
        pulseAge = pulseLen = 0;
    }

    static void tick() {
        if (!HITSTOP.isEmpty()) {
            HITSTOP.entrySet().removeIf(e -> {
                int left = e.getValue() - 1;
                if (left <= 0) return true;
                e.setValue(left);
                return false;
            });
        }
        // Critically damped spring integration
        float k = 0.28f, d = 0.62f;
        pitchVel = (pitchVel - k * pitchDisp) * d;
        pitchDisp += pitchVel;
        if (!Float.isFinite(pitchDisp) || !Float.isFinite(pitchVel)
                || (Math.abs(pitchDisp) < 0.005f && Math.abs(pitchVel) < 0.005f)) pitchDisp = pitchVel = 0f;

        rollVel = (rollVel - k * rollDisp) * d;
        rollDisp += rollVel;
        if (!Float.isFinite(rollDisp) || !Float.isFinite(rollVel)
                || (Math.abs(rollDisp) < 0.005f && Math.abs(rollVel) < 0.005f)) rollDisp = rollVel = 0f;

        fovVel = (fovVel - 0.22f * fovDisp) * 0.64f;
        fovDisp += fovVel;
        if (!Float.isFinite(fovDisp) || !Float.isFinite(fovVel)
                || (Math.abs(fovDisp) < 0.01f && Math.abs(fovVel) < 0.01f)) fovDisp = fovVel = 0f;

        if (pulseLen > 0) {
            pulseAge++;
            if (pulseAge >= pulseLen) pulseLen = pulseAge = 0;
        }
    }

    static void triggerHitstop(UUID bossId, int ticks) {
        if (SpellMotion.quality() == 0 || SolMagicClient.reducedFlash) return;
        HITSTOP.put(bossId, Math.clamp(ticks, 1, 2));
    }

    /** Returns fractional animation freeze offset for BossRenderer.drawBoss() during micro-hitstop. */
    static float freezeOffset(UUID bossId) {
        Integer left = HITSTOP.get(bossId);
        return left != null && left > 0 ? 1.5f : 0f;
    }

    private static float attenuation(Vec3 origin, double maxDist) {
        var player = Minecraft.getInstance().player;
        if (player == null) return 0f;
        double dist = player.position().distanceTo(origin);
        if (dist >= maxDist) return 0f;
        float k = (float) (1.0 - dist / maxDist);
        return k * k;
    }

    /** Overhead slam / stomp: dips camera pitch downward then springs back up. */
    static void impulseSlam(Vec3 origin, float strength) {
        if (!activeCamera()) return;
        float a = attenuation(origin, 34.0) * strength;
        if (a <= 0.02f) return;
        pitchVel = Math.clamp(pitchVel + 1.65f * a, -2.5f, 2.5f);
        fovVel = Math.clamp(fovVel + 0.9f * a, -2.0f, 2.0f);
    }

    /** Horizontal cleave / sweep: subtle roll recoil along the swing direction. */
    static void impulseSweep(Vec3 origin, float strength, int sign) {
        if (!activeCamera()) return;
        float a = attenuation(origin, 28.0) * strength;
        if (a <= 0.02f) return;
        rollVel = Math.clamp(rollVel + sign * 1.15f * a, -2.0f, 2.0f);
    }

    /** Shockwave / phase transition blast: gentle outward FOV punch (+2.2 deg max -> 0). */
    static void impulseBlast(Vec3 origin, float strength) {
        if (!activeCamera()) return;
        float a = attenuation(origin, 42.0) * strength;
        if (a <= 0.02f) return;
        fovVel = Math.clamp(fovVel + 1.85f * a, -2.6f, 2.6f);
        pitchVel = Math.clamp(pitchVel - 0.8f * a, -2.0f, 2.0f);
    }

    static void triggerPhasePulse(int rgb, int durationTicks) {
        if (SolMagicClient.reducedFlash || SpellMotion.quality() == 0) return;
        pulseRgb = rgb & 0x00FFFFFF;
        pulseAge = 0;
        pulseLen = Math.max(8, durationTicks);
    }

    /** Subtle 12% outer-edge vignette pulse (88% center completely unobstructed). */
    private static void renderVignette(GuiGraphics g) {
        if (pulseLen <= 0 || SolMagicClient.reducedFlash || SpellMotion.quality() == 0) return;
        float u = pulseAge / (float) pulseLen;
        float env = (float) Math.sin(Math.min(1f, u) * Math.PI);
        int maxAlpha = Math.clamp(Math.round(env * 46f), 0, 48); // <= ~19% opacity at very edge
        if (maxAlpha <= 2) return;
        int w = g.guiWidth(), h = g.guiHeight();
        int edgeX = Math.max(12, w * 12 / 100);
        int edgeY = Math.max(10, h * 12 / 100);
        int cEdge = (maxAlpha << 24) | pulseRgb;
        int cClear = pulseRgb; // alpha 0
        // Top & bottom thin bands
        g.fillGradient(0, 0, w, edgeY, cEdge, cClear);
        g.fillGradient(0, h - edgeY, w, h, cClear, cEdge);
        // Left & right stepped fade bands (3 slices each, zero center occlusion)
        for (int s = 0; s < 3; s++) {
            float f = 1f - s / 3f;
            int sliceA = Math.round(maxAlpha * f * 0.65f);
            int c = (sliceA << 24) | pulseRgb;
            int sw = Math.max(4, edgeX / 3);
            g.fill(s * sw, edgeY, (s + 1) * sw, h - edgeY, c);
            g.fill(w - (s + 1) * sw, edgeY, w - s * sw, h - edgeY, c);
        }
    }
}
