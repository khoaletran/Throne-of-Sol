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
        ModelPart headPart = bakedRoot.getChild(e.headBone());
        ModelPart bodyPart = bakedRoot.getChild(e.bodyBone());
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
