package solrpg.client.model.race;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

// Mojang mappings, Minecraft Java 1.21.1; geometry only.
// Bake once; render HEAD and BODY beneath their corresponding posed player anchors.
public final class R3T3Layer {
    public static final String HEAD = "r3_t3_head";
    public static final String BODY = "r3_t3_body";
    private R3T3Layer() {}

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("r3_t3_head", CubeListBuilder.create()
                .texOffs(0, 10).addBox(-3.315F, -1.455F, -5.725F, 6.63F, 1.79F, 1.55F)
                .texOffs(50, 11).addBox(-2.84F, 5.65F, -6.44F, 5.68F, 1.34F, 1.2F)
                .texOffs(54, 4).addBox(-1.445F, 6.445F, -6.995F, 2.89F, 0.53F, 0.59F)
                .texOffs(60, 8).addBox(-0.62F, 5.72F, -7.175F, 1.24F, 0.92F, 0.71F)
                .texOffs(53, 6).addBox(-2.185F, 5.295F, -7.25F, 4.37F, 0.67F, 0.82F), PartPose.ZERO);
        PartDefinition p1 = p0.addOrReplaceChild("r3_t3_p_1_beard_heavy_moustache_l", CubeListBuilder.create()
                .texOffs(14, 26).addBox(-0.515F, -1.26175473F, -0.52F, 1.03F, 2.52350946F, 1.04F), PartPose.offsetAndRotation(-1.725F, -2.34F, -5.27F, -0.17525613F, 0F, 1.8479904F));
        PartDefinition p2 = p0.addOrReplaceChild("r3_t3_p_3_beard_heavy_moustache_r", CubeListBuilder.create()
                .texOffs(35, 23).addBox(-0.515F, -1.26175473F, -0.52F, 1.03F, 2.52350946F, 1.04F), PartPose.offsetAndRotation(1.725F, -2.34F, -5.27F, -0.17525613F, 0F, -1.8479904F));
        PartDefinition p3 = p0.addOrReplaceChild("r3_t3_p_9_beard_pleat_0_0", CubeListBuilder.create()
                .texOffs(49, 20).addBox(-1.005F, -1.545F, -0.87F, 2.01F, 3.09F, 1.74F), PartPose.offsetAndRotation(-1.68F, 0.85F, -5.08F, 0F, 0F, 0.2268928F));
        PartDefinition p4 = p0.addOrReplaceChild("r3_t3_p_10_beard_pleat_0_1", CubeListBuilder.create()
                .texOffs(57, 20).addBox(-0.92F, -1.545F, -0.785F, 1.84F, 3.09F, 1.57F), PartPose.offsetAndRotation(-2.08F, 3.59F, -5.39F, 0F, 0F, -0.19198622F));
        PartDefinition p5 = p0.addOrReplaceChild("r3_t3_p_11_beard_pleat_0_2", CubeListBuilder.create()
                .texOffs(0, 23).addBox(-0.835F, -1.545F, -0.7F, 1.67F, 3.09F, 1.4F), PartPose.offsetAndRotation(-1.92F, 6.33F, -5.7F, 0F, 0F, 0.15707963F));
        PartDefinition p6 = p0.addOrReplaceChild("r3_t3_p_12_beard_ember_closed_tip_0", CubeListBuilder.create()
                .texOffs(7, 23).addBox(-0.56F, -0.485F, -0.565F, 1.12F, 0.97F, 1.13F), PartPose.offsetAndRotation(-2.08F, 7.69F, -5.99F, 0F, 0F, 0.13962634F));
        PartDefinition p7 = p0.addOrReplaceChild("r3_t3_p_13_beard_pleat_1_0", CubeListBuilder.create()
                .texOffs(41, 19).addBox(-1.005F, -1.675F, -0.87F, 2.01F, 3.35F, 1.74F), PartPose.offsetAndRotation(-0.14F, 0.98F, -5.21F, 0F, 0F, -0.2268928F));
        PartDefinition p8 = p0.addOrReplaceChild("r3_t3_p_14_beard_pleat_1_1", CubeListBuilder.create()
                .texOffs(28, 23).addBox(-0.92F, -1.675F, -0.785F, 1.84F, 3.35F, 1.57F), PartPose.offsetAndRotation(0.14F, 3.98F, -5.52F, 0F, 0F, 0.19198622F));
        PartDefinition p9 = p0.addOrReplaceChild("r3_t3_p_15_beard_pleat_1_2", CubeListBuilder.create()
                .texOffs(20, 25).addBox(-0.835F, -1.675F, -0.7F, 1.67F, 3.35F, 1.4F), PartPose.offsetAndRotation(-0.14F, 6.98F, -5.83F, 0F, 0F, -0.15707963F));
        PartDefinition p10 = p0.addOrReplaceChild("r3_t3_p_16_beard_ember_closed_tip_1", CubeListBuilder.create()
                .texOffs(40, 25).addBox(-0.56F, -0.485F, -0.565F, 1.12F, 0.97F, 1.13F), PartPose.offsetAndRotation(0F, 8.47F, -5.99F, 0F, 0F, -0.13962634F));
        PartDefinition p11 = p0.addOrReplaceChild("r3_t3_p_17_beard_pleat_2_0", CubeListBuilder.create()
                .texOffs(12, 21).addBox(-1.005F, -1.545F, -0.87F, 2.01F, 3.09F, 1.74F), PartPose.offsetAndRotation(1.96F, 0.85F, -5.08F, 0F, 0F, 0.2268928F));
        PartDefinition p12 = p0.addOrReplaceChild("r3_t3_p_18_beard_pleat_2_1", CubeListBuilder.create()
                .texOffs(7, 26).addBox(-0.92F, -1.545F, -0.785F, 1.84F, 3.09F, 1.57F), PartPose.offsetAndRotation(1.8F, 3.59F, -5.39F, 0F, 0F, -0.19198622F));
        PartDefinition p13 = p0.addOrReplaceChild("r3_t3_p_19_beard_pleat_2_2", CubeListBuilder.create()
                .texOffs(0, 28).addBox(-0.835F, -1.545F, -0.7F, 1.67F, 3.09F, 1.4F), PartPose.offsetAndRotation(2.2F, 6.33F, -5.7F, 0F, 0F, 0.15707963F));
        PartDefinition p14 = p0.addOrReplaceChild("r3_t3_p_20_beard_ember_closed_tip_2", CubeListBuilder.create()
                .texOffs(35, 27).addBox(-0.56F, -0.485F, -0.565F, 1.12F, 0.97F, 1.13F), PartPose.offsetAndRotation(2.08F, 7.69F, -5.99F, 0F, 0F, 0.13962634F));
        PartDefinition p15 = root.addOrReplaceChild("r3_t3_body", CubeListBuilder.create()
                .texOffs(29, 17).addBox(-2.845F, 1.815F, -3.82F, 0.89F, 1.15F, 0.66F)
                .texOffs(12, 19).addBox(1.955F, 1.815F, -3.82F, 0.89F, 1.15F, 0.66F)
                .texOffs(0, 0).addBox(-3.705F, 2.435F, -3.365F, 7.41F, 8.61F, 1.21F)
                .texOffs(17, 10).addBox(-3.68F, 7.555F, -3.895F, 7.36F, 1.17F, 0.73F)
                .texOffs(0, 19).addBox(-2.45F, 8.355F, -3.89F, 4.9F, 2.49F, 0.72F)
                .texOffs(33, 16).addBox(-3.48F, 10.575F, -3.44F, 6.96F, 0.99F, 1.02F)
                .texOffs(18, 0).addBox(-8.735F, -1.25F, -2.14F, 4.27F, 1.2F, 4.4F)
                .texOffs(34, 11).addBox(-8.68F, -1.785F, -1.905F, 3.84F, 0.89F, 3.97F)
                .texOffs(61, 4).addBox(-7.595F, -1.79F, -2.63F, 0.79F, 0.76F, 0.56F)
                .texOffs(36, 0).addBox(4.465F, -1.25F, -2.14F, 4.27F, 1.2F, 4.4F)
                .texOffs(17, 12).addBox(4.84F, -1.785F, -1.905F, 3.84F, 0.89F, 3.97F)
                .texOffs(11, 31).addBox(6.805F, -1.79F, -2.63F, 0.79F, 0.76F, 0.56F)
                .texOffs(18, 6).addBox(-3.83F, 3.225F, 2.19F, 7.66F, 2.59F, 1.28F), PartPose.ZERO);
        PartDefinition p16 = p15.addOrReplaceChild("r3_t3_forge_bell_l", CubeListBuilder.create()
                .texOffs(27, 28).addBox(-0.45F, -0.99F, -0.575F, 0.9F, 1.12F, 1.15F)
                .texOffs(20, 21).addBox(-1.02F, -0.114F, -0.6F, 2.04F, 1.14F, 1.92F)
                .texOffs(50, 14).addBox(-1.62F, 0.762F, -1.066F, 3.24F, 2.076F, 3.012F)
                .texOffs(0, 14).addBox(-2.016F, 2.67F, -1.45F, 4.032F, 1.092F, 3.78F)
                .texOffs(36, 6).addBox(-2.106F, 3.396F, -1.516F, 4.212F, 0.576F, 3.912F)
                .texOffs(7, 31).addBox(-0.38F, 3.732F, 0.055F, 0.76F, 0.72F, 0.77F), PartPose.offsetAndRotation(-2.59F, 5.09F, 4F, 0.06981317F, 0F, -0.12217305F));
        PartDefinition p17 = p15.addOrReplaceChild("r3_t3_forge_bell_r", CubeListBuilder.create()
                .texOffs(14, 30).addBox(-0.45F, -0.99F, -0.575F, 0.9F, 1.12F, 1.15F)
                .texOffs(53, 8).addBox(-0.782F, -0.0874F, -0.376F, 1.564F, 0.874F, 1.472F)
                .texOffs(54, 0).addBox(-1.242F, 0.5842F, -0.7146F, 2.484F, 1.5916F, 2.3092F)
                .texOffs(29, 19).addBox(-1.5456F, 2.047F, -1.009F, 3.0912F, 0.8372F, 2.898F)
                .texOffs(16, 17).addBox(-1.6146F, 2.6036F, -1.0596F, 3.2292F, 0.4416F, 2.9992F)
                .texOffs(19, 30).addBox(-0.38F, 2.7772F, 0.055F, 0.76F, 0.72F, 0.77F), PartPose.offsetAndRotation(2.59F, 4.15F, 4F, -0.10471976F, 0F, 0.12217305F));
        return LayerDefinition.create(mesh,64,64);
    }
}
