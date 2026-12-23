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

    // Rendering may be called several times per frame (Epic Fight, inventory).
    // Advance only by elapsed player ticks, never by frame count or age * current speed.
    private static final java.util.WeakHashMap<net.minecraft.client.player.AbstractClientPlayer,WingMotion> wings=new java.util.WeakHashMap<>();
    private static final class WingMotion {
        double last=-1;
        float phase, speed=.11f, amplitude=7, spread=4, pitch;
        void update(int race,RaceAnimator.AnimState s){
            double now=s.owner().tickCount+(double)s.partialTick();
            if(last<0 || now<last-1)last=now;
            if(now<=last)return;
            float dt=(float)Math.min(3,now-last);
            last=now;
            boolean air=s.airborne()||s.gliding();
            float drive=s.moving()?Math.max(s.moveSpeed(),s.sprinting()?.75f:0):0;
            float blend=1-(float)Math.exp(-dt*.32);
            float frequency=air?(race==9?.24f:race==8?.30f:.36f):.11f+.14f*drive;
            speed+=blend*(frequency-speed);
            phase=(phase+dt*speed)%(2*(float)Math.PI);
            float amp=air?(s.gliding()?9:32):(7+14*drive)*(s.crouching()?.45f:1);
            amplitude+=blend*(amp-amplitude);
            spread+=blend*((air?(s.gliding()?34:26):(s.crouching()?-12:4+10*drive))-spread);
            pitch+=blend*((air?(s.gliding()?14:8):(s.crouching()?-6:6*drive))-pitch);
        }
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
        boolean useFoldedWing = wingModel != null && sol.magic.SolBlockModel.hasWingRig(wingModel);
        if (useFoldedWing) {
            if (bodyPart.hasChild("anim_wing_l_0")) bodyPart.getChild("anim_wing_l_0").visible = false;
            if (bodyPart.hasChild("anim_wing_r_0")) bodyPart.getChild("anim_wing_r_0").visible = false;
        }
        VertexConsumer base = buffers.getBuffer(e.translucent() ? RenderType.entityTranslucent(e.albedo())
                                                             : RenderType.entityCutoutNoCull(e.albedo()));
        anchored(headPart, head, pose, base, packedLight, overlay);
        anchored(bodyPart, body, pose, base, packedLight, overlay);
        if (e.hasGlow()&&!sol.magic.SolBlockModel.shaders()) {
            // Use the same pose and UVs. Texture alpha keeps non-emissive texels out of this pass.
            VertexConsumer glow = buffers.getBuffer(RenderType.entityTranslucentEmissive(e.emissive()));
            anchored(headPart, head, pose, glow, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
            anchored(bodyPart, body, pose, glow, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        }
        if (useFoldedWing) {
            float flapDeg = 0f, flexDeg = 0f, spreadDeg = 6f, pitchDeg = 0f;
            if (state!=null && state.owner()!=null) {
                var motion=wings.computeIfAbsent(state.owner(),player->new WingMotion());
                motion.update(e.race(),state);
                flapDeg=net.minecraft.util.Mth.sin(motion.phase)*motion.amplitude;
                flexDeg=net.minecraft.util.Mth.sin(motion.phase-.62f)*motion.amplitude;
                spreadDeg=motion.spread;
                pitchDeg=motion.pitch;
            }
            pose.pushPose();
            try {
                body.apply(pose);
                pose.translate(0.0, 1.50, 0.0);
                sol.magic.SolBlockModel.renderWingPair(wingModel, pose, buffers, flapDeg, flexDeg, spreadDeg, pitchDeg, packedLight);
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
