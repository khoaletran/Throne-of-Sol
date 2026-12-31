package sol.magic;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.lang.ref.WeakReference;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import sol.BossArt;
import sol.SolItems;

/**
 * Renders Bò Sữa's real 3D SolBlockModel ritual props, PNG VFX strips, and Spyglass scope overlays.
 * Zero placeholder cubes when the corresponding prop asset is present.
 */
public final class PuzzleVfxRenderer {
    private static final ResourceLocation WHITE = ResourceLocation.parse("solrpg:textures/misc/white.png");
    private static final ResourceLocation CLUE_BEAM = ResourceLocation.parse("solrpg:textures/vfx/puzzle/clue_beam.png");
    private static final ResourceLocation CLUE_LOCK = ResourceLocation.parse("solrpg:textures/vfx/puzzle/clue_lock.png");
    private static final ResourceLocation FLOW_ARROW = ResourceLocation.parse("solrpg:textures/vfx/puzzle/flow_arrow.png");
    private static final ResourceLocation SCOPE_MIRROR = ResourceLocation.parse("solrpg:textures/vfx/puzzle/scope_black_mirror.png");
    private static final ResourceLocation SCOPE_CLOUD = ResourceLocation.parse("solrpg:textures/vfx/puzzle/scope_cloud_lens.png");
    private static final ResourceLocation SCOPE_FROST = ResourceLocation.parse("solrpg:textures/vfx/puzzle/scope_frost_lens.png");

    private static BossArt.Evidence[] marks = new BossArt.Evidence[0];
    private static BossArt.PuzzleState puzzle;
    private static long markTime, puzzleTime;
    private static WeakReference<Object> world = new WeakReference<>(null);
    private static float smoothA, smoothB, smoothTide;
    private static final float[][] CLOCK_OV = {null, {0, 0, 0, 0, 0, 0}, {0, 0, 0, 0, 0, 0}};
    private static final float[][] TIDE_OV = {null, {0, 0, 0, 0, 0, 0}};
    private static final float[][] VALVE_OV = {null, {0, 0, 0, 0, 0, 0}};
    private static final float[][] VAULT_OV = {null, {0, 0, 0, 0, 0, 0}, {0, 0, 0, 0, 0, 0}, {0, 0, 0, 0, 0, 0}};

    private static void checkWorld() {
        var lvl = Minecraft.getInstance().level;
        if (lvl != world.get()) {
            world = new WeakReference<>(lvl);
            marks = new BossArt.Evidence[0];
            puzzle = null;
        }
    }

    public static void receiveMarks(String json) {
        checkWorld();
        var lvl = Minecraft.getInstance().level;
        if (lvl == null) return;
        marks = BossArt.JSON.fromJson(json, BossArt.Evidence[].class);
        if (marks == null) marks = new BossArt.Evidence[0];
        markTime = lvl.getGameTime();
    }

    public static void receivePuzzle(String json) {
        checkWorld();
        var lvl = Minecraft.getInstance().level;
        if (lvl == null) return;
        puzzle = BossArt.JSON.fromJson(json, BossArt.PuzzleState.class);
        puzzleTime = lvl.getGameTime();
    }

    private static void texturedBeam(MultiBufferSource source, PoseStack ps, ResourceLocation tex,
                                     float x, float y0, float y1, float z, float halfW,
                                     float r, float g, float b, float a) {
        VertexConsumer vc = source.getBuffer(RenderType.entityTranslucent(tex));
        Matrix4f m = ps.last().pose();
        NaturalPowersRenderer.quad(vc, m, x - halfW, y0, z, x + halfW, y0, z, x + halfW, y1, z, x - halfW, y1, z, 0, 1, 1, 0, r, g, b, a);
        NaturalPowersRenderer.quad(vc, m, x, y0, z - halfW, x, y0, z + halfW, x, y1, z + halfW, x, y1, z - halfW, 0, 1, 1, 0, r, g, b, a);
    }

    private static void floorRing(VertexConsumer vc, Matrix4f m, float cx, float y, float cz,
                                  float rIn, float rOut, int segs, float red, float green, float blue, float alpha) {
        for (int i = 0; i < segs; i++) {
            double a0 = 2 * Math.PI * i / segs;
            double a1 = 2 * Math.PI * (i + 1) / segs;
            float c0 = (float) Math.cos(a0), s0 = (float) Math.sin(a0);
            float c1 = (float) Math.cos(a1), s1 = (float) Math.sin(a1);
            NaturalPowersRenderer.quad(vc, m,
                cx + s0 * rIn, y, cz + c0 * rIn,
                cx + s0 * rOut, y, cz + c0 * rOut,
                cx + s1 * rOut, y, cz + c1 * rOut,
                cx + s1 * rIn, y, cz + c1 * rIn,
                0, 0, 1, 1, red, green, blue, alpha);
        }
    }

    private static void flowBeam(VertexConsumer vc, Matrix4f m, Vec3 a, Vec3 b, float halfW,
                                 float scroll, float r, float g, float bl, float alpha) {
        Vec3 d = b.subtract(a);
        double len = d.length();
        if (len < 0.01) return;
        Vec3 side = new Vec3(-d.z, 0, d.x);
        if (side.lengthSqr() < 0.001) side = new Vec3(1, 0, 0);
        side = side.normalize().scale(halfW);
        float v1 = (float) Math.max(1.0, len * 0.5);
        NaturalPowersRenderer.quad(vc, m,
            (float) (a.x - side.x), (float) a.y, (float) (a.z - side.z),
            (float) (a.x + side.x), (float) a.y, (float) (a.z + side.z),
            (float) (b.x + side.x), (float) b.y, (float) (b.z + side.z),
            (float) (b.x - side.x), (float) b.y, (float) (b.z - side.z),
            0, scroll + v1, 1, scroll, r, g, bl, alpha);
    }

    private static String stationPropFor(String label) {
        if (label == null || label.isEmpty()) return null;
        if (label.startsWith("Sổ ") || label.equals("Thư phụ") || label.startsWith("Chỉ dẫn")) return "props/prop_ledger";
        if (label.startsWith("Bia ") || label.equals("Bóng cũ")) return "props/prop_tablet";
        if (label.startsWith("Giếng")) return "props/prop_well_seal";
        if (label.startsWith("Di vật") || label.equals("Mảnh vành trong") || label.equals("Ký ức vực sâu") || label.equals("Vọng âm")) return "props/prop_relic_pedestal";
        if (label.equals("Van xả") || label.equals("Van giải áp") || label.equals("Ống dẫn") || label.equals("Nối ống")
            || label.equals("Nén") || label.equals("Xả") || label.equals("Cân áp") || label.equals("Bộ lọc")
            || label.equals("Lọc khí") || label.equals("Khóa nóng") || label.equals("Dẫn lạnh")) return "props/prop_pressure_valve";
        if (label.equals("Cờ trắng") || label.equals("Cờ đỏ")) return "props/prop_war_banner";
        if (label.equals("Cột tây") || label.equals("Cột giữa") || label.equals("Cột đông")
            || label.equals("Gương tây") || label.equals("Gương đông") || label.equals("Thu sáng")) return "props/prop_lightning_pylon";
        if (label.equals("Vành ngoài") || label.equals("Vành trong") || label.equals("Khớp vòng")
            || label.equals("Thiên cầu") || label.equals("Bình minh") || label.equals("Đêm cực")) return "props/prop_astrolabe_clock";
        if (label.equals("Cửa tây") || label.equals("Cửa đông") || label.equals("Cạn")
            || label.equals("Sâu") || label.equals("Bơm nước") || label.equals("Kênh nước")) return "props/prop_tide_gauge";
        if (label.equals("Gieo hạt") || label.equals("Thu quả")) return "props/prop_root_node_life";
        if (label.equals("Khoan băng") || label.equals("Ngọc lam") || label.equals("Ngọc tím")) return "props/prop_frost_arch_hand";
        if (label.equals("Đánh thức Hộ Vệ") || label.equals("Đối diện Dẫn Đường")) return "props/prop_summon_pillar";
        if (label.startsWith("↓ ") || label.equals("Về cửa hầm") || label.equals("◆") || label.equals("●") || label.equals("▲")) return "props/prop_vault_lock";
        return null;
    }

    private static void drawMarkProp(PoseStack ps, MultiBufferSource buf, BossArt.Evidence mk,
                                     int kind, float age, boolean holdingMirror) {
        int idx = mk.idx();
        // Central bell pillar already exists physically at (0,0,0) in Mercury shrine.
        if (kind == 0 && idx == 2) return;
        String prop;
        String clip = "idle";
        float yaw = (float) Math.toDegrees(mk.direction());
        boolean translucent = false;
        float[][] overrides = null;

        if (kind == 0 && idx == 0) prop = "props/prop_bell_mould_silver";
        else if (kind == 0 && idx == 1) prop = "props/prop_bell_mould_copper";
        else if (kind == 1 || kind == 9) {
            prop = "props/prop_pressure_valve";
            VALVE_OV[1][5] = mk.found() ? 90f : 0f;
            overrides = VALVE_OV;
        } else if (kind == 2 || kind == 10) {
            if (idx < 2) prop = "props/prop_ledger";
            else if (idx == 3 || idx == 4 || (kind == 10 && idx == 2)) prop = "props/prop_war_banner";
            else prop = "props/prop_tablet";
        } else if (kind == 3 || kind == 11) {
            prop = "props/prop_lightning_pylon";
            clip = mk.found() ? "charged" : "idle";
        } else if (kind == 6 && idx == 4) {
            prop = "props/prop_well_seal";
        } else if (kind == 7 || kind == 15) {
            if (mk.flow() < 0) prop = "props/prop_root_node_life";
            else if (mk.flow() > 0) prop = "props/prop_root_node_parasite";
            else prop = "props/prop_relic_pedestal";
        } else if (kind == 8 && idx >= 3) {
            prop = mk.found() ? "props/prop_bronze_bowl_lit" : "props/prop_bronze_bowl";
        } else if (kind == 13 && idx >= 1) {
            prop = "props/prop_frost_arch_hand";
            translucent = true;
        } else if (kind == 14 && idx == 1) {
            prop = "props/prop_ledger";
        } else if ((kind == 8 || kind == 9 || kind == 13 || kind == 14) && idx == 0) {
            prop = "props/prop_relic_pedestal";
        } else {
            prop = "props/prop_tablet";
        }

        ps.pushPose();
        ps.translate(mk.x(), mk.y() - 1.25, mk.z());
        if (overrides != null) {
            SolBlockModel.renderProp(prop, ps, buf, 1.0f, yaw, 1.0f, translucent, overrides);
        } else {
            SolBlockModel.renderClip(prop, ps, buf, 1.0f, yaw, 0, 0, 1.0f, LightTexture.FULL_BRIGHT, translucent, clip, age);
        }
        ps.popPose();
    }

    static void render(PoseStack ps, Vec3 camera, float pt) {
        checkWorld();
        var mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;
        long now = mc.level.getGameTime();
        if (now - markTime > 35) marks = new BossArt.Evidence[0];
        if (now - puzzleTime > 35) puzzle = null;

        var bufferSource = mc.renderBuffers().bufferSource();
        int kind = puzzle != null ? puzzle.kind() : -1;
        boolean holdingMirror = mc.player.getMainHandItem().is(SolItems.RITUAL_BLACK_MIRROR.get())
            || mc.player.getOffhandItem().is(SolItems.RITUAL_BLACK_MIRROR.get());
        boolean holdingLantern = mc.player.getMainHandItem().is(SolItems.RITUAL_ABYSS_LANTERN.get())
            || mc.player.getOffhandItem().is(SolItems.RITUAL_ABYSS_LANTERN.get());

        float age = now + pt;
        float pulse = 0.5f + 0.5f * (float) Math.sin(age * 0.14f);
        float scroll = age * 0.055f;
        boolean pushed = false;

        // 0. Render Bò Sữa's 3D props underneath all nearby TextDisplay stations at every stage
        for (var entity : mc.level.entitiesForRendering()) {
            if (!(entity instanceof net.minecraft.world.entity.Display.TextDisplay td)) continue;
            if (td.distanceToSqr(mc.player) > 64 * 64) continue;
            var trs = td.textRenderState();
            if (trs == null || trs.text() == null) continue;
            String label = trs.text().getString();
            String prop = stationPropFor(label);
            if (prop == null) continue;
            boolean dup = false;
            for (var mk : marks) {
                double dx = mk.x() - td.getX(), dz = mk.z() - td.getZ();
                if (dx * dx + dz * dz < 2.25 && Math.abs((mk.y() - 1.25) - (td.getY() - 1.6)) < 2.5) {
                    dup = true;
                    break;
                }
            }
            if (dup) continue;
            if (!pushed) {
                ps.pushPose();
                ps.translate(-camera.x, -camera.y, -camera.z);
                pushed = true;
            }
            ps.pushPose();
            ps.translate(td.getX(), td.getY() - 1.6, td.getZ());
            SolBlockModel.renderClip(prop, ps, bufferSource, 1.0f, 0f, 0, 0, 1.0f, LightTexture.FULL_BRIGHT,
                prop.equals("props/prop_frost_arch_hand"), "idle", age);
            ps.popPose();
        }

        if (marks.length == 0 && puzzle == null) {
            if (pushed) {
                if (!SolBlockModel.shaders()) bufferSource.endBatch();
                ps.popPose();
            }
            return;
        }

        if (!pushed) {
            ps.pushPose();
            ps.translate(-camera.x, -camera.y, -camera.z);
        }
        Matrix4f m = ps.last().pose();

        // 1. Render real 3D props & PNG clue beacons / lock badges
        for (int i = 0; i < marks.length; i++) {
            var mk = marks[i];
            int st = mk.state(); // 0=unread, 1=read, 2=locked
            drawMarkProp(ps, bufferSource, mk, kind, age, holdingMirror);

            float mx = (float) mk.x(), my = (float) mk.y(), mz = (float) mk.z();
            if (st == 0) {
                texturedBeam(bufferSource, ps, CLUE_BEAM, mx, my - 1.1f, my + 6.8f, mz, 0.42f + 0.06f * pulse, 1.0f, 0.84f, 0.34f, 0.45f + 0.18f * pulse);
            } else if (st == 2) {
                ps.pushPose();
                ps.translate(mx, my + 0.75, mz);
                ps.mulPose(mc.getEntityRenderDispatcher().cameraOrientation());
                VertexConsumer lvc = bufferSource.getBuffer(RenderType.entityTranslucent(CLUE_LOCK));
                NaturalPowersRenderer.quad(lvc, ps.last().pose(), -0.35f, -0.35f, 0, 0.35f, -0.35f, 0, 0.35f, 0.35f, 0, -0.35f, 0.35f, 0, 0, 1, 1, 0, 1, 1, 1, 0.92f);
                ps.popPose();
            }

            if (mk.flow() != 0) {
                float dx = (float) Math.sin(mk.direction()) * 1.8f * mk.flow();
                float dz = (float) Math.cos(mk.direction()) * 1.8f * mk.flow();
                VertexConsumer fvc = bufferSource.getBuffer(RenderType.entityTranslucent(FLOW_ARROW));
                flowBeam(fvc, m, new Vec3(mx, my - 0.9, mz), new Vec3(mx + dx, my - 0.9, mz + dz), 0.28f, scroll,
                    mk.flow() > 0 ? 0.95f : 0.25f, mk.flow() > 0 ? 0.28f : 0.95f, mk.flow() > 0 ? 0.65f : 0.75f, 0.85f);
            }
        }

        // 2. Render centerpiece 3D mechanisms using real SolBlockModel props
        if (puzzle != null && puzzle.active()) {
            float ox = (float) puzzle.ox(), oy = (float) puzzle.oy(), oz = (float) puzzle.oz();
            VertexConsumer fvc = bufferSource.getBuffer(RenderType.entityTranslucent(FLOW_ARROW));
            VertexConsumer wvc = bufferSource.getBuffer(RenderType.entityTranslucent(WHITE));
            switch (puzzle.kind()) {
                case 0 -> { // Mercury shrine: furnace -> bell fire flow
                    boolean leftLit = (puzzle.a() & 1) != 0;
                    boolean rightLit = (puzzle.a() & 2) != 0;
                    if (leftLit) flowBeam(fvc, m, new Vec3(ox - 15, oy + 1.4, oz - 6), new Vec3(ox, oy + 3.2, oz), 0.25f, scroll, 1.0f, 0.65f, 0.20f, 0.85f);
                    if (rightLit) flowBeam(fvc, m, new Vec3(ox + 15, oy + 1.4, oz - 6), new Vec3(ox, oy + 3.2, oz), 0.25f, scroll, 1.0f, 0.65f, 0.20f, 0.85f);
                    if (leftLit && rightLit) {
                        floorRing(wvc, m, ox, oy + 0.12f, oz, 1.4f + pulse * 0.45f, 1.75f + pulse * 0.45f, 24, 1.0f, 0.84f, 0.25f, 0.72f);
                    }
                }
                case 1 -> { // Venus shrine: gas flow arrows between vents
                    int stage = puzzle.a();
                    Vec3 v1 = new Vec3(ox, oy + 1.8, oz - 20);
                    Vec3 v2 = new Vec3(ox - 19, oy + 1.8, oz + 8);
                    Vec3 v3 = new Vec3(ox + 19, oy + 1.8, oz + 8);
                    flowBeam(fvc, m, v1, v2, 0.30f, scroll, stage >= 1 ? 0.3f : 0.65f, stage >= 1 ? 0.95f : 0.25f, stage >= 1 ? 0.85f : 0.8f, 0.75f);
                    flowBeam(fvc, m, v2, v3, 0.30f, scroll, stage >= 2 ? 0.3f : 0.65f, stage >= 2 ? 0.95f : 0.25f, stage >= 2 ? 0.85f : 0.8f, 0.75f);
                }
                case 3 -> { // Jupiter shrine: lightning circuit + countdown ring
                    Vec3 p1 = new Vec3(ox - 24, oy + 4.5, oz - 10);
                    Vec3 p2 = new Vec3(ox + 24, oy + 4.5, oz + 10);
                    Vec3 center = new Vec3(ox, oy + 4.2, oz);
                    if (puzzle.a() >= 1) flowBeam(fvc, m, p1, p2, 0.32f, scroll * 2f, 0.72f, 0.55f, 1.0f, 0.88f);
                    if (puzzle.a() >= 2) flowBeam(fvc, m, p2, center, 0.34f, scroll * 2f, 0.45f, 0.92f, 1.0f, 0.92f);
                    if (puzzle.timer() > 0) {
                        float ratio = Math.clamp(puzzle.timer() / 500f, 0.05f, 1f);
                        floorRing(wvc, m, (float) mc.player.getX(), (float) mc.player.getY() + 0.12f, (float) mc.player.getZ(),
                            ratio * 2.2f, ratio * 2.2f + 0.22f, 24, 0.55f, 0.85f, 1.0f, 0.82f);
                    }
                }
                case 4 -> { // Saturn shrine: real 3D prop_astrolabe_clock (bones: 1=hand_outer, 2=hand_inner)
                    float targetA = puzzle.a() * 90f;
                    float targetB = puzzle.b() * 90f;
                    smoothA += (targetA - smoothA) * 0.20f;
                    smoothB += (targetB - smoothB) * 0.20f;
                    ps.pushPose();
                    ps.translate(ox, oy + 0.02, oz);
                    CLOCK_OV[1][4] = smoothA; CLOCK_OV[2][4] = smoothB;
                    SolBlockModel.renderProp("props/prop_astrolabe_clock", ps, bufferSource, 1.85f, 0f, 1.0f, false, CLOCK_OV);
                    ps.popPose();
                }
                case 6 -> { // Neptune shrine: real 3D prop_tide_gauge (bone 1=water_level, +Y = 0.28 * step)
                    smoothTide += (puzzle.a() - smoothTide) * 0.18f;
                    float waterOffset = 0.28f * Math.clamp(smoothTide, 0f, 14f);
                    ps.pushPose();
                    ps.translate(ox, oy, oz);
                    TIDE_OV[1][1] = waterOffset;
                    SolBlockModel.renderProp("props/prop_tide_gauge", ps, bufferSource, 1.0f, 0f, 1.0f, true, TIDE_OV);
                    ps.popPose();
                }
                case 8 -> { // Mercury temple: angled sunbeams + reflected beam to Bowl #8 when holding Black Mirror
                    texturedBeam(bufferSource, ps, CLUE_BEAM, ox - 9, oy + 0.2f, oy + 12.0f, oz - 87, 0.65f, 1.0f, 0.90f, 0.45f, 0.35f + 0.12f * pulse);
                    texturedBeam(bufferSource, ps, CLUE_BEAM, ox + 9, oy + 0.2f, oy + 12.0f, oz - 87, 0.65f, 1.0f, 0.90f, 0.45f, 0.35f + 0.12f * pulse);
                    ps.pushPose();
                    ps.translate(ox, oy + 0.02, oz - 107);
                    CLOCK_OV[1][4] = holdingMirror ? 315f : 0f; CLOCK_OV[2][4] = 0f;
                    SolBlockModel.renderProp("props/prop_astrolabe_clock", ps, bufferSource, 2.2f, 0f, 0.95f, false, CLOCK_OV);
                    ps.popPose();
                }
                case 12 -> { // Saturn temple: astrolabe clock centered on 6-arc ring
                    ps.pushPose();
                    ps.translate(ox, oy + 0.02, oz - 107);
                    CLOCK_OV[1][4] = 120f; CLOCK_OV[2][4] = 0f;
                    SolBlockModel.renderProp("props/prop_astrolabe_clock", ps, bufferSource, 2.5f, 0f, 0.95f, false, CLOCK_OV);
                    ps.popPose();
                }
                case 13 -> { // Uranus temple: sightline through ice arch
                    flowBeam(fvc, m, new Vec3(ox - 11, oy + 1.5, oz - 28), new Vec3(ox + 11, oy + 1.5, oz - 28), 0.28f, scroll, 0.45f, 0.92f, 1.0f, 0.72f);
                }
                case 14 -> { // Neptune temple: Abyss Lantern aura ring
                    if (holdingLantern) {
                        floorRing(wvc, m, (float) mc.player.getX(), (float) mc.player.getY() + 0.15f, (float) mc.player.getZ(),
                            5.7f, 6.0f, 32, 0.22f, 0.82f, 1.0f, 0.55f);
                    }
                }
                case 16 -> { // Sun temple: throne astrolabe ring
                    ps.pushPose();
                    ps.translate(ox, oy + 0.02, oz + 66);
                    SolBlockModel.renderProp("props/prop_astrolabe_clock", ps, bufferSource, 2.8f, 0f, 0.95f, false, null);
                    ps.popPose();
                }
                case 101, 106 -> { // 3-floor shaft lock beside north stairwell
                    int fl = puzzle.a();
                    VAULT_OV[1][1] = fl > 0 ? 0.10f : 0f;
                    VAULT_OV[2][1] = fl > 1 ? 0.10f : 0f;
                    VAULT_OV[3][1] = fl > 2 ? 0.10f : 0f;
                    ps.pushPose();
                    ps.translate(ox, oy, oz);
                    SolBlockModel.renderProp("props/prop_vault_lock", ps, bufferSource, 1.0f, 0f, 1.0f, false, VAULT_OV);
                    ps.popPose();
                }
                default -> {}
            }
        }
        if (!SolBlockModel.shaders()) bufferSource.endBatch();

        // 3. Crisp floating label for only the single closest nearby mark (<6.5m)
        Font font = mc.font;
        BossArt.Evidence closest = null;
        double bestDistSq = 6.5 * 6.5;
        for (var mk : marks) {
            if (mk.label() == null || mk.label().isEmpty()) continue;
            double distSq = mc.player.distanceToSqr(mk.x(), mk.y(), mk.z());
            if (distSq <= bestDistSq) {
                bestDistSq = distSq;
                closest = mk;
            }
        }
        if (closest != null) {
            ps.pushPose();
            ps.translate(closest.x(), closest.y() + 1.35, closest.z());
            ps.mulPose(mc.getEntityRenderDispatcher().cameraOrientation());
            ps.scale(-0.024f, -0.024f, 0.024f);
            Matrix4f tm = ps.last().pose();
            int titleCol = closest.state() == 1 ? 0x62F0A0 : closest.state() == 2 ? 0xFF7060 : 0xFFE27A;
            int hintCol = closest.state() == 2 ? 0xFFB5AC : 0xE8E4D8;
            float w1 = -font.width(closest.label()) / 2f;
            font.drawInBatch(closest.label(), w1, -10, titleCol, true, tm, bufferSource, Font.DisplayMode.NORMAL, 0x70000000, LightTexture.FULL_BRIGHT);
            if (closest.state() != 1 && closest.hint() != null && !closest.hint().isEmpty()) {
                float w2 = -font.width(closest.hint()) / 2f;
                font.drawInBatch(closest.hint(), w2, 1, hintCol, true, tm, bufferSource, Font.DisplayMode.NORMAL, 0x70000000, LightTexture.FULL_BRIGHT);
            }
            ps.popPose();
        }
        if (!SolBlockModel.shaders()) bufferSource.endBatch();
        ps.popPose();
    }

    /** Renders Bò Sữa's 256×256 PNG Spyglass overlays without stretching aspect ratio. */
    static void renderLensOverlay(GuiGraphics g, float pt) {
        var mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null || !mc.player.isUsingItem()) return;
        var item = mc.player.getUseItem().getItem();
        if (!(item instanceof SolItems.RitualToolItem tool) || !tool.spyglass) return;

        int w = g.guiWidth(), h = g.guiHeight();
        int size = Math.min(w, h);
        int left = (w - size) / 2;
        int top = (h - size) / 2;

        ResourceLocation scope = switch (tool.kind) {
            case 0 -> SCOPE_MIRROR;
            case 1 -> SCOPE_CLOUD;
            default -> SCOPE_FROST;
        };
        int shadeCol = switch (tool.kind) {
            case 0 -> 0xE0080706;
            case 1 -> 0xCC1E1004;
            default -> 0xCC061626;
        };
        int textCol = switch (tool.kind) {
            case 0 -> 0xFFE6C068;
            case 1 -> 0xFFFFB86C;
            default -> 0xFF9EE4FF;
        };

        // Letterbox edges matching scope tint so square PNG never stretches
        if (left > 0) {
            g.fill(0, 0, left, h, shadeCol);
            g.fill(left + size, 0, w, h, shadeCol);
        }
        if (top > 0) {
            g.fill(0, 0, w, top, shadeCol);
            g.fill(0, top + size, w, h, shadeCol);
        }
        RenderSystem.enableBlend();
        g.blit(scope, left, top, 0, 0, size, size, size, size);
        RenderSystem.disableBlend();

        String label = switch (tool.kind) {
            case 0 -> "GƯƠNG ĐEN • Ngước lên mái kính để hứng sáng";
            case 1 -> "KÍNH LỌC MÂY • Soi tìm dấu bàn tay ấm";
            default -> "MẢNH BĂNG MIÊN • Ngắm xuyên tâm vòm băng";
        };
        g.drawCenteredString(mc.font, label, w / 2, h - 18, textCol);
    }
}
