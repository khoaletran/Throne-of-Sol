package solrpg.client.model.race;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

// Mojang mappings, Minecraft Java 1.21.1; geometry only.
// Bake once; render HEAD and BODY beneath their corresponding posed player anchors.
public final class R5T2Layer {
    public static final String HEAD = "r5_t2_head";
    public static final String BODY = "r5_t2_body";
    private R5T2Layer() {}

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("r5_t2_head", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition p1 = root.addOrReplaceChild("r5_t2_body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.505F, 0.75F, -2.86F, 7.01F, 5.52F, 0.76F), PartPose.ZERO);
        PartDefinition p2 = p1.addOrReplaceChild("r5_t2_p_0_basalt_shell_heavy_right_spine", CubeListBuilder.create()
                .texOffs(16, 0).addBox(-1.855F, -1.095F, -1.745F, 3.71F, 2.19F, 3.49F), PartPose.offsetAndRotation(-6.23F, -0.33F, -0.12F, 0F, 0F, -0.17453293F));
        PartDefinition p3 = p1.addOrReplaceChild("r5_t2_p_1_basalt_shell_heavy_right_front", CubeListBuilder.create()
                .texOffs(31, 0).addBox(-1.98F, -1.47F, -0.945F, 3.96F, 2.94F, 1.89F), PartPose.offsetAndRotation(-6.23F, 0.33F, -3.32F, 0F, -0.13962634F, -0.15707963F));
        PartDefinition p4 = p1.addOrReplaceChild("r5_t2_p_2_basalt_shell_heavy_right_facet", CubeListBuilder.create()
                .texOffs(26, 10).addBox(-1.44F, -0.965F, -0.5F, 2.88F, 1.93F, 1F), PartPose.offsetAndRotation(-6.41F, 0.05F, -4.26F, 0F, -0.2268928F, -0.33161256F));
        PartDefinition p5 = p1.addOrReplaceChild("r5_t2_p_3_basalt_shell_heavy_right_back", CubeListBuilder.create()
                .texOffs(43, 0).addBox(-1.835F, -1.46F, -0.93F, 3.67F, 2.92F, 1.86F), PartPose.offsetAndRotation(-6.45F, 0.52F, 3.33F, 0F, 0.19198622F, 0.13962634F));
        PartDefinition p6 = p1.addOrReplaceChild("r5_t2_p_4_basalt_shell_heavy_right_back_prism", CubeListBuilder.create()
                .texOffs(34, 10).addBox(-1.265F, -0.81F, -0.47F, 2.53F, 1.62F, 0.94F), PartPose.offsetAndRotation(-6.67F, -0.13F, 4.42F, 0F, 0.29670597F, -0.26179939F));
        PartDefinition p7 = p1.addOrReplaceChild("r5_t2_p_5_basalt_shell_left_front", CubeListBuilder.create()
                .texOffs(55, 0).addBox(-1.34F, -1.035F, -0.8F, 2.68F, 2.07F, 1.6F), PartPose.offsetAndRotation(5.4F, 1.52F, -3F, 0F, 0F, 0.27925268F));
        PartDefinition p8 = p1.addOrReplaceChild("r5_t2_p_6_basalt_shell_left_facet", CubeListBuilder.create()
                .texOffs(58, 12).addBox(-0.97F, -0.585F, -0.325F, 1.94F, 1.17F, 0.65F), PartPose.offsetAndRotation(5.47F, 1.17F, -3.84F, 0F, 0F, 0.33161256F));
        PartDefinition p9 = p1.addOrReplaceChild("r5_t2_p_7_basalt_shell_left_back", CubeListBuilder.create()
                .texOffs(55, 4).addBox(-1.395F, -1.065F, -0.845F, 2.79F, 2.13F, 1.69F), PartPose.offsetAndRotation(5.78F, 1.27F, 3.03F, 0F, 0F, -0.20943951F));
        PartDefinition p10 = p1.addOrReplaceChild("r5_t2_p_9_basalt_shell_right_upper_chisel_panel", CubeListBuilder.create()
                .texOffs(41, 5).addBox(-1.64F, -1.33F, -0.56F, 3.28F, 2.66F, 1.12F), PartPose.offsetAndRotation(-2.25F, 2.19F, -3.1F, 0F, 0F, -0.2268928F));
        PartDefinition p11 = p1.addOrReplaceChild("r5_t2_p_10_basalt_shell_right_upper_cut_plane", CubeListBuilder.create()
                .texOffs(10, 11).addBox(-1.4F, -0.885F, -0.26F, 2.8F, 1.77F, 0.52F), PartPose.offsetAndRotation(-2.205F, 1.8F, -3.77F, 0F, 0F, -0.2268928F));
        PartDefinition p12 = p1.addOrReplaceChild("r5_t2_p_11_basalt_shell_right_lower_chisel_panel", CubeListBuilder.create()
                .texOffs(50, 8).addBox(-1.47F, -1.185F, -0.56F, 2.94F, 2.37F, 1.12F), PartPose.offsetAndRotation(-2.08F, 4.69F, -3.1F, 0F, 0F, -0.31415927F));
        PartDefinition p13 = p1.addOrReplaceChild("r5_t2_p_12_basalt_shell_right_lower_cut_plane", CubeListBuilder.create()
                .texOffs(58, 14).addBox(-1.23F, -0.74F, -0.26F, 2.46F, 1.48F, 0.52F), PartPose.offsetAndRotation(-2.0384F, 4.3F, -3.77F, 0F, 0F, -0.31415927F));
        PartDefinition p14 = p1.addOrReplaceChild("r5_t2_p_13_basalt_shell_left_upper_chisel_panel", CubeListBuilder.create()
                .texOffs(41, 9).addBox(-1.605F, -1.16F, -0.56F, 3.21F, 2.32F, 1.12F), PartPose.offsetAndRotation(1.78F, 2.56F, -3.1F, 0F, 0F, 0.31415927F));
        PartDefinition p15 = p1.addOrReplaceChild("r5_t2_p_14_basalt_shell_left_upper_cut_plane", CubeListBuilder.create()
                .texOffs(17, 11).addBox(-1.365F, -0.715F, -0.26F, 2.73F, 1.43F, 0.52F), PartPose.offsetAndRotation(1.7444F, 2.17F, -3.77F, 0F, 0F, 0.31415927F));
        PartDefinition p16 = p1.addOrReplaceChild("r5_t2_p_15_basalt_shell_left_lower_chisel_panel", CubeListBuilder.create()
                .texOffs(50, 12).addBox(-1.33F, -1.285F, -0.56F, 2.66F, 2.57F, 1.12F), PartPose.offsetAndRotation(1.15F, 5.14F, -3.1F, 0F, 0F, 0.2268928F));
        PartDefinition p17 = p1.addOrReplaceChild("r5_t2_p_16_basalt_shell_left_lower_cut_plane", CubeListBuilder.create()
                .texOffs(10, 7).addBox(-1.09F, -0.84F, -0.26F, 2.18F, 1.68F, 0.52F), PartPose.offsetAndRotation(1.127F, 4.75F, -3.77F, 0F, 0F, 0.2268928F));
        PartDefinition p18 = p1.addOrReplaceChild("r5_t2_p_17_stone_rift_0_channel", CubeListBuilder.create()
                .texOffs(54, 5).addBox(-0.14F, -0.69095948F, -0.09F, 0.28F, 1.38191896F, 0.18F), PartPose.offsetAndRotation(-3.31F, 2.045F, -4.13F, 0.0289493F, 0F, -0.99684902F));
        PartDefinition p19 = p1.addOrReplaceChild("r5_t2_p_18_stone_rift_0_vein", CubeListBuilder.create()
                .texOffs(28, 8).addBox(-0.08F, -0.69095948F, -0.055F, 0.16F, 1.38191896F, 0.11F), PartPose.offsetAndRotation(-3.31F, 2.045F, -4.26F, 0.0289493F, 0F, -0.99684902F));
        PartDefinition p20 = p1.addOrReplaceChild("r5_t2_p_19_stone_rift_1_channel", CubeListBuilder.create()
                .texOffs(29, 8).addBox(-0.14F, -0.81526069F, -0.09F, 0.28F, 1.63052139F, 0.18F), PartPose.offsetAndRotation(-1.93F, 2.265F, -4.085F, 0.03066985F, 0F, -1.76217511F));
        PartDefinition p21 = p1.addOrReplaceChild("r5_t2_p_20_stone_rift_1_vein", CubeListBuilder.create()
                .texOffs(30, 8).addBox(-0.08F, -0.81526069F, -0.055F, 0.16F, 1.63052139F, 0.11F), PartPose.offsetAndRotation(-1.93F, 2.265F, -4.215F, 0.03066985F, 0F, -1.76217511F));
        PartDefinition p22 = p1.addOrReplaceChild("r5_t2_p_21_stone_rift_2_channel", CubeListBuilder.create()
                .texOffs(29, 6).addBox(-0.195F, -0.69364977F, -0.09F, 0.39F, 1.38729954F, 0.18F), PartPose.offsetAndRotation(-0.76F, 2.695F, -4.015F, 0.06491983F, 0F, -0.56395914F));
        PartDefinition p23 = p1.addOrReplaceChild("r5_t2_p_22_stone_rift_2_vein", CubeListBuilder.create()
                .texOffs(24, 11).addBox(-0.115F, -0.69364977F, -0.055F, 0.23F, 1.38729954F, 0.11F), PartPose.offsetAndRotation(-0.76F, 2.695F, -4.145F, 0.06491983F, 0F, -0.56395914F));
        PartDefinition p24 = p1.addOrReplaceChild("r5_t2_p_23_stone_rift_3_channel", CubeListBuilder.create()
                .texOffs(26, 8).addBox(-0.195F, -0.58311663F, -0.09F, 0.39F, 1.16623325F, 0.18F), PartPose.offsetAndRotation(-0.61F, 3.82F, -3.965F, 0.00857472F, 0F, 0.38687572F));
        PartDefinition p25 = p1.addOrReplaceChild("r5_t2_p_24_stone_rift_3_vein", CubeListBuilder.create()
                .texOffs(25, 11).addBox(-0.115F, -0.58311663F, -0.055F, 0.23F, 1.16623325F, 0.11F), PartPose.offsetAndRotation(-0.61F, 3.82F, -4.095F, 0.00857472F, 0F, 0.38687572F));
        PartDefinition p26 = p1.addOrReplaceChild("r5_t2_p_25_stone_rift_4_channel", CubeListBuilder.create()
                .texOffs(59, 8).addBox(-0.14F, -0.7942764F, -0.09F, 0.28F, 1.5885528F, 0.18F), PartPose.offsetAndRotation(0.385F, 3.445F, -4.025F, -0.06930087F, 0F, -1.36102516F));
        PartDefinition p27 = p1.addOrReplaceChild("r5_t2_p_26_stone_rift_4_vein", CubeListBuilder.create()
                .texOffs(59, 10).addBox(-0.08F, -0.7942764F, -0.055F, 0.16F, 1.5885528F, 0.11F), PartPose.offsetAndRotation(0.385F, 3.445F, -4.155F, -0.06930087F, 0F, -1.36102516F));
        PartDefinition p28 = p1.addOrReplaceChild("r5_t2_p_27_stone_rift_5_channel", CubeListBuilder.create()
                .texOffs(60, 8).addBox(-0.14F, -0.8430599F, -0.09F, 0.28F, 1.68611981F, 0.18F), PartPose.offsetAndRotation(1.925F, 3.26F, -4.135F, -0.06528491F, 0F, -1.99988323F));
        PartDefinition p29 = p1.addOrReplaceChild("r5_t2_p_28_stone_rift_5_vein", CubeListBuilder.create()
                .texOffs(60, 10).addBox(-0.08F, -0.8430599F, -0.055F, 0.16F, 1.68611981F, 0.11F), PartPose.offsetAndRotation(1.925F, 3.26F, -4.265F, -0.06528491F, 0F, -1.99988323F));
        PartDefinition p30 = p1.addOrReplaceChild("r5_t2_p_29_stone_rift_6_channel", CubeListBuilder.create()
                .texOffs(61, 8).addBox(-0.14F, -0.70947163F, -0.09F, 0.28F, 1.41894327F, 0.18F), PartPose.offsetAndRotation(-0.295F, 4.825F, -3.99F, -0.0422976F, 0F, -0.85528417F));
        PartDefinition p31 = p1.addOrReplaceChild("r5_t2_p_30_stone_rift_6_vein", CubeListBuilder.create()
                .texOffs(61, 10).addBox(-0.08F, -0.70947163F, -0.055F, 0.16F, 1.41894327F, 0.11F), PartPose.offsetAndRotation(-0.295F, 4.825F, -4.12F, -0.0422976F, 0F, -0.85528417F));
        PartDefinition p32 = p1.addOrReplaceChild("r5_t2_p_31_basalt_shell_scapeplate_0", CubeListBuilder.create()
                .texOffs(31, 5).addBox(-1.43F, -1.33F, -0.9F, 2.86F, 2.66F, 1.8F), PartPose.offsetAndRotation(-2.2F, 2.58F, 3.03F, 0F, 0F, -0.31415927F));
        PartDefinition p33 = p1.addOrReplaceChild("r5_t2_p_32_basalt_shell_scapeplate_1", CubeListBuilder.create()
                .texOffs(16, 6).addBox(-1.43F, -1.33F, -0.9F, 2.86F, 2.66F, 1.8F), PartPose.offsetAndRotation(0.06F, 4.12F, 3.03F, 0F, 0F, 0.19198622F));
        PartDefinition p34 = p1.addOrReplaceChild("r5_t2_p_33_basalt_shell_scapeplate_2", CubeListBuilder.create()
                .texOffs(0, 7).addBox(-1.43F, -1.33F, -0.9F, 2.86F, 2.66F, 1.8F), PartPose.offsetAndRotation(2.1F, 4.63F, 3.03F, 0F, 0F, 0.34906585F));
        PartDefinition p35 = p1.addOrReplaceChild("r5_t2_p_34_stone_rift_amber_growth", CubeListBuilder.create()
                .texOffs(50, 5).addBox(-0.415F, -0.73676658F, -0.37F, 0.83F, 1.47353317F, 0.74F), PartPose.offsetAndRotation(-6.75F, -0.49F, 4.965F, 0.441774F, 0F, 2.29245118F));
        PartDefinition p36 = p1.addOrReplaceChild("r5_t2_p_35_stone_rift_amber_nodule", CubeListBuilder.create()
                .texOffs(26, 6).addBox(-0.345F, -0.51657526F, -0.3F, 0.69F, 1.03315052F, 0.6F), PartPose.offsetAndRotation(-6.185F, 0.49F, 4.915F, 0.56137686F, 0F, 2.46149462F));
        return LayerDefinition.create(mesh,64,64);
    }
}
