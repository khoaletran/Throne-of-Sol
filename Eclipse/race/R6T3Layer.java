package solrpg.client.model.race;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

// Mojang mappings, Minecraft Java 1.21.1; geometry only.
// Bake once; render HEAD and BODY beneath their corresponding posed player anchors.
public final class R6T3Layer {
    public static final String HEAD = "r6_t3_head";
    public static final String BODY = "r6_t3_body";
    private R6T3Layer() {}

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("r6_t3_head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.235F, -7.585F, -5.005F, 6.47F, 1.17F, 0.87F)
                .texOffs(15, 0).addBox(-3F, -7.495F, -5.305F, 6F, 0.79F, 0.33F)
                .texOffs(28, 0).addBox(-2.89F, -7.93F, -5.415F, 5.78F, 1.44F, 0.41F)
                .texOffs(41, 0).addBox(-2.17F, -7.765F, -5.615F, 4.34F, 1.07F, 0.29F), PartPose.ZERO);
        PartDefinition p19 = p0.addOrReplaceChild("r6_t3_p_26_coral_crest_petals_0", CubeListBuilder.create()
                .texOffs(52, 6).addBox(-0.61F, -0.37F, -0.115F, 1.22F, 0.74F, 0.23F), PartPose.offsetAndRotation(-2.41F, -7.39F, -5.58F, 0F, 0F, -0.27925268F));
        PartDefinition p20 = p0.addOrReplaceChild("r6_t3_p_27_coral_crest_petals_1", CubeListBuilder.create()
                .texOffs(45, 8).addBox(-0.61F, -0.37F, -0.115F, 1.22F, 0.74F, 0.23F), PartPose.offsetAndRotation(-1.28F, -7.52F, -5.58F, 0F, 0F, -0.27925268F));
        PartDefinition p21 = p0.addOrReplaceChild("r6_t3_p_28_coral_crest_petals_2", CubeListBuilder.create()
                .texOffs(58, 6).addBox(-0.61F, -0.37F, -0.115F, 1.22F, 0.74F, 0.23F), PartPose.offsetAndRotation(1.28F, -7.52F, -5.58F, 0F, 0F, 0.27925268F));
        PartDefinition p22 = p0.addOrReplaceChild("r6_t3_p_29_coral_crest_petals_3", CubeListBuilder.create()
                .texOffs(61, 6).addBox(-0.61F, -0.37F, -0.115F, 1.22F, 0.74F, 0.23F), PartPose.offsetAndRotation(2.41F, -7.39F, -5.58F, 0F, 0F, 0.27925268F));
        PartDefinition p23 = p0.addOrReplaceChild("r6_t3_p_30_crest_abyss_gem_mount", CubeListBuilder.create()
                .texOffs(59, 4).addBox(-0.68F, -0.605F, -0.215F, 1.36F, 1.21F, 0.43F), PartPose.offsetAndRotation(0F, -7.24F, -5.72F, 0F, 0F, 0.78539816F));
        PartDefinition p24 = p0.addOrReplaceChild("r6_t3_p_31_crest_abyss_gem", CubeListBuilder.create()
                .texOffs(55, 5).addBox(-0.47F, -0.465F, -0.13F, 0.94F, 0.93F, 0.26F), PartPose.offsetAndRotation(0F, -7.24F, -6.05F, 0F, 0F, 0.78539816F));
        PartDefinition a1 = p0.addOrReplaceChild("anim_ear_l", CubeListBuilder.create(), PartPose.offset(4.61F, -4.17F, 0.88F));
        PartDefinition p1 = a1.addOrReplaceChild("r6_t3_ear_fin_l", CubeListBuilder.create()
                .texOffs(0, 15).addBox(-0.485F, -0.77F, -0.65F, 1.17F, 1.76F, 1.2F), PartPose.ZERO);
        PartDefinition p2 = p1.addOrReplaceChild("r6_t3_p_1_fin_l_membrane_0", CubeListBuilder.create()
                .texOffs(16, 8).addBox(-0.845F, -2.07937781F, -0.305F, 1.69F, 4.15875562F, 0.61F), PartPose.offsetAndRotation(1.63328F, -1.58168F, 0.57664F, 0.34162995F, 0F, -2.1741562F));
        PartDefinition p3 = p1.addOrReplaceChild("r6_t3_p_2_fin_l_ray_tip_0", CubeListBuilder.create()
                .texOffs(10, 3).addBox(-0.565F, -0.51984445F, -0.255F, 1.13F, 1.0396889F, 0.51F), PartPose.offsetAndRotation(3.64988F, -2.97128F, 1.44744F, 0.34162995F, 0F, -2.1741562F));
        PartDefinition p4 = p1.addOrReplaceChild("r6_t3_p_3_fin_l_membrane_1", CubeListBuilder.create()
                .texOffs(0, 3).addBox(-0.845F, -3.07796047F, -0.305F, 1.69F, 6.15592095F, 0.61F), PartPose.offsetAndRotation(2.9658F, -0.55F, 0.8952F, 0.33612222F, 0F, -1.73674841F));
        PartDefinition p5 = p1.addOrReplaceChild("r6_t3_p_4_fin_l_membrane_2", CubeListBuilder.create()
                .texOffs(45, 2).addBox(-0.845F, -2.25128122F, -0.305F, 1.69F, 4.50256244F, 0.61F), PartPose.offsetAndRotation(2.22176F, 0.6372F, 0.77728F, 0.40995075F, 0F, -1.42145807F));
        PartDefinition p6 = p1.addOrReplaceChild("r6_t3_p_5_fin_l_ray_tip_2", CubeListBuilder.create()
                .texOffs(60, 0).addBox(-0.565F, -0.56282031F, -0.255F, 1.13F, 1.12564061F, 0.51F), PartPose.offsetAndRotation(4.77396F, 1.0212F, 1.89888F, 0.40995075F, 0F, -1.42145807F));
        PartDefinition p7 = p1.addOrReplaceChild("r6_t3_p_6_fin_l_membrane_3", CubeListBuilder.create()
                .texOffs(31, 4).addBox(-0.845F, -2.38753286F, -0.305F, 1.69F, 4.77506572F, 0.61F), PartPose.offsetAndRotation(1.9894F, 1.7728F, 1.1536F, 0.56265961F, 0F, -1.02818582F));
        PartDefinition p8 = p1.addOrReplaceChild("r6_t3_p_7_fin_l_membrane_4", CubeListBuilder.create()
                .texOffs(0, 10).addBox(-0.845F, -2.04202775F, -0.305F, 1.69F, 4.08405549F, 0.61F), PartPose.offsetAndRotation(1.543F, 2.2236F, 1.1156F, 0.6498724F, 0F, -0.83299782F));
        PartDefinition p9 = p1.addOrReplaceChild("r6_t3_p_8_fin_l_bio_rib", CubeListBuilder.create()
                .texOffs(15, 12).addBox(-0.115F, -1.36188289F, -0.11F, 0.23F, 2.72376578F, 0.22F), PartPose.offsetAndRotation(1.58F, -0.88F, 0.015F, 0.28660448F, 0F, -1.9143352F));
        PartDefinition a2 = p0.addOrReplaceChild("anim_ear_r", CubeListBuilder.create(), PartPose.offset(-4.61F, -4.17F, 0.88F));
        PartDefinition p10 = a2.addOrReplaceChild("r6_t3_ear_fin_r", CubeListBuilder.create()
                .texOffs(5, 15).addBox(-0.685F, -0.77F, -0.65F, 1.17F, 1.76F, 1.2F), PartPose.ZERO);
        PartDefinition p11 = p10.addOrReplaceChild("r6_t3_p_10_fin_r_membrane_0", CubeListBuilder.create()
                .texOffs(5, 10).addBox(-0.845F, -2.07937781F, -0.305F, 1.69F, 4.15875562F, 0.61F), PartPose.offsetAndRotation(-1.63328F, -1.58168F, 0.57664F, 0.34162995F, 0F, 2.1741562F));
        PartDefinition p12 = p10.addOrReplaceChild("r6_t3_p_11_fin_r_ray_tip_0", CubeListBuilder.create()
                .texOffs(60, 2).addBox(-0.565F, -0.51984445F, -0.255F, 1.13F, 1.0396889F, 0.51F), PartPose.offsetAndRotation(-3.64988F, -2.97128F, 1.44744F, 0.34162995F, 0F, 2.1741562F));
        PartDefinition p13 = p10.addOrReplaceChild("r6_t3_p_12_fin_r_membrane_1", CubeListBuilder.create()
                .texOffs(5, 3).addBox(-0.845F, -3.07796047F, -0.305F, 1.69F, 6.15592095F, 0.61F), PartPose.offsetAndRotation(-2.9658F, -0.55F, 0.8952F, 0.33612222F, 0F, 1.73674841F));
        PartDefinition p14 = p10.addOrReplaceChild("r6_t3_p_13_fin_r_membrane_2", CubeListBuilder.create()
                .texOffs(24, 6).addBox(-0.845F, -2.25128122F, -0.305F, 1.69F, 4.50256244F, 0.61F), PartPose.offsetAndRotation(-2.22176F, 0.6372F, 0.77728F, 0.40995075F, 0F, 1.42145807F));
        PartDefinition p15 = p10.addOrReplaceChild("r6_t3_p_14_fin_r_ray_tip_2", CubeListBuilder.create()
                .texOffs(55, 3).addBox(-0.565F, -0.56282031F, -0.255F, 1.13F, 1.12564061F, 0.51F), PartPose.offsetAndRotation(-4.77396F, 1.0212F, 1.89888F, 0.40995075F, 0F, 1.42145807F));
        PartDefinition p16 = p10.addOrReplaceChild("r6_t3_p_15_fin_r_membrane_3", CubeListBuilder.create()
                .texOffs(36, 4).addBox(-0.845F, -2.38753286F, -0.305F, 1.69F, 4.77506572F, 0.61F), PartPose.offsetAndRotation(-1.9894F, 1.7728F, 1.1536F, 0.56265961F, 0F, 1.02818582F));
        PartDefinition p17 = p10.addOrReplaceChild("r6_t3_p_16_fin_r_membrane_4", CubeListBuilder.create()
                .texOffs(10, 12).addBox(-0.845F, -2.04202775F, -0.305F, 1.69F, 4.08405549F, 0.61F), PartPose.offsetAndRotation(-1.543F, 2.2236F, 1.1156F, 0.6498724F, 0F, 0.83299782F));
        PartDefinition p18 = p10.addOrReplaceChild("r6_t3_p_17_fin_r_bio_rib", CubeListBuilder.create()
                .texOffs(23, 8).addBox(-0.115F, -1.36188289F, -0.11F, 0.23F, 2.72376578F, 0.22F), PartPose.offsetAndRotation(-1.58F, -0.88F, 0.015F, 0.28660448F, 0F, 1.9143352F));
        PartDefinition p25 = root.addOrReplaceChild("r6_t3_body", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition p26 = p25.addOrReplaceChild("r6_t3_p_18_gill_collar_l_shell_panel", CubeListBuilder.create()
                .texOffs(51, 0).addBox(-1.56F, -0.795F, -0.505F, 3.12F, 1.59F, 1.01F), PartPose.offsetAndRotation(1.61F, 1.38F, -2.71F, 0F, 0F, -0.31415927F));
        PartDefinition p27 = p25.addOrReplaceChild("r6_t3_p_19_gill_collar_l_nacre_cut", CubeListBuilder.create()
                .texOffs(31, 2).addBox(-1.315F, -0.64F, -0.205F, 2.63F, 1.28F, 0.41F), PartPose.offsetAndRotation(1.66F, 1.48F, -3.3F, 0F, 0F, -0.31415927F));
        PartDefinition p28 = p25.addOrReplaceChild("r6_t3_p_20_gill_collar_r_shell_panel", CubeListBuilder.create()
                .texOffs(15, 2).addBox(-1.56F, -0.795F, -0.505F, 3.12F, 1.59F, 1.01F), PartPose.offsetAndRotation(-1.61F, 1.38F, -2.71F, 0F, 0F, 0.31415927F));
        PartDefinition p29 = p25.addOrReplaceChild("r6_t3_p_21_gill_collar_r_nacre_cut", CubeListBuilder.create()
                .texOffs(38, 2).addBox(-1.315F, -0.64F, -0.205F, 2.63F, 1.28F, 0.41F), PartPose.offsetAndRotation(-1.66F, 1.48F, -3.3F, 0F, 0F, 0.31415927F));
        PartDefinition a3 = p25.addOrReplaceChild("anim_tail_0", CubeListBuilder.create(), PartPose.offset(0F, 9.69F, 2.87F));
        PartDefinition p30 = a3.addOrReplaceChild("r6_t3_fish_tail", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition p42 = p30.addOrReplaceChild("r6_t3_p_32_tail_base_keel", CubeListBuilder.create()
                .texOffs(24, 2).addBox(-0.93F, -1.15550855F, -0.58F, 1.86F, 2.31101709F, 1.16F), PartPose.offsetAndRotation(0F, 0.46F, 1.06F, 1.16135912F, 0F, 0F));
        PartDefinition a4 = a3.addOrReplaceChild("anim_tail_1", CubeListBuilder.create(), PartPose.offset(0F, 0.92F, 2.12F));
        PartDefinition p31 = a4.addOrReplaceChild("r6_t3_fish_tail_mid", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition p39 = p31.addOrReplaceChild("r6_t3_p_33_tail_mid_colour", CubeListBuilder.create()
                .texOffs(10, 8).addBox(-0.84F, -1.14431202F, -0.515F, 1.68F, 2.28862404F, 1.03F), PartPose.offsetAndRotation(0F, 0.615F, 0.965F, 1.00339687F, 0F, 0F));
        PartDefinition p40 = p31.addOrReplaceChild("r6_t3_p_34_tail_last_colour", CubeListBuilder.create()
                .texOffs(50, 3).addBox(-0.68F, -0.94540996F, -0.41F, 1.36F, 1.89081993F, 0.82F), PartPose.offsetAndRotation(0F, 1.6F, 2.8F, 1.16868231F, 0F, 0F));
        PartDefinition p41 = p31.addOrReplaceChild("r6_t3_p_35_tail_bio_line", CubeListBuilder.create()
                .texOffs(50, 6).addBox(-0.215F, -1.15101043F, -0.145F, 0.43F, 2.30202085F, 0.29F), PartPose.offsetAndRotation(0F, 0.165F, 1.19F, 0.98640817F, 0F, 0F));
        PartDefinition a5 = a4.addOrReplaceChild("anim_tail_2", CubeListBuilder.create(), PartPose.offset(0F, 1.97F, 3.67F));
        PartDefinition p32 = a5.addOrReplaceChild("r6_t3_fish_tail_fluke", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 0F, 0F, 0.19198622F, 0F, 0F));
        PartDefinition p33 = p32.addOrReplaceChild("r6_t3_p_36_fluke_l_main", CubeListBuilder.create()
                .texOffs(10, 5).addBox(-1.19F, -0.88995786F, -0.36F, 2.38F, 1.77991573F, 0.72F), PartPose.offsetAndRotation(1.16F, 0.17F, 0.265F, 0.4724595F, 0F, -1.39320016F));
        PartDefinition p34 = p32.addOrReplaceChild("r6_t3_p_37_fluke_l_blade", CubeListBuilder.create()
                .texOffs(41, 4).addBox(-0.71F, -0.846478F, -0.27F, 1.42F, 1.69295599F, 0.54F), PartPose.offsetAndRotation(2.7F, 0.265F, 1.04F, 0.45237768F, 0F, -1.6299378F));
        PartDefinition p35 = p32.addOrReplaceChild("r6_t3_p_38_fluke_l_trim", CubeListBuilder.create()
                .texOffs(29, 6).addBox(-0.175F, -1.45277321F, -0.145F, 0.35F, 2.90554642F, 0.29F), PartPose.offsetAndRotation(1.905F, -0.265F, 0.71F, 0.46387855F, 0F, -1.48989223F));
        PartDefinition p36 = p32.addOrReplaceChild("r6_t3_p_39_fluke_r_main", CubeListBuilder.create()
                .texOffs(17, 5).addBox(-1.19F, -0.88995786F, -0.36F, 2.38F, 1.77991573F, 0.72F), PartPose.offsetAndRotation(-1.16F, 0.17F, 0.265F, 0.4724595F, 0F, 1.39320016F));
        PartDefinition p37 = p32.addOrReplaceChild("r6_t3_p_40_fluke_r_blade", CubeListBuilder.create()
                .texOffs(41, 7).addBox(-0.71F, -0.846478F, -0.27F, 1.42F, 1.69295599F, 0.54F), PartPose.offsetAndRotation(-2.7F, 0.265F, 1.04F, 0.45237768F, 0F, 1.6299378F));
        PartDefinition p38 = p32.addOrReplaceChild("r6_t3_p_41_fluke_r_trim", CubeListBuilder.create()
                .texOffs(21, 8).addBox(-0.175F, -1.45277321F, -0.145F, 0.35F, 2.90554642F, 0.29F), PartPose.offsetAndRotation(-1.905F, -0.265F, 0.71F, 0.46387855F, 0F, 1.48989223F));
        return LayerDefinition.create(mesh,64,64);
    }
}
