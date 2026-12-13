package sol;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import yesman.epicfight.api.client.event.EpicFightClientEventHooks;
import yesman.epicfight.api.utils.math.MathUtils;
import yesman.epicfight.api.utils.math.OpenMatrix4f;
import yesman.epicfight.api.utils.math.Vec3f;
import yesman.epicfight.client.renderer.patched.entity.PatchedLivingEntityRenderer;
import yesman.epicfight.client.renderer.patched.layer.PatchedLayer;
import yesman.epicfight.client.world.capabilites.entitypatch.player.AbstractClientPlayerPatch;

public class RaceVisualLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private static final ResourceLocation WHITE = ResourceLocation.fromNamespaceAndPath("solrpg", "textures/misc/white.png");
    private static final float P = 1.0f / 16.0f;
    static int previewRace, previewTier;

    public RaceVisualLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
        super(parent);
    }

    public static void register(IEventBus bus) {
        bus.addListener((EntityRenderersEvent.AddLayers e) -> {
            try {
                var addLayer = LivingEntityRenderer.class.getDeclaredMethod("addLayer", RenderLayer.class);
                addLayer.setAccessible(true);
                for (PlayerSkin.Model skin : e.getSkins()) {
                    if (e.getSkin(skin) instanceof PlayerRenderer pr) {
                        addLayer.invoke(pr, new RaceVisualLayer(pr));
                    }
                }
            } catch (Throwable ignored) {}
        });
        try {
            EpicFightClientEventHooks.Registry.MODIFY_PATCHED_ENTITY.registerEvent(ev -> {
                if (ev.get(EntityType.PLAYER) instanceof PatchedLivingEntityRenderer plr) {
                    plr.addPatchedLayerAlways(RaceVisualLayer.class, new EpicFightLayer());
                }
            });
        } catch (Throwable ignored) {}
    }

    @Override
    public void render(PoseStack ps, MultiBufferSource buf, int light, AbstractClientPlayer player,
                       float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        int[] rt = getRaceTier(player);
        if (rt == null) return;
        int race = rt[0], tier = rt[1];

        // Batch solid pass then emissive pass (at most 2 RenderType switches per frame)
        for (int pass = 0; pass < 2; pass++) {
            boolean emissive = pass == 1;
            VertexConsumer vc = buf.getBuffer(emissive ? RenderType.entityTranslucentEmissive(WHITE) : RenderType.entityCutoutNoCull(WHITE));

            ps.pushPose();
            getParentModel().head.translateAndRotate(ps);
            renderHead(vc, emissive, player, race, tier, ps, light, ageInTicks);
            ps.popPose();

            ps.pushPose();
            getParentModel().body.translateAndRotate(ps);
            renderBody(vc, emissive, player, race, tier, ps, light, ageInTicks);
            ps.popPose();
        }
    }

    private static int[] getRaceTier(AbstractClientPlayer player) {
        if (player == null || player.isInvisible()) return null;
        if (player != Minecraft.getInstance().player) return null;
        if (previewRace >= 1 && previewRace <= 9) {
            return new int[]{previewRace, Math.clamp(previewTier, 1, 3)};
        }
        if (Panel.state == null) return null;
        int race = Panel.state[1];
        if (race < 1 || race > 9) return null;
        int tier = Math.clamp(Panel.tierOf(Panel.state, race), 1, 3);
        return new int[]{race, tier};
    }

    public static class EpicFightLayer extends PatchedLayer<AbstractClientPlayer, AbstractClientPlayerPatch<AbstractClientPlayer>, PlayerModel<AbstractClientPlayer>, RaceVisualLayer> {
        @Override
        protected void renderLayer(AbstractClientPlayerPatch<AbstractClientPlayer> patch, AbstractClientPlayer player,
                                   RaceVisualLayer originalLayer, PoseStack ps, MultiBufferSource buf, int light,
                                   OpenMatrix4f[] poses, float bob, float yRot, float xRot, float partialTicks) {
            int[] rt = getRaceTier(player);
            if (rt == null || poses == null || poses.length < 10) return;
            int race = rt[0], tier = rt[1];
            float age = player.tickCount + partialTicks;

            OpenMatrix4f headMat = new OpenMatrix4f()
                    .scale(new Vec3f(-1.0f, -1.0f, 1.0f))
                    .mulFront(poses[9])
                    .translate(0.0f, 0.02f, 0.0f);
            OpenMatrix4f bodyMat = new OpenMatrix4f()
                    .scale(new Vec3f(-1.0f, -1.0f, 1.0f))
                    .translate(new Vec3f(0.0f, -0.5f, 0.0f))
                    .mulFront(poses[8]);

            for (int pass = 0; pass < 2; pass++) {
                boolean emissive = pass == 1;
                VertexConsumer vc = buf.getBuffer(emissive ? RenderType.entityTranslucentEmissive(WHITE) : RenderType.entityCutoutNoCull(WHITE));

                ps.pushPose();
                MathUtils.mulStack(ps, headMat);
                renderHead(vc, emissive, player, race, tier, ps, light, age);
                ps.popPose();

                ps.pushPose();
                MathUtils.mulStack(ps, bodyMat);
                renderBody(vc, emissive, player, race, tier, ps, light, age);
                ps.popPose();
            }
        }
    }

    private static void renderHead(VertexConsumer vc, boolean emissivePass, AbstractClientPlayer p, int race, int tier, PoseStack ps, int light, float age) {
        switch (race) {
            case 1 -> {
                box(vc, emissivePass, true, ps, -1.0f, -7.2f, -4.15f, 2.0f, 1.2f, 0.2f, 1f, 0.85f, 0.35f, 0.9f, LightTexture.FULL_BRIGHT);
                if (tier >= 2) {
                    ps.pushPose();
                    ps.translate(0, -10.5f * P, 2.0f * P);
                    ps.mulPose(Axis.XP.rotationDegrees(25f));
                    ps.mulPose(Axis.YP.rotationDegrees(tier == 3 ? age * 1.4f : 0f));
                    ring(vc, emissivePass, true, ps, 8, 5.2f, 0.6f, 0.5f, 1f, 0.84f, 0.3f, 0.9f, LightTexture.FULL_BRIGHT);
                    ps.popPose();
                }
                if (tier == 3) {
                    for (int i = 0; i < 4; i++) {
                        ps.pushPose();
                        ps.mulPose(Axis.YP.rotationDegrees(45f + i * 90f));
                        box(vc, emissivePass, true, ps, -0.5f, -10.2f, -4.2f, 1.0f, 2.5f, 0.6f, 1f, 0.9f, 0.4f, 0.95f, LightTexture.FULL_BRIGHT);
                        ps.popPose();
                    }
                    box(vc, emissivePass, false, ps, -4.2f, -8.3f, -4.2f, 8.4f, 0.7f, 8.4f, 0.95f, 0.76f, 0.25f, 1f, light);
                }
            }
            case 2 -> {
                for (int side : new int[]{-1, 1}) {
                    ps.pushPose();
                    ps.translate(side * 4.1f * P, -5.2f * P, -0.5f * P);
                    ps.mulPose(Axis.ZP.rotationDegrees(side * 30f));
                    ps.mulPose(Axis.YP.rotationDegrees(-side * 20f));
                    box(vc, emissivePass, false, ps, -0.4f, -2.5f, -0.5f, 0.8f, 2.8f, 1.2f, 0.92f, 0.95f, 1.0f, 1f, light);
                    if (tier >= 2) {
                        box(vc, emissivePass, true, ps, -0.3f, -3.8f, -0.3f, 0.6f, 1.6f, 0.8f, 0.45f, 0.82f, 1.0f, 0.9f, LightTexture.FULL_BRIGHT);
                    }
                    ps.popPose();
                }
                if (tier == 3) {
                    ps.pushPose();
                    ps.translate(0, -8.2f * P, -1.5f * P);
                    ps.mulPose(Axis.XP.rotationDegrees(-25f));
                    box(vc, emissivePass, true, ps, -0.6f, -3.2f, -0.5f, 1.2f, 3.2f, 1.6f, 1.0f, 0.82f, 0.25f, 0.95f, LightTexture.FULL_BRIGHT);
                    ps.popPose();
                }
            }
            case 3 -> {
                float beardLen = tier == 1 ? 3.5f : tier == 2 ? 6.5f : 8.5f;
                box(vc, emissivePass, false, ps, -2.8f, -0.5f, -4.3f, 5.6f, beardLen, 1.4f, 0.48f, 0.25f, 0.12f, 1f, light);
                box(vc, emissivePass, false, ps, -1.6f, -1.2f, -4.5f, 3.2f, 1.2f, 1.2f, 0.42f, 0.21f, 0.10f, 1f, light);
                if (tier >= 2) {
                    box(vc, emissivePass, false, ps, -1.2f, 3.2f, -4.5f, 2.4f, 1.2f, 1.6f, 0.85f, 0.58f, 0.22f, 1f, light);
                    box(vc, emissivePass, false, ps, -4.1f, -6.8f, -4.4f, 8.2f, 1.6f, 8.8f, 0.45f, 0.30f, 0.18f, 1f, light);
                    box(vc, emissivePass, true, ps, -3.0f, -6.6f, -4.6f, 2.2f, 1.2f, 0.4f, 1.0f, 0.72f, 0.22f, 0.95f, LightTexture.FULL_BRIGHT);
                    box(vc, emissivePass, true, ps, 0.8f, -6.6f, -4.6f, 2.2f, 1.2f, 0.4f, 1.0f, 0.72f, 0.22f, 0.95f, LightTexture.FULL_BRIGHT);
                }
                if (tier == 3) {
                    box(vc, emissivePass, true, ps, -1.0f, 5.8f, -4.45f, 2.0f, 2.8f, 1.5f, 1.0f, 0.5f, 0.15f, 0.85f, LightTexture.FULL_BRIGHT);
                    box(vc, emissivePass, false, ps, -4.2f, -8.8f, -4.2f, 8.4f, 1.2f, 8.4f, 0.88f, 0.62f, 0.24f, 1f, light);
                }
            }
            case 4 -> {
                for (int side : new int[]{-1, 1}) {
                    ps.pushPose();
                    ps.translate(side * 2.6f * P, -8.0f * P, -0.5f * P);
                    ps.mulPose(Axis.ZP.rotationDegrees(side * (tier == 1 ? 14f : 22f)));
                    ps.mulPose(Axis.XP.rotationDegrees(-12f));
                    float h = tier == 1 ? 2.8f : tier == 2 ? 4.5f : 6.2f;
                    box(vc, emissivePass, true, ps, -0.65f, -h, -0.65f, 1.3f, h, 1.3f, 0.45f, 0.88f, 1.0f, 0.88f, LightTexture.FULL_BRIGHT);
                    if (tier >= 2) {
                        ps.translate(0, -h * P, 0);
                        ps.mulPose(Axis.XP.rotationDegrees(28f));
                        box(vc, emissivePass, true, ps, -0.45f, -2.8f, -0.45f, 0.9f, 2.8f, 0.9f, 0.7f, 0.96f, 1.0f, 0.92f, LightTexture.FULL_BRIGHT);
                    }
                    ps.popPose();
                }
                if (tier >= 2) {
                    box(vc, emissivePass, true, ps, -2.8f, -4.6f, -4.06f, 1.6f, 0.9f, 0.1f, 0.35f, 0.92f, 1.0f, 0.95f, LightTexture.FULL_BRIGHT);
                    box(vc, emissivePass, true, ps, 1.2f, -4.6f, -4.06f, 1.6f, 0.9f, 0.1f, 0.35f, 0.92f, 1.0f, 0.95f, LightTexture.FULL_BRIGHT);
                }
                if (tier == 3) {
                    box(vc, emissivePass, true, ps, -1.0f, -10.8f, -4.2f, 2.0f, 2.6f, 0.8f, 0.55f, 0.95f, 1.0f, 0.9f, LightTexture.FULL_BRIGHT);
                }
            }
            case 5 -> {
                if (tier >= 2) {
                    box(vc, emissivePass, true, ps, -2.8f, -4.6f, -4.06f, 1.7f, 0.95f, 0.1f, 1.0f, 0.48f, 0.1f, 0.95f, LightTexture.FULL_BRIGHT);
                    box(vc, emissivePass, true, ps, 1.1f, -4.6f, -4.06f, 1.7f, 0.95f, 0.1f, 1.0f, 0.48f, 0.1f, 0.95f, LightTexture.FULL_BRIGHT);
                }
                if (tier == 3) {
                    for (int side : new int[]{-1, 1}) {
                        ps.pushPose();
                        ps.translate(side * 3.0f * P, -8.0f * P, 0);
                        ps.mulPose(Axis.ZP.rotationDegrees(side * 15f));
                        box(vc, emissivePass, false, ps, -0.9f, -3.2f, -0.9f, 1.8f, 3.2f, 1.8f, 0.25f, 0.24f, 0.28f, 1f, light);
                        box(vc, emissivePass, true, ps, -0.5f, -4.2f, -0.5f, 1.0f, 1.2f, 1.0f, 1.0f, 0.72f, 0.2f, 0.95f, LightTexture.FULL_BRIGHT);
                        ps.popPose();
                    }
                }
            }
            case 6 -> {
                for (int side : new int[]{-1, 1}) {
                    ps.pushPose();
                    ps.translate(side * 4.05f * P, -4.0f * P, 0.2f * P);
                    ps.mulPose(Axis.YP.rotationDegrees(-side * 38f));
                    float w = tier == 1 ? 2.6f : tier == 2 ? 4.0f : 5.2f;
                    float h = tier == 1 ? 3.2f : tier == 2 ? 4.4f : 5.4f;
                    box(vc, emissivePass, tier >= 2, ps, side > 0 ? 0f : -w, -h * 0.5f, -0.25f, w, h, 0.5f,
                            0.18f, 0.78f, 0.92f, tier >= 2 ? 0.9f : 1f, tier >= 2 ? LightTexture.FULL_BRIGHT : light);
                    ps.popPose();
                }
                if (tier == 3) {
                    box(vc, emissivePass, true, ps, -1.8f, -10.4f, -4.1f, 0.8f, 2.4f, 0.8f, 0.25f, 0.95f, 0.9f, 0.95f, LightTexture.FULL_BRIGHT);
                    box(vc, emissivePass, true, ps, -0.4f, -11.2f, -4.1f, 0.8f, 3.2f, 0.8f, 0.4f, 1.0f, 0.95f, 0.95f, LightTexture.FULL_BRIGHT);
                    box(vc, emissivePass, true, ps, 1.0f, -10.4f, -4.1f, 0.8f, 2.4f, 0.8f, 0.25f, 0.95f, 0.9f, 0.95f, LightTexture.FULL_BRIGHT);
                }
            }
            case 7 -> {
                float earLen = tier == 1 ? 4.5f : tier == 2 ? 7.0f : 9.5f;
                for (int side : new int[]{-1, 1}) {
                    ps.pushPose();
                    ps.translate(side * 3.9f * P, -4.4f * P, -0.4f * P);
                    ps.mulPose(Axis.YP.rotationDegrees(-side * 28f));
                    ps.mulPose(Axis.ZP.rotationDegrees(side * 16f));
                    float x0 = side > 0 ? 0f : -earLen;
                    box(vc, emissivePass, false, ps, x0 * 0.65f, -0.9f, -0.45f, earLen * 0.65f, 1.8f, 0.9f, 0.96f, 0.82f, 0.70f, 1f, light);
                    float tipX = side > 0 ? earLen * 0.60f : -earLen;
                    box(vc, emissivePass, false, ps, tipX, -0.5f, -0.3f, earLen * 0.40f, 1.0f, 0.6f, 0.98f, 0.85f, 0.73f, 1f, light);
                    if (tier == 3) {
                        float cuffX = side > 0 ? earLen * 0.45f : -earLen * 0.45f - 0.9f;
                        box(vc, emissivePass, true, ps, cuffX, -1.05f, -0.55f, 0.9f, 2.1f, 1.1f, 1.0f, 0.84f, 0.25f, 0.95f, LightTexture.FULL_BRIGHT);
                    }
                    ps.popPose();
                }
                if (tier >= 2) {
                    box(vc, emissivePass, false, ps, -4.15f, -7.2f, -4.15f, 8.3f, 0.9f, 8.3f, 0.28f, 0.72f, 0.32f, 1f, light);
                    box(vc, emissivePass, true, ps, -2.8f, -4.6f, -4.06f, 1.6f, 0.9f, 0.1f, 0.3f, 1.0f, 0.55f, 0.95f, LightTexture.FULL_BRIGHT);
                    box(vc, emissivePass, true, ps, 1.2f, -4.6f, -4.06f, 1.6f, 0.9f, 0.1f, 0.3f, 1.0f, 0.55f, 0.95f, LightTexture.FULL_BRIGHT);
                }
                if (tier == 3) {
                    for (int side : new int[]{-1, 1}) {
                        ps.pushPose();
                        ps.translate(side * 2.5f * P, -8.0f * P, -1.0f * P);
                        ps.mulPose(Axis.ZP.rotationDegrees(side * 22f));
                        box(vc, emissivePass, false, ps, -0.45f, -4.2f, -0.45f, 0.9f, 4.2f, 0.9f, 0.45f, 0.32f, 0.18f, 1f, light);
                        box(vc, emissivePass, true, ps, -0.9f, -4.8f, -0.9f, 1.8f, 1.2f, 1.8f, 0.55f, 1.0f, 0.72f, 0.92f, LightTexture.FULL_BRIGHT);
                        ps.popPose();
                    }
                }
            }
            case 8 -> {
                for (int side : new int[]{-1, 1}) {
                    ps.pushPose();
                    ps.translate(side * 2.4f * P, -7.9f * P, -1.2f * P);
                    ps.mulPose(Axis.XP.rotationDegrees(tier == 1 ? 15f : 25f));
                    ps.mulPose(Axis.ZP.rotationDegrees(side * (tier == 1 ? 18f : 28f)));
                    float h = tier == 1 ? 2.6f : tier == 2 ? 4.2f : 5.8f;
                    box(vc, emissivePass, false, ps, -0.65f, -h, -0.65f, 1.3f, h, 1.3f, 0.18f, 0.05f, 0.08f, 1f, light);
                    if (tier >= 2) {
                        ps.translate(0, -h * P, 0);
                        ps.mulPose(Axis.XP.rotationDegrees(-35f));
                        box(vc, emissivePass, tier == 3, ps, -0.45f, -2.8f, -0.45f, 0.9f, 2.8f, 0.9f,
                                0.92f, 0.15f, 0.22f, 0.95f, tier == 3 ? LightTexture.FULL_BRIGHT : light);
                    }
                    ps.popPose();
                }
                if (tier >= 2) {
                    box(vc, emissivePass, true, ps, -2.8f, -4.6f, -4.06f, 1.7f, 0.95f, 0.1f, 1.0f, 0.12f, 0.2f, 0.95f, LightTexture.FULL_BRIGHT);
                    box(vc, emissivePass, true, ps, 1.1f, -4.6f, -4.06f, 1.7f, 0.95f, 0.1f, 1.0f, 0.12f, 0.2f, 0.95f, LightTexture.FULL_BRIGHT);
                }
            }
            case 9 -> {
                for (int side : new int[]{-1, 1}) {
                    ps.pushPose();
                    ps.translate(side * 2.5f * P, -7.8f * P, 0.5f * P);
                    ps.mulPose(Axis.XP.rotationDegrees(-42f));
                    ps.mulPose(Axis.ZP.rotationDegrees(side * 16f));
                    float h = tier == 1 ? 3.2f : tier == 2 ? 5.2f : 7.0f;
                    box(vc, emissivePass, tier == 3, ps, -0.7f, -h, -0.7f, 1.4f, h, 1.4f,
                            tier == 1 ? 0.55f : 0.95f, tier == 1 ? 0.36f : 0.72f, 0.18f, 1f,
                            tier == 3 ? LightTexture.FULL_BRIGHT : light);
                    ps.popPose();
                }
                if (tier >= 2) {
                    box(vc, emissivePass, true, ps, -2.8f, -4.6f, -4.06f, 1.7f, 0.95f, 0.1f, 1.0f, 0.76f, 0.15f, 0.95f, LightTexture.FULL_BRIGHT);
                    box(vc, emissivePass, true, ps, 1.1f, -4.6f, -4.06f, 1.7f, 0.95f, 0.1f, 1.0f, 0.76f, 0.15f, 0.95f, LightTexture.FULL_BRIGHT);
                }
            }
        }
    }

    private static void renderBody(VertexConsumer vc, boolean emissivePass, AbstractClientPlayer p, int race, int tier, PoseStack ps, int light, float age) {
        float flap = (p.onGround() ? 8f : 26f) + Mth.sin(age * (p.onGround() ? 0.12f : 0.35f)) * (p.onGround() ? 4f : 14f);

        switch (race) {
            case 1 -> {
                if (tier >= 2) {
                    box(vc, emissivePass, false, ps, -5.8f, -0.4f, -2.2f, 2.2f, 1.2f, 4.4f, 0.95f, 0.78f, 0.28f, 1f, light);
                    box(vc, emissivePass, false, ps, 3.6f, -0.4f, -2.2f, 2.2f, 1.2f, 4.4f, 0.95f, 0.78f, 0.28f, 1f, light);
                }
                if (tier == 3) {
                    ps.pushPose();
                    ps.translate(0, 4.5f * P, 3.2f * P);
                    ps.mulPose(Axis.ZP.rotationDegrees(age * 0.9f));
                    ring(vc, emissivePass, true, ps, 8, 8.5f, 0.8f, 0.6f, 1.0f, 0.82f, 0.28f, 0.85f, LightTexture.FULL_BRIGHT);
                    ps.popPose();
                }
            }
            case 2 -> {
                float span = tier == 1 ? 8f : tier == 2 ? 12f : 16f;
                for (int side : new int[]{-1, 1}) {
                    ps.pushPose();
                    ps.translate(side * 1.8f * P, 2.0f * P, 2.2f * P);
                    ps.mulPose(Axis.YP.rotationDegrees(-side * (22f + flap)));
                    ps.mulPose(Axis.ZP.rotationDegrees(side * 10f));
                    float x0 = side > 0 ? 0f : -span;
                    box(vc, emissivePass, false, ps, x0, -1.0f, -0.35f, span, 4.5f, 0.7f, 0.94f, 0.96f, 1.0f, 1f, light);
                    if (tier >= 2) {
                        box(vc, emissivePass, false, ps, side > 0 ? 1.5f : -span + 1.5f, 3.0f, -0.25f, span * 0.8f, 3.8f, 0.5f, 0.65f, 0.85f, 1.0f, 1f, light);
                    }
                    if (tier == 3) {
                        box(vc, emissivePass, true, ps, side > 0 ? span * 0.72f : -span, -1.2f, -0.4f, span * 0.28f, 5.2f, 0.8f, 1.0f, 0.82f, 0.25f, 0.92f, LightTexture.FULL_BRIGHT);
                    }
                    ps.popPose();
                }
                if (tier >= 2) {
                    ps.pushPose();
                    ps.translate(0, 10.5f * P, 2.2f * P);
                    ps.mulPose(Axis.XP.rotationDegrees(55f));
                    box(vc, emissivePass, false, ps, -2.5f, 0f, -0.3f, 5.0f, 6.0f, 0.6f, 0.85f, 0.92f, 1.0f, 1f, light);
                    ps.popPose();
                }
            }
            case 3 -> {
                if (tier >= 2) {
                    box(vc, emissivePass, false, ps, -6.2f, -0.4f, -2.4f, 2.4f, 2.4f, 4.8f, 0.42f, 0.44f, 0.48f, 1f, light);
                    box(vc, emissivePass, false, ps, 3.8f, -0.4f, -2.4f, 2.4f, 2.4f, 4.8f, 0.42f, 0.44f, 0.48f, 1f, light);
                }
                if (tier == 3) {
                    box(vc, emissivePass, true, ps, -5.8f, 0.2f, -2.5f, 1.6f, 1.2f, 5.0f, 1.0f, 0.52f, 0.15f, 0.9f, LightTexture.FULL_BRIGHT);
                    box(vc, emissivePass, true, ps, 4.2f, 0.2f, -2.5f, 1.6f, 1.2f, 5.0f, 1.0f, 0.52f, 0.15f, 0.9f, LightTexture.FULL_BRIGHT);
                }
            }
            case 4 -> {
                if (tier >= 2) {
                    for (int side : new int[]{-1, 1}) {
                        ps.pushPose();
                        ps.translate(side * 4.8f * P, 0.2f * P, 0);
                        ps.mulPose(Axis.ZP.rotationDegrees(side * 28f));
                        box(vc, emissivePass, true, ps, -0.8f, -3.5f, -0.8f, 1.6f, 3.5f, 1.6f, 0.48f, 0.9f, 1.0f, 0.85f, LightTexture.FULL_BRIGHT);
                        ps.popPose();
                    }
                }
                if (tier == 3) {
                    for (int i = 0; i < 4; i++) {
                        float ang = age * 0.06f + i * (Mth.HALF_PI);
                        ps.pushPose();
                        ps.translate(Mth.cos(ang) * 7.5f * P, (4.0f + Mth.sin(ang * 2f) * 2.0f) * P, (4.5f + Mth.sin(ang) * 2.5f) * P);
                        ps.mulPose(Axis.YP.rotationDegrees(age * 2f));
                        box(vc, emissivePass, true, ps, -0.8f, -1.6f, -0.8f, 1.6f, 3.2f, 1.6f, 0.6f, 0.95f, 1.0f, 0.9f, LightTexture.FULL_BRIGHT);
                        ps.popPose();
                    }
                }
            }
            case 5 -> {
                box(vc, emissivePass, false, ps, -6.2f, -0.5f, -2.5f, 2.6f, 2.8f, 5.0f, 0.26f, 0.25f, 0.28f, 1f, light);
                box(vc, emissivePass, false, ps, 3.6f, -0.5f, -2.5f, 2.6f, 2.8f, 5.0f, 0.26f, 0.25f, 0.28f, 1f, light);
                if (tier >= 2) {
                    for (int side : new int[]{-1, 1}) {
                        ps.pushPose();
                        ps.translate(side * 5.2f * P, -0.4f * P, 0);
                        ps.mulPose(Axis.ZP.rotationDegrees(side * 20f));
                        box(vc, emissivePass, true, ps, -0.7f, -3.0f, -0.7f, 1.4f, 3.0f, 1.4f, 1.0f, 0.72f, 0.2f, 0.92f, LightTexture.FULL_BRIGHT);
                        ps.popPose();
                    }
                }
                if (tier == 3) {
                    box(vc, emissivePass, true, ps, -1.5f, 3.0f, -2.25f, 3.0f, 3.0f, 0.5f, 1.0f, 0.68f, 0.15f, 0.95f, LightTexture.FULL_BRIGHT);
                    ps.pushPose();
                    ps.translate(0, 5.5f * P, 3.6f * P);
                    ps.mulPose(Axis.ZP.rotationDegrees(-age * 0.7f));
                    ring(vc, emissivePass, false, ps, 6, 9.0f, 1.4f, 1.2f, 0.28f, 0.26f, 0.30f, 1f, light);
                    ps.popPose();
                }
            }
            case 6 -> {
                if (tier >= 2) {
                    box(vc, emissivePass, true, ps, -0.35f, 1.0f, 2.0f, 0.7f, 7.5f, 2.6f, 0.15f, 0.85f, 0.95f, 0.88f, LightTexture.FULL_BRIGHT);
                }
                if (tier == 3) {
                    ps.pushPose();
                    ps.translate(0, 10.5f * P, 2.2f * P);
                    ps.mulPose(Axis.XP.rotationDegrees(62f));
                    ps.mulPose(Axis.YP.rotationDegrees(Mth.sin(age * 0.2f) * 14f));
                    box(vc, emissivePass, true, ps, -0.35f, 0f, -0.5f, 0.7f, 7.5f, 3.0f, 0.22f, 0.95f, 1.0f, 0.9f, LightTexture.FULL_BRIGHT);
                    ps.popPose();
                }
            }
            case 8 -> {
                ps.pushPose();
                ps.translate(0, 10.5f * P, 2.1f * P);
                ps.mulPose(Axis.XP.rotationDegrees(58f));
                ps.mulPose(Axis.ZP.rotationDegrees(Mth.sin(age * 0.18f) * 18f));
                box(vc, emissivePass, false, ps, -0.45f, 0f, -0.45f, 0.9f, 8.5f, 0.9f, 0.16f, 0.04f, 0.08f, 1f, light);
                box(vc, emissivePass, tier == 3, ps, -1.2f, 8.0f, -0.45f, 2.4f, 2.2f, 0.9f,
                        0.92f, 0.12f, 0.22f, 0.95f, tier == 3 ? LightTexture.FULL_BRIGHT : light);
                ps.popPose();
                if (tier >= 2) {
                    float span = tier == 2 ? 11.5f : 15.5f;
                    for (int side : new int[]{-1, 1}) {
                        ps.pushPose();
                        ps.translate(side * 1.8f * P, 2.2f * P, 2.2f * P);
                        ps.mulPose(Axis.YP.rotationDegrees(-side * (24f + flap * 0.75f)));
                        float x0 = side > 0 ? 0f : -span;
                        box(vc, emissivePass, false, ps, x0, -0.8f, -0.25f, span, 6.2f, 0.5f, 0.12f, 0.04f, 0.08f, 1f, light);
                        box(vc, emissivePass, tier == 3, ps, x0, -1.4f, -0.35f, span, 0.9f, 0.7f,
                                0.88f, 0.12f, 0.22f, 0.95f, tier == 3 ? LightTexture.FULL_BRIGHT : light);
                        ps.popPose();
                    }
                }
                if (tier == 3) {
                    ps.pushPose();
                    ps.translate(0, 4.5f * P, 3.0f * P);
                    ps.mulPose(Axis.ZP.rotationDegrees(-age * 1.1f));
                    ring(vc, emissivePass, true, ps, 6, 7.8f, 0.6f, 0.5f, 0.95f, 0.12f, 0.24f, 0.85f, LightTexture.FULL_BRIGHT);
                    ps.popPose();
                }
            }
            case 9 -> {
                ps.pushPose();
                ps.translate(0, 10.2f * P, 2.1f * P);
                ps.mulPose(Axis.XP.rotationDegrees(68f));
                ps.mulPose(Axis.YP.rotationDegrees(Mth.sin(age * 0.14f) * 12f));
                float tLen = tier == 1 ? 7.5f : tier == 2 ? 10.0f : 12.5f;
                box(vc, emissivePass, false, ps, -1.1f, 0f, -1.1f, 2.2f, tLen, 2.2f, 0.62f, 0.22f, 0.14f, 1f, light);
                box(vc, emissivePass, tier == 3, ps, -0.45f, 1.5f, 0.9f, 0.9f, tLen - 2f, 1.2f,
                        0.98f, 0.76f, 0.2f, 0.95f, tier == 3 ? LightTexture.FULL_BRIGHT : light);
                ps.popPose();
                if (tier >= 2) {
                    box(vc, emissivePass, false, ps, -6.0f, -0.4f, -2.3f, 2.4f, 2.2f, 4.6f, 0.72f, 0.26f, 0.15f, 1f, light);
                    box(vc, emissivePass, false, ps, 3.6f, -0.4f, -2.3f, 2.4f, 2.2f, 4.6f, 0.72f, 0.26f, 0.15f, 1f, light);
                    float span = tier == 2 ? 12.5f : 16.5f;
                    for (int side : new int[]{-1, 1}) {
                        ps.pushPose();
                        ps.translate(side * 1.8f * P, 2.0f * P, 2.2f * P);
                        ps.mulPose(Axis.YP.rotationDegrees(-side * (24f + flap * 0.8f)));
                        float x0 = side > 0 ? 0f : -span;
                        box(vc, emissivePass, false, ps, x0, -0.8f, -0.25f, span, 6.5f, 0.5f, 0.58f, 0.18f, 0.12f, 1f, light);
                        box(vc, emissivePass, tier == 3, ps, x0, -1.5f, -0.4f, span, 1.1f, 0.8f,
                                0.98f, 0.76f, 0.2f, 0.95f, tier == 3 ? LightTexture.FULL_BRIGHT : light);
                        ps.popPose();
                    }
                }
                if (tier == 3) {
                    box(vc, emissivePass, true, ps, -5.6f, -1.2f, -1.2f, 1.4f, 1.2f, 2.4f, 1.0f, 0.82f, 0.25f, 0.95f, LightTexture.FULL_BRIGHT);
                    box(vc, emissivePass, true, ps, 4.2f, -1.2f, -1.2f, 1.4f, 1.2f, 2.4f, 1.0f, 0.82f, 0.25f, 0.95f, LightTexture.FULL_BRIGHT);
                }
            }
        }
    }

    private static void ring(VertexConsumer vc, boolean emissivePass, boolean emissive, PoseStack ps, int segs, float radiusPx, float thickPx, float depthPx,
                             float r, float g, float b, float a, int light) {
        if (emissive != emissivePass) return;
        for (int i = 0; i < segs; i++) {
            float deg = i * (360f / segs);
            ps.pushPose();
            ps.mulPose(Axis.ZP.rotationDegrees(deg));
            ps.translate(0, radiusPx * P, 0);
            box(vc, emissivePass, emissive, ps, -thickPx * 1.5f, -thickPx * 0.5f, -depthPx * 0.5f, thickPx * 3.0f, thickPx, depthPx, r, g, b, a, light);
            ps.popPose();
        }
    }

    private static void box(VertexConsumer vc, boolean emissivePass, boolean emissive, PoseStack ps, float px, float py, float pz,
                            float pw, float ph, float pd,
                            float r, float g, float b, float a, int light) {
        if (emissive != emissivePass) return;
        float x0 = px * P, y0 = py * P, z0 = pz * P;
        float x1 = (px + pw) * P, y1 = (py + ph) * P, z1 = (pz + pd) * P;
        PoseStack.Pose pose = ps.last();

        quad(vc, pose, x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1, 0, -1, 0, r, g, b, a, light);
        quad(vc, pose, x0, y1, z1, x1, y1, z1, x1, y1, z0, x0, y1, z0, 0, 1, 0, r, g, b, a, light);
        quad(vc, pose, x1, y0, z0, x0, y0, z0, x0, y1, z0, x1, y1, z0, 0, 0, -1, r, g, b, a, light);
        quad(vc, pose, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1, 0, 0, 1, r, g, b, a, light);
        quad(vc, pose, x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0, -1, 0, 0, r, g, b, a, light);
        quad(vc, pose, x1, y0, z1, x1, y0, z0, x1, y1, z0, x1, y1, z1, 1, 0, 0, r, g, b, a, light);
    }

    private static void quad(VertexConsumer vc, PoseStack.Pose pose,
                             float x0, float y0, float z0,
                             float x1, float y1, float z1,
                             float x2, float y2, float z2,
                             float x3, float y3, float z3,
                             float nx, float ny, float nz,
                             float r, float g, float b, float a, int light) {
        vc.addVertex(pose, x0, y0, z0).setColor(r, g, b, a).setUv(0f, 0f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, nx, ny, nz);
        vc.addVertex(pose, x1, y1, z1).setColor(r, g, b, a).setUv(1f, 0f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, nx, ny, nz);
        vc.addVertex(pose, x2, y2, z2).setColor(r, g, b, a).setUv(1f, 1f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, nx, ny, nz);
        vc.addVertex(pose, x3, y3, z3).setColor(r, g, b, a).setUv(0f, 1f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, nx, ny, nz);
    }
}
