package solrpg.client.model.race;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

// Mojang mappings, Minecraft Java 1.21.1; geometry only.
// Bake once; render HEAD and BODY beneath their corresponding posed player anchors.
public final class R7T2Layer {
    public static final String HEAD = "r7_t2_head";
    public static final String BODY = "r7_t2_body";
    private R7T2Layer() {}

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("r7_t2_head", CubeListBuilder.create()
                .texOffs(54, 6).addBox(-3.99F, -7.825F, -4.98F, 0.46F, 0.45F, 0.34F)
                .texOffs(56, 6).addBox(3.53F, -7.825F, -4.98F, 0.46F, 0.45F, 0.34F), PartPose.ZERO);
        PartDefinition p6 = p0.addOrReplaceChild("r7_t2_p_5_wreath_holly_right_1", CubeListBuilder.create()
                .texOffs(28, 3).addBox(-0.17F, -1.0341905F, -0.18F, 0.34F, 2.06838101F, 0.36F), PartPose.offsetAndRotation(-1.025F, -7.55F, -4.495F, -0.04352603F, 0F, 1.44464061F));
        PartDefinition p7 = p0.addOrReplaceChild("r7_t2_p_6_wreath_holly_right_2", CubeListBuilder.create()
                .texOffs(30, 3).addBox(-0.21F, -1.10538455F, -0.195F, 0.42F, 2.2107691F, 0.39F), PartPose.offsetAndRotation(-3.155F, -7.445F, -4.555F, -0.01357035F, 0F, 1.5934169F));
        PartDefinition p8 = p0.addOrReplaceChild("r7_t2_p_7_wreath_holly_right_3", CubeListBuilder.create()
                .texOffs(32, 3).addBox(-0.215F, -1.14251915F, -0.215F, 0.43F, 2.28503829F, 0.43F), PartPose.offsetAndRotation(-4.425F, -7.435F, -3.44F, 1.4226237F, 0F, 1.36177338F));
        PartDefinition p9 = p0.addOrReplaceChild("r7_t2_p_8_wreath_tip_0_right", CubeListBuilder.create()
                .texOffs(8, 5).addBox(-0.645F, -0.21F, -0.16F, 1.29F, 0.42F, 0.32F), PartPose.offsetAndRotation(-1.05F, -7.69F, -4.71F, 0F, 0F, 0.50614548F));
        PartDefinition p10 = p0.addOrReplaceChild("r7_t2_p_9_wreath_tip_1_right", CubeListBuilder.create()
                .texOffs(12, 5).addBox(-0.645F, -0.21F, -0.16F, 1.29F, 0.42F, 0.32F), PartPose.offsetAndRotation(-2.8F, -7.86F, -4.71F, 0F, 0F, 0.31415927F));
        PartDefinition p16 = p0.addOrReplaceChild("r7_t2_p_19_wreath_holly_left_1", CubeListBuilder.create()
                .texOffs(40, 3).addBox(-0.17F, -1.0341905F, -0.18F, 0.34F, 2.06838101F, 0.36F), PartPose.offsetAndRotation(1.025F, -7.55F, -4.495F, -0.04352603F, 0F, -1.44464061F));
        PartDefinition p17 = p0.addOrReplaceChild("r7_t2_p_20_wreath_holly_left_2", CubeListBuilder.create()
                .texOffs(42, 4).addBox(-0.21F, -1.10538455F, -0.195F, 0.42F, 2.2107691F, 0.39F), PartPose.offsetAndRotation(3.155F, -7.445F, -4.555F, -0.01357035F, 0F, -1.5934169F));
        PartDefinition p18 = p0.addOrReplaceChild("r7_t2_p_21_wreath_holly_left_3", CubeListBuilder.create()
                .texOffs(44, 4).addBox(-0.215F, -1.14251915F, -0.215F, 0.43F, 2.28503829F, 0.43F), PartPose.offsetAndRotation(4.425F, -7.435F, -3.44F, 1.4226237F, 0F, -1.36177338F));
        PartDefinition p19 = p0.addOrReplaceChild("r7_t2_p_22_wreath_tip_0_left", CubeListBuilder.create()
                .texOffs(8, 6).addBox(-0.645F, -0.21F, -0.16F, 1.29F, 0.42F, 0.32F), PartPose.offsetAndRotation(1.05F, -7.69F, -4.71F, 0F, 0F, -0.50614548F));
        PartDefinition p20 = p0.addOrReplaceChild("r7_t2_p_23_wreath_tip_1_left", CubeListBuilder.create()
                .texOffs(12, 6).addBox(-0.645F, -0.21F, -0.16F, 1.29F, 0.42F, 0.32F), PartPose.offsetAndRotation(2.8F, -7.86F, -4.71F, 0F, 0F, -0.31415927F));
        PartDefinition p21 = p0.addOrReplaceChild("r7_t2_p_36_eye_ember_right", CubeListBuilder.create()
                .texOffs(53, 4).addBox(-0.49F, -0.22F, -0.075F, 0.98F, 0.44F, 0.15F), PartPose.offsetAndRotation(-1.64F, -4.4F, -4.24F, 0F, 0F, -0.15707963F));
        PartDefinition p22 = p0.addOrReplaceChild("r7_t2_p_37_eye_ember_left", CubeListBuilder.create()
                .texOffs(53, 5).addBox(-0.49F, -0.22F, -0.075F, 0.98F, 0.44F, 0.15F), PartPose.offsetAndRotation(1.64F, -4.4F, -4.24F, 0F, 0F, 0.15707963F));
        PartDefinition a1 = p0.addOrReplaceChild("anim_ear_l", CubeListBuilder.create(), PartPose.offset(4.03F, -4.389999996F, -1.470000004F));
        PartDefinition p11 = a1.addOrReplaceChild("r7_t2_p_14_ear_leaf_left_1", CubeListBuilder.create()
                .texOffs(57, 3).addBox(-0.79F, -1.09460863F, -0.405F, 1.58F, 2.18921725F, 0.81F), PartPose.offsetAndRotation(1.45791672F, -0.2030400043F, 0.489222204F, 0.46333952F, 0F, -1.77966497F));
        PartDefinition p12 = a1.addOrReplaceChild("r7_t2_p_15_ear_leaf_left_2", CubeListBuilder.create()
                .texOffs(0, 5).addBox(-0.55F, -1.30146737F, -0.335F, 1.1F, 2.60293473F, 0.67F), PartPose.offsetAndRotation(3.52825285F, -0.7715520043F, 1.546573414F, 0.4517377F, 0F, -1.88822485F));
        PartDefinition p13 = a1.addOrReplaceChild("r7_t2_p_16_ear_leaf_left_3", CubeListBuilder.create()
                .texOffs(38, 3).addBox(-0.28F, -1.22905309F, -0.17F, 0.56F, 2.45810617F, 0.34F), PartPose.offsetAndRotation(5.66039007F, -1.583712004F, 2.635487334F, 0.43755777F, 0F, -1.98366882F));
        PartDefinition p14 = a1.addOrReplaceChild("r7_t2_p_17_ear_rose_cartilage_left", CubeListBuilder.create()
                .texOffs(62, 4).addBox(-0.23F, -1.82817231F, -0.11F, 0.46F, 3.65634461F, 0.22F), PartPose.offsetAndRotation(2.84844099F, -0.6038160043F, 0.874383464F, 0.4799113F, 0F, -1.87943703F));
        PartDefinition p15 = a1.addOrReplaceChild("r7_t2_p_18_leaf_cuff_left", CubeListBuilder.create()
                .texOffs(23, 3).addBox(-0.2F, -0.65F, -0.425F, 0.4F, 1.3F, 0.85F), PartPose.offsetAndRotation(3.65185501F, -0.7715520043F, 1.609698854F, 0.01745329F, -0.55850536F, -0.34906585F));
        PartDefinition a4 = p0.addOrReplaceChild("anim_ear_r", CubeListBuilder.create(), PartPose.offset(-4.03F, -4.389999996F, -1.470000004F));
        PartDefinition p1 = a4.addOrReplaceChild("r7_t2_p_0_ear_leaf_right_1", CubeListBuilder.create()
                .texOffs(57, 0).addBox(-0.79F, -1.09460863F, -0.405F, 1.58F, 2.18921725F, 0.81F), PartPose.offsetAndRotation(-1.45791672F, -0.2030400043F, 0.489222204F, 0.46333952F, 0F, 1.77966497F));
        PartDefinition p2 = a4.addOrReplaceChild("r7_t2_p_1_ear_leaf_right_2", CubeListBuilder.create()
                .texOffs(16, 3).addBox(-0.55F, -1.30146737F, -0.335F, 1.1F, 2.60293473F, 0.67F), PartPose.offsetAndRotation(-3.52825285F, -0.7715520043F, 1.546573414F, 0.4517377F, 0F, 1.88822485F));
        PartDefinition p3 = a4.addOrReplaceChild("r7_t2_p_2_ear_leaf_right_3", CubeListBuilder.create()
                .texOffs(26, 3).addBox(-0.28F, -1.22905309F, -0.17F, 0.56F, 2.45810617F, 0.34F), PartPose.offsetAndRotation(-5.66039007F, -1.583712004F, 2.635487334F, 0.43755777F, 0F, 1.98366882F));
        PartDefinition p4 = a4.addOrReplaceChild("r7_t2_p_3_ear_rose_cartilage_right", CubeListBuilder.create()
                .texOffs(62, 0).addBox(-0.23F, -1.82817231F, -0.11F, 0.46F, 3.65634461F, 0.22F), PartPose.offsetAndRotation(-2.84844099F, -0.6038160043F, 0.874383464F, 0.4799113F, 0F, 1.87943703F));
        PartDefinition p5 = a4.addOrReplaceChild("r7_t2_p_4_leaf_cuff_right", CubeListBuilder.create()
                .texOffs(20, 3).addBox(-0.2F, -0.65F, -0.425F, 0.4F, 1.3F, 0.85F), PartPose.offsetAndRotation(-3.65185501F, -0.7715520043F, 1.609698854F, 0.01745329F, 0.55850536F, 0.34906585F));
        PartDefinition p23 = root.addOrReplaceChild("r7_t2_body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.48F, 1.215F, -2.66F, 6.96F, 4.37F, 0.56F)
                .texOffs(16, 0).addBox(-2.33F, 1.4F, -3.055F, 4.66F, 2.06F, 0.51F), PartPose.ZERO);
        PartDefinition p24 = p23.addOrReplaceChild("r7_t2_vine_right", CubeListBuilder.create(), PartPose.offset(-3.72F, 0.39F, 2.59F));
        PartDefinition a5 = p24.addOrReplaceChild("anim_cloth_vine_r_0", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition p25 = a5.addOrReplaceChild("r7_t2_p_11_vine_shoulder_right_1", CubeListBuilder.create()
                .texOffs(34, 3).addBox(-0.215F, -0.94086396F, -0.205F, 0.43F, 1.88172793F, 0.41F), PartPose.offsetAndRotation(-0.8F, 0.475F, 0.14F, 0.14935405F, 0F, 1.03498509F));
        PartDefinition a6 = a5.addOrReplaceChild("anim_cloth_vine_r_1", CubeListBuilder.create(), PartPose.offset(-1.600000003F, 0.9499999993F, 0.2799999979F));
        PartDefinition p26 = a6.addOrReplaceChild("r7_t2_p_12_vine_shoulder_right_2", CubeListBuilder.create()
                .texOffs(36, 3).addBox(-0.22F, -0.93773664F, -0.18F, 0.44F, 1.87547327F, 0.36F), PartPose.offsetAndRotation(-0.2049999971F, 0.9150000007F, 0.01000000209F, 0.01066418F, 0F, 0.22040405F));
        PartDefinition p27 = a6.addOrReplaceChild("r7_t2_p_13_vine_shoulder_right_3", CubeListBuilder.create()
                .texOffs(50, 6).addBox(-0.14F, -0.55679889F, -0.15F, 0.28F, 1.11359777F, 0.3F), PartPose.offsetAndRotation(-0.1299999971F, 2.310000001F, 0.05500000209F, 0.06290079F, 0F, -0.52807445F));
        PartDefinition p28 = p23.addOrReplaceChild("r7_t2_vine_left", CubeListBuilder.create(), PartPose.offset(3.72F, 0.39F, 2.59F));
        PartDefinition a2 = p28.addOrReplaceChild("anim_cloth_vine_l_0", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition p29 = a2.addOrReplaceChild("r7_t2_p_25_vine_shoulder_left_1", CubeListBuilder.create()
                .texOffs(46, 4).addBox(-0.215F, -0.94086396F, -0.205F, 0.43F, 1.88172793F, 0.41F), PartPose.offsetAndRotation(0.8F, 0.475F, 0.14F, 0.14935405F, 0F, -1.03498509F));
        PartDefinition a3 = a2.addOrReplaceChild("anim_cloth_vine_l_1", CubeListBuilder.create(), PartPose.offset(1.600000003F, 0.9499999993F, 0.2799999979F));
        PartDefinition p30 = a3.addOrReplaceChild("r7_t2_p_26_vine_shoulder_left_2", CubeListBuilder.create()
                .texOffs(48, 4).addBox(-0.22F, -0.93773664F, -0.18F, 0.44F, 1.87547327F, 0.36F), PartPose.offsetAndRotation(0.2049999971F, 0.9150000007F, 0.01000000209F, 0.01066418F, 0F, -0.22040405F));
        PartDefinition p31 = a3.addOrReplaceChild("r7_t2_p_27_vine_shoulder_left_3", CubeListBuilder.create()
                .texOffs(52, 6).addBox(-0.14F, -0.55679889F, -0.15F, 0.28F, 1.11359777F, 0.3F), PartPose.offsetAndRotation(0.1299999971F, 2.310000001F, 0.05500000209F, 0.06290079F, 0F, 0.52807445F));
        PartDefinition p32 = p23.addOrReplaceChild("r7_t2_p_30_leaf_mantle_locket", CubeListBuilder.create()
                .texOffs(4, 5).addBox(-0.8F, -0.8F, -0.2F, 1.6F, 1.6F, 0.4F), PartPose.offsetAndRotation(0F, 3.44F, -3.19F, 0F, 0F, 0.78539816F));
        PartDefinition p33 = p23.addOrReplaceChild("r7_t2_p_31_leaf_mantle_heart", CubeListBuilder.create()
                .texOffs(50, 4).addBox(-0.41F, -0.41F, -0.125F, 0.82F, 0.82F, 0.25F), PartPose.offsetAndRotation(0F, 3.44F, -3.46F, 0F, 0F, 0.78539816F));
        PartDefinition p34 = p23.addOrReplaceChild("r7_t2_p_32_leaf_mantle_lapel_right", CubeListBuilder.create()
                .texOffs(43, 0).addBox(-1.35F, -1.35F, -0.295F, 2.7F, 2.7F, 0.59F), PartPose.offsetAndRotation(-2.55F, 2.88F, -2.84F, 0F, 0F, -0.50614548F));
        PartDefinition p35 = p23.addOrReplaceChild("r7_t2_p_33_leaf_mantle_spaulder_right", CubeListBuilder.create()
                .texOffs(27, 0).addBox(-1.06F, -0.47F, -0.94F, 2.12F, 0.94F, 1.88F), PartPose.offsetAndRotation(-4.27F, 1.4F, -3.1F, 0F, 0F, -0.34906585F));
        PartDefinition p36 = p23.addOrReplaceChild("r7_t2_p_34_leaf_mantle_lapel_left", CubeListBuilder.create()
                .texOffs(50, 0).addBox(-1.35F, -1.35F, -0.295F, 2.7F, 2.7F, 0.59F), PartPose.offsetAndRotation(2.55F, 2.88F, -2.84F, 0F, 0F, 0.50614548F));
        PartDefinition p37 = p23.addOrReplaceChild("r7_t2_p_35_leaf_mantle_spaulder_left", CubeListBuilder.create()
                .texOffs(35, 0).addBox(-1.06F, -0.47F, -0.94F, 2.12F, 0.94F, 1.88F), PartPose.offsetAndRotation(4.27F, 1.4F, -3.1F, 0F, 0F, 0.34906585F));
        return LayerDefinition.create(mesh,64,64);
    }
}
