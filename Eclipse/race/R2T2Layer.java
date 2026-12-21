package solrpg.client.model.race;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

// Mojang mappings, Minecraft Java 1.21.1; geometry only.
// Bake once; render HEAD and BODY beneath their corresponding posed player anchors.
public final class R2T2Layer {
    public static final String HEAD = "r2_t2_head";
    public static final String BODY = "r2_t2_body";
    private R2T2Layer() {}

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("r2_t2_head", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition p3 = p0.addOrReplaceChild("r2_t2_p_6_ear_cuff_silver_l", CubeListBuilder.create()
                .texOffs(9, 18).addBox(-0.375F, -0.51F, -0.52F, 0.75F, 1.02F, 1.04F), PartPose.offsetAndRotation(-5.08F, -4.11F, 1.89F, 0F, 0F, -0.20943951F));
        PartDefinition p6 = p0.addOrReplaceChild("r2_t2_p_20_ear_cuff_silver_r", CubeListBuilder.create()
                .texOffs(37, 11).addBox(-0.375F, -0.51F, -0.52F, 0.75F, 1.02F, 1.04F), PartPose.offsetAndRotation(5.08F, -4.11F, 1.89F, 0F, 0F, 0.20943951F));
        PartDefinition a1 = p0.addOrReplaceChild("anim_ear_l", CubeListBuilder.create(), PartPose.offset(-4.685000001F, -3.88F, 1.639999998F));
        PartDefinition p1 = a1.addOrReplaceChild("r2_t2_p_4_ear_feather_outer_l", CubeListBuilder.create()
                .texOffs(16, 16).addBox(-0.52F, -1.60388006F, -0.435F, 1.04F, 3.20776012F, 0.87F), PartPose.offsetAndRotation(-1.202499999F, -1.025F, 0.7100000018F, 0.54392094F, 0F, 2.11027862F));
        PartDefinition p2 = a1.addOrReplaceChild("r2_t2_p_5_ear_feather_blue_l", CubeListBuilder.create()
                .texOffs(5, 18).addBox(-0.405F, -1.35747007F, -0.35F, 0.81F, 2.71494015F, 0.7F), PartPose.offsetAndRotation(-1.029999999F, -0.07000000003F, 0.8800000018F, 0.59422288F, 0F, 1.92488441F));
        PartDefinition a5 = p0.addOrReplaceChild("anim_ear_r", CubeListBuilder.create(), PartPose.offset(4.685000001F, -3.88F, 1.639999998F));
        PartDefinition p4 = a5.addOrReplaceChild("r2_t2_p_18_ear_feather_outer_r", CubeListBuilder.create()
                .texOffs(20, 16).addBox(-0.52F, -1.60388006F, -0.435F, 1.04F, 3.20776012F, 0.87F), PartPose.offsetAndRotation(1.202499999F, -1.025F, 0.7100000018F, 0.54392094F, 0F, -2.11027862F));
        PartDefinition p5 = a5.addOrReplaceChild("r2_t2_p_19_ear_feather_blue_r", CubeListBuilder.create()
                .texOffs(0, 21).addBox(-0.405F, -1.35747007F, -0.35F, 0.81F, 2.71494015F, 0.7F), PartPose.offsetAndRotation(1.029999999F, -0.07000000003F, 0.8800000018F, 0.59422288F, 0F, -1.92488441F));
        PartDefinition p7 = root.addOrReplaceChild("r2_t2_body", CubeListBuilder.create()
                .texOffs(0, 11).addBox(-3.41F, 0.5F, -3.16F, 6.82F, 5.84F, 0.98F)
                .texOffs(16, 11).addBox(-3.155F, 0.535F, 2.075F, 6.31F, 3.03F, 1.37F)
                .texOffs(54, 0).addBox(-1.91F, 0.595F, 3.21F, 3.82F, 2.55F, 0.68F), PartPose.ZERO);
        PartDefinition p8 = p7.addOrReplaceChild("r2_t2_p_1_bird_storm_harness_badge", CubeListBuilder.create()
                .texOffs(54, 4).addBox(-1.52F, -1.485F, -0.375F, 3.04F, 2.97F, 0.75F), PartPose.offsetAndRotation(0F, 3.29F, -3.42F, 0F, 0F, 0.17453293F));
        PartDefinition p11 = p7.addOrReplaceChild("r2_t2_tail", CubeListBuilder.create(), PartPose.offset(0F, 9.9F, 3.12F));
        PartDefinition a9 = p11.addOrReplaceChild("anim_tail_0", CubeListBuilder.create(), PartPose.offset(-0.5100000033F, 0.07000000643F, 0.07999999239F));
        PartDefinition p12 = a9.addOrReplaceChild("r2_t2_p_32_tail_fan_feather_0", CubeListBuilder.create()
                .texOffs(54, 8).addBox(-0.65F, -2.99488314F, -0.445F, 1.3F, 5.98976627F, 0.89F), PartPose.offsetAndRotation(-1.044999997F, 2.169999994F, 1.780000008F, 0.63645351F, 0F, 0.44879262F));
        PartDefinition a10 = p11.addOrReplaceChild("anim_tail_1", CubeListBuilder.create(), PartPose.offset(0F, 0.06999999976F, 0.08000000109F));
        PartDefinition p13 = a10.addOrReplaceChild("r2_t2_p_33_tail_fan_feather_1", CubeListBuilder.create()
                .texOffs(59, 8).addBox(-0.65F, -3.02430571F, -0.445F, 1.3F, 6.04861141F, 0.89F), PartPose.offsetAndRotation(0F, 2.445F, 1.779999999F, 0.62928249F, 0F, 0F));
        PartDefinition a11 = p11.addOrReplaceChild("anim_tail_2", CubeListBuilder.create(), PartPose.offset(0.5100000033F, 0.07000000643F, 0.07999999239F));
        PartDefinition p14 = a11.addOrReplaceChild("r2_t2_p_34_tail_fan_feather_2", CubeListBuilder.create()
                .texOffs(32, 11).addBox(-0.65F, -2.99488314F, -0.445F, 1.3F, 5.98976627F, 0.89F), PartPose.offsetAndRotation(1.044999997F, 2.169999994F, 1.780000008F, 0.63645351F, 0F, -0.44879262F));
        PartDefinition a2 = p7.addOrReplaceChild("anim_wing_l_0", CubeListBuilder.create(), PartPose.offset(-3.15F, 1.75F, 3.4F));
        PartDefinition p9 = a2.addOrReplaceChild("r2_t2_wing_l", CubeListBuilder.create()
                .texOffs(24, 16).addBox(-0.375F, 0.385F, -0.06F, 0.95F, 1.03F, 1.09F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0.08726646F, 0F));
        PartDefinition a3 = a2.addOrReplaceChild("anim_wing_l_1", CubeListBuilder.create(), PartPose.offset(0.07844016614F, 0.9F, 0.8965752285F));
        PartDefinition a4 = a3.addOrReplaceChild("r2_t2_wing_l_piece4", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-12.62F, -3.3F, 0.81F, 13F, 10F, 0.18F), PartPose.offsetAndRotation(-0.07844016614F, -0.9F, -0.8965752285F, 0F, 0.08726646F, 0F));
        PartDefinition a6 = p7.addOrReplaceChild("anim_wing_r_0", CubeListBuilder.create(), PartPose.offset(3.15F, 1.75F, 3.4F));
        PartDefinition p10 = a6.addOrReplaceChild("r2_t2_wing_r", CubeListBuilder.create()
                .texOffs(0, 18).addBox(-0.575F, 0.385F, -0.06F, 0.95F, 1.03F, 1.09F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, -0.08726646F, 0F));
        PartDefinition a7 = a6.addOrReplaceChild("anim_wing_r_1", CubeListBuilder.create(), PartPose.offset(-0.07844016614F, 0.9F, 0.8965752285F));
        PartDefinition a8 = a7.addOrReplaceChild("r2_t2_wing_r_piece8", CubeListBuilder.create()
                .texOffs(27, 0).addBox(-0.38F, -3.3F, 0.81F, 13F, 10F, 0.18F), PartPose.offsetAndRotation(0.07844016614F, -0.9F, -0.8965752285F, 0F, -0.08726646F, 0F));
        return LayerDefinition.create(mesh,64,64);
    }
}
