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
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import solrpg.client.model.race.RaceAnimator.AnimState;
import solrpg.client.model.race.RaceAssets;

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
                        addLayer.invoke(pr, new BossArmorLayer(pr));
                    }
                }
            } catch (Throwable ignored) {}
        });
        if (ModList.get().isLoaded("epicfight")) {
            EpicFightClientCompat.registerRaceLayer();
        }
    }

    static ModelPart baked(int race, int tier) {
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
                pose -> getParentModel().body.translateAndRotate(pose),
                previewRace != 0 ? AnimState.STATIC : AnimState.from(player, partialTick, limbSwing, limbSwingAmount, ageInTicks)
        );
    }

    static int[] getRaceTier(AbstractClientPlayer player) {
        if (player == null || player.isInvisible()) return null;
        var film=sol.magic.AwakenClientFx.form(player.getId());
        if(film!=null)return film;
        if (player != Minecraft.getInstance().player) return RaceForms.visible(Panel.forms.get(player.getUUID()));
        if (previewRace >= 1 && previewRace <= 9) {
            return new int[]{previewRace, Math.clamp(previewTier, 1, 3)};
        }
        if (Panel.state == null || Panel.state.length < 2) return null;
        int race = Panel.state[1];
        if (race < 1 || race > 9) return null;
        int tier = Math.clamp(Panel.tierOf(Panel.state, race), 1, 3);
        return new int[]{race, tier};
    }
}
