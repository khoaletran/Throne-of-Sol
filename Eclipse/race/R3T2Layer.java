package solrpg.client.model.race;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

// Mojang mappings, Minecraft Java 1.21.1; geometry only.
// Bake once; render HEAD and BODY beneath their corresponding posed player anchors.
public final class R3T2Layer {
    public static final String HEAD = "r3_t2_head";
    public static final String BODY = "r3_t2_body";
    private R3T2Layer() {}

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("r3_t2_head", CubeListBuilder.create()
                .texOffs(17, 6).addBox(-3.315F, -1.455F, -5.725F, 6.63F, 1.79F, 1.55F)
                .texOffs(28, 17).addBox(-2.78F, 4.015F, -6.735F, 1.7F, 0.87F, 1.77F)
                .texOffs(30, 10).addBox(-2.345F, 4.255F, -6.98F, 0.83F, 0.49F, 0.32F)
                .texOffs(35, 17).addBox(-0.85F, 4.305F, -6.735F, 1.7F, 0.87F, 1.77F)
                .texOffs(50, 13).addBox(-0.415F, 4.545F, -6.98F, 0.83F, 0.49F, 0.32F)
                .texOffs(0, 19).addBox(1.08F, 4.015F, -6.735F, 1.7F, 0.87F, 1.77F)
                .texOffs(53, 13).addBox(1.515F, 4.255F, -6.98F, 0.83F, 0.49F, 0.32F)
                .texOffs(30, 11).addBox(-3.145F, -6.79F, -5.225F, 6.29F, 0.96F, 0.99F), PartPose.ZERO);
        PartDefinition p1 = p0.addOrReplaceChild("r3_t2_p_1_beard_heavy_moustache_l", CubeListBuilder.create()
                .texOffs(58, 14).addBox(-0.515F, -1.26175473F, -0.52F, 1.03F, 2.52350946F, 1.04F), PartPose.offsetAndRotation(-1.725F, -2.34F, -5.27F, -0.17525613F, 0F, 1.8479904F));
        PartDefinition p2 = p0.addOrReplaceChild("r3_t2_p_3_beard_heavy_moustache_r", CubeListBuilder.create()
                .texOffs(7, 19).addBox(-0.515F, -1.26175473F, -0.52F, 1.03F, 2.52350946F, 1.04F), PartPose.offsetAndRotation(1.725F, -2.34F, -5.27F, -0.17525613F, 0F, -1.8479904F));
        PartDefinition p12 = p0.addOrReplaceChild("r3_t2_p_31_forge_goggle_bezel_l", CubeListBuilder.create()
                .texOffs(14, 15).addBox(-1.17F, -0.985F, -0.525F, 2.34F, 1.97F, 1.05F), PartPose.offsetAndRotation(-1.66F, -6.36F, -5.23F, 0F, 0F, -0.20943951F));
        PartDefinition p13 = p0.addOrReplaceChild("r3_t2_p_32_forge_goggle_lens_l", CubeListBuilder.create()
                .texOffs(0, 22).addBox(-0.86F, -0.67F, -0.29F, 1.72F, 1.34F, 0.58F), PartPose.offsetAndRotation(-1.66F, -6.36F, -5.87F, 0F, 0F, -0.20943951F));
        PartDefinition p14 = p0.addOrReplaceChild("r3_t2_p_34_forge_goggle_bezel_r", CubeListBuilder.create()
                .texOffs(21, 15).addBox(-1.17F, -0.985F, -0.525F, 2.34F, 1.97F, 1.05F), PartPose.offsetAndRotation(1.66F, -6.36F, -5.23F, 0F, 0F, 0.20943951F));
        PartDefinition p15 = p0.addOrReplaceChild("r3_t2_p_35_forge_goggle_lens_r", CubeListBuilder.create()
                .texOffs(12, 19).addBox(-0.86F, -0.67F, -0.29F, 1.72F, 1.34F, 0.58F), PartPose.offsetAndRotation(1.66F, -6.36F, -5.87F, 0F, 0F, 0.20943951F));
        PartDefinition a1 = p0.addOrReplaceChild("anim_beard_l_0", CubeListBuilder.create(), PartPose.offset(-1.414932678F, -0.6647993938F, -5.08F));
        PartDefinition p3 = a1.addOrReplaceChild("r3_t2_p_9_beard_pleat_0_0", CubeListBuilder.create()
                .texOffs(56, 4).addBox(-1.005F, -1.17833333F, -0.87F, 2.01F, 2.35666667F, 1.74F), PartPose.offsetAndRotation(-0.2650673218F, 1.148132724F, 0F, 0F, 0F, 0.2268928F));
        PartDefinition a2 = a1.addOrReplaceChild("anim_beard_l_1", CubeListBuilder.create(), PartPose.offset(-0.7100192846F, 2.147190412F, -0.155F));
        PartDefinition p4 = a2.addOrReplaceChild("r3_t2_p_10_beard_pleat_0_1", CubeListBuilder.create()
                .texOffs(30, 13).addBox(-0.92F, -1.17833333F, -0.785F, 1.84F, 2.35666667F, 1.57F), PartPose.offsetAndRotation(0.04495196279F, 1.007608982F, -0.155F, 0F, 0F, -0.19198622F));
        PartDefinition a3 = a2.addOrReplaceChild("anim_beard_l_2", CubeListBuilder.create(), PartPose.offset(0.329536235F, 2.00737129F, -0.31F));
        PartDefinition p5 = a3.addOrReplaceChild("r3_t2_p_11_beard_pleat_0_2", CubeListBuilder.create()
                .texOffs(37, 13).addBox(-0.835F, -1.17833333F, -0.7F, 1.67F, 2.35666667F, 1.4F), PartPose.offsetAndRotation(-0.1245842722F, 1.006904362F, -0.155F, 0F, 0F, 0.15707963F));
        PartDefinition a4 = p0.addOrReplaceChild("anim_beard_m_0", CubeListBuilder.create(), PartPose.offset(-0.4343109585F, -0.6614675023F, -5.21F));
        PartDefinition p6 = a4.addOrReplaceChild("r3_t2_p_14_beard_pleat_1_0", CubeListBuilder.create()
                .texOffs(56, 9).addBox(-1.005F, -1.30833333F, -0.87F, 2.01F, 2.61666667F, 1.74F), PartPose.offsetAndRotation(0.2943109585F, 1.274800832F, 0F, 0F, 0F, -0.2268928F));
        PartDefinition a5 = a4.addOrReplaceChild("anim_beard_m_1", CubeListBuilder.create(), PartPose.offset(0.7062873245F, 2.403386808F, -0.155F));
        PartDefinition p7 = a5.addOrReplaceChild("r3_t2_p_15_beard_pleat_1_1", CubeListBuilder.create()
                .texOffs(50, 19).addBox(-0.92F, -1.30833333F, -0.785F, 1.84F, 2.61666667F, 1.57F), PartPose.offsetAndRotation(-0.131976366F, 1.138080695F, -0.155F, 0F, 0F, 0.19198622F));
        PartDefinition a6 = a5.addOrReplaceChild("anim_beard_m_2", CubeListBuilder.create(), PartPose.offset(-0.4991314631F, 2.267449027F, -0.31F));
        PartDefinition p8 = a6.addOrReplaceChild("r3_t2_p_16_beard_pleat_1_2", CubeListBuilder.create()
                .texOffs(57, 19).addBox(-0.835F, -1.30833333F, -0.7F, 1.67F, 2.61666667F, 1.4F), PartPose.offsetAndRotation(0.08715509713F, 1.137298338F, -0.155F, 0F, 0F, -0.15707963F));
        PartDefinition a7 = p0.addOrReplaceChild("anim_beard_r_0", CubeListBuilder.create(), PartPose.offset(2.225067322F, -0.6647993938F, -5.08F));
        PartDefinition p9 = a7.addOrReplaceChild("r3_t2_p_19_beard_pleat_2_0", CubeListBuilder.create()
                .texOffs(50, 14).addBox(-1.005F, -1.17833333F, -0.87F, 2.01F, 2.35666667F, 1.74F), PartPose.offsetAndRotation(-0.2650673218F, 1.148132724F, 0F, 0F, 0F, 0.2268928F));
        PartDefinition a8 = a7.addOrReplaceChild("anim_beard_r_1", CubeListBuilder.create(), PartPose.offset(-0.5900192846F, 2.147190412F, -0.155F));
        PartDefinition p10 = a8.addOrReplaceChild("r3_t2_p_20_beard_pleat_2_1", CubeListBuilder.create()
                .texOffs(0, 15).addBox(-0.92F, -1.17833333F, -0.785F, 1.84F, 2.35666667F, 1.57F), PartPose.offsetAndRotation(0.1649519628F, 1.007608982F, -0.155F, 0F, 0F, -0.19198622F));
        PartDefinition a9 = a8.addOrReplaceChild("anim_beard_r_2", CubeListBuilder.create(), PartPose.offset(0.569536235F, 2.00737129F, -0.31F));
        PartDefinition p11 = a9.addOrReplaceChild("r3_t2_p_21_beard_pleat_2_2", CubeListBuilder.create()
                .texOffs(7, 15).addBox(-0.835F, -1.17833333F, -0.7F, 1.67F, 2.35666667F, 1.4F), PartPose.offsetAndRotation(-0.004584272231F, 1.006904362F, -0.155F, 0F, 0F, 0.15707963F));
        PartDefinition p16 = root.addOrReplaceChild("r3_t2_body", CubeListBuilder.create()
                .texOffs(17, 19).addBox(-2.845F, 1.815F, -3.82F, 0.89F, 1.15F, 0.66F)
                .texOffs(21, 19).addBox(1.955F, 1.815F, -3.82F, 0.89F, 1.15F, 0.66F)
                .texOffs(0, 0).addBox(-3.585F, 2.495F, -3.365F, 7.17F, 8.49F, 1.21F)
                .texOffs(34, 9).addBox(-3.605F, 7.555F, -3.895F, 7.21F, 1.17F, 0.73F)
                .texOffs(51, 0).addBox(-2.205F, 8.355F, -3.89F, 4.41F, 2.49F, 0.72F)
                .texOffs(34, 6).addBox(-3.355F, 10.475F, -3.44F, 6.71F, 0.99F, 1.02F)
                .texOffs(17, 0).addBox(-8.445F, -1.25F, -2.03F, 4.05F, 1.2F, 4.18F)
                .texOffs(0, 10).addBox(-8.365F, -1.785F, -1.79F, 3.57F, 0.89F, 3.74F)
                .texOffs(25, 19).addBox(-7.415F, -1.79F, -2.5F, 0.79F, 0.76F, 0.56F)
                .texOffs(34, 0).addBox(4.395F, -1.25F, -2.03F, 4.05F, 1.2F, 4.18F)
                .texOffs(15, 10).addBox(4.795F, -1.785F, -1.79F, 3.57F, 0.89F, 3.74F)
                .texOffs(42, 17).addBox(6.625F, -1.79F, -2.5F, 0.79F, 0.76F, 0.56F), PartPose.ZERO);
        PartDefinition p17 = p16.addOrReplaceChild("r3_t2_p_33_soot_apron_rear_strap_l", CubeListBuilder.create()
                .texOffs(51, 4).addBox(-0.655F, -3.6141977F, -0.435F, 1.31F, 7.2283954F, 0.87F), PartPose.offsetAndRotation(-1.89F, 4.58F, 2.885F, 0.03736138F, 0F, -0.33576015F));
        PartDefinition p18 = p16.addOrReplaceChild("r3_t2_p_36_soot_apron_rear_strap_r", CubeListBuilder.create()
                .texOffs(45, 11).addBox(-0.655F, -3.6141977F, -0.435F, 1.31F, 7.2283954F, 0.87F), PartPose.offsetAndRotation(1.89F, 4.58F, 2.885F, 0.03736138F, 0F, 0.33576015F));
        return LayerDefinition.create(mesh,64,64);
    }
}
