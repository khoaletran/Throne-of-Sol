package sol.magic;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.joml.Matrix4f;

/**
 * SOL Magic V2 VFX Engine — combines 100% original implementations of the 4 reference-mod techniques
 * WITH Dot's 35 Blockbench assets:
 *  1) SteeredMote (inward swirl -> outward burst particles, zero 2D cartoon stickers)
 *  2) ImpactDebris (arcing tumbling 3D `manh_vo_dat` earth/stone chunks on every explosion & sword slam)
 *  3) Continuous 3D Ribbon Trail (smooth curved strip with scrolling UV & tapered alpha)
 *  4) Multi-Layer Vanilla Particle Bursts (`CLOUD`/`POOF` ocean foam, `FLAME` + smoke, `ELECTRIC_SPARK`, `SNOWFLAKE`)
 *  5) Distance-Attenuated ScreenShake (respects Low FX / reducedFlash)
 */
public final class SolVfxEngine {
    public static final ResourceLocation RIBBON_SLASH_WHITE = ResourceLocation.parse("solrpg:textures/solmagic/ribbons/slash_white_core.png");
    public static final ResourceLocation RIBBON_SLASH_RED = ResourceLocation.parse("solrpg:textures/solmagic/ribbons/slash_red_core.png");
    public static final ResourceLocation RIBBON_LIGHTNING = ResourceLocation.parse("solrpg:textures/solmagic/ribbons/lightning_core.png");
    public static final ResourceLocation RIBBON_CRACK_DASHED = ResourceLocation.parse("solrpg:textures/solmagic/ribbons/crack_dashed.png");

    private static final class DebrisChunk {
        double x, y, z, vx, vy, vz, groundY;
        float yaw, pitch, vyaw, vpitch, scale;
        int age, life;
        boolean bounced;
    }

    /** Velocity-aligned 3D streak particle backed by a zero-GC ring buffer pool. */
    private static final class StretchedSpark {
        boolean active;
        double x, y, z, vx, vy, vz, gravity, drag, groundY;
        float width, lengthMult;
        int rgb, age, life;
        boolean bounced;
    }

    private static final int SPARK_POOL_SIZE = 320;
    private static final StretchedSpark[] SPARK_POOL = new StretchedSpark[SPARK_POOL_SIZE];
    private static int sparkCursor = 0;
    private static int activeSparks = 0;
    static int sparkCount() { return activeSparks; }
    static int liveCount() { return activeSparks + MOTES.size() + DEBRIS.size() + SPRITES.size(); }
    static {
        for (int i = 0; i < SPARK_POOL_SIZE; i++) SPARK_POOL[i] = new StretchedSpark();
    }

    private static StretchedSpark allocSpark() {
        StretchedSpark sp = SPARK_POOL[sparkCursor];
        sparkCursor = (sparkCursor + 1) % SPARK_POOL_SIZE;
        if (!sp.active) activeSparks++;
        sp.active = true;
        sp.age = 0;
        sp.bounced = false;
        return sp;
    }

    private static final class SteeredMote {
        double x, y, z;
        double targetX, targetY, targetZ;
        double angle, radius, yOff, speed;
        float size;
        int rgb;
        int age, life;
        boolean inward;
    }

    private static final class CustomSprite {
        ResourceLocation tex;
        boolean flipbook4h;
        boolean additive;
        double x, y, z, vx, vy, vz, gravity;
        float size, endSize;
        int age, life;
    }

    private static final Map<String, ResourceLocation> SPRITE_CACHE = new HashMap<>();
    private static final List<DebrisChunk> DEBRIS = new ArrayList<>();
    private static final List<SteeredMote> MOTES = new ArrayList<>();
    private static final List<CustomSprite> SPRITES = new ArrayList<>();
    private static float shakeAmp = 0f;
    private static float shakeFreq = 1f;
    private static int shakeTicks = 0;
    private static boolean installed = false;
    private static final Random RNG = new Random();

    public static void install() {
        if (installed) return;
        installed = true;
        NeoForge.EVENT_BUS.addListener((ViewportEvent.ComputeCameraAngles ev) -> {
            if (shakeTicks <= 0 || shakeAmp <= 0.01f || (SolMagicClient.reducedFlash || SpellMotion.quality()==0) || !SpellMotion.shaking()) return;
            float t = (float) (ev.getCamera().getEntity().tickCount + ev.getPartialTick());
            float decay = Math.min(1f, shakeTicks / 10f);
            ev.setPitch(ev.getPitch() + Mth.sin(t * 2.1f * shakeFreq) * shakeAmp * decay);
            ev.setYaw(ev.getYaw() + Mth.cos(t * 1.7f * shakeFreq) * shakeAmp * 0.7f * decay);
            ev.setRoll(ev.getRoll() + Mth.sin(t * 2.6f * shakeFreq) * shakeAmp * 0.45f * decay);
        });
    }

    public static void reset() {
        DEBRIS.clear();
        for (int i = 0; i < SPARK_POOL_SIZE; i++) SPARK_POOL[i].active = false;
        activeSparks = 0;
        sparkCursor = 0;
        MOTES.clear();
        SPRITES.clear();
        shakeAmp = 0f;
        shakeTicks = 0;
    }

    public static void spawnSprite(String fileName, Vec3 pos, Vec3 vel, float size, float endSize, int life, double gravity, boolean additive) {
        if (FxOptions.Layer.SPARK.value==0 || SPRITES.size() >= 640) return;
        if ((SolMagicClient.reducedFlash || SpellMotion.quality() == 0) && RNG.nextBoolean()) return;
        CustomSprite s = new CustomSprite();
        s.tex = SPRITE_CACHE.computeIfAbsent(fileName, k -> ResourceLocation.parse("solrpg:textures/solmagic/particles/" + k + ".png"));
        s.flipbook4h = fileName.endsWith("_4f");
        s.additive = additive;
        s.x = pos.x; s.y = pos.y; s.z = pos.z;
        s.vx = vel.x; s.vy = vel.y; s.vz = vel.z;
        s.gravity = gravity;
        s.size = size; s.endSize = endSize;
        s.life = Math.max(4, life);
        SPRITES.add(s);
    }

    public static void spawnNuclearBlast(Vec3 center, float radius, boolean ultimate) {
        // Stage 1: Thermal flash + Mach spark ring
        spawnImpactFlash(center, ultimate ? 8.0f : 4.2f, 0xE8FAFF);
        int sparkN = ultimate ? 24 : 12;
        for (int i = 0; i < sparkN; i++) {
            double ang = i * (Math.PI * 2.0 / sparkN);
            double sp = (ultimate ? 0.42 : 0.28) + RNG.nextDouble() * 0.16;
            spawnSprite(i % 2 == 0 ? "steel_spark" : "ember_spark", center.add(Math.cos(ang) * 0.8, 0.5, Math.sin(ang) * 0.8),
                new Vec3(Math.cos(ang) * sp, 0.04, Math.sin(ang) * sp), ultimate ? 0.55f : 0.36f, 0.08f, 18 + RNG.nextInt(8), 0.0, true);
        }
        // Stage 2: Rising mushroom stem + billowing cap
        int stemH = ultimate ? 14 : 7;
        for (int y = 0; y <= stemH; y += 2) {
            Vec3 p = center.add((RNG.nextDouble() - 0.5) * 1.4, y, (RNG.nextDouble() - 0.5) * 1.4);
            boolean low = y <= 4;
            float smokeScale = low ? 0.55f : 1.0f;
            spawnSprite("flame_lick_4f", p, new Vec3(0, 0.12 + RNG.nextDouble() * 0.08, 0), (ultimate ? 2.6f : 1.4f) * (low ? 0.72f : 1.0f), (ultimate ? 3.8f : 2.1f) * (low ? 0.72f : 1.0f), 22 + y, -0.004, true);
            spawnSprite("c4_smoke_puff_4f", p, new Vec3((RNG.nextDouble() - 0.5) * 0.06, 0.10, (RNG.nextDouble() - 0.5) * 0.06), (ultimate ? 3.0f : 1.6f) * smokeScale, (ultimate ? 4.8f : 2.6f) * smokeScale, 34 + y, -0.002, false);
            if (low) spawnSprite("heavy_dust_4f", center.add((RNG.nextDouble() - 0.5) * 2.0, 0.4, (RNG.nextDouble() - 0.5) * 2.0),
                new Vec3((RNG.nextDouble() - 0.5) * 0.25, 0.05, (RNG.nextDouble() - 0.5) * 0.25), 1.2f, 2.2f, 24, 0.002, false);
        }
        int capN = ultimate ? 16 : 8;
        double capR = Math.max(2.5, radius * 0.45);
        for (int i = 0; i < capN; i++) {
            double ang = i * (Math.PI * 2.0 / capN);
            Vec3 p = center.add(Math.cos(ang) * capR * 0.35, stemH, Math.sin(ang) * capR * 0.35);
            Vec3 vel = new Vec3(Math.cos(ang) * (ultimate ? 0.22 : 0.12), 0.06 + RNG.nextDouble() * 0.06, Math.sin(ang) * (ultimate ? 0.22 : 0.12));
            spawnSprite(i % 2 == 0 ? "c4_smoke_puff_4f" : "flame_lick_4f", p, vel, ultimate ? 3.2f : 1.8f, ultimate ? 5.6f : 3.2f, 36 + RNG.nextInt(12), -0.002, i % 2 != 0);
            spawnSprite("silver_ash", p, vel.scale(0.8), 0.28f, 0.08f, 42 + RNG.nextInt(14), 0.006, false);
        }
        // Stage 3: Fallout debris + camera shake
        spawnImpactDebris(center, ultimate ? 32 : 14, ultimate ? 1.6f : 1.0f);
        shakeNear(center, ultimate ? 2.8f : 1.3f, 24, 56.0);
    }

    public static void spawnImpactFlash(Vec3 pos, float radius, int rgb) {
        if (FxOptions.Layer.GLOW.value==0 || SolMagicClient.reducedFlash || SpellMotion.quality() == 0) return;
        spawnSprite("light_star", pos.add(0, 0.35, 0), Vec3.ZERO, radius * 0.45f, radius * 1.45f, 5, 0.0, true);
        for (int i = 0; i < 4; i++) {
            double ang = i * (Math.PI * 0.5) + RNG.nextDouble() * 0.45;
            Vec3 vel = new Vec3(Math.cos(ang) * 0.22, 0.08 + RNG.nextDouble() * 0.1, Math.sin(ang) * 0.22);
            spawnSprite("faint_spark", pos.add(0, 0.3, 0), vel, radius * 0.18f, 0.04f, 8 + RNG.nextInt(5), 0.0, true);
        }
    }

    public static void spawnDashTrail(String powerId, Vec3 from, Vec3 to) {
        if(FxOptions.Layer.SPARK.value==0)return;
        Vec3 delta = to.subtract(from);
        if (delta.lengthSqr() < 0.25) return;
        String streak = switch (powerId) {
            case "sol_hoa" -> "ember_spark";
            case "sol_loi" -> "volt_spark";
            case "sol_dich_chuyen", "sol_bong_toi" -> "blink_spark";
            default -> "wind_streak";
        };
        Vec3 dir = delta.normalize();
        for (int i = 0; i < 6; i++) {
            double f = i / 5.0;
            Vec3 p = from.lerp(to, f);
            spawnSchoolParticles(powerId, p, 0.45, 2, false);
            spawnSprite(streak, p.add(0, 0.2, 0), dir.scale(-0.08).add(0, 0.03, 0), 0.34f, 0.08f, 10 + i, 0.0, true);
        }
    }

    public static void spawnSchoolParticles(String powerId, Vec3 pos, double spread, int count, boolean burst) {
        if(FxOptions.Layer.SPARK.value==0)return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;
        if (mc.player.position().distanceToSqr(pos) > 72 * 72) return;
        String[] set = switch (powerId) {
            case "sol_hoa" -> new String[]{"flame_lick_4f", "ember_spark", "ash_wisp"};
            case "sol_loi" -> new String[]{"electric_arc_4f", "volt_spark"};
            case "sol_thuy" -> new String[]{"sea_foam_puff_4f", "water_droplet", "mist_spray"};
            case "sol_bong_toi" -> new String[]{"shadow_wisp", "ink_drop", "dark_glass_shard"};
            case "sol_anh_sang" -> new String[]{"light_star", "prism_mote"};
            case "sol_bang" -> new String[]{"frost_crystal", "ice_shard", "cold_mist"};
            case "sol_gio" -> new String[]{"wind_streak", "air_wisp"};
            case "sol_moc" -> new String[]{"leaf_flutter_4f", "petal_drift", "heal_pollen"};
            case "sol_thach" -> new String[]{"earth_dust_4f", "stone_chip"};
            case "sol_trong_luc" -> new String[]{"gravity_mote_purple", "amethyst_shard"};
            case "sol_khe_gio" -> new String[]{"chrono_sand", "clock_flake", "roman_glyph"};
            case "sol_dich_chuyen" -> new String[]{"blink_spark", "rift_shard"};
            case "sol_cat_khong_gian" -> new String[]{"rift_shard", "incision_chip", "faint_spark"};
            case "sol_phan_than" -> new String[]{"c4_smoke_puff_4f", "dissolve_voxel", "ember_spark"};
            case "sol_to_tuyen" -> new String[]{"silk_fiber", "wire_glint", "silk_thread"};
            case "sol_ho_linh" -> new String[]{"spirit_orb", "aura_mote"};
            case "sol_fenrir" -> new String[]{"fenrir_moon_mote", "ice_shard", "cold_mist"};
            case "sol_nemea" -> new String[]{"nemea_gold_mote", "earth_dust_4f", "ember_spark"};
            case "sol_roc" -> new String[]{"roc_storm_mote", "wind_streak", "electric_arc_4f"};
            case "sol_cu_the" -> new String[]{"heavy_dust_4f", "stone_chip", "earth_dust_4f"};
            case "sol_hat_nhan" -> new String[]{"silver_ash", "steel_spark", "aura_mote"};
            case "sol_kiem_linh" -> new String[]{"steel_spark", "incision_chip", "faint_spark"};
            default -> new String[]{"aura_mote"};
        };
        int n = (SolMagicClient.reducedFlash || FxOptions.detail(FxOptions.Layer.SPARK,SpellMotion.quality())<=1) ? Math.max(1,count/2) : count;
        for (int i = 0; i < n; i++) {
            String tex = set[i % set.length];
            boolean add = tex.equals("flame_lick_4f") || tex.equals("ember_spark") || tex.equals("electric_arc_4f")
                || tex.equals("volt_spark") || tex.equals("light_star") || tex.equals("prism_mote")
                || tex.equals("frost_crystal") || tex.equals("wind_streak") || tex.equals("heal_pollen")
                || tex.equals("gravity_mote_purple") || tex.equals("chrono_sand") || tex.equals("roman_glyph")
                || tex.equals("blink_spark") || tex.equals("rift_shard") || tex.equals("faint_spark")
                || tex.equals("wire_glint") || tex.equals("spirit_orb") || tex.equals("aura_mote")
                || tex.equals("fenrir_moon_mote") || tex.equals("nemea_gold_mote") || tex.equals("roc_storm_mote")
                || tex.equals("steel_spark");
            double ang = RNG.nextDouble() * Math.PI * 2.0;
            double r = RNG.nextDouble() * spread;
            Vec3 p = pos.add(Math.cos(ang) * r, RNG.nextDouble() * (burst ? 0.6 : 1.8), Math.sin(ang) * r);
            Vec3 v;
            if (burst) {
                double sp = 0.08 + RNG.nextDouble() * 0.22;
                v = new Vec3(Math.cos(ang) * sp, 0.06 + RNG.nextDouble() * 0.20, Math.sin(ang) * sp);
            } else {
                v = new Vec3((RNG.nextDouble() - 0.5) * 0.05, 0.03 + RNG.nextDouble() * 0.07, (RNG.nextDouble() - 0.5) * 0.05);
            }
            float baseSize = tex.endsWith("_4f") ? (0.48f + RNG.nextFloat() * 0.36f) : (0.18f + RNG.nextFloat() * 0.16f);
            float endSize = tex.endsWith("_4f") ? baseSize * 1.35f : baseSize * 0.25f;
            double grav = (tex.equals("stone_chip") || tex.equals("ice_shard") || tex.equals("dark_glass_shard") || tex.equals("water_droplet") || tex.equals("ink_drop") || tex.equals("amethyst_shard")) ? 0.018 : -0.002;
            spawnSprite(tex, p, v, baseSize, endSize, (burst ? 14 : 18) + RNG.nextInt(12), grav, add);
        }
    }

    /** Trigger a subtle distance-attenuated camera shake (disabled automatically in Low FX / reducedFlash). */
    public static void shakeNear(Vec3 origin, float maxAmp, int durationTicks, double maxDist) {
        if ((SolMagicClient.reducedFlash || SpellMotion.quality()==0) || !SpellMotion.shaking()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        double dist = mc.player.position().distanceTo(origin);
        if (dist > maxDist) return;
        float k = (float) (1.0 - dist / maxDist);
        float amp = maxAmp * k * k;
        if (amp >= shakeAmp || shakeTicks <= 2) {
            shakeAmp = Math.min(2.6f, amp);
            shakeTicks = Math.max(shakeTicks, durationTicks);
            shakeFreq = 1.0f + RNG.nextFloat() * 0.4f;
        }
    }

    /** Spawn arcing 3D earth/stone chunks (`manh_vo_dat` model) on explosions, meteor hits & Cự Kiếm plunges. */
    public static void spawnImpactDebris(Vec3 center, int count, float power) {
        if(FxOptions.Layer.SPARK.value==0)return;
        int n = (SolMagicClient.reducedFlash || SpellMotion.quality()==0) ? Math.max(4, count / 2) : count;
        for (int i = 0; i < n && DEBRIS.size() < 96; i++) {
            double ang = RNG.nextDouble() * Math.PI * 2.0;
            double spd = (0.14 + RNG.nextDouble() * 0.24) * power;
            DebrisChunk c = new DebrisChunk();
            c.x = center.x + Math.cos(ang) * (0.4 + RNG.nextDouble() * 0.8);
            c.y = center.y + 0.15;
            c.z = center.z + Math.sin(ang) * (0.4 + RNG.nextDouble() * 0.8);
            c.groundY = center.y + 0.05;
            c.vx = Math.cos(ang) * spd;
            c.vy = (0.32 + RNG.nextDouble() * 0.34) * power;
            c.vz = Math.sin(ang) * spd;
            c.yaw = RNG.nextFloat() * 360f;
            c.pitch = RNG.nextFloat() * 360f;
            c.vyaw = (RNG.nextFloat() - 0.5f) * 26f;
            c.vpitch = (RNG.nextFloat() - 0.5f) * 26f;
            c.scale = (0.38f + RNG.nextFloat() * 0.42f) * Math.min(1.8f, 0.7f + power * 0.3f);
            c.life = 28 + RNG.nextInt(18);
            DEBRIS.add(c);
        }
        // Soft dust plume + smoke cloud combo
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null) {
            int smokeN = (SolMagicClient.reducedFlash || SpellMotion.quality()==0) ? 4 : 10;
            for (int i = 0; i < smokeN; i++) {
                double a = RNG.nextDouble() * Math.PI * 2.0;
                double r = 0.5 + RNG.nextDouble() * 1.4 * power;
                mc.level.addParticle(ParticleTypes.CLOUD, center.x + Math.cos(a) * r, center.y + 0.25, center.z + Math.sin(a) * r,
                    Math.cos(a) * 0.08 * power, 0.06 + RNG.nextDouble() * 0.08, Math.sin(a) * 0.08 * power);
            }
        }
    }

    /** Spawn swirling inward motes (used by Awakening & charge windups — zero 2D cartoon stickers). */
    public static void spawnSwirlMotes(Vec3 center, int rgb, int count, boolean inward) {
        if(FxOptions.Layer.SPARK.value==0)return;
        int n = (SolMagicClient.reducedFlash || SpellMotion.quality()==0) ? Math.max(6, count / 2) : count;
        for (int i = 0; i < n && MOTES.size() < 480; i++) {
            SteeredMote m = new SteeredMote();
            m.angle = RNG.nextDouble() * Math.PI * 2.0;
            m.radius = inward ? (2.2 + RNG.nextDouble() * 1.8) : (0.35 + RNG.nextDouble() * 0.6);
            m.yOff = inward ? (RNG.nextDouble() * 0.6) : (0.8 + RNG.nextDouble() * 0.8);
            m.targetX = center.x;
            m.targetY = center.y + 1.05;
            m.targetZ = center.z;
            m.x = center.x + Math.cos(m.angle) * m.radius;
            m.y = center.y + m.yOff;
            m.z = center.z + Math.sin(m.angle) * m.radius;
            m.speed = 0.18 + RNG.nextDouble() * 0.22;
            m.size = 0.045f + RNG.nextFloat() * 0.055f;
            m.rgb = rgb;
            m.life = 14 + RNG.nextInt(12);
            m.inward = inward;
            MOTES.add(m);
        }
    }

    /** Layer 4B: Velocity-aligned stretched spark streaks biased along a primary direction vector (Zero-GC pool). */
    public static void spawnStretchedBurst(Vec3 pos, Vec3 dir, int rgb, int count, float speed, float spread) {
        if (FxOptions.Layer.SPARK.value == 0) return;
        int n = (SolMagicClient.reducedFlash || SpellMotion.quality() == 0) ? Math.max(2, count / 2) : count;
        Vec3 baseDir = dir.lengthSqr() > 1e-5 ? dir.normalize() : new Vec3(0, 1, 0);
        for (int i = 0; i < n; i++) {
            double rx = (RNG.nextDouble() - 0.5) * 2.0 * spread;
            double ry = (RNG.nextDouble() - 0.35) * 2.0 * spread;
            double rz = (RNG.nextDouble() - 0.5) * 2.0 * spread;
            Vec3 v = baseDir.add(rx, ry, rz);
            if (v.lengthSqr() < 1e-5) v = new Vec3(0, 1, 0);
            v = v.normalize().scale(speed * (0.65 + RNG.nextDouble() * 0.70));
            StretchedSpark sp = allocSpark();
            sp.x = pos.x; sp.y = pos.y; sp.z = pos.z;
            sp.groundY = pos.y - 0.45;
            sp.vx = v.x; sp.vy = v.y; sp.vz = v.z;
            sp.gravity = 0.024;
            sp.drag = 0.93;
            sp.width = 0.032f + RNG.nextFloat() * 0.026f;
            sp.lengthMult = 2.2f + RNG.nextFloat() * 1.1f;
            sp.rgb = rgb;
            sp.life = 10 + RNG.nextInt(10);
        }
    }

    /** Layer 4A: Inward-accelerating Kepler spiral motes converging on a weapon socket or core. */
    public static void spawnSpiralPull(Vec3 center, int rgb, int count, double radius, double height) {
        if (FxOptions.Layer.SPARK.value == 0 || MOTES.size() >= 480) return;
        int n = (SolMagicClient.reducedFlash || SpellMotion.quality() == 0) ? Math.max(4, count / 2) : count;
        for (int i = 0; i < n && MOTES.size() < 480; i++) {
            SteeredMote m = new SteeredMote();
            m.angle = RNG.nextDouble() * Math.PI * 2.0;
            m.radius = Math.max(0.6, radius * (0.65 + RNG.nextDouble() * 0.55));
            m.yOff = (RNG.nextDouble() - 0.25) * height;
            m.targetX = center.x;
            m.targetY = center.y + height * 0.35;
            m.targetZ = center.z;
            m.x = center.x + Math.cos(m.angle) * m.radius;
            m.y = center.y + m.yOff;
            m.z = center.z + Math.sin(m.angle) * m.radius;
            m.speed = 0.22 + RNG.nextDouble() * 0.24;
            m.size = 0.048f + RNG.nextFloat() * 0.048f;
            m.rgb = rgb;
            m.life = 12 + RNG.nextInt(8);
            m.inward = true;
            MOTES.add(m);
        }
    }

    /** Layer 4C: Floor-skimming radial burst (y <= 1.05m) keeping eye-level sightlines clear. */
    public static void spawnBossFloorShock(Vec3 center, double radius, int rgb, String spriteName, int count) {
        if (FxOptions.Layer.SPARK.value == 0) return;
        int n = (SolMagicClient.reducedFlash || SpellMotion.quality() == 0) ? Math.max(4, count / 2) : count;
        double rBase = Math.clamp(radius * 0.28, 0.35, 3.2);
        for (int i = 0; i < n; i++) {
            double ang = (Math.PI * 2.0 * i) / n + (RNG.nextDouble() - 0.5) * 0.22;
            double spd = 0.22 + RNG.nextDouble() * 0.28;
            StretchedSpark sp = allocSpark();
            sp.x = center.x + Math.cos(ang) * rBase;
            sp.y = center.y + 0.14 + RNG.nextDouble() * 0.26;
            sp.z = center.z + Math.sin(ang) * rBase;
            sp.groundY = center.y + 0.06;
            sp.vx = Math.cos(ang) * spd;
            sp.vy = 0.02 + RNG.nextDouble() * 0.07;
            sp.vz = Math.sin(ang) * spd;
            sp.gravity = 0.010;
            sp.drag = 0.88;
            sp.width = 0.042f + RNG.nextFloat() * 0.025f;
            sp.lengthMult = 2.6f;
            sp.rgb = rgb;
            sp.life = 11 + RNG.nextInt(7);
        }
        int smokeN = Math.max(2, n / 4);
        for (int i = 0; i < smokeN; i++) {
            double ang = (Math.PI * 2.0 * i) / smokeN + RNG.nextDouble() * 0.4;
            spawnSprite(spriteName,
                new Vec3(center.x + Math.cos(ang) * rBase, center.y + 0.20, center.z + Math.sin(ang) * rBase),
                new Vec3(Math.cos(ang) * 0.15, 0.015, Math.sin(ang) * 0.15),
                0.55f, 1.35f, 14 + RNG.nextInt(8), 0.001, false);
        }
    }

    /** Multi-layer vanilla particle combos (SP Movesets-style) — e.g. white CLOUD/POOF foam on water waves. */
    public static void spawnElementBurst(String powerId, Vec3 pos, int scaleCount) {
        if(FxOptions.Layer.SPARK.value==0)return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        spawnSchoolParticles(powerId, pos, 1.4, Math.max(6, scaleCount / 2), true);
        int n = (SolMagicClient.reducedFlash || SpellMotion.quality()==0) ? Math.max(3, scaleCount / 2) : scaleCount;
        for (int i = 0; i < n; i++) {
            double a = RNG.nextDouble() * Math.PI * 2.0;
            double sp = 0.06 + RNG.nextDouble() * 0.18;
            double dx = Math.cos(a) * sp, dz = Math.sin(a) * sp;
            switch (powerId) {
                case "sol_thuy" -> {
                    mc.level.addParticle(i % 2 == 0 ? ParticleTypes.CLOUD : ParticleTypes.SPLASH, pos.x, pos.y + 0.3, pos.z, dx, 0.12 + RNG.nextDouble() * 0.16, dz);
                    if (i % 3 == 0) mc.level.addParticle(ParticleTypes.POOF, pos.x, pos.y + 0.6, pos.z, dx * 0.7, 0.08, dz * 0.7);
                }
                case "sol_hoa" -> {
                    mc.level.addParticle(i % 3 == 0 ? ParticleTypes.CAMPFIRE_COSY_SMOKE : ParticleTypes.FLAME, pos.x, pos.y + 0.2, pos.z, dx * 0.7, 0.1 + RNG.nextDouble() * 0.12, dz * 0.7);
                }
                case "sol_loi" -> {
                    mc.level.addParticle(ParticleTypes.ELECTRIC_SPARK, pos.x, pos.y + 0.5, pos.z, dx * 1.4, 0.08 + RNG.nextDouble() * 0.2, dz * 1.4);
                }
                case "sol_bang", "sol_fenrir" -> {
                    mc.level.addParticle(i % 2 == 0 ? ParticleTypes.SNOWFLAKE : ParticleTypes.CLOUD, pos.x, pos.y + 0.2, pos.z, dx * 0.8, 0.05 + RNG.nextDouble() * 0.08, dz * 0.8);
                }
                case "sol_bong_toi" -> {
                    mc.level.addParticle(i % 2 == 0 ? ParticleTypes.SQUID_INK : ParticleTypes.SCULK_SOUL, pos.x, pos.y + 0.2, pos.z, dx * 0.6, 0.06, dz * 0.6);
                }
                case "sol_gio", "sol_roc" -> {
                    mc.level.addParticle(i % 3 == 0 ? ParticleTypes.CLOUD : ParticleTypes.SWEEP_ATTACK, pos.x, pos.y + 0.4, pos.z, dx * 1.2, 0.05, dz * 1.2);
                }
                case "sol_anh_sang", "sol_khe_gio" -> {
                    mc.level.addParticle(ParticleTypes.END_ROD, pos.x, pos.y + 0.4, pos.z, dx * 0.6, 0.08, dz * 0.6);
                }
                case "sol_moc" -> {
                    mc.level.addParticle(ParticleTypes.HAPPY_VILLAGER, pos.x + dx * 4, pos.y + 0.4 + RNG.nextDouble(), pos.z + dz * 4, 0, 0.05, 0);
                }
                case "sol_cat_khong_gian", "sol_kiem_linh" -> {
                    mc.level.addParticle(i % 2 == 0 ? ParticleTypes.CRIT : ParticleTypes.END_ROD, pos.x, pos.y + 0.6, pos.z, dx * 1.5, 0.08, dz * 1.5);
                }
                case "sol_phan_than" -> {
                    mc.level.addParticle(i % 2 == 0 ? ParticleTypes.CLOUD : ParticleTypes.FLAME, pos.x, pos.y + 0.5, pos.z, dx * 1.3, 0.14, dz * 1.3);
                }
                default -> {
                    mc.level.addParticle(ParticleTypes.CLOUD, pos.x, pos.y + 0.3, pos.z, dx, 0.08, dz);
                }
            }
        }
    }

    /** Continuous curved 3D ribbon trail (Black Clover Rebirth-style, zero overlapping flat discs). */
    public static void drawRibbon(
        MultiBufferSource buf,
        Matrix4f mat,
        ResourceLocation tex,
        List<Vec3> pts,
        float halfWidth,
        int rgb,
        float alpha,
        float uvScroll
    ) {
        if (pts.size() < 2 || alpha <= 0.02f) return;
        VertexConsumer vc = buf.getBuffer(RenderType.entityTranslucentEmissive(tex));
        int r = (rgb >> 16) & 255, g = (rgb >> 8) & 255, b = rgb & 255;
        int segments = pts.size() - 1;
        float t1 = 0f, a1 = segments == 1 ? alpha : 0f;
        for (int i = 0; i < segments; i++) {
            float t0 = t1, a0 = a1;
            // Advance even for skipped segments so UVs stay aligned.
            t1 = (i + 1) / (float) segments;
            a1 = segments == 1 ? alpha : alpha * (float) Math.sin(t1 * Math.PI);
            Vec3 a = pts.get(i), c = pts.get(i + 1);
            Vec3 dir = c.subtract(a);
            if (dir.lengthSqr() < 1e-6) continue;
            Vec3 side = dir.cross(new Vec3(0, 1, 0));
            if (side.lengthSqr() < 1e-5) side = dir.cross(new Vec3(1, 0, 0));
            side = side.normalize().scale(halfWidth);
            int c0 = ((int) (a0 * 255) << 24) | (r << 16) | (g << 8) | b;
            int c1 = ((int) (a1 * 255) << 24) | (r << 16) | (g << 8) | b;
            vc.addVertex(mat, (float) (a.x - side.x), (float) (a.y - side.y), (float) (a.z - side.z)).setColor(c0).setUv(t0 + uvScroll, 0f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
            vc.addVertex(mat, (float) (a.x + side.x), (float) (a.y + side.y), (float) (a.z + side.z)).setColor(c0).setUv(t0 + uvScroll, 1f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
            vc.addVertex(mat, (float) (c.x + side.x), (float) (c.y + side.y), (float) (c.z + side.z)).setColor(c1).setUv(t1 + uvScroll, 1f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
            vc.addVertex(mat, (float) (c.x - side.x), (float) (c.y - side.y), (float) (c.z - side.z)).setColor(c1).setUv(t1 + uvScroll, 0f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
        }
    }

    public static void clientTick() {
        if (shakeTicks > 0) {
            shakeTicks--;
            if (shakeTicks == 0) shakeAmp = 0f;
        }
        Iterator<DebrisChunk> dit = DEBRIS.iterator();
        while (dit.hasNext()) {
            DebrisChunk c = dit.next();
            c.age++;
            c.x += c.vx;
            c.y += c.vy;
            c.z += c.vz;
            c.vy -= 0.042;
            c.vx *= 0.96;
            c.vz *= 0.96;
            c.yaw += c.vyaw;
            c.pitch += c.vpitch;
            if (!c.bounced && c.vy < 0 && c.y <= c.groundY) {
                c.y = c.groundY;
                c.vy = -c.vy * 0.30;
                c.vx *= 0.68;
                c.vz *= 0.68;
                c.bounced = true;
                if (SpellMotion.quality() >= 1 && FxOptions.Layer.SPARK.value != 0) {
                    spawnStretchedBurst(new Vec3(c.x, c.y + 0.06, c.z), new Vec3(c.vx, 0.6, c.vz), 0xFFD9A6, 2, 0.18f, 0.8f);
                    spawnSprite("earth_dust_4f", new Vec3(c.x, c.y + 0.12, c.z), new Vec3(0, 0.03, 0), 0.36f, 0.82f, 12, 0.0, false);
                }
            }
            if (c.age >= c.life) dit.remove();
        }
        if (activeSparks > 0) {
            for (int i = 0; i < SPARK_POOL_SIZE; i++) {
                StretchedSpark sp = SPARK_POOL[i];
                if (!sp.active) continue;
                sp.age++;
                sp.x += sp.vx;
                sp.y += sp.vy;
                sp.z += sp.vz;
                sp.vy -= sp.gravity;
                sp.vx *= sp.drag;
                sp.vz *= sp.drag;
                if (!sp.bounced && sp.vy < 0 && sp.y <= sp.groundY) {
                    sp.y = sp.groundY;
                    sp.vy = -sp.vy * 0.35;
                    sp.vx *= 0.65;
                    sp.vz *= 0.65;
                    sp.bounced = true;
                }
                if (sp.age >= sp.life) {
                    sp.active = false;
                    activeSparks--;
                }
            }
        }
        Iterator<SteeredMote> mit = MOTES.iterator();
        while (mit.hasNext()) {
            SteeredMote m = mit.next();
            m.age++;
            float p = m.age / (float) m.life;
            m.angle += m.inward ? (0.24 + 0.42 / (0.35 + m.radius)) : 0.14;
            if (m.inward) {
                m.radius *= 0.86;
                m.x = m.targetX + Math.cos(m.angle) * m.radius;
                m.y = Mth.lerp(p, m.y, m.targetY);
                m.z = m.targetZ + Math.sin(m.angle) * m.radius;
            } else {
                m.radius += m.speed;
                m.x = m.targetX + Math.cos(m.angle) * m.radius;
                m.y += 0.06;
                m.z = m.targetZ + Math.sin(m.angle) * m.radius;
            }
            if (m.age >= m.life) mit.remove();
        }
        Iterator<CustomSprite> sit = SPRITES.iterator();
        while (sit.hasNext()) {
            CustomSprite s = sit.next();
            s.age++;
            s.x += s.vx;
            s.y += s.vy;
            s.z += s.vz;
            s.vy -= s.gravity;
            s.vx *= 0.94;
            s.vz *= 0.94;
            if (s.age >= s.life) sit.remove();
        }
    }

    private static final ResourceLocation SHOCKWAVE_TEX = ResourceLocation.parse("solrpg:textures/solmagic/ribbons/shockwave_ring.png");

    /** Crisp shader-independent ground warning ring + contracting inner countdown ring. */
    public static void drawTelegraphRing(MultiBufferSource buf, Matrix4f mat, Vec3 center, float radius, int rgb, float progress, float alpha) {
        if (radius <= 0.1f || alpha <= 0.02f) return;
        VertexConsumer vc = buf.getBuffer(RenderType.entityTranslucent(RIBBON_SLASH_WHITE));
        float y = (float) center.y + 0.08f;
        int aOuter = Math.clamp(Math.round(alpha * 235f), 0, 255);
        int colOuter = (aOuter << 24) | (rgb & 0x00FFFFFF);
        drawFlatRing(vc, mat, (float) center.x, y, (float) center.z, Math.max(0.1f, radius - 0.22f), radius, colOuter);
        float innerR = radius * (1f - Mth.clamp(progress, 0f, 1f));
        if (innerR > 0.25f) {
            int aInner = Math.clamp(Math.round(alpha * 0.75f * 235f), 0, 255);
            int colInner = (aInner << 24) | (rgb & 0x00FFFFFF);
            drawFlatRing(vc, mat, (float) center.x, y + 0.02f, (float) center.z, Math.max(0.05f, innerR - 0.14f), innerR, colInner);
        }
    }

    private static final int RING_SEGMENTS = 48;
    private static final float[] RING_COS = new float[RING_SEGMENTS + 1];
    private static final float[] RING_SIN = new float[RING_SEGMENTS + 1];
    static {
        // Keep the original endpoint at 2*pi, including its rounding.
        for (int i = 0; i <= RING_SEGMENTS; i++) {
            double angle = (Math.PI * 2.0 * i) / RING_SEGMENTS;
            RING_COS[i] = (float) Math.cos(angle);
            RING_SIN[i] = (float) Math.sin(angle);
        }
    }

    private static void drawFlatRing(VertexConsumer vc, Matrix4f mat, float cx, float y, float cz, float rIn, float rOut, int argb) {
        for (int i = 0; i < RING_SEGMENTS; i++) {
            float c0 = RING_COS[i], s0 = RING_SIN[i];
            float c1 = RING_COS[i + 1], s1 = RING_SIN[i + 1];
            vc.addVertex(mat, cx + c0 * rIn, y, cz + s0 * rIn).setColor(argb).setUv(0f, 0f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
            vc.addVertex(mat, cx + c0 * rOut, y, cz + s0 * rOut).setColor(argb).setUv(0f, 1f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
            vc.addVertex(mat, cx + c1 * rOut, y, cz + s1 * rOut).setColor(argb).setUv(1f, 1f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
            vc.addVertex(mat, cx + c1 * rIn, y, cz + s1 * rIn).setColor(argb).setUv(1f, 0f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
        }
    }

    /** Shader-independent fake ground illumination flash at the exact impact frame. */
    public static void drawGroundGlow(MultiBufferSource buf, Matrix4f mat, Vec3 center, float radius, int rgb, float alpha) {
        if (radius <= 0.1f || alpha <= 0.02f) return;
        VertexConsumer vc = buf.getBuffer(RenderType.eyes(SHOCKWAVE_TEX));
        int a = Math.clamp(Math.round(alpha * 255f), 0, 255);
        int col = (a << 24) | (rgb & 0x00FFFFFF);
        float y = (float) center.y + 0.06f;
        float x = (float) center.x, z = (float) center.z;
        vc.addVertex(mat, x - radius, y, z - radius).setColor(col).setUv(0f, 0f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
        vc.addVertex(mat, x + radius, y, z - radius).setColor(col).setUv(1f, 0f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
        vc.addVertex(mat, x + radius, y, z + radius).setColor(col).setUv(1f, 1f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
        vc.addVertex(mat, x - radius, y, z + radius).setColor(col).setUv(0f, 1f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
    }

    public static void render(PoseStack ps, Vec3 cam, float pt) {
        if (DEBRIS.isEmpty() && activeSparks == 0 && MOTES.isEmpty() && SPRITES.isEmpty()) return;
        Minecraft mc = Minecraft.getInstance();
        MultiBufferSource.BufferSource buf = SolBlockModel.spellBuffers();
        org.joml.Quaternionf camRot = mc.gameRenderer.getMainCamera().rotation();

        ps.pushPose();
        ps.translate(-cam.x, -cam.y, -cam.z);

        // 1) Tumbling 3D earth/stone chunks using Dot's `manh_vo_dat` model
        for (DebrisChunk c : DEBRIS) {
            if (cam.distanceToSqr(c.x, c.y, c.z) > 64 * 64) continue;
            float fade = 1f - Math.max(0f, (c.age - c.life * 0.65f) / (c.life * 0.35f));
            ps.pushPose();
            ps.translate(c.x, c.y, c.z);
            SolBlockModel.render("manh_vo_dat", ps, buf, c.scale * fade, c.yaw, c.pitch, 0f, fade, LightTexture.FULL_BRIGHT, false);
            ps.popPose();
        }

        // 1b) Velocity-aligned 3D stretched sparks (sheath + core, Zero-GC ring buffer)
        if (activeSparks > 0) {
            VertexConsumer vc = buf.getBuffer(RenderType.entityTranslucentEmissive(RIBBON_SLASH_WHITE));
            Matrix4f mat = ps.last().pose();
            boolean drawCore = SpellMotion.quality() >= 1 && !SolMagicClient.reducedFlash;
            for (int i = 0; i < SPARK_POOL_SIZE; i++) {
                StretchedSpark sp = SPARK_POOL[i];
                if (!sp.active) continue;
                double px = sp.x + sp.vx * pt, py = sp.y + sp.vy * pt, pz = sp.z + sp.vz * pt;
                if (cam.distanceToSqr(px, py, pz) > 56 * 56) continue;
                Vec3 vel = new Vec3(sp.vx, sp.vy, sp.vz);
                double spd = vel.length();
                if (spd < 1e-4) continue;
                Vec3 vDir = vel.scale(1.0 / spd);
                Vec3 toCam = new Vec3(cam.x - px, cam.y - py, cam.z - pz);
                Vec3 side = vDir.cross(toCam);
                if (side.lengthSqr() < 1e-5) side = vDir.cross(new Vec3(0, 1, 0));
                if (side.lengthSqr() < 1e-5) side = new Vec3(1, 0, 0);
                side = side.normalize();
                float fade = 1f - (sp.age + pt) / sp.life;
                fade = Math.clamp(fade * fade * SolBlockModel.sightlineFade(new Vec3(px, py, pz), 0.55), 0f, 1f);
                int aHead = Math.clamp(Math.round(fade * 245f), 0, 255);
                if (aHead <= 4) continue;
                float len = (float) Math.clamp(0.18 + spd * sp.lengthMult, 0.16, 1.65);
                float hx = (float) (vDir.x * len * 0.5), hy = (float) (vDir.y * len * 0.5), hz = (float) (vDir.z * len * 0.5);
                float sx = (float) (side.x * sp.width), sy = (float) (side.y * sp.width), sz = (float) (side.z * sp.width);
                int colHead = (aHead << 24) | (sp.rgb & 0x00FFFFFF);
                int colTail = (Math.max(4, aHead / 5) << 24) | (sp.rgb & 0x00FFFFFF);
                float x0 = (float) px - hx, y0 = (float) py - hy, z0 = (float) pz - hz;
                float x1 = (float) px + hx, y1 = (float) py + hy, z1 = (float) pz + hz;
                vc.addVertex(mat, x0 - sx * 0.35f, y0 - sy * 0.35f, z0 - sz * 0.35f).setColor(colTail).setUv(0f, 0f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
                vc.addVertex(mat, x0 + sx * 0.35f, y0 + sy * 0.35f, z0 + sz * 0.35f).setColor(colTail).setUv(0f, 1f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
                vc.addVertex(mat, x1 + sx, y1 + sy, z1 + sz).setColor(colHead).setUv(1f, 1f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
                vc.addVertex(mat, x1 - sx, y1 - sy, z1 - sz).setColor(colHead).setUv(1f, 0f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
                if (drawCore) {
                    int coreCol = (aHead << 24) | 0x00F4FBFF;
                    float cx = sx * 0.38f, cy = sy * 0.38f, cz = sz * 0.38f;
                    vc.addVertex(mat, x0 - cx * 0.35f, y0 - cy * 0.35f, z0 - cz * 0.35f).setColor((colTail & 0xFF000000) | 0x00FFFFFF).setUv(0f, 0f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
                    vc.addVertex(mat, x0 + cx * 0.35f, y0 + cy * 0.35f, z0 + cz * 0.35f).setColor((colTail & 0xFF000000) | 0x00FFFFFF).setUv(0f, 1f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
                    vc.addVertex(mat, x1 + cx, y1 + cy, z1 + cz).setColor(coreCol).setUv(1f, 1f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
                    vc.addVertex(mat, x1 - cx, y1 - cy, z1 - cz).setColor(coreCol).setUv(1f, 0f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
                }
            }
        }

        // 2) Micro-pixel camera-billboarded SteeredMotes (0.04–0.10b crisp squares)
        if (!MOTES.isEmpty()) {
            VertexConsumer vc = buf.getBuffer(RenderType.entityTranslucentEmissive(RIBBON_SLASH_WHITE));
            for (SteeredMote m : MOTES) {
                float fade = 1f - (m.age / (float) m.life);
                int a = Math.clamp(Math.round(fade * 240f), 0, 255);
                int col = (a << 24) | (m.rgb & 0x00FFFFFF);
                float s = m.size;
                ps.pushPose();
                ps.translate(m.x, m.y, m.z);
                ps.mulPose(camRot);
                Matrix4f mat = ps.last().pose();
                vc.addVertex(mat, -s, -s, 0).setColor(col).setUv(0.5f, 0.5f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
                vc.addVertex(mat, -s, s, 0).setColor(col).setUv(0.5f, 0.5f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
                vc.addVertex(mat, s, s, 0).setColor(col).setUv(0.5f, 0.5f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
                vc.addVertex(mat, s, -s, 0).setColor(col).setUv(0.5f, 0.5f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
                ps.popPose();
            }
        }

        // 3) Dot's 46 custom pixel-art particles & 4-frame horizontal flipbooks (Riot Fast-In/Slow-Out + Value Decay)
        for (CustomSprite sp : SPRITES) {
            float progress = Math.min(1f, (sp.age + pt) / sp.life);
            float inv = 1f - progress;
            float easeOut = 1f - inv * inv * inv;
            float fade = 1f - progress * progress;
            int a = Math.clamp(Math.round(fade * 255f), 0, 255);
            if (a <= 4) continue;
            float val = (!sp.additive && progress > 0.25f) ? Mth.lerp((progress - 0.25f) / 0.75f, 0.85f, 0.55f) : 1.0f;
            int cByte = Math.clamp(Math.round(val * 255f), 0, 255);
            int col = (a << 24) | (cByte << 16) | (cByte << 8) | cByte;
            float s = Mth.lerp(easeOut, sp.size, sp.endSize) * 0.5f;
            int frame = sp.flipbook4h ? Math.min(3, (int) (progress * 4f)) : 0;
            float u0 = sp.flipbook4h ? frame * 0.25f : 0f;
            float u1 = sp.flipbook4h ? u0 + 0.25f : 1f;
            ps.pushPose();
            ps.translate(sp.x + sp.vx * pt, sp.y + sp.vy * pt, sp.z + sp.vz * pt);
            ps.mulPose(camRot);
            Matrix4f mat = ps.last().pose();
            VertexConsumer vc = buf.getBuffer(sp.additive ? RenderType.entityTranslucentEmissive(sp.tex) : RenderType.entityTranslucent(sp.tex));
            vc.addVertex(mat, -s, -s, 0).setColor(col).setUv(u0, 1f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
            vc.addVertex(mat, s, -s, 0).setColor(col).setUv(u1, 1f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
            vc.addVertex(mat, s, s, 0).setColor(col).setUv(u1, 0f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
            vc.addVertex(mat, -s, s, 0).setColor(col).setUv(u0, 0f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
            ps.popPose();
        }

        ps.popPose();
        buf.endBatch();
    }
}
