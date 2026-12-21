package solrpg.client.model.race;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

// Mojang mappings, Minecraft Java 1.21.1; geometry only.
// Bake once; render HEAD and BODY beneath their corresponding posed player anchors.
public final class R1T2Layer {
    public static final String HEAD = "r1_t2_head";
    public static final String BODY = "r1_t2_body";
    private R1T2Layer() {}

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("r1_t2_head", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition p1 = p0.addOrReplaceChild("r1_t2_p_0_sun_tabard_forehead_seal", CubeListBuilder.create()
                .texOffs(51, 8).addBox(-0.585F, -0.585F, -0.325F, 1.17F, 1.17F, 0.65F), PartPose.offsetAndRotation(0F, -5.81F, -4.62F, 0F, 0F, 0.78539816F));
        PartDefinition p2 = p0.addOrReplaceChild("r1_t2_p_1_sun_tabard_forehead_cloisonne", CubeListBuilder.create()
                .texOffs(46, 4).addBox(-0.315F, -0.315F, -0.155F, 0.63F, 0.63F, 0.31F), PartPose.offsetAndRotation(0F, -5.81F, -5.06F, 0F, 0F, 0.78539816F));
        PartDefinition p3 = root.addOrReplaceChild("r1_t2_body", CubeListBuilder.create()
                .texOffs(38, 0).addBox(-0.735F, 1.01F, -3.095F, 3.73F, 2.96F, 0.91F)
                .texOffs(0, 0).addBox(4.21F, -1.43F, -1.585F, 3.68F, 1.34F, 3.55F)
                .texOffs(0, 5).addBox(4.67F, -2.115F, -1.46F, 3.12F, 1.13F, 3.24F)
                .texOffs(56, 0).addBox(4.88F, -1.625F, -2.11F, 2.74F, 0.71F, 0.54F), PartPose.ZERO);
        PartDefinition p4 = p3.addOrReplaceChild("r1_t2_p_3_sun_cloak_bronze_pin", CubeListBuilder.create()
                .texOffs(41, 9).addBox(-0.845F, -0.675F, -0.275F, 1.69F, 1.35F, 0.55F), PartPose.offsetAndRotation(2.5F, 1.39F, -3.22F, 0F, 0F, 0.38397244F));
        PartDefinition p5 = p3.addOrReplaceChild("r1_t2_p_4_sun_cloak_pin_face", CubeListBuilder.create()
                .texOffs(51, 10).addBox(-0.495F, -0.445F, -0.195F, 0.99F, 0.89F, 0.39F), PartPose.offsetAndRotation(2.5F, 1.39F, -3.58F, 0F, 0F, 0.38397244F));
        PartDefinition p6 = p3.addOrReplaceChild("r1_t2_p_5_sun_cloak_cross_chest", CubeListBuilder.create()
                .texOffs(41, 4).addBox(-0.62F, -2.01457812F, -0.415F, 1.24F, 4.02915624F, 0.83F), PartPose.offsetAndRotation(1.92F, 1.93F, -2.745F, 0.00248191F, 0F, 0.95112387F));
        PartDefinition p7 = p3.addOrReplaceChild("r1_t2_p_9_sun_cloak_shoulder_roll", CubeListBuilder.create()
                .texOffs(56, 7).addBox(-0.765F, -1.20585032F, -0.55F, 1.53F, 2.41170064F, 1.1F), PartPose.offsetAndRotation(5.515F, 0.285F, 2.475F, 0.69801734F, 0F, 0.4902757F));
        PartDefinition p8 = p3.addOrReplaceChild("r1_t2_p_10_sun_cloak_shoulder_tuck", CubeListBuilder.create()
                .texOffs(46, 8).addBox(-0.74F, -1.14061387F, -0.49F, 1.48F, 2.28122774F, 0.98F), PartPose.offsetAndRotation(4.02F, 1.35F, 3.32F, 0.0701953F, 0F, 1.34926752F));
        PartDefinition p9 = p3.addOrReplaceChild("r1_t2_battle_flag", CubeListBuilder.create(), PartPose.offset(2.89F, 1.49F, 3.3F));
        PartDefinition p10 = p9.addOrReplaceChild("r1_t2_p_11_sun_battle_flag_shoulder_yoke", CubeListBuilder.create()
                .texOffs(28, 0).addBox(-1.77F, -1.82374614F, -0.525F, 3.54F, 3.64749229F, 1.05F), PartPose.offsetAndRotation(-1.04F, 1.495F, 0.225F, 0.12368757F, 0F, 0.59873016F));
        PartDefinition a1 = p9.addOrReplaceChild("anim_cloth_flag_long_0", CubeListBuilder.create(), PartPose.offset(-1.799981185F, 2.546458477F, 0.5497250721F));
        PartDefinition p11 = a1.addOrReplaceChild("r1_t2_p_12_sun_battle_flag_half_sun", CubeListBuilder.create()
                .texOffs(15, 0).addBox(-2.725F, -2.875F, -0.49F, 5.45F, 5.75F, 0.98F), PartPose.offsetAndRotation(0.5099811855F, 2.413541523F, 0.3002749279F, 0.06981317F, 0F, -0.08726646F));
        PartDefinition p14 = a1.addOrReplaceChild("r1_t2_p_15_sun_battle_flag_selvedge", CubeListBuilder.create()
                .texOffs(38, 4).addBox(-0.36F, -2.26208422F, -0.315F, 0.72F, 4.52416843F, 0.63F), PartPose.offsetAndRotation(2.899981185F, 2.438541523F, 0.8302749279F, 0.07079034F, 0F, -0.03546185F));
        PartDefinition a2 = a1.addOrReplaceChild("anim_cloth_flag_long_1", CubeListBuilder.create(), PartPose.offset(-0.9100188181F, 4.333541527F, 0.4702749315F));
        PartDefinition p12 = a2.addOrReplaceChild("r1_t2_p_13_sun_battle_flag_long_tail", CubeListBuilder.create()
                .texOffs(48, 0).addBox(-1.31F, -3.26069394F, -0.45F, 2.62F, 6.52138789F, 0.9F), PartPose.offsetAndRotation(-0.9149999964F, 3.099999997F, 0.4299999965F, 0.13225902F, 0F, 0.28701172F));
        PartDefinition a3 = a1.addOrReplaceChild("anim_cloth_flag_short_0", CubeListBuilder.create(), PartPose.offset(2.049981188F, 4.30354152F, 0.6502749205F));
        PartDefinition p13 = a3.addOrReplaceChild("r1_t2_p_14_sun_battle_flag_short_tail", CubeListBuilder.create()
                .texOffs(56, 2).addBox(-1F, -1.9817732F, -0.425F, 2F, 3.96354639F, 0.85F), PartPose.offsetAndRotation(0.5549999976F, 1.870000004F, 0.3500000074F, 0.17754075F, 0F, -0.28851057F));
        return LayerDefinition.create(mesh,64,64);
    }
}
