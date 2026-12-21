package solrpg.client.model.race;

import java.util.List;
import java.util.function.Supplier;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Client-side integration helper. Register on the mod bus; renderer/pose ownership stays with the caller. */
public final class RaceAssets {
    public static final String MOD_ID = "solrpg";

    public record Entry(int race, int tier, String key, ModelLayerLocation layer,
                        Supplier<LayerDefinition> geometry, ResourceLocation albedo,
                        ResourceLocation emissive, boolean translucent, boolean hasGlow) {
        public String headBone() { return key + "_head"; }
        public String bodyBone() { return key + "_body"; }
    }

    @FunctionalInterface
    public interface Anchor {
        /** Apply the already-posed skeleton's anchor relative to the renderer's current pose stack. */
        void apply(PoseStack pose);
    }

    private static final List<Entry> ALL = List.of(
            make(1, 1, R1T1Layer::createBodyLayer),
            make(1, 2, R1T2Layer::createBodyLayer),
            make(1, 3, R1T3Layer::createBodyLayer),
            make(2, 1, R2T1Layer::createBodyLayer),
            make(2, 2, R2T2Layer::createBodyLayer),
            make(2, 3, R2T3Layer::createBodyLayer),
            make(3, 1, R3T1Layer::createBodyLayer),
            make(3, 2, R3T2Layer::createBodyLayer),
            make(3, 3, R3T3Layer::createBodyLayer),
            make(4, 1, R4T1Layer::createBodyLayer),
            make(4, 2, R4T2Layer::createBodyLayer),
            make(4, 3, R4T3Layer::createBodyLayer),
            make(5, 1, R5T1Layer::createBodyLayer),
            make(5, 2, R5T2Layer::createBodyLayer),
            make(5, 3, R5T3Layer::createBodyLayer),
            make(6, 1, R6T1Layer::createBodyLayer),
            make(6, 2, R6T2Layer::createBodyLayer),
            make(6, 3, R6T3Layer::createBodyLayer),
            make(7, 1, R7T1Layer::createBodyLayer),
            make(7, 2, R7T2Layer::createBodyLayer),
            make(7, 3, R7T3Layer::createBodyLayer),
            make(8, 1, R8T1Layer::createBodyLayer),
            make(8, 2, R8T2Layer::createBodyLayer),
            make(8, 3, R8T3Layer::createBodyLayer),
            make(9, 1, R9T1Layer::createBodyLayer),
            make(9, 2, R9T2Layer::createBodyLayer),
            make(9, 3, R9T3Layer::createBodyLayer)
    );

    private RaceAssets() { }

    private static Entry make(int race, int tier, Supplier<LayerDefinition> geometry) {
        String key = "r" + race + "_t" + tier;
        String texture = "textures/entity/race/" + key + "/race_parts";
        boolean glow = (race == 1 && (tier == 1 || tier == 2 || tier == 3)) || (race == 2 && (tier == 3)) || (race == 3 && (tier == 2 || tier == 3)) || (race == 4 && (tier == 2 || tier == 3)) || (race == 5 && (tier == 2 || tier == 3)) || (race == 6 && (tier == 2 || tier == 3)) || (race == 7 && (tier == 2 || tier == 3)) || (race == 8 && (tier == 2 || tier == 3)) || (race == 9 && (tier == 2 || tier == 3));
        return new Entry(race, tier, key,
                new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(MOD_ID, "race/" + key), "main"),
                geometry, ResourceLocation.fromNamespaceAndPath(MOD_ID, texture + ".png"),
                ResourceLocation.fromNamespaceAndPath(MOD_ID, texture + "_emissive.png"), race == 4, glow);
    }

    public static Entry entry(int race, int tier) {
        if (race < 1 || race > 9 || tier < 1 || tier > 3) throw new IllegalArgumentException("race/tier");
        return ALL.get((race - 1) * 3 + tier - 1);
    }

    public static void register(EntityRenderersEvent.RegisterLayerDefinitions event) {
        for (Entry e : ALL) event.registerLayerDefinition(e.layer(), e.geometry());
    }

    public static void render(Entry e, ModelPart bakedRoot, PoseStack pose, MultiBufferSource buffers,
                              int packedLight, int overlay, Anchor head, Anchor body) {
        render(e, bakedRoot, pose, buffers, packedLight, overlay, head, body, RaceAnimator.AnimState.STATIC);
    }

    private static String foldedWingModel(int race, int tier) {
        if (race == 2) return tier == 1 ? "dieu_c1" : tier == 2 ? "dieu_c2" : tier == 3 ? "dieu_c3" : null;
        if (race == 8) return tier == 2 ? "ac_quy_c2" : tier == 3 ? "ac_quy_c3" : null;
        if (race == 9) return tier == 2 ? "long_c2" : tier == 3 ? "long_c3" : null;
        return null;
    }

    public static void render(Entry e, ModelPart bakedRoot, PoseStack pose, MultiBufferSource buffers,
                              int packedLight, int overlay, Anchor head, Anchor body, RaceAnimator.AnimState state) {
        // The baked tree is shared between players. Reset and animate once before either pass.
        RaceAnimator.animate(e.race(), e.tier(), bakedRoot, state);
        ModelPart headPart = bakedRoot.getChild(e.headBone());
        ModelPart bodyPart = bakedRoot.getChild(e.bodyBone());
        String wingModel = foldedWingModel(e.race(), e.tier());
        boolean useFoldedWing = wingModel != null && sol.magic.SolBlockModel.get(wingModel) != null;
        if (useFoldedWing) {
            if (bodyPart.hasChild("anim_wing_l_0")) bodyPart.getChild("anim_wing_l_0").visible = false;
            if (bodyPart.hasChild("anim_wing_r_0")) bodyPart.getChild("anim_wing_r_0").visible = false;
        }
        VertexConsumer base = buffers.getBuffer(e.translucent() ? RenderType.entityTranslucent(e.albedo())
                                                             : RenderType.entityCutoutNoCull(e.albedo()));
        anchored(headPart, head, pose, base, packedLight, overlay);
        anchored(bodyPart, body, pose, base, packedLight, overlay);
        if (e.hasGlow()) {
            // Use the same pose and UVs. Texture alpha keeps non-emissive texels out of this pass.
            VertexConsumer glow = buffers.getBuffer(RenderType.entityTranslucentEmissive(e.emissive()));
            anchored(headPart, head, pose, glow, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
            anchored(bodyPart, body, pose, glow, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        }
        if (useFoldedWing) {
            float flapDeg = 0f, spreadDeg = 0f, pitchDeg = 0f;
            if (state != null && state != RaceAnimator.AnimState.STATIC) {
                float t = state.ageInTicks();
                boolean air = state.airborne() || state.gliding();
                float drive = state.moving() ? Math.min(1f, Math.max(state.moveSpeed(), state.limbSwingAmount())) : 0f;
                if (state.sprinting() && state.moving()) drive = Math.max(0.75f, drive);
                float freq = e.race() == 9 ? 0.24f : e.race() == 8 ? 0.30f : 0.36f;
                float wave = net.minecraft.util.Mth.sin(t * (air ? freq : (0.11f + 0.14f * drive)));
                float flapAmp = air ? (state.gliding() ? 9f : 32f) : (7f + 14f * drive);
                if (state.crouching() && !air) flapAmp *= 0.45f;
                flapDeg = wave * flapAmp;
                spreadDeg = air ? (state.gliding() ? 34f : 26f) : (state.crouching() ? -12f : 4f + 10f * drive);
                pitchDeg = air ? (state.gliding() ? 14f : 8f) : (state.crouching() ? -6f : 6f * drive);
            }
            pose.pushPose();
            try {
                body.apply(pose);
                pose.translate(0.0, 1.50, 0.0);
                sol.magic.SolBlockModel.renderWingPair(wingModel, pose, buffers, flapDeg, spreadDeg, pitchDeg, packedLight);
            } finally {
                pose.popPose();
            }
        }
    }

    private static void anchored(ModelPart part, Anchor anchor, PoseStack pose, VertexConsumer out,
                                 int packedLight, int overlay) {
        pose.pushPose();
        try {
            anchor.apply(pose);
            part.render(pose, out, packedLight, overlay);
        } finally {
            pose.popPose();
        }
    }
}
