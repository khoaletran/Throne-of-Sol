package solrpg.client.model.race;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

// Mojang mappings, Minecraft Java 1.21.1; geometry only.
// Bake once; render HEAD and BODY beneath their corresponding posed player anchors.
public final class R5T3Layer {
    public static final String HEAD = "r5_t3_head";
    public static final String BODY = "r5_t3_body";
    private R5T3Layer() {}

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("r5_t3_head", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition p1 = root.addOrReplaceChild("r5_t3_body", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition p2 = p1.addOrReplaceChild("r5_t3_p_0_basalt_shell_left_collar_fragment", CubeListBuilder.create()
                .texOffs(53, 0).addBox(-1.83F, -1.385F, -0.74F, 3.66F, 2.77F, 1.48F), PartPose.offsetAndRotation(3.44F, 1.93F, -3.13F, 0F, 0F, 0.26179939F));
        PartDefinition p3 = p1.addOrReplaceChild("r5_t3_p_1_basalt_shell_left_collar_shear_facet", CubeListBuilder.create()
                .texOffs(47, 9).addBox(-1.555F, -0.975F, -0.235F, 3.11F, 1.95F, 0.47F), PartPose.offsetAndRotation(3.56F, 1.6F, -3.9F, 0F, 0F, 0.31415927F));
        PartDefinition p4 = p1.addOrReplaceChild("r5_t3_p_2_basalt_shell_left_main_fragment", CubeListBuilder.create()
                .texOffs(23, 9).addBox(-1.04F, -1.465F, -0.725F, 2.08F, 2.93F, 1.45F), PartPose.offsetAndRotation(2.77F, 4.31F, -3.09F, 0F, 0F, 0.31415927F));
        PartDefinition p5 = p1.addOrReplaceChild("r5_t3_p_3_basalt_shell_left_main_shear_facet", CubeListBuilder.create()
                .texOffs(43, 13).addBox(-0.765F, -1.055F, -0.235F, 1.53F, 2.11F, 0.47F), PartPose.offsetAndRotation(2.89F, 3.98F, -3.86F, 0F, 0F, 0.26179939F));
        PartDefinition p6 = p1.addOrReplaceChild("r5_t3_p_4_basalt_shell_left_fall_fragment", CubeListBuilder.create()
                .texOffs(40, 5).addBox(-1.47F, -1.225F, -0.655F, 2.94F, 2.45F, 1.31F), PartPose.offsetAndRotation(2.22F, 7.5F, -2.98F, 0F, 0F, -0.34906585F));
        PartDefinition p7 = p1.addOrReplaceChild("r5_t3_p_5_basalt_shell_left_fall_shear_facet", CubeListBuilder.create()
                .texOffs(58, 5).addBox(-1.195F, -0.815F, -0.235F, 2.39F, 1.63F, 0.47F), PartPose.offsetAndRotation(2.34F, 7.17F, -3.75F, 0F, 0F, -0.29670597F));
        PartDefinition p8 = p1.addOrReplaceChild("r5_t3_p_6_basalt_shell_right_collar_fragment", CubeListBuilder.create()
                .texOffs(29, 5).addBox(-1.905F, -1.135F, -0.775F, 3.81F, 2.27F, 1.55F), PartPose.offsetAndRotation(-2.82F, 1.76F, -3.09F, 0F, 0F, -0.2268928F));
        PartDefinition p9 = p1.addOrReplaceChild("r5_t3_p_7_basalt_shell_right_collar_shear_facet", CubeListBuilder.create()
                .texOffs(55, 9).addBox(-1.63F, -0.725F, -0.235F, 3.26F, 1.45F, 0.47F), PartPose.offsetAndRotation(-2.92F, 1.43F, -3.86F, 0F, 0F, -0.27925268F));
        PartDefinition p10 = p1.addOrReplaceChild("r5_t3_p_8_basalt_shell_right_main_fragment", CubeListBuilder.create()
                .texOffs(0, 12).addBox(-1.29F, -1.405F, -0.72F, 2.58F, 2.81F, 1.44F), PartPose.offsetAndRotation(-3.2F, 5.12F, -3.12F, 0F, 0F, -0.36651914F));
        PartDefinition p11 = p1.addOrReplaceChild("r5_t3_p_9_basalt_shell_right_main_shear_facet", CubeListBuilder.create()
                .texOffs(38, 13).addBox(-1.015F, -0.995F, -0.235F, 2.03F, 1.99F, 0.47F), PartPose.offsetAndRotation(-3.3F, 4.79F, -3.89F, 0F, 0F, -0.31415927F));
        PartDefinition p12 = p1.addOrReplaceChild("r5_t3_p_10_basalt_shell_right_fall_fragment", CubeListBuilder.create()
                .texOffs(49, 5).addBox(-1.435F, -0.97F, -0.665F, 2.87F, 1.94F, 1.33F), PartPose.offsetAndRotation(-1.67F, 7.32F, -2.9F, 0F, 0F, 0.36651914F));
        PartDefinition p13 = p1.addOrReplaceChild("r5_t3_p_11_basalt_shell_right_fall_shear_facet", CubeListBuilder.create()
                .texOffs(23, 14).addBox(-1.16F, -0.56F, -0.235F, 2.32F, 1.12F, 0.47F), PartPose.offsetAndRotation(-1.77F, 6.99F, -3.67F, 0F, 0F, 0.31415927F));
        PartDefinition p14 = p1.addOrReplaceChild("r5_t3_p_12_basalt_shell_left_cap", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-1.855F, -1.055F, -1.795F, 3.71F, 2.11F, 3.59F), PartPose.offsetAndRotation(6.56F, 0F, -0.05F, 0F, 0F, 0.2268928F));
        PartDefinition p15 = p1.addOrReplaceChild("r5_t3_p_13_basalt_shell_left_back_break", CubeListBuilder.create()
                .texOffs(29, 0).addBox(-1.9F, -1.26F, -0.96F, 3.8F, 2.52F, 1.92F), PartPose.offsetAndRotation(5.93F, 1.04F, 3.32F, 0F, -0.12217305F, -0.2443461F));
        PartDefinition p16 = p1.addOrReplaceChild("r5_t3_p_14_basalt_shell_right_cap", CubeListBuilder.create()
                .texOffs(0, 6).addBox(-1.62F, -0.97F, -1.555F, 3.24F, 1.94F, 3.11F), PartPose.offsetAndRotation(-6.19F, 0.11F, -0.08F, 0F, 0F, -0.2443461F));
        PartDefinition p17 = p1.addOrReplaceChild("r5_t3_p_15_basalt_shell_right_back_break", CubeListBuilder.create()
                .texOffs(41, 0).addBox(-1.855F, -1.14F, -0.905F, 3.71F, 2.28F, 1.81F), PartPose.offsetAndRotation(-6.02F, 1.16F, 3.38F, 0F, 0.19198622F, 0.2268928F));
        PartDefinition p18 = p1.addOrReplaceChild("r5_t3_p_16_basalt_shell_back_seed", CubeListBuilder.create()
                .texOffs(15, 0).addBox(-2.21F, -2.42F, -1.1F, 4.42F, 4.84F, 2.2F), PartPose.offsetAndRotation(0.13F, 4.06F, 3.3F, 0F, 0F, 0.31415927F));
        PartDefinition p19 = p1.addOrReplaceChild("r5_t3_p_17_basalt_shell_back_cleavage", CubeListBuilder.create()
                .texOffs(9, 13).addBox(-1.56F, -1.645F, -0.385F, 3.12F, 3.29F, 0.77F), PartPose.offsetAndRotation(0.23F, 4.12F, 4.44F, 0F, 0F, 0.38397244F));
        PartDefinition p20 = p1.addOrReplaceChild("r5_t3_p_18_heart_bezel_recess", CubeListBuilder.create()
                .texOffs(13, 8).addBox(-1.905F, -1.895F, -0.47F, 3.81F, 3.79F, 0.94F), PartPose.offsetAndRotation(0F, 4.6F, -2.61F, 0F, 0F, 0.78539816F));
        PartDefinition p21 = p1.addOrReplaceChild("r5_t3_p_19_heart_keyline", CubeListBuilder.create()
                .texOffs(55, 11).addBox(-1.385F, -1.405F, -0.31F, 2.77F, 2.81F, 0.62F), PartPose.offsetAndRotation(0F, 4.6F, -3.29F, 0F, 0F, 0.78539816F));
        PartDefinition p22 = p1.addOrReplaceChild("r5_t3_p_20_heart_core_plate", CubeListBuilder.create()
                .texOffs(17, 13).addBox(-1.19F, -1.19F, -0.26F, 2.38F, 2.38F, 0.52F), PartPose.offsetAndRotation(0F, 4.6F, -3.81F, 0F, 0F, 0.78539816F));
        PartDefinition p23 = p1.addOrReplaceChild("r5_t3_p_21_heart_core_lens", CubeListBuilder.create()
                .texOffs(17, 16).addBox(-0.86F, -0.86F, -0.17F, 1.72F, 1.72F, 0.34F), PartPose.offsetAndRotation(0F, 4.6F, -4.2F, 0F, 0F, 0.78539816F));
        PartDefinition p24 = p1.addOrReplaceChild("r5_t3_p_22_heart_core_nimbus", CubeListBuilder.create()
                .texOffs(61, 15).addBox(-0.46F, -0.46F, -0.115F, 0.92F, 0.92F, 0.23F), PartPose.offsetAndRotation(0F, 4.6F, -4.46F, 0F, 0F, 0.78539816F));
        PartDefinition p25 = p1.addOrReplaceChild("r5_t3_p_23_stone_rift_splinter_0", CubeListBuilder.create()
                .texOffs(13, 6).addBox(-0.18F, -0.66206118F, -0.11F, 0.36F, 1.32412235F, 0.22F), PartPose.offsetAndRotation(2.325F, 2.86F, -4.01F, 0F, 0F, -2.05808818F));
        PartDefinition p26 = p1.addOrReplaceChild("r5_t3_p_24_stone_rift_splinter_1", CubeListBuilder.create()
                .texOffs(29, 14).addBox(-0.18F, -0.79011075F, -0.11F, 0.36F, 1.5802215F, 0.22F), PartPose.offsetAndRotation(-2.715F, 6.015F, -4.045F, -0.04431209F, 0F, 1.10431586F));
        PartDefinition p27 = p1.addOrReplaceChild("r5_t3_p_25_stone_rift_splinter_2", CubeListBuilder.create()
                .texOffs(62, 11).addBox(-0.18F, -0.55879334F, -0.11F, 0.36F, 1.11758669F, 0.22F), PartPose.offsetAndRotation(1.885F, 6.445F, -4.01F, 0F, 0F, -0.81070921F));
        PartDefinition a1 = p1.addOrReplaceChild("anim_orbit", CubeListBuilder.create(), PartPose.offset(0F, 4.42F, 7.92F));
        PartDefinition p28 = a1.addOrReplaceChild("r5_t3_stone_orbit", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 0F, 0F, 0.03490659F, 0.19198622F, 0.29670597F));
        PartDefinition a2 = a1.addOrReplaceChild("anim_sat_0", CubeListBuilder.create(), PartPose.offset(-7.287831956F, -2.353520377F, 1.484199185F));
        PartDefinition p29 = a2.addOrReplaceChild("r5_t3_orbit_rock_0", CubeListBuilder.create()
                .texOffs(0, 17).addBox(-1.055F, -0.865F, -0.715F, 2.11F, 1.73F, 1.43F), PartPose.offsetAndRotation(0F, 0F, 0F, 0.2378405837F, 0.177788454F, 0.5448926462F));
        PartDefinition p30 = p29.addOrReplaceChild("r5_t3_p_27_orbit_boulder_facet_0", CubeListBuilder.create()
                .texOffs(8, 18).addBox(-0.655F, -0.575F, -0.48F, 1.31F, 1.15F, 0.96F), PartPose.offsetAndRotation(0.41F, -0.28F, 0.57F, 0F, 0F, 0.36651914F));
        PartDefinition p31 = p29.addOrReplaceChild("r5_t3_p_28_orbit_ore_0", CubeListBuilder.create()
                .texOffs(62, 13).addBox(-0.295F, -0.33F, -0.105F, 0.59F, 0.66F, 0.21F), PartPose.offsetAndRotation(0.47F, -0.27F, 1.14F, 0F, 0F, 0.31415927F));
        PartDefinition a3 = a1.addOrReplaceChild("anim_sat_1", CubeListBuilder.create(), PartPose.offset(-2.507842264F, -6.012899153F, 0.6294211265F));
        PartDefinition p32 = a3.addOrReplaceChild("r5_t3_orbit_rock_1", CubeListBuilder.create()
                .texOffs(47, 12).addBox(-0.905F, -0.865F, -0.715F, 1.81F, 1.73F, 1.43F), PartPose.offsetAndRotation(0F, 0F, 0F, 0.00748195464F, 0.1052708156F, 1.122338597F));
        PartDefinition p33 = p32.addOrReplaceChild("r5_t3_p_30_orbit_boulder_facet_1", CubeListBuilder.create()
                .texOffs(22, 16).addBox(-0.655F, -0.575F, -0.48F, 1.31F, 1.15F, 0.96F), PartPose.offsetAndRotation(0.41F, -0.28F, 0.57F, 0F, 0F, 0.36651914F));
        PartDefinition a4 = a1.addOrReplaceChild("anim_sat_2", CubeListBuilder.create(), PartPose.offset(4.931869253F, -4.030966433F, -0.8761137387F));
        PartDefinition p34 = a4.addOrReplaceChild("r5_t3_orbit_rock_2", CubeListBuilder.create()
                .texOffs(31, 9).addBox(-1.055F, -0.865F, -0.715F, 2.11F, 1.73F, 1.43F), PartPose.offsetAndRotation(0F, 0F, 0F, 0.3521739911F, -0.0006042039643F, 1.689548783F));
        PartDefinition p35 = p34.addOrReplaceChild("r5_t3_p_32_orbit_boulder_facet_2", CubeListBuilder.create()
                .texOffs(38, 16).addBox(-0.655F, -0.575F, -0.48F, 1.31F, 1.15F, 0.96F), PartPose.offsetAndRotation(0.41F, -0.28F, 0.57F, 0F, 0F, 0.36651914F));
        PartDefinition a5 = a1.addOrReplaceChild("anim_sat_3", CubeListBuilder.create(), PartPose.offset(7.416061316F, 1.786592273F, -1.496436639F));
        PartDefinition p36 = a5.addOrReplaceChild("r5_t3_orbit_rock_3", CubeListBuilder.create()
                .texOffs(54, 15).addBox(-0.905F, -0.865F, -0.715F, 1.81F, 1.73F, 1.43F), PartPose.offsetAndRotation(0F, 0F, 0F, 0.006829015044F, -0.1062899683F, 2.256827909F));
        PartDefinition p37 = p36.addOrReplaceChild("r5_t3_p_34_orbit_boulder_facet_3", CubeListBuilder.create()
                .texOffs(27, 17).addBox(-0.655F, -0.575F, -0.48F, 1.31F, 1.15F, 0.96F), PartPose.offsetAndRotation(0.41F, -0.28F, 0.57F, 0F, 0F, 0.36651914F));
        PartDefinition p38 = p36.addOrReplaceChild("r5_t3_p_35_orbit_ore_3", CubeListBuilder.create()
                .texOffs(62, 14).addBox(-0.295F, -0.33F, -0.105F, 0.59F, 0.66F, 0.21F), PartPose.offsetAndRotation(0.47F, -0.27F, 1.14F, 0F, 0F, 0.31415927F));
        PartDefinition a6 = a1.addOrReplaceChild("anim_sat_4", CubeListBuilder.create(), PartPose.offset(2.914833794F, 5.541647743F, -0.6985586966F));
        PartDefinition p39 = a6.addOrReplaceChild("r5_t3_orbit_rock_4", CubeListBuilder.create()
                .texOffs(39, 9).addBox(-1.055F, -0.865F, -0.715F, 2.11F, 1.73F, 1.43F), PartPose.offsetAndRotation(0F, 0F, 0F, 0.2367225217F, -0.1782878525F, 2.834402938F));
        PartDefinition p40 = p39.addOrReplaceChild("r5_t3_p_37_orbit_boulder_facet_4", CubeListBuilder.create()
                .texOffs(32, 17).addBox(-0.655F, -0.575F, -0.48F, 1.31F, 1.15F, 0.96F), PartPose.offsetAndRotation(0.41F, -0.28F, 0.57F, 0F, 0F, 0.36651914F));
        PartDefinition a7 = a1.addOrReplaceChild("anim_sat_5", CubeListBuilder.create(), PartPose.offset(-5.055893606F, 3.55412539F, 0.9113355923F));
        PartDefinition p41 = a7.addOrReplaceChild("r5_t3_orbit_rock_5", CubeListBuilder.create()
                .texOffs(31, 13).addBox(-0.905F, -0.865F, -0.715F, 1.81F, 1.73F, 1.43F), PartPose.offsetAndRotation(0F, 0F, 0F, -0.1885901804F, -0.1925657279F, -2.862657852F));
        PartDefinition p42 = p41.addOrReplaceChild("r5_t3_p_39_orbit_boulder_facet_5", CubeListBuilder.create()
                .texOffs(43, 16).addBox(-0.655F, -0.575F, -0.48F, 1.31F, 1.15F, 0.96F), PartPose.offsetAndRotation(0.41F, -0.28F, 0.57F, 0F, 0F, 0.36651914F));
        return LayerDefinition.create(mesh,64,64);
    }
}
