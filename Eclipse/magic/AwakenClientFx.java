package sol.magic;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

/**
 * Upgraded ~1.05s Near-Death Awakening sequence (ZERO white-screen flash, ZERO blindness, ZERO control lock):
 *  - Tick 0: muffled ear dip + soft edge-only dark vignette (center 72% crystal clear)
 *  - Tick 3: deep heartbeat
 *  - Tick 2..14: 24-particle swirling inward vortex + pulsing ground ring
 *  - Tick 14..26: dramatic 3D power-signature burst recognizable BEFORE name reveal
 *  - Tick 21..76: small name + power icon reveal above hotbar
 */
public final class AwakenClientFx {
    private static final ResourceLocation TEX_WHITE_CORE = SolLayers.texture("anh_sang",true);
    private static final ResourceLocation TEX_RED_CORE = SolLayers.texture("anh_sang",true);
    private static final ResourceLocation TEX_SPEED_FADE = SolLayers.texture("anh_sang",true);
    private static final ResourceLocation TEX_COLD_SPARK = ResourceLocation.withDefaultNamespace("textures/particle/glow.png");
    private static final ResourceLocation TEX_STONE_ATLAS = SolLayers.texture("anh_sang",true);
    private static final ResourceLocation TEX_DUST_ATLAS = SolLayers.texture("anh_sang",true);
    private static final ResourceLocation TEX_FAINT_SPARK = ResourceLocation.withDefaultNamespace("textures/particle/glow.png");
    private static final int FULL_BRIGHT = LightTexture.FULL_BRIGHT;
    private static final int TOTAL_TICKS = 76;
    // Keep the authored 14-tick impact and stretch only the build-up and release.
    private static float phase(float t) {
        return t;
    }

    private static final class ActiveAwaken {
        final int entityId;
        final String powerId;
        final SolMagicRegistry.PowerSpec spec;
        final long seed;
        final boolean isSelf;
        final NaturalPowersRenderer.ActiveFx emblem;
        int age = 0;
        boolean shortForm;
        boolean playedHeart = false, playedPull = false, playedBurst = false, playedSlam = false;
        Vec3 lastPos = Vec3.ZERO;
        Vec3 lastFwd = new Vec3(0, 0, 1);

        ActiveAwaken(SolMagicNet.AwakenFxPayload msg) {
            this.entityId = msg.entityId();
            this.powerId = msg.powerId();
            this.spec = SolMagicRegistry.power(msg.powerId());
            this.seed = msg.seed();
            this.emblem = new NaturalPowersRenderer.ActiveFx(spec,seed);
            this.isSelf = msg.isSelf();
        }
    }

    private static final List<ActiveAwaken> ACTIVE = new ArrayList<>();

    public static void start(SolMagicNet.AwakenFxPayload msg) {
        if(SolMagicRegistry.power(msg.powerId())==null) return;
        ACTIVE.removeIf(a->a.entityId==msg.entityId());
        ACTIVE.add(new ActiveAwaken(msg));
        SpellMotion.awaken(msg.entityId(),SolMagicRegistry.power(msg.powerId()),false);
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null && mc.player != null && msg.isSelf()) {
            mc.level.playLocalSound(mc.player.getX(), mc.player.getY(), mc.player.getZ(),
                SoundEvents.AMBIENT_UNDERWATER_ENTER, SoundSource.PLAYERS, 0.45f, 0.55f, false);
        }
    }

    static void brief(int entity,SolMagicRegistry.PowerSpec power){
        var fx=new ActiveAwaken(new SolMagicNet.AwakenFxPayload(entity,power.id(),entity*31L,false));
        fx.shortForm=true;
        fx.age=10;
        ACTIVE.removeIf(a->a.entityId==entity);
        ACTIVE.add(fx);
    }

    public static void reset() { ACTIVE.clear(); }

    public static void clientTick() {
        if (ACTIVE.isEmpty()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) { ACTIVE.clear(); return; }
        Iterator<ActiveAwaken> it = ACTIVE.iterator();
        while (it.hasNext()) {
            ActiveAwaken a = it.next();
            a.age++;
            if(a.age==10||a.age==13||a.age==16)SolVfxEngine.spawnSwirlMotes(a.lastPos,a.spec==null?0xffe6a0:a.spec.themeColor(),8,true);
            if(a.age==17)SolVfxEngine.spawnElementBurst(a.powerId,a.lastPos.add(0,.4,0),12);
            Entity ent = mc.level.getEntity(a.entityId);
            if (ent != null) {
                a.lastPos = ent.position();
                Vec3 look = ent.getLookAngle();
                double len = Math.hypot(look.x, look.z);
                a.lastFwd = len > 1e-4 ? new Vec3(look.x / len, 0, look.z / len)
                    : new Vec3(-Math.sin(Math.toRadians(ent.getYRot())), 0, Math.cos(Math.toRadians(ent.getYRot())));
            }
            double x = a.lastPos.x, y = a.lastPos.y, z = a.lastPos.z;
            if (a.isSelf && !a.playedHeart && a.age >= 4) {
                a.playedHeart = true;
                MagicAudio.play(a.powerId,1,x,y,z);
                mc.level.playLocalSound(x, y, z, SoundEvents.WARDEN_HEARTBEAT, SoundSource.PLAYERS, 0.92f, 0.72f, false);
            }
            if (!a.playedPull && a.age >= 10 && "sol_trong_luc".equals(a.powerId)) {
                a.playedPull = true;
                mc.level.playLocalSound(x, y, z, SoundEvents.BEACON_AMBIENT, SoundSource.PLAYERS, 0.45f, 0.48f, false);
            }
            if (!a.playedBurst && a.age >= 17) {
                a.playedBurst = true;
                MagicAudio.play(a.powerId,a.spec.skills().size(),x,y,z);
                playBurstSound(mc, a, x, y, z);
            }
            if (!a.playedSlam && a.age >= 18 && "sol_trong_luc".equals(a.powerId)) {
                a.playedSlam = true;
                mc.level.playLocalSound(x, y, z, SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 0.72f, 0.48f, false);
                mc.level.playLocalSound(x, y, z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 0.48f, 0.42f, false);
            }
            if (a.age >= (a.shortForm?38:TOTAL_TICKS)) it.remove();
        }
    }

    private static void playBurstSound(Minecraft mc, ActiveAwaken a, double x, double y, double z) {
        if (mc.level == null) return;
        switch (a.powerId) {
            case "sol_cat_khong_gian" -> {
                mc.level.playLocalSound(x, y, z, SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.0f, 1.85f, false);
                mc.level.playLocalSound(x, y, z, SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 0.35f, 1.65f, false);
                mc.level.playLocalSound(x, y, z, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.45f, 1.75f, false);
            }
            case "sol_trong_luc" -> {}
            case "sol_hoa" -> {
                mc.level.playLocalSound(x, y, z, SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 0.9f, 0.75f, false);
                mc.level.playLocalSound(x, y, z, SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 0.85f, 0.85f, false);
            }
            case "sol_loi" -> {
                mc.level.playLocalSound(x, y, z, SoundEvents.TRIDENT_THUNDER.value(), SoundSource.PLAYERS, 0.85f, 1.35f, false);
                mc.level.playLocalSound(x, y, z, SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.PLAYERS, 0.35f, 1.45f, false);
            }
            case "sol_thuy" -> {
                mc.level.playLocalSound(x, y, z, SoundEvents.PLAYER_SPLASH_HIGH_SPEED, SoundSource.PLAYERS, 0.95f, 1.0f, false);
            }
            case "sol_bong_toi" -> {
                mc.level.playLocalSound(x, y, z, SoundEvents.WITHER_AMBIENT, SoundSource.PLAYERS, 0.45f, 0.65f, false);
                mc.level.playLocalSound(x, y, z, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.65f, 0.6f, false);
            }
            case "sol_anh_sang" -> {
                mc.level.playLocalSound(x, y, z, SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.7f, 1.35f, false);
                mc.level.playLocalSound(x, y, z, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.8f, 1.25f, false);
            }
            case "sol_bang" -> {
                mc.level.playLocalSound(x, y, z, SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 0.85f, 1.4f, false);
            }
            case "sol_gio" -> {
                mc.level.playLocalSound(x, y, z, SoundEvents.ENDER_DRAGON_FLAP, SoundSource.PLAYERS, 0.85f, 1.45f, false);
            }
            case "sol_moc" -> {
                mc.level.playLocalSound(x, y, z, SoundEvents.GRASS_BREAK, SoundSource.PLAYERS, 0.95f, 0.7f, false);
            }
            case "sol_thach" -> {
                mc.level.playLocalSound(x, y, z, SoundEvents.STONE_BREAK, SoundSource.PLAYERS, 1.0f, 0.55f, false);
                mc.level.playLocalSound(x, y, z, SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 0.45f, 0.65f, false);
            }
            default -> {
                SoundEvent ev = SoundEvents.AMETHYST_BLOCK_CHIME;
                mc.level.playLocalSound(x, y, z, ev, SoundSource.PLAYERS, 0.8f, 0.95f, false);
            }
        }
    }

    public static void renderWorld(PoseStack ps, Vec3 cam, float partialTick) {
        if (ACTIVE.isEmpty()) return;
        Minecraft mc = Minecraft.getInstance();
        MultiBufferSource.BufferSource buf = SolBlockModel.spellBuffers();
        Quaternionf camRot = mc.gameRenderer.getMainCamera().rotation();
        ps.pushPose();
        ps.translate(-cam.x, -cam.y, -cam.z);
        Matrix4f mat = ps.last().pose();

        for (ActiveAwaken a : ACTIVE) {
            float t = phase(a.age + partialTick);
            if (t > 42f) continue;

            int color = (a.spec != null) ? a.spec.themeColor() : 0xFFE6A0;
            float cr = ((color >> 16) & 255) / 255f;
            float cg = ((color >> 8) & 255) / 255f;
            float cb = (color & 255) / 255f;

            if (t > 28) continue;

            // Phase 3 (ticks 13..27): unmistakable 3D Blockbench signature burst + elements + debris!
            if (t >= 10f && t <= 20f) {
                float dt = t - 10f;
                float alpha = Math.max(0f, 1f - dt / 10f);
                float grow = Math.min(1f, dt / 3.0f);
                String modelName = switch (a.powerId) {
                    case "sol_hoa" -> "hoa_cau";
                    case "sol_nemea" -> "nemea";
                    case "sol_phan_than" -> "phan_than_du_than";
                    case "sol_cu_the" -> "cu_bua_dap";
                    case "sol_thuy" -> "song_than_3_tang";
                    case "sol_bang" -> "gai_bang_cum";
                    case "sol_trong_luc" -> "thien_thach_giang";
                    case "sol_khe_gio" -> "vong_thoi_gian_julius";
                    case "sol_anh_sang" -> "lang_kinh_quang";
                    case "sol_gio" -> "mat_xoay_vong";
                    case "sol_moc" -> "hoa_rung_thuc";
                    case "sol_thach" -> "cot_da_bazan";
                    case "sol_bong_toi" -> "gai_bong_toi";
                    case "sol_dich_chuyen" -> "dau_neo_dich_chuyen";
                    case "sol_ho_linh" -> "ho_linh_stand";
                    case "sol_kiem_linh" -> "kiem_linh_cam_tay";
                    case "sol_hat_nhan" -> "tam_bao_core";
                    case "sol_to_tuyen" -> "mui_kim_xa_to";
                    case "sol_fenrir" -> "vuot_bang_fenrir";
                    case "sol_roc" -> "long_vu_roc";
                    default -> "";
                };
                if (!modelName.isEmpty()) {
                    float targetH = "sol_ho_linh".equals(a.powerId) ? 2.0f : "sol_thien_thach".equals(a.powerId) ? 2.2f : 1.7f;
                    Vec3 pos = a.lastPos.add(0, "sol_ho_linh".equals(a.powerId) ? 0.3 : 1.35 + dt * 0.04, 0)
                        .subtract(a.lastFwd.scale(1.15));
                    ps.pushPose();
                    ps.translate(pos.x, pos.y, pos.z);
                    SolBlockModel.renderGrounded(modelName, ps, buf, targetH * (0.45f + 0.55f * grow), dt * 1.2f, 0f, alpha * 0.92f, FULL_BRIGHT, false);
                    ps.popPose();
                } else if ("sol_cat_khong_gian".equals(a.powerId)) {
                    Vec3 right = new Vec3(-a.lastFwd.z, 0, a.lastFwd.x);
                    Vec3 c = a.lastPos.add(0, 1.15, 0).add(a.lastFwd.scale(1.15));
                    SolVfxEngine.drawRibbon(buf, mat, SolVfxEngine.RIBBON_SLASH_WHITE,
                        List.of(c.subtract(right.scale(2.8 * grow)), c, c.add(right.scale(2.8 * grow))), 0.22f, 0xFFFFFF, alpha, 0f);
                    SolVfxEngine.drawRibbon(buf, mat, SolVfxEngine.RIBBON_SLASH_RED,
                        List.of(c.subtract(right.scale(2.0 * grow)).add(0, -0.35, 0), c, c.add(right.scale(2.0 * grow)).add(0, 0.35, 0)), 0.14f, 0xFF4040, alpha * 0.8f, 0f);
                } else if ("sol_loi".equals(a.powerId)) {
                    List<Vec3> bolt = new ArrayList<>();
                    Random rng = new Random(a.seed + 11);
                    for (int i = 0; i <= 6; i++) {
                        double py = a.lastPos.y + 0.2 + i * 0.95;
                        double jx = (i == 0 || i == 6) ? 0 : (rng.nextDouble() - 0.5) * 0.65;
                        double jz = (i == 0 || i == 6) ? 0 : (rng.nextDouble() - 0.5) * 0.65;
                        bolt.add(new Vec3(a.lastPos.x + jx, py, a.lastPos.z + jz));
                    }
                    SolVfxEngine.drawRibbon(buf, mat, SolVfxEngine.RIBBON_LIGHTNING, bolt, 0.11f, 0x9AE6FF, alpha, 0f);
                }
            }
        }
        buf.endBatch();
        ps.popPose();
    }

    public static void renderHud(GuiGraphics g, float partialTick) {
        if (ACTIVE.isEmpty()) return;
        Minecraft mc = Minecraft.getInstance();
        int w = g.guiWidth(), h = g.guiHeight();
        for (ActiveAwaken a : ACTIVE) {
            if (!a.isSelf) continue;
            float t = phase(a.age + partialTick);
            // Subtle edge-only dark vignette (center 72% stays crystal clear!)
            if (t < 22f) {
                float env = (t < 8f) ? (t / 8f) : Math.max(0f, 1f - (t - 8f) / 14f);
                int maxAlpha = (int) ((SolMagicClient.reducedFlash?28:88) * env);
                int borderX = Math.max(24, (int) (w * 0.14f));
                int borderY = Math.max(18, (int) (h * 0.14f));
                for (int s = 0; s < 4; s++) {
                    int al = (int) (maxAlpha * (1f - (float) s / 4));
                    int col = (al << 24) | 0x08060B;
                    int x0 = s * borderX / 4, x1 = (s + 1) * borderX / 4;
                    int y0 = s * borderY / 4, y1 = (s + 1) * borderY / 4;
                    g.fill(x0, 0, x1, h, col);
                    g.fill(w - x1, 0, w - x0, h, col);
                    g.fill(x1, y0, w - x1, y1, col);
                    g.fill(x1, h - y1, w - x1, h - y0, col);
                }
            }
            if (t >= 21f && t <= 76f) {
                float alpha = (t < 27f) ? (t - 21f) / 6f : (t > 62f ? Math.max(0f, (76f - t) / 14f) : 1f);
                int ab = Math.clamp((int) (alpha * 255f), 8, 255);
                String name = (a.spec != null) ? a.spec.name() : a.powerId;
                int theme = (a.spec != null) ? a.spec.themeColor() : 0xFFD47B;
                int cy=h-69, cx=w/2;
                String sub = (a.spec.title() != null && !a.spec.title().isEmpty())
                    ? "« " + a.spec.title() + " »  ·  " + a.spec.passive().name()
                    : "Nội tại  ·  " + a.spec.passive().name();
                int half=Math.min(w/2-8,Math.max(94,Math.max(mc.font.width("Thức tỉnh  ·  "+name),mc.font.width(sub))/2+24));
                int reveal=(int)(half*(1-Math.pow(1-alpha,3)));
                if (alpha <= 0.38f || reveal < 4) continue;
                g.fillGradient(cx-reveal,cy-14,cx+reveal,cy+15,(int)(alpha*221)<<24|0x0b0916,(int)(alpha*183)<<24|0x181222);
                int rim=(ab<<24)|(theme&0xffffff);
                g.fill(cx-reveal,cy-15,cx+reveal,cy-14,rim);
                g.fill(cx-reveal,cy+15,cx+reveal,cy+16,rim);
                {
                    SolSkillWheel.disc(g,cx,cy-20,13,rim);
                    SolSkillWheel.disc(g,cx,cy-20,12,0xff151020);
                    g.blit(SolSkillWheel.sigil(a.spec),cx-8,cy-28,0f,0f,16,16,16,16);
                    String title="Thức tỉnh  ·  "+name;
                    float k=SolMagicClient.reducedFlash?0:Math.max(0,1-(t-23)/14f);
                    int width=mc.font.width(title);
                    int x=cx-width/2;
                    for(int j=0;j<title.length();j++){
                        String ch=title.substring(j,j+1);
                        int dx=0,dy=0,ink=0xffe3ae;
                        double f=j/(double)title.length();
                        switch(a.spec.slug()){
                            case "hoa" -> {dy=(int)(k*7*Math.sin(j+t));if(k>f)ink=0xff6b2d;}
                            case "loi" -> {dx=(int)(k*3*Math.cos(j*t));dy=(int)(k*3*Math.sin(j*t));}
                            case "thuy","gio" -> dy=(int)(5*k*Math.sin(f*10+t*.6));
                            case "moc","thach","bang" -> dy=(int)(k*(j%2==0?6:-6));
                            case "cat_khong_gian" -> dy=(int)((f<.5?-6:6)*k);
                            case "trong_luc","dich_chuyen" -> dx=(int)((f-.5)*54*k);
                            case "khe_gio" -> {if(f>1-k)ink=0xa48249;}
                            case "to_tuyen" -> {if(k>f)g.fill(x,cy-11,x+1,cy+10,rim);}
                            case "phan_than" -> {if(k>.1)g.drawString(mc.font,ch,x+(int)(k*12),cy-5,0x777cbaff,false);}
                            case "fenrir","nemea","roc" -> dy=(int)(k*6*Math.cos(j*.82));
                            case "ho_linh","anh_sang","bong_toi" -> {if(k>.35)ink=(theme&0xffffff)|0x727272;}
                        }
                        g.drawString(mc.font,ch,x+dx,cy-5,(ab<<24)|ink,true);
                        x+=mc.font.width(ch);
                    }
                    g.drawCenteredString(mc.font,sub,cx,cy+5,(ab<<24)|0xe7e1f7);
                }
            }
        }
    }

    private static void drawRibbon(MultiBufferSource buf, ResourceLocation tex, Matrix4f mat, Vec3 c, Vec3 u, Vec3 v, float a) {
        if (a <= 0.02f) return;
        VertexConsumer vc = buf.getBuffer(RenderType.entityTranslucent(tex));
        Vec3 p0 = c.subtract(u).subtract(v), p1 = c.add(u).subtract(v), p2 = c.add(u).add(v), p3 = c.subtract(u).add(v);
        quad(vc, mat, (float) p0.x, (float) p0.y, (float) p0.z, (float) p1.x, (float) p1.y, (float) p1.z, (float) p2.x, (float) p2.y, (float) p2.z, (float) p3.x, (float) p3.y, (float) p3.z, 0, 1, 1, 0, 1, 1, 1, a);
    }

    private static void drawStar(MultiBufferSource buf, PoseStack ps, Quaternionf camRot, Vec3 pos, float sz, float a, float r, float g, float b) {
        if (a <= 0.02f) return;
        ps.pushPose();
        ps.translate(pos.x, pos.y, pos.z);
        ps.mulPose(camRot);
        Matrix4f m = ps.last().pose();
        VertexConsumer vc = buf.getBuffer(RenderType.entityTranslucent(TEX_FAINT_SPARK));
        float l = sz * 0.5f, t = sz * 0.09f;
        quad(vc, m, -l, -t, 0, l, -t, 0, l, t, 0, -l, t, 0, 0, 1, 1, 0, r, g, b, a);
        quad(vc, m, -t, -l, 0, t, -l, 0, t, l, 0, -t, l, 0, 0, 1, 1, 0, r, g, b, a);
        ps.popPose();
    }

    private static void billboard(MultiBufferSource buf, PoseStack ps, Quaternionf camRot, ResourceLocation tex, float x, float y, float z, float size, float u0, float uSpan, float r, float g, float b, float a) {
        if (a <= 0.02f) return;
        ps.pushPose();
        ps.translate(x, y, z);
        ps.mulPose(camRot);
        Matrix4f m = ps.last().pose();
        VertexConsumer vc = buf.getBuffer(RenderType.entityTranslucent(tex));
        float s = size * 0.5f;
        quad(vc, m, -s, -s, 0, s, -s, 0, s, s, 0, -s, s, 0, u0, 1f, u0 + uSpan, 0f, r, g, b, a);
        ps.popPose();
    }

    private static void quad(VertexConsumer vc, Matrix4f m, float x0, float y0, float z0, float x1, float y1, float z1, float x2, float y2, float z2, float x3, float y3, float z3, float u0, float v0, float u1, float v1, float r, float g, float b, float a) {
        vc.addVertex(m, x0, y0, z0).setColor(r, g, b, a).setUv(u0, v0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULL_BRIGHT).setNormal(0, 1, 0);
        vc.addVertex(m, x1, y1, z1).setColor(r, g, b, a).setUv(u1, v0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULL_BRIGHT).setNormal(0, 1, 0);
        vc.addVertex(m, x2, y2, z2).setColor(r, g, b, a).setUv(u1, v1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULL_BRIGHT).setNormal(0, 1, 0);
        vc.addVertex(m, x3, y3, z3).setColor(r, g, b, a).setUv(u0, v1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULL_BRIGHT).setNormal(0, 1, 0);
    }
}
