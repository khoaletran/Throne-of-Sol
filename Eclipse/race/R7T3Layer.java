package solrpg.client.model.race;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

// Mojang mappings, Minecraft Java 1.21.1; geometry only.
// Bake once; render HEAD and BODY beneath their corresponding posed player anchors.
public final class R7T3Layer {
    public static final String HEAD = "r7_t3_head";
    public static final String BODY = "r7_t3_body";
    private R7T3Layer() {}

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("r7_t3_head", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition p7 = p0.addOrReplaceChild("r7_t3_p_6_arbor_wreath_band_right_1", CubeListBuilder.create()
                .texOffs(53, 7).addBox(-0.245F, -1.10077246F, -0.225F, 0.49F, 2.20154491F, 0.45F), PartPose.offsetAndRotation(-1.1F, -7.66F, -4.53F, -0.03634612F, 0F, 1.56170567F));
        PartDefinition p8 = p0.addOrReplaceChild("r7_t3_p_7_arbor_wreath_band_right_2", CubeListBuilder.create()
                .texOffs(55, 7).addBox(-0.25F, -1.04145331F, -0.225F, 0.5F, 2.08290662F, 0.45F), PartPose.offsetAndRotation(-3.24F, -7.595F, -4.57F, 0F, 0F, 1.51796093F));
        PartDefinition p9 = p0.addOrReplaceChild("r7_t3_p_8_arbor_wreath_band_right_3", CubeListBuilder.create()
                .texOffs(57, 9).addBox(-0.225F, -1.07130761F, -0.2F, 0.45F, 2.14261522F, 0.4F), PartPose.offsetAndRotation(-4.43F, -7.5F, -3.51F, 1.42537567F, 0F, 1.31019394F));
        PartDefinition p10 = p0.addOrReplaceChild("r7_t3_p_9_arbor_wreath_leaf_0_right", CubeListBuilder.create()
                .texOffs(42, 4).addBox(-0.755F, -0.28F, -0.18F, 1.51F, 0.56F, 0.36F), PartPose.offsetAndRotation(-1.08F, -7.87F, -4.85F, 0F, 0F, -0.54105207F));
        PartDefinition p11 = p0.addOrReplaceChild("r7_t3_p_10_arbor_wreath_leaf_1_right", CubeListBuilder.create()
                .texOffs(46, 4).addBox(-0.75F, -0.305F, -0.18F, 1.5F, 0.61F, 0.36F), PartPose.offsetAndRotation(-2.33F, -7.82F, -4.89F, 0F, 0F, 0.36651914F));
        PartDefinition p12 = p0.addOrReplaceChild("r7_t3_p_11_arbor_wreath_leaf_2_right", CubeListBuilder.create()
                .texOffs(50, 4).addBox(-0.73F, -0.32F, -0.18F, 1.46F, 0.64F, 0.36F), PartPose.offsetAndRotation(-3.7F, -7.79F, -4.86F, 0F, 0F, -0.45378561F));
        PartDefinition p13 = p0.addOrReplaceChild("r7_t3_p_12_arbor_wreath_blossom_right", CubeListBuilder.create()
                .texOffs(46, 6).addBox(-0.47F, -0.325F, -0.155F, 0.94F, 0.65F, 0.31F), PartPose.offsetAndRotation(-2.17F, -7.89F, -5.08F, 0F, 0F, -0.41887902F));
        PartDefinition p20 = p0.addOrReplaceChild("r7_t3_p_22_arbor_wreath_band_left_1", CubeListBuilder.create()
                .texOffs(38, 6).addBox(-0.245F, -1.10077246F, -0.225F, 0.49F, 2.20154491F, 0.45F), PartPose.offsetAndRotation(1.1F, -7.66F, -4.53F, -0.03634612F, 0F, -1.56170567F));
        PartDefinition p21 = p0.addOrReplaceChild("r7_t3_p_23_arbor_wreath_band_left_2", CubeListBuilder.create()
                .texOffs(29, 8).addBox(-0.25F, -1.04145331F, -0.225F, 0.5F, 2.08290662F, 0.45F), PartPose.offsetAndRotation(3.24F, -7.595F, -4.57F, 0F, 0F, -1.51796093F));
        PartDefinition p22 = p0.addOrReplaceChild("r7_t3_p_24_arbor_wreath_band_left_3", CubeListBuilder.create()
                .texOffs(31, 8).addBox(-0.225F, -1.07130761F, -0.2F, 0.45F, 2.14261522F, 0.4F), PartPose.offsetAndRotation(4.43F, -7.5F, -3.51F, 1.42537567F, 0F, -1.31019394F));
        PartDefinition p23 = p0.addOrReplaceChild("r7_t3_p_25_arbor_wreath_leaf_0_left", CubeListBuilder.create()
                .texOffs(38, 5).addBox(-0.755F, -0.28F, -0.18F, 1.51F, 0.56F, 0.36F), PartPose.offsetAndRotation(1.08F, -7.87F, -4.85F, 0F, 0F, 0.54105207F));
        PartDefinition p24 = p0.addOrReplaceChild("r7_t3_p_26_arbor_wreath_leaf_1_left", CubeListBuilder.create()
                .texOffs(42, 5).addBox(-0.75F, -0.305F, -0.18F, 1.5F, 0.61F, 0.36F), PartPose.offsetAndRotation(2.33F, -7.82F, -4.89F, 0F, 0F, -0.36651914F));
        PartDefinition p25 = p0.addOrReplaceChild("r7_t3_p_27_arbor_wreath_leaf_2_left", CubeListBuilder.create()
                .texOffs(46, 5).addBox(-0.73F, -0.32F, -0.18F, 1.46F, 0.64F, 0.36F), PartPose.offsetAndRotation(3.7F, -7.79F, -4.86F, 0F, 0F, 0.45378561F));
        PartDefinition p26 = p0.addOrReplaceChild("r7_t3_p_28_arbor_wreath_blossom_left", CubeListBuilder.create()
                .texOffs(46, 7).addBox(-0.47F, -0.325F, -0.155F, 0.94F, 0.65F, 0.31F), PartPose.offsetAndRotation(3.17F, -7.89F, -5.08F, 0F, 0F, 0.41887902F));
        PartDefinition p27 = p0.addOrReplaceChild("r7_t3_p_42_wreath_center_bud", CubeListBuilder.create()
                .texOffs(43, 6).addBox(-0.47F, -0.47F, -0.18F, 0.94F, 0.94F, 0.36F), PartPose.offsetAndRotation(0F, -7.64F, -4.86F, 0F, 0F, 0.78539816F));
        PartDefinition p28 = p0.addOrReplaceChild("r7_t3_p_43_wreath_center_petal", CubeListBuilder.create()
                .texOffs(42, 8).addBox(-0.215F, -0.325F, -0.09F, 0.43F, 0.65F, 0.18F), PartPose.offsetAndRotation(0F, -7.19F, -4.91F, 0F, 0F, 0.29670597F));
        PartDefinition a1 = p0.addOrReplaceChild("anim_ear_l", CubeListBuilder.create(), PartPose.offset(4.03F, -4.389999995F, -1.470000007F));
        PartDefinition p14 = a1.addOrReplaceChild("r7_t3_p_16_ear_leaf_left_1", CubeListBuilder.create()
                .texOffs(25, 3).addBox(-0.79F, -1.44427527F, -0.405F, 1.58F, 2.88855054F, 0.81F), PartPose.offsetAndRotation(1.76391789F, -0.2679000046F, 0.6455015167F, 0.46333952F, 0F, -1.77966497F));
        PartDefinition p15 = a1.addOrReplaceChild("r7_t3_p_17_ear_leaf_left_2", CubeListBuilder.create()
                .texOffs(30, 3).addBox(-0.55F, -1.71721389F, -0.335F, 1.1F, 3.43442777F, 0.67F), PartPose.offsetAndRotation(4.4956114F, -1.018020005F, 2.040617697F, 0.4517377F, 0F, -1.88822485F));
        PartDefinition p16 = a1.addOrReplaceChild("r7_t3_p_18_ear_leaf_left_3", CubeListBuilder.create()
                .texOffs(61, 4).addBox(-0.28F, -1.62166727F, -0.17F, 0.56F, 3.24333454F, 0.34F), PartPose.offsetAndRotation(7.308848F, -2.089620005F, 3.477379127F, 0.43755777F, 0F, -1.98366882F));
        PartDefinition p17 = a1.addOrReplaceChild("r7_t3_p_19_ear_rose_cartilage_left", CubeListBuilder.create()
                .texOffs(59, 0).addBox(-0.23F, -2.40541035F, -0.11F, 0.46F, 4.8108207F, 0.22F), PartPose.offsetAndRotation(3.59863741F, -0.7919100046F, 1.257519847F, 0.47315191F, 0F, -1.88156919F));
        PartDefinition p18 = a1.addOrReplaceChild("r7_t3_p_20_leaf_cuff_left", CubeListBuilder.create()
                .texOffs(60, 8).addBox(-0.2F, -0.65F, -0.425F, 0.4F, 1.3F, 0.85F), PartPose.offsetAndRotation(4.65869758F, -1.018020005F, 2.123908217F, 0.01745329F, -0.55850536F, -0.34906585F));
        PartDefinition p19 = a1.addOrReplaceChild("r7_t3_p_21_leaf_cuff_tip_left", CubeListBuilder.create()
                .texOffs(37, 9).addBox(-0.145F, -0.49F, -0.355F, 0.29F, 0.98F, 0.71F), PartPose.offsetAndRotation(6.1264732F, -1.580610005F, 2.873522877F, 0.01745329F, -0.48869219F, -0.38397244F));
        PartDefinition a5 = p0.addOrReplaceChild("anim_ear_r", CubeListBuilder.create(), PartPose.offset(-4.03F, -4.389999995F, -1.470000007F));
        PartDefinition p1 = a5.addOrReplaceChild("r7_t3_p_0_ear_leaf_right_1", CubeListBuilder.create()
                .texOffs(16, 3).addBox(-0.79F, -1.44427527F, -0.405F, 1.58F, 2.88855054F, 0.81F), PartPose.offsetAndRotation(-1.76391789F, -0.2679000046F, 0.6455015167F, 0.46333952F, 0F, 1.77966497F));
        PartDefinition p2 = a5.addOrReplaceChild("r7_t3_p_1_ear_leaf_right_2", CubeListBuilder.create()
                .texOffs(21, 3).addBox(-0.55F, -1.71721389F, -0.335F, 1.1F, 3.43442777F, 0.67F), PartPose.offsetAndRotation(-4.4956114F, -1.018020005F, 2.040617697F, 0.4517377F, 0F, 1.88822485F));
        PartDefinition p3 = a5.addOrReplaceChild("r7_t3_p_2_ear_leaf_right_3", CubeListBuilder.create()
                .texOffs(61, 0).addBox(-0.28F, -1.62166727F, -0.17F, 0.56F, 3.24333454F, 0.34F), PartPose.offsetAndRotation(-7.308848F, -2.089620005F, 3.477379127F, 0.43755777F, 0F, 1.98366882F));
        PartDefinition p4 = a5.addOrReplaceChild("r7_t3_p_3_ear_rose_cartilage_right", CubeListBuilder.create()
                .texOffs(57, 0).addBox(-0.23F, -2.40541035F, -0.11F, 0.46F, 4.8108207F, 0.22F), PartPose.offsetAndRotation(-3.59863741F, -0.7919100046F, 1.257519847F, 0.47315191F, 0F, 1.88156919F));
        PartDefinition p5 = a5.addOrReplaceChild("r7_t3_p_4_leaf_cuff_right", CubeListBuilder.create()
                .texOffs(54, 4).addBox(-0.2F, -0.65F, -0.425F, 0.4F, 1.3F, 0.85F), PartPose.offsetAndRotation(-4.65869758F, -1.018020005F, 2.123908217F, 0.01745329F, 0.55850536F, 0.34906585F));
        PartDefinition p6 = a5.addOrReplaceChild("r7_t3_p_5_leaf_cuff_tip_right", CubeListBuilder.create()
                .texOffs(40, 8).addBox(-0.145F, -0.49F, -0.355F, 0.29F, 0.98F, 0.71F), PartPose.offsetAndRotation(-6.1264732F, -1.580610005F, 2.873522877F, 0.01745329F, 0.48869219F, 0.38397244F));
        PartDefinition p29 = root.addOrReplaceChild("r7_t3_body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.48F, 1.33F, -2.66F, 6.96F, 5.46F, 0.56F)
                .texOffs(16, 0).addBox(-2.33F, 1.4F, -3.055F, 4.66F, 2.06F, 0.51F), PartPose.ZERO);
        PartDefinition p30 = p29.addOrReplaceChild("r7_t3_leaf_ribbon_right", CubeListBuilder.create(), PartPose.offset(-3.53F, 0.38F, 2.59F));
        PartDefinition a6 = p30.addOrReplaceChild("anim_cloth_ribbon_r_0", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition p31 = a6.addOrReplaceChild("r7_t3_p_13_trailing_canopy_right_1", CubeListBuilder.create()
                .texOffs(59, 11).addBox(-0.32F, -1.08891001F, -0.18F, 0.64F, 2.17782001F, 0.36F), PartPose.offsetAndRotation(-0.475F, 0.95F, 0.24F, 0.22222852F, 0F, 0.46364761F));
        PartDefinition a7 = a6.addOrReplaceChild("anim_cloth_ribbon_r_1", CubeListBuilder.create(), PartPose.offset(-0.9500000017F, 1.899999996F, 0.4799999964F));
        PartDefinition p32 = a7.addOrReplaceChild("r7_t3_p_14_trailing_canopy_right_2", CubeListBuilder.create()
                .texOffs(57, 6).addBox(-0.39F, -1.20525931F, -0.185F, 0.78F, 2.41051862F, 0.37F), PartPose.offsetAndRotation(-0.5349999983F, 1.020000004F, 0.3550000036F, 0.29897667F, 0F, 0.48306264F));
        PartDefinition a8 = a7.addOrReplaceChild("anim_cloth_ribbon_r_2", CubeListBuilder.create(), PartPose.offset(-1.069999995F, 2.040000008F, 0.7100000048F));
        PartDefinition p33 = a8.addOrReplaceChild("r7_t3_p_15_trailing_canopy_right_3", CubeListBuilder.create()
                .texOffs(61, 11).addBox(-0.235F, -1.21285819F, -0.135F, 0.47F, 2.42571639F, 0.27F), PartPose.offsetAndRotation(0.3599999966F, 1.119999996F, 0.2949999987F, 0.2456915F, 0F, -0.31099828F));
        PartDefinition p34 = p29.addOrReplaceChild("r7_t3_leaf_ribbon_left", CubeListBuilder.create(), PartPose.offset(3.53F, 0.38F, 2.59F));
        PartDefinition a2 = p34.addOrReplaceChild("anim_cloth_ribbon_l_0", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition p35 = a2.addOrReplaceChild("r7_t3_p_29_trailing_canopy_left_1", CubeListBuilder.create()
                .texOffs(33, 8).addBox(-0.32F, -1.08891001F, -0.18F, 0.64F, 2.17782001F, 0.36F), PartPose.offsetAndRotation(0.475F, 0.95F, 0.24F, 0.22222852F, 0F, -0.46364761F));
        PartDefinition a3 = a2.addOrReplaceChild("anim_cloth_ribbon_l_1", CubeListBuilder.create(), PartPose.offset(0.9500000017F, 1.899999996F, 0.4799999964F));
        PartDefinition p36 = a3.addOrReplaceChild("r7_t3_p_30_trailing_canopy_left_2", CubeListBuilder.create()
                .texOffs(50, 5).addBox(-0.39F, -1.20525931F, -0.185F, 0.78F, 2.41051862F, 0.37F), PartPose.offsetAndRotation(0.5349999983F, 1.020000004F, 0.3550000036F, 0.29897667F, 0F, -0.48306264F));
        PartDefinition a4 = a3.addOrReplaceChild("anim_cloth_ribbon_l_2", CubeListBuilder.create(), PartPose.offset(1.069999995F, 2.040000008F, 0.7100000048F));
        PartDefinition p37 = a4.addOrReplaceChild("r7_t3_p_31_trailing_canopy_left_3", CubeListBuilder.create()
                .texOffs(35, 8).addBox(-0.235F, -1.21285819F, -0.135F, 0.47F, 2.42571639F, 0.27F), PartPose.offsetAndRotation(-0.3599999966F, 1.119999996F, 0.2949999987F, 0.2456915F, 0F, 0.31099828F));
        PartDefinition p38 = p29.addOrReplaceChild("r7_t3_p_34_leaf_mantle_locket", CubeListBuilder.create()
                .texOffs(38, 3).addBox(-0.8F, -0.8F, -0.2F, 1.6F, 1.6F, 0.4F), PartPose.offsetAndRotation(0F, 3.44F, -3.19F, 0F, 0F, 0.78539816F));
        PartDefinition p39 = p29.addOrReplaceChild("r7_t3_p_35_leaf_mantle_heart", CubeListBuilder.create()
                .texOffs(40, 6).addBox(-0.41F, -0.41F, -0.125F, 0.82F, 0.82F, 0.25F), PartPose.offsetAndRotation(0F, 3.44F, -3.46F, 0F, 0F, 0.78539816F));
        PartDefinition p40 = p29.addOrReplaceChild("r7_t3_p_36_leaf_mantle_lapel_right", CubeListBuilder.create()
                .texOffs(43, 0).addBox(-1.35F, -1.35F, -0.295F, 2.7F, 2.7F, 0.59F), PartPose.offsetAndRotation(-2.55F, 2.88F, -2.84F, 0F, 0F, -0.50614548F));
        PartDefinition p41 = p29.addOrReplaceChild("r7_t3_p_37_leaf_mantle_spaulder_right", CubeListBuilder.create()
                .texOffs(27, 0).addBox(-1.06F, -0.47F, -0.94F, 2.12F, 0.94F, 1.88F), PartPose.offsetAndRotation(-4.27F, 1.4F, -3.1F, 0F, 0F, -0.34906585F));
        PartDefinition p42 = p29.addOrReplaceChild("r7_t3_p_38_leaf_mantle_vine_tail_right", CubeListBuilder.create()
                .texOffs(25, 7).addBox(-0.75F, -2.07F, -0.235F, 1.5F, 4.14F, 0.47F), PartPose.offsetAndRotation(-2.83F, 6.55F, -2.59F, 0F, 0F, 0.2268928F));
        PartDefinition p43 = p29.addOrReplaceChild("r7_t3_p_39_leaf_mantle_lapel_left", CubeListBuilder.create()
                .texOffs(50, 0).addBox(-1.35F, -1.35F, -0.295F, 2.7F, 2.7F, 0.59F), PartPose.offsetAndRotation(2.55F, 2.88F, -2.84F, 0F, 0F, 0.50614548F));
        PartDefinition p44 = p29.addOrReplaceChild("r7_t3_p_40_leaf_mantle_spaulder_left", CubeListBuilder.create()
                .texOffs(35, 0).addBox(-1.06F, -0.47F, -0.94F, 2.12F, 0.94F, 1.88F), PartPose.offsetAndRotation(4.27F, 1.4F, -3.1F, 0F, 0F, 0.34906585F));
        PartDefinition p45 = p29.addOrReplaceChild("r7_t3_p_41_leaf_mantle_vine_tail_left", CubeListBuilder.create()
                .texOffs(34, 3).addBox(-0.75F, -2.07F, -0.235F, 1.5F, 4.14F, 0.47F), PartPose.offsetAndRotation(2.83F, 6.55F, -2.59F, 0F, 0F, -0.2268928F));
        return LayerDefinition.create(mesh,64,64);
    }
}
