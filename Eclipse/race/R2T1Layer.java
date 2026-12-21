package solrpg.client.model.race;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

// Mojang mappings, Minecraft Java 1.21.1; geometry only.
// Bake once; render HEAD and BODY beneath their corresponding posed player anchors.
public final class R2T1Layer {
    public static final String HEAD = "r2_t1_head";
    public static final String BODY = "r2_t1_body";
    private R2T1Layer() {}

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("r2_t1_head", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition a1 = p0.addOrReplaceChild("anim_ear_l", CubeListBuilder.create(), PartPose.offset(-4.685000002F, -3.880000002F, 1.639999999F));
        PartDefinition p1 = a1.addOrReplaceChild("r2_t1_p_4_ear_feather_outer_l", CubeListBuilder.create()
                .texOffs(57, 6).addBox(-0.52F, -1.40011607F, -0.435F, 1.04F, 2.80023213F, 0.87F), PartPose.offsetAndRotation(-0.9049999984F, -1.024999998F, 0.7100000012F, 0.63454109F, 0F, 2.24622979F));
        PartDefinition p2 = a1.addOrReplaceChild("r2_t1_p_5_ear_feather_blue_l", CubeListBuilder.create()
                .texOffs(49, 8).addBox(-0.405F, -1.17034183F, -0.35F, 0.81F, 2.34068366F, 0.7F), PartPose.offsetAndRotation(-0.7749999984F, -0.0699999978F, 0.8800000012F, 0.70677271F, 0F, 2.02439402F));
        PartDefinition a5 = p0.addOrReplaceChild("anim_ear_r", CubeListBuilder.create(), PartPose.offset(4.685000002F, -3.880000002F, 1.639999999F));
        PartDefinition p3 = a5.addOrReplaceChild("r2_t1_p_14_ear_feather_outer_r", CubeListBuilder.create()
                .texOffs(53, 8).addBox(-0.52F, -1.40011607F, -0.435F, 1.04F, 2.80023213F, 0.87F), PartPose.offsetAndRotation(0.9049999984F, -1.024999998F, 0.7100000012F, 0.63454109F, 0F, -2.24622979F));
        PartDefinition p4 = a5.addOrReplaceChild("r2_t1_p_15_ear_feather_blue_r", CubeListBuilder.create()
                .texOffs(57, 10).addBox(-0.405F, -1.17034183F, -0.35F, 0.81F, 2.34068366F, 0.7F), PartPose.offsetAndRotation(0.7749999984F, -0.0699999978F, 0.8800000012F, 0.70677271F, 0F, -2.02439402F));
        PartDefinition p5 = root.addOrReplaceChild("r2_t1_body", CubeListBuilder.create()
                .texOffs(34, 5).addBox(-3.055F, 0.825F, -3.16F, 6.11F, 5.19F, 0.98F)
                .texOffs(34, 0).addBox(-3.155F, 0.535F, 2.075F, 6.31F, 3.03F, 1.37F)
                .texOffs(50, 0).addBox(-1.665F, 0.595F, 3.21F, 3.33F, 2.55F, 0.68F), PartPose.ZERO);
        PartDefinition p6 = p5.addOrReplaceChild("r2_t1_p_1_bird_storm_harness_badge", CubeListBuilder.create()
                .texOffs(50, 4).addBox(-1.295F, -1.205F, -0.375F, 2.59F, 2.41F, 0.75F), PartPose.offsetAndRotation(0F, 3.29F, -3.42F, 0F, 0F, 0.17453293F));
        PartDefinition a2 = p5.addOrReplaceChild("anim_wing_l_0", CubeListBuilder.create(), PartPose.offset(-3.15F, 1.75F, 3.4F));
        PartDefinition p7 = a2.addOrReplaceChild("r2_t1_wing_l", CubeListBuilder.create()
                .texOffs(59, 0).addBox(-0.375F, 0.205F, -0.06F, 0.95F, 1.03F, 1.09F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0.08726646F, 0F));
        PartDefinition a3 = a2.addOrReplaceChild("anim_wing_l_1", CubeListBuilder.create(), PartPose.offset(0.07844016614F, 0.72F, 0.8965752285F));
        PartDefinition a4 = a3.addOrReplaceChild("r2_t1_wing_l_piece4", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-7.62F, -2.64F, 0.81F, 8F, 8F, 0.18F), PartPose.offsetAndRotation(-0.07844016614F, -0.72F, -0.8965752285F, 0F, 0.08726646F, 0F));
        PartDefinition a6 = p5.addOrReplaceChild("anim_wing_r_0", CubeListBuilder.create(), PartPose.offset(3.15F, 1.75F, 3.4F));
        PartDefinition p8 = a6.addOrReplaceChild("r2_t1_wing_r", CubeListBuilder.create()
                .texOffs(59, 3).addBox(-0.575F, 0.205F, -0.06F, 0.95F, 1.03F, 1.09F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, -0.08726646F, 0F));
        PartDefinition a7 = a6.addOrReplaceChild("anim_wing_r_1", CubeListBuilder.create(), PartPose.offset(-0.07844016614F, 0.72F, 0.8965752285F));
        PartDefinition a8 = a7.addOrReplaceChild("r2_t1_wing_r_piece8", CubeListBuilder.create()
                .texOffs(17, 0).addBox(-0.38F, -2.64F, 0.81F, 8F, 8F, 0.18F), PartPose.offsetAndRotation(0.07844016614F, -0.72F, -0.8965752285F, 0F, -0.08726646F, 0F));
        return LayerDefinition.create(mesh,64,64);
    }
}
