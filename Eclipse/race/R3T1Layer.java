package solrpg.client.model.race;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

// Mojang mappings, Minecraft Java 1.21.1; geometry only.
// Bake once; render HEAD and BODY beneath their corresponding posed player anchors.
public final class R3T1Layer {
    public static final String HEAD = "r3_t1_head";
    public static final String BODY = "r3_t1_body";
    private R3T1Layer() {}

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("r3_t1_head", CubeListBuilder.create()
                .texOffs(17, 0).addBox(-3.315F, -1.455F, -5.725F, 6.63F, 1.79F, 1.55F)
                .texOffs(7, 17).addBox(-1.85F, 2.08F, -6.415F, 1.65F, 0.54F, 1.55F)
                .texOffs(27, 13).addBox(0.2F, 2.08F, -6.415F, 1.65F, 0.54F, 1.55F), PartPose.ZERO);
        PartDefinition p1 = p0.addOrReplaceChild("r3_t1_p_1_beard_heavy_moustache_l", CubeListBuilder.create()
                .texOffs(20, 14).addBox(-0.515F, -1.26175473F, -0.52F, 1.03F, 2.52350946F, 1.04F), PartPose.offsetAndRotation(-1.725F, -2.34F, -5.27F, -0.17525613F, 0F, 1.8479904F));
        PartDefinition p2 = p0.addOrReplaceChild("r3_t1_p_3_beard_heavy_moustache_r", CubeListBuilder.create()
                .texOffs(34, 13).addBox(-0.515F, -1.26175473F, -0.52F, 1.03F, 2.52350946F, 1.04F), PartPose.offsetAndRotation(1.725F, -2.34F, -5.27F, -0.17525613F, 0F, -1.8479904F));
        PartDefinition a1 = p0.addOrReplaceChild("anim_beard_l_0", CubeListBuilder.create(), PartPose.offset(-0.6024114665F, -0.6759056987F, -5.08F));
        PartDefinition p3 = a1.addOrReplaceChild("r3_t1_p_9_beard_pleat_0_0", CubeListBuilder.create()
                .texOffs(0, 10).addBox(-1.005F, -0.745F, -0.87F, 2.01F, 1.49F, 1.74F), PartPose.offsetAndRotation(-0.1675885335F, 0.7259056987F, 0F, 0F, 0F, 0.2268928F));
        PartDefinition a2 = a1.addOrReplaceChild("anim_beard_l_1", CubeListBuilder.create(), PartPose.offset(-0.4924591518F, 1.293202422F, -0.155F));
        PartDefinition p4 = a2.addOrReplaceChild("r3_t1_p_10_beard_pleat_0_1", CubeListBuilder.create()
                .texOffs(20, 10).addBox(-0.92F, -0.745F, -0.785F, 1.84F, 1.49F, 1.57F), PartPose.offsetAndRotation(-0.01512938165F, 0.5727032763F, -0.155F, 0F, 0F, -0.19198622F));
        PartDefinition a3 = a2.addOrReplaceChild("anim_beard_l_2", CubeListBuilder.create(), PartPose.offset(0.2242188072F, 1.140445495F, -0.31F));
        PartDefinition p5 = a3.addOrReplaceChild("r3_t1_p_11_beard_pleat_0_2", CubeListBuilder.create()
                .texOffs(7, 14).addBox(-0.835F, -0.745F, -0.7F, 1.67F, 1.49F, 1.4F), PartPose.offsetAndRotation(-0.01934818885F, 0.5722577814F, -0.155F, 0F, 0F, 0.15707963F));
        PartDefinition a4 = p0.addOrReplaceChild("anim_beard_r_0", CubeListBuilder.create(), PartPose.offset(0.6024114665F, -0.6759056987F, -5.21F));
        PartDefinition p6 = a4.addOrReplaceChild("r3_t1_p_13_beard_pleat_1_0", CubeListBuilder.create()
                .texOffs(8, 10).addBox(-1.005F, -0.745F, -0.87F, 2.01F, 1.49F, 1.74F), PartPose.offsetAndRotation(0.1675885335F, 0.7259056987F, 0F, 0F, 0F, -0.2268928F));
        PartDefinition a5 = a4.addOrReplaceChild("anim_beard_r_1", CubeListBuilder.create(), PartPose.offset(0.4924591518F, 1.293202422F, -0.155F));
        PartDefinition p7 = a5.addOrReplaceChild("r3_t1_p_14_beard_pleat_1_1", CubeListBuilder.create()
                .texOffs(0, 14).addBox(-0.92F, -0.745F, -0.785F, 1.84F, 1.49F, 1.57F), PartPose.offsetAndRotation(0.01512938165F, 0.5727032763F, -0.155F, 0F, 0F, 0.19198622F));
        PartDefinition a6 = a5.addOrReplaceChild("anim_beard_r_2", CubeListBuilder.create(), PartPose.offset(-0.2242188072F, 1.140445495F, -0.31F));
        PartDefinition p8 = a6.addOrReplaceChild("r3_t1_p_15_beard_pleat_1_2", CubeListBuilder.create()
                .texOffs(0, 18).addBox(-0.835F, -0.745F, -0.7F, 1.67F, 1.49F, 1.4F), PartPose.offsetAndRotation(0.01934818885F, 0.5722577814F, -0.155F, 0F, 0F, -0.15707963F));
        PartDefinition p9 = root.addOrReplaceChild("r3_t1_body", CubeListBuilder.create()
                .texOffs(27, 10).addBox(-2.845F, 1.815F, -3.82F, 0.89F, 1.15F, 0.66F)
                .texOffs(25, 16).addBox(1.955F, 1.815F, -3.82F, 0.89F, 1.15F, 0.66F)
                .texOffs(0, 0).addBox(-3.465F, 2.555F, -3.365F, 6.93F, 8.37F, 1.21F)
                .texOffs(33, 6).addBox(-3.53F, 7.555F, -3.895F, 7.06F, 1.17F, 0.73F)
                .texOffs(47, 9).addBox(-1.96F, 8.355F, -3.89F, 3.92F, 2.49F, 0.72F)
                .texOffs(49, 6).addBox(-3.23F, 10.375F, -3.44F, 6.46F, 0.99F, 1.02F)
                .texOffs(34, 0).addBox(-8.155F, -1.25F, -1.92F, 3.83F, 1.2F, 3.96F)
                .texOffs(50, 0).addBox(-8.05F, -1.785F, -1.675F, 3.3F, 0.89F, 3.51F)
                .texOffs(61, 9).addBox(-7.235F, -1.79F, -2.37F, 0.79F, 0.76F, 0.56F)
                .texOffs(17, 4).addBox(4.325F, -1.25F, -1.92F, 3.83F, 1.2F, 3.96F)
                .texOffs(33, 8).addBox(4.75F, -1.785F, -1.675F, 3.3F, 0.89F, 3.51F)
                .texOffs(61, 11).addBox(6.445F, -1.79F, -2.37F, 0.79F, 0.76F, 0.56F), PartPose.ZERO);
        PartDefinition p10 = p9.addOrReplaceChild("r3_t1_p_23_soot_apron_rear_strap_l", CubeListBuilder.create()
                .texOffs(57, 9).addBox(-0.575F, -3.2450886F, -0.4F, 1.15F, 6.49017719F, 0.8F), PartPose.offsetAndRotation(-1.84F, 4.28F, 2.82F, 0.02465514F, 0F, -0.3822236F));
        PartDefinition p11 = p9.addOrReplaceChild("r3_t1_p_24_soot_apron_rear_strap_r", CubeListBuilder.create()
                .texOffs(16, 10).addBox(-0.575F, -3.2450886F, -0.4F, 1.15F, 6.49017719F, 0.8F), PartPose.offsetAndRotation(1.84F, 4.28F, 2.82F, 0.02465514F, 0F, 0.3822236F));
        return LayerDefinition.create(mesh,64,64);
    }
}
