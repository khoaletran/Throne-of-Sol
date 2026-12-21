package solrpg.client.model.race;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

// Mojang mappings, Minecraft Java 1.21.1; geometry only.
// Bake once; render HEAD and BODY beneath their corresponding posed player anchors.
public final class R4T2Layer {
    public static final String HEAD = "r4_t2_head";
    public static final String BODY = "r4_t2_body";
    private R4T2Layer() {}

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("r4_t2_head", CubeListBuilder.create()
                .texOffs(18, 3).addBox(-3.8F, -5.455F, -4.84F, 7.6F, 1.53F, 0.76F)
                .texOffs(18, 8).addBox(-3.56F, -5.155F, -5.16F, 7.12F, 0.99F, 0.42F)
                .texOffs(48, 10).addBox(-3.225F, -4.655F, -5.315F, 6.45F, 0.27F, 0.19F)
                .texOffs(38, 0).addBox(4.135F, -7.255F, -4.165F, 0.83F, 1.39F, 7.77F)
                .texOffs(33, 11).addBox(4.91F, -6.84F, -3.225F, 0.34F, 0.72F, 5.85F)
                .texOffs(0, 3).addBox(-4.965F, -7.255F, -4.165F, 0.83F, 1.39F, 7.77F)
                .texOffs(18, 12).addBox(-5.25F, -6.84F, -3.225F, 0.34F, 0.72F, 5.85F)
                .texOffs(0, 0).addBox(-4.255F, -7.515F, -4.94F, 8.51F, 1.45F, 0.84F)
                .texOffs(18, 6).addBox(-3.94F, -7.395F, -5.33F, 7.88F, 1.13F, 0.48F)
                .texOffs(33, 10).addBox(-3.655F, -7.365F, -5.505F, 7.31F, 0.29F, 0.19F)
                .texOffs(19, 0).addBox(-4.27F, -7.515F, 4.075F, 8.54F, 1.45F, 0.81F)
                .texOffs(18, 10).addBox(-3.425F, -7.115F, 4.82F, 6.85F, 0.65F, 0.44F), PartPose.ZERO);
        PartDefinition p1 = p0.addOrReplaceChild("r4_t2_p_3_frost_visor_l_bevel", CubeListBuilder.create()
                .texOffs(0, 16).addBox(-0.845F, -0.68F, -0.395F, 1.69F, 1.36F, 0.79F), PartPose.offsetAndRotation(3.09F, -3.45F, -4.5F, 0F, 0F, 0.34906585F));
        PartDefinition p2 = p0.addOrReplaceChild("r4_t2_p_4_frost_visor_l_cheek_panel", CubeListBuilder.create()
                .texOffs(34, 8).addBox(-0.68F, -0.455F, -0.215F, 1.36F, 0.91F, 0.43F), PartPose.offsetAndRotation(3.13F, -3.53F, -5.03F, 0F, 0F, 0.34906585F));
        PartDefinition p3 = p0.addOrReplaceChild("r4_t2_p_7_frost_visor_r_bevel", CubeListBuilder.create()
                .texOffs(5, 16).addBox(-0.845F, -0.68F, -0.395F, 1.69F, 1.36F, 0.79F), PartPose.offsetAndRotation(-3.09F, -3.45F, -4.5F, 0F, 0F, -0.34906585F));
        PartDefinition p4 = p0.addOrReplaceChild("r4_t2_p_8_frost_visor_r_cheek_panel", CubeListBuilder.create()
                .texOffs(10, 16).addBox(-0.68F, -0.455F, -0.215F, 1.36F, 0.91F, 0.43F), PartPose.offsetAndRotation(-3.13F, -3.53F, -5.03F, 0F, 0F, -0.34906585F));
        PartDefinition p5 = p0.addOrReplaceChild("r4_t2_p_14_ice_low_circlet_forehead_inset", CubeListBuilder.create()
                .texOffs(14, 16).addBox(-0.565F, -0.545F, -0.19F, 1.13F, 1.09F, 0.38F), PartPose.offsetAndRotation(0F, -6.69F, -5.46F, 0F, 0F, 0.78539816F));
        PartDefinition p6 = root.addOrReplaceChild("r4_t2_body", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition p7 = p6.addOrReplaceChild("r4_t2_p_17_ice_collar_l_underlay", CubeListBuilder.create()
                .texOffs(0, 13).addBox(-1.665F, -0.88F, -0.55F, 3.33F, 1.76F, 1.1F), PartPose.offsetAndRotation(1.97F, 1.61F, -2.72F, 0F, 0F, -0.26179939F));
        PartDefinition p8 = p6.addOrReplaceChild("r4_t2_p_18_ice_collar_l_cut_panel", CubeListBuilder.create()
                .texOffs(56, 0).addBox(-1.315F, -0.685F, -0.265F, 2.63F, 1.37F, 0.53F), PartPose.offsetAndRotation(1.71F, 1.73F, -3.39F, 0F, 0F, -0.26179939F));
        PartDefinition p10 = p6.addOrReplaceChild("r4_t2_p_20_ice_collar_r_underlay", CubeListBuilder.create()
                .texOffs(9, 13).addBox(-1.665F, -0.88F, -0.55F, 3.33F, 1.76F, 1.1F), PartPose.offsetAndRotation(-1.97F, 1.61F, -2.72F, 0F, 0F, 0.26179939F));
        PartDefinition p11 = p6.addOrReplaceChild("r4_t2_p_21_ice_collar_r_cut_panel", CubeListBuilder.create()
                .texOffs(56, 2).addBox(-1.315F, -0.685F, -0.265F, 2.63F, 1.37F, 0.53F), PartPose.offsetAndRotation(-1.71F, 1.73F, -3.39F, 0F, 0F, 0.26179939F));
        PartDefinition p13 = p6.addOrReplaceChild("r4_t2_p_23_ice_collar_aperture", CubeListBuilder.create()
                .texOffs(10, 18).addBox(-0.645F, -0.625F, -0.19F, 1.29F, 1.25F, 0.38F), PartPose.offsetAndRotation(0F, 2.31F, -3.69F, 0F, 0F, 0.78539816F));
        PartDefinition a1 = p6.addOrReplaceChild("anim_shoulder_l", CubeListBuilder.create(), PartPose.offset(2.43F, 2.32F, -2.72F));
        PartDefinition p9 = a1.addOrReplaceChild("r4_t2_p_19_ice_collar_l_slate", CubeListBuilder.create()
                .texOffs(56, 4).addBox(-0.895F, -0.605F, -0.43F, 1.79F, 1.21F, 0.86F), PartPose.offsetAndRotation(0.46F, 0.32F, -0.08F, 0F, 0F, -0.45378561F));
        PartDefinition a2 = p6.addOrReplaceChild("anim_shoulder_r", CubeListBuilder.create(), PartPose.offset(-2.43F, 2.32F, -2.72F));
        PartDefinition p12 = a2.addOrReplaceChild("r4_t2_p_22_ice_collar_r_slate", CubeListBuilder.create()
                .texOffs(56, 7).addBox(-0.895F, -0.605F, -0.43F, 1.79F, 1.21F, 0.86F), PartPose.offsetAndRotation(-0.46F, 0.32F, -0.08F, 0F, 0F, 0.45378561F));
        return LayerDefinition.create(mesh,64,64);
    }
}
