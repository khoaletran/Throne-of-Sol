package sol;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.EntityType;
import yesman.epicfight.api.client.event.EpicFightClientEventHooks;
import yesman.epicfight.api.client.input.action.EpicFightInputAction;
import yesman.epicfight.api.utils.math.MathUtils;
import yesman.epicfight.api.utils.math.OpenMatrix4f;
import yesman.epicfight.api.utils.math.Vec3f;
import yesman.epicfight.client.renderer.patched.entity.PatchedLivingEntityRenderer;
import yesman.epicfight.client.renderer.patched.layer.PatchedLayer;
import yesman.epicfight.client.world.capabilites.entitypatch.player.AbstractClientPlayerPatch;

/**
 * Client-only bridge to Epic Fight.
 * Split from EpicFightCompat so Dedicated Server never loads client-only classes.
 */
final class EpicFightClientCompat {
    private static boolean bridgedGuard;

    static void installClientScaleHook() {
        EpicFightClientEventHooks.Render.PREPARE_MODEL_TO_RENDER.registerEvent(event -> {
            if (event.getEntityPatch().getOriginal() instanceof AbstractClientPlayer player) {
                float scale = player.getScale();
                if (scale != 1.0F) event.getPoseStack().scale(scale, scale, scale);
            }
        });
    }

    static void registerRaceLayer() {
        try {
            EpicFightClientEventHooks.Registry.MODIFY_PATCHED_ENTITY.registerEvent(ev -> {
                if (ev.get(EntityType.PLAYER) instanceof PatchedLivingEntityRenderer plr) {
                    plr.addPatchedLayerAlways(RaceVisualLayer.class, new EpicFightLayer());
                }
            });
        } catch (Throwable ignored) {}
    }

    static void practiceGuard(Minecraft m) {
        var key = EpicFightInputAction.GUARD.keyMapping();
        boolean held = m.player != null && m.level != null && m.screen == null && m.isWindowActive()
            && (m.options.keyUse.isDown() || org.lwjgl.glfw.GLFW.glfwGetMouseButton(m.getWindow().getWindow(), 1) == 1);
        if (held && (!key.isDown() || bridgedGuard)) {
            String name = "Phân Thân Thầy Kael • " + m.player.getScoreboardName();
            if (!m.level.getEntitiesOfClass(
                net.minecraft.world.entity.monster.Zombie.class,
                m.player.getBoundingBox().inflate(8),
                z -> z.hasCustomName() && z.getCustomName().getString().endsWith(name)
            ).isEmpty()) {
                key.setDown(true);
                bridgedGuard = true;
                return;
            }
        }
        if (bridgedGuard) {
            key.setDown(false);
            bridgedGuard = false;
        }
    }

    public static class EpicFightLayer extends PatchedLayer<AbstractClientPlayer, AbstractClientPlayerPatch<AbstractClientPlayer>, PlayerModel<AbstractClientPlayer>, RaceVisualLayer> {
        @Override
        protected void renderLayer(AbstractClientPlayerPatch<AbstractClientPlayer> patch, AbstractClientPlayer player,
                                   RaceVisualLayer originalLayer, PoseStack ps, MultiBufferSource buf, int light,
                                   OpenMatrix4f[] poses, float bob, float yRot, float xRot, float partialTicks) {
            int[] rt = RaceVisualLayer.getRaceTier(player);
            if (rt == null || poses == null || poses.length < 10) return;
            int race = rt[0], tier = rt[1];

            OpenMatrix4f headMat = new OpenMatrix4f()
                .scale(new Vec3f(-1.0f, -1.0f, 1.0f))
                .mulFront(poses[9])
                .translate(0.0f, 0.014f, 0.0f);
            OpenMatrix4f bodyMat = new OpenMatrix4f()
                .scale(new Vec3f(-1.0f, -1.0f, 1.0f))
                .translate(new Vec3f(0.0f, -0.386f, 0.0f))
                .mulFront(poses[8]);

            solrpg.client.model.race.RaceAssets.Entry entry = solrpg.client.model.race.RaceAssets.entry(race, tier);
            solrpg.client.model.race.RaceAssets.render(
                entry,
                RaceVisualLayer.baked(race, tier),
                ps,
                buf,
                light,
                OverlayTexture.NO_OVERLAY,
                pose -> MathUtils.mulStack(pose, headMat),
                pose -> MathUtils.mulStack(pose, bodyMat),
                RaceVisualLayer.previewRace != 0
                    ? solrpg.client.model.race.RaceAnimator.AnimState.STATIC
                    : solrpg.client.model.race.RaceAnimator.AnimState.from(
                        player, partialTicks,
                        player.walkAnimation.position(partialTicks),
                        player.walkAnimation.speed(partialTicks),
                        player.tickCount + partialTicks,
                        patch != null && patch.isEpicFightMode()
                    )
            );
        }
    }
}
