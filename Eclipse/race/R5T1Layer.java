package solrpg.client.model.race;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

// Mojang mappings, Minecraft Java 1.21.1; geometry only.
// Bake once; render HEAD and BODY beneath their corresponding posed player anchors.
public final class R5T1Layer {
    public static final String HEAD = "r5_t1_head";
    public static final String BODY = "r5_t1_body";
    private R5T1Layer() {}

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("r5_t1_head", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition p1 = root.addOrReplaceChild("r5_t1_body", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition p2 = p1.addOrReplaceChild("r5_t1_p_0_basalt_shell_primary_shoulder_base", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-1.995F, -1.19F, -1.71F, 3.99F, 2.38F, 3.42F), PartPose.offsetAndRotation(6.24F, -0.43F, -0.1F, 0F, 0F, 0.13962634F));
        PartDefinition p3 = p1.addOrReplaceChild("r5_t1_p_1_basalt_shell_primary_shoulder_slab", CubeListBuilder.create()
                .texOffs(15, 0).addBox(-1.805F, -1.52F, -0.92F, 3.61F, 3.04F, 1.84F), PartPose.offsetAndRotation(6.18F, 0.24F, -3.22F, 0F, 0.12217305F, 0.20943951F));
        PartDefinition p4 = p1.addOrReplaceChild("r5_t1_p_2_basalt_shell_primary_shoulder_bevel", CubeListBuilder.create()
                .texOffs(37, 3).addBox(-1.15F, -0.89F, -0.43F, 2.3F, 1.78F, 0.86F), PartPose.offsetAndRotation(6.44F, -0.64F, -3.99F, 0F, 0.20943951F, 0.27925268F));
        PartDefinition p5 = p1.addOrReplaceChild("r5_t1_p_3_basalt_shell_primary_shoulder_rear", CubeListBuilder.create()
                .texOffs(26, 0).addBox(-1.745F, -1.345F, -0.955F, 3.49F, 2.69F, 1.91F), PartPose.offsetAndRotation(6.39F, 0.41F, 3.22F, 0F, -0.15707963F, -0.19198622F));
        PartDefinition p6 = p1.addOrReplaceChild("r5_t1_p_4_basalt_shell_primary_shoulder_back_cut", CubeListBuilder.create()
                .texOffs(44, 4).addBox(-1.07F, -0.755F, -0.44F, 2.14F, 1.51F, 0.88F), PartPose.offsetAndRotation(6.82F, 0.08F, 4.21F, 0F, -0.2443461F, 0.29670597F));
        PartDefinition p7 = p1.addOrReplaceChild("r5_t1_p_5_basalt_shell_clavicle_crawl", CubeListBuilder.create()
                .texOffs(37, 0).addBox(-1.685F, -0.88F, -0.59F, 3.37F, 1.76F, 1.18F), PartPose.offsetAndRotation(2.72F, 1.4F, -2.71F, 0F, 0F, 0.2443461F));
        PartDefinition p8 = p1.addOrReplaceChild("r5_t1_p_6_basalt_shell_rib_crawl", CubeListBuilder.create()
                .texOffs(47, 0).addBox(-1.33F, -0.97F, -0.64F, 2.66F, 1.94F, 1.28F), PartPose.offsetAndRotation(1.98F, 2.96F, -2.79F, 0F, 0F, 0.40142573F));
        PartDefinition p9 = p1.addOrReplaceChild("r5_t1_p_7_basalt_shell_rib_bevel", CubeListBuilder.create()
                .texOffs(0, 6).addBox(-0.855F, -0.63F, -0.305F, 1.71F, 1.26F, 0.61F), PartPose.offsetAndRotation(1.52F, 3.54F, -3.63F, 0F, 0F, 0.55850536F));
        PartDefinition p10 = p1.addOrReplaceChild("r5_t1_p_8_basalt_shell_lower_chip", CubeListBuilder.create()
                .texOffs(58, 4).addBox(-0.815F, -0.635F, -0.475F, 1.63F, 1.27F, 0.95F), PartPose.offsetAndRotation(0.55F, 5.09F, -2.61F, 0F, 0F, 0.45378561F));
        PartDefinition p11 = p1.addOrReplaceChild("r5_t1_p_9_basalt_shell_rear_1", CubeListBuilder.create()
                .texOffs(55, 0).addBox(-1.345F, -1.185F, -0.65F, 2.69F, 2.37F, 1.3F), PartPose.offsetAndRotation(2.53F, 2.04F, 2.79F, 0F, 0F, -0.20943951F));
        PartDefinition p12 = p1.addOrReplaceChild("r5_t1_p_10_basalt_shell_rear_2", CubeListBuilder.create()
                .texOffs(51, 4).addBox(-0.935F, -0.855F, -0.585F, 1.87F, 1.71F, 1.17F), PartPose.offsetAndRotation(1.27F, 3.83F, 2.7F, 0F, 0F, -0.41887902F));
        PartDefinition p13 = p1.addOrReplaceChild("r5_t1_p_11_basalt_shell_rear_3", CubeListBuilder.create()
                .texOffs(15, 5).addBox(-0.595F, -0.605F, -0.49F, 1.19F, 1.21F, 0.98F), PartPose.offsetAndRotation(0.46F, 5.52F, 2.61F, 0F, 0F, -0.31415927F));
        PartDefinition p14 = p1.addOrReplaceChild("r5_t1_p_12_stone_rift_dry_trace", CubeListBuilder.create()
                .texOffs(63, 0).addBox(-0.13F, -0.62205305F, -0.085F, 0.26F, 1.2441061F, 0.17F), PartPose.offsetAndRotation(5.995F, 0.435F, -4.31F, -0.17776861F, 0F, -1.03037683F));
        PartDefinition p15 = p1.addOrReplaceChild("r5_t1_p_13_stone_rift_dry_fleck", CubeListBuilder.create()
                .texOffs(63, 2).addBox(-0.1F, -0.27540879F, -0.075F, 0.2F, 0.55081757F, 0.15F), PartPose.offsetAndRotation(1.715F, 3.16F, -3.965F, -0.01815583F, 0F, 0.51238946F));
        return LayerDefinition.create(mesh,64,64);
    }
}
