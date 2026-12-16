package sol;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.world.entity.EntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import solrpg.client.model.race.RaceAssets;
import yesman.epicfight.api.client.event.EpicFightClientEventHooks;
import yesman.epicfight.api.utils.math.MathUtils;
import yesman.epicfight.api.utils.math.OpenMatrix4f;
import yesman.epicfight.api.utils.math.Vec3f;
import yesman.epicfight.client.renderer.patched.entity.PatchedLivingEntityRenderer;
import yesman.epicfight.client.renderer.patched.layer.PatchedLayer;
import yesman.epicfight.client.world.capabilites.entitypatch.player.AbstractClientPlayerPatch;

public class RaceVisualLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private static final ModelPart[] BAKED = new ModelPart[27];
    static int previewRace, previewTier;

    public RaceVisualLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
        super(parent);
    }

    public static void register(IEventBus bus) {
        bus.addListener(RaceAssets::register);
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

    private static ModelPart baked(int race, int tier) {
        int idx = (race - 1) * 3 + (tier - 1);
        ModelPart part = BAKED[idx];
        if (part == null) {
            EntityModelSet set = Minecraft.getInstance().getEntityModels();
            part = set.bakeLayer(RaceAssets.entry(race, tier).layer());
            BAKED[idx] = part;
        }
        return part;
    }

    @Override
    public void render(PoseStack ps, MultiBufferSource buf, int light, AbstractClientPlayer player,
                       float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        int[] rt = getRaceTier(player);
        if (rt == null) return;
        int race = rt[0], tier = rt[1];
        RaceAssets.Entry entry = RaceAssets.entry(race, tier);
        RaceAssets.render(
                entry,
                baked(race, tier),
                ps,
                buf,
                light,
                OverlayTexture.NO_OVERLAY,
                pose -> getParentModel().head.translateAndRotate(pose),
                pose -> getParentModel().body.translateAndRotate(pose)
        );
    }

    private static int[] getRaceTier(AbstractClientPlayer player) {
        if (player == null || player.isInvisible()) return null;
        if (player != Minecraft.getInstance().player) return RaceForms.visible(Panel.forms.get(player.getUUID()));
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

            OpenMatrix4f headMat = new OpenMatrix4f()
                    .scale(new Vec3f(-1.0f, -1.0f, 1.0f))
                    .mulFront(poses[9])
                    .translate(0.0f, 0.014f, 0.0f);
            OpenMatrix4f bodyMat = new OpenMatrix4f()
                    .scale(new Vec3f(-1.0f, -1.0f, 1.0f))
                    .translate(new Vec3f(0.0f, -0.386f, 0.0f))
                    .mulFront(poses[8]);

            RaceAssets.Entry entry = RaceAssets.entry(race, tier);
            RaceAssets.render(
                    entry,
                    baked(race, tier),
                    ps,
                    buf,
                    light,
                    OverlayTexture.NO_OVERLAY,
                    pose -> MathUtils.mulStack(pose, headMat),
                    pose -> MathUtils.mulStack(pose, bodyMat)
            );
        }
    }
}
