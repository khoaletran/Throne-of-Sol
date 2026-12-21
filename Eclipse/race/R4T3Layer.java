package solrpg.client.model.race;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

// Mojang mappings, Minecraft Java 1.21.1; geometry only.
// Bake once; render HEAD and BODY beneath their corresponding posed player anchors.
public final class R4T3Layer {
    public static final String HEAD = "r4_t3_head";
    public static final String BODY = "r4_t3_body";
    private R4T3Layer() {}

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("r4_t3_head", CubeListBuilder.create()
                .texOffs(18, 3).addBox(-4.01F, -5.605F, -4.84F, 8.02F, 2.19F, 0.76F)
                .texOffs(18, 9).addBox(-3.77F, -5.305F, -5.16F, 7.54F, 1.65F, 0.42F)
                .texOffs(49, 10).addBox(-3.435F, -4.535F, -5.315F, 6.87F, 0.39F, 0.19F)
                .texOffs(38, 0).addBox(4.135F, -7.52F, -4.165F, 0.83F, 1.66F, 7.77F)
                .texOffs(18, 12).addBox(4.91F, -6.97F, -3.225F, 0.34F, 0.72F, 5.85F)
                .texOffs(0, 3).addBox(-4.965F, -7.52F, -4.165F, 0.83F, 1.66F, 7.77F)
                .texOffs(0, 13).addBox(-5.25F, -6.97F, -3.225F, 0.34F, 0.72F, 5.85F)
                .texOffs(0, 0).addBox(-4.255F, -8.175F, -4.94F, 8.51F, 2.05F, 0.84F)
                .texOffs(18, 6).addBox(-3.94F, -8.055F, -5.33F, 7.88F, 1.73F, 0.48F)
                .texOffs(49, 11).addBox(-3.655F, -7.725F, -5.505F, 7.31F, 0.29F, 0.19F)
                .texOffs(19, 0).addBox(-4.27F, -8.175F, 4.075F, 8.54F, 2.05F, 0.81F)
                .texOffs(34, 10).addBox(-3.425F, -7.69F, 4.82F, 6.85F, 1.08F, 0.44F), PartPose.ZERO);
        PartDefinition p1 = p0.addOrReplaceChild("r4_t3_p_3_frost_visor_l_bevel", CubeListBuilder.create()
                .texOffs(45, 16).addBox(-0.965F, -0.68F, -0.395F, 1.93F, 1.36F, 0.79F), PartPose.offsetAndRotation(3F, -3.17F, -4.5F, 0F, 0F, 0.34906585F));
        PartDefinition p2 = p0.addOrReplaceChild("r4_t3_p_4_frost_visor_l_cheek_panel", CubeListBuilder.create()
                .texOffs(13, 13).addBox(-0.8F, -0.455F, -0.215F, 1.6F, 0.91F, 0.43F), PartPose.offsetAndRotation(3.13F, -3.25F, -5.03F, 0F, 0F, 0.34906585F));
        PartDefinition p3 = p0.addOrReplaceChild("r4_t3_p_7_frost_visor_l_jaw_tile", CubeListBuilder.create()
                .texOffs(13, 15).addBox(-0.735F, -0.62F, -0.31F, 1.47F, 1.24F, 0.62F), PartPose.offsetAndRotation(2.94F, -2.42F, -4.38F, 0F, 0F, 0.43633231F));
        PartDefinition p4 = p0.addOrReplaceChild("r4_t3_p_8_frost_visor_l_jaw_inlay", CubeListBuilder.create()
                .texOffs(6, 23).addBox(-0.425F, -0.375F, -0.17F, 0.85F, 0.75F, 0.34F), PartPose.offsetAndRotation(2.91F, -2.43F, -4.84F, 0F, 0F, 0.43633231F));
        PartDefinition p5 = p0.addOrReplaceChild("r4_t3_p_9_frost_visor_r_bevel", CubeListBuilder.create()
                .texOffs(0, 20).addBox(-0.965F, -0.68F, -0.395F, 1.93F, 1.36F, 0.79F), PartPose.offsetAndRotation(-3F, -3.17F, -4.5F, 0F, 0F, -0.34906585F));
        PartDefinition p6 = p0.addOrReplaceChild("r4_t3_p_10_frost_visor_r_cheek_panel", CubeListBuilder.create()
                .texOffs(13, 17).addBox(-0.8F, -0.455F, -0.215F, 1.6F, 0.91F, 0.43F), PartPose.offsetAndRotation(-3.13F, -3.25F, -5.03F, 0F, 0F, -0.34906585F));
        PartDefinition p7 = p0.addOrReplaceChild("r4_t3_p_13_frost_visor_r_jaw_tile", CubeListBuilder.create()
                .texOffs(51, 21).addBox(-0.735F, -0.62F, -0.31F, 1.47F, 1.24F, 0.62F), PartPose.offsetAndRotation(-2.94F, -2.42F, -4.38F, 0F, 0F, -0.43633231F));
        PartDefinition p8 = p0.addOrReplaceChild("r4_t3_p_14_frost_visor_r_jaw_inlay", CubeListBuilder.create()
                .texOffs(9, 23).addBox(-0.425F, -0.375F, -0.17F, 0.85F, 0.75F, 0.34F), PartPose.offsetAndRotation(-2.91F, -2.43F, -4.84F, 0F, 0F, -0.43633231F));
        PartDefinition p9 = p0.addOrReplaceChild("r4_t3_p_18_ice_low_circlet_forehead_inset", CubeListBuilder.create()
                .texOffs(60, 12).addBox(-0.81F, -0.79F, -0.19F, 1.62F, 1.58F, 0.38F), PartPose.offsetAndRotation(0F, -7.05F, -5.46F, 0F, 0F, 0.78539816F));
        PartDefinition p10 = root.addOrReplaceChild("r4_t3_body", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition p11 = p10.addOrReplaceChild("r4_t3_p_21_ice_collar_l_underlay", CubeListBuilder.create()
                .texOffs(51, 12).addBox(-1.665F, -0.88F, -0.55F, 3.33F, 1.76F, 1.1F), PartPose.offsetAndRotation(1.97F, 2.03F, -2.72F, 0F, 0F, -0.26179939F));
        PartDefinition p12 = p10.addOrReplaceChild("r4_t3_p_22_ice_collar_l_cut_panel", CubeListBuilder.create()
                .texOffs(13, 19).addBox(-1.315F, -0.685F, -0.265F, 2.63F, 1.37F, 0.53F), PartPose.offsetAndRotation(1.71F, 2.15F, -3.39F, 0F, 0F, -0.26179939F));
        PartDefinition p13 = p10.addOrReplaceChild("r4_t3_p_23_ice_collar_l_slate", CubeListBuilder.create()
                .texOffs(6, 20).addBox(-0.895F, -0.605F, -0.43F, 1.79F, 1.21F, 0.86F), PartPose.offsetAndRotation(2.89F, 3.06F, -2.8F, 0F, 0F, -0.45378561F));
        PartDefinition p14 = p10.addOrReplaceChild("r4_t3_p_24_ice_collar_l_rear_scale", CubeListBuilder.create()
                .texOffs(31, 12).addBox(-1.755F, -1.375F, -0.555F, 3.51F, 2.75F, 1.11F), PartPose.offsetAndRotation(2.31F, 2.58F, 2.74F, 0F, 0F, 0.2268928F));
        PartDefinition p15 = p10.addOrReplaceChild("r4_t3_p_25_ice_collar_l_rear_inset", CubeListBuilder.create()
                .texOffs(51, 18).addBox(-1.155F, -0.745F, -0.275F, 2.31F, 1.49F, 0.55F), PartPose.offsetAndRotation(2.64F, 2.47F, 3.46F, 0F, 0F, 0.2268928F));
        PartDefinition p16 = p10.addOrReplaceChild("r4_t3_p_26_ice_collar_r_underlay", CubeListBuilder.create()
                .texOffs(51, 15).addBox(-1.665F, -0.88F, -0.55F, 3.33F, 1.76F, 1.1F), PartPose.offsetAndRotation(-1.97F, 2.03F, -2.72F, 0F, 0F, 0.26179939F));
        PartDefinition p17 = p10.addOrReplaceChild("r4_t3_p_27_ice_collar_r_cut_panel", CubeListBuilder.create()
                .texOffs(20, 19).addBox(-1.315F, -0.685F, -0.265F, 2.63F, 1.37F, 0.53F), PartPose.offsetAndRotation(-1.71F, 2.15F, -3.39F, 0F, 0F, 0.26179939F));
        PartDefinition p18 = p10.addOrReplaceChild("r4_t3_p_28_ice_collar_r_slate", CubeListBuilder.create()
                .texOffs(45, 19).addBox(-0.895F, -0.605F, -0.43F, 1.79F, 1.21F, 0.86F), PartPose.offsetAndRotation(-2.89F, 3.06F, -2.8F, 0F, 0F, 0.45378561F));
        PartDefinition p19 = p10.addOrReplaceChild("r4_t3_p_29_ice_collar_r_rear_scale", CubeListBuilder.create()
                .texOffs(41, 12).addBox(-1.755F, -1.375F, -0.555F, 3.51F, 2.75F, 1.11F), PartPose.offsetAndRotation(-2.31F, 2.58F, 2.74F, 0F, 0F, -0.2268928F));
        PartDefinition p20 = p10.addOrReplaceChild("r4_t3_p_30_ice_collar_r_rear_inset", CubeListBuilder.create()
                .texOffs(57, 18).addBox(-1.155F, -0.745F, -0.275F, 2.31F, 1.49F, 0.55F), PartPose.offsetAndRotation(-2.64F, 2.47F, 3.46F, 0F, 0F, -0.2268928F));
        PartDefinition p21 = p10.addOrReplaceChild("r4_t3_p_31_ice_collar_aperture", CubeListBuilder.create()
                .texOffs(60, 14).addBox(-0.645F, -0.625F, -0.19F, 1.29F, 1.25F, 0.38F), PartPose.offsetAndRotation(0F, 2.89F, -3.69F, 0F, 0F, 0.78539816F));
        PartDefinition a1 = p10.addOrReplaceChild("anim_orbit", CubeListBuilder.create(), PartPose.offset(0F, 4.3F, 7.71F));
        PartDefinition p22 = a1.addOrReplaceChild("r4_t3_crystal_ring", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 0F, 0F, 0.05235988F, 0F, 0.2268928F));
        PartDefinition a2 = a1.addOrReplaceChild("anim_sat_0", CubeListBuilder.create(), PartPose.offset(1.568006493F, -6.79178238F, -0.3653049916F));
        PartDefinition p23 = a2.addOrReplaceChild("r4_t3_float_crystal_0", CubeListBuilder.create()
                .texOffs(56, 0).addBox(-0.96F, -1.315F, -0.77F, 1.92F, 2.63F, 1.54F)
                .texOffs(60, 16).addBox(-0.475F, -2.195F, -0.38F, 0.95F, 0.95F, 0.76F)
                .texOffs(35, 6).addBox(-0.43F, -0.975F, 0.71F, 0.86F, 1.95F, 0.46F), PartPose.offsetAndRotation(0F, 0F, 0F, 0.13962634F, 0F, 0.2268928F));
        PartDefinition a3 = a1.addOrReplaceChild("anim_sat_1", CubeListBuilder.create(), PartPose.offset(6.99597707F, 1.615148551F, 0F));
        PartDefinition p24 = a3.addOrReplaceChild("r4_t3_float_crystal_1", CubeListBuilder.create()
                .texOffs(56, 5).addBox(-0.96F, -1.315F, -0.77F, 1.92F, 2.63F, 1.54F)
                .texOffs(27, 19).addBox(-0.475F, -2.195F, -0.38F, 0.95F, 0.95F, 0.76F)
                .texOffs(12, 21).addBox(-0.43F, -0.975F, 0.71F, 0.86F, 1.95F, 0.46F), PartPose.offsetAndRotation(0F, 0F, 0F, 0.1094113252F, -0.04745029076F, 1.3608313F));
        PartDefinition a4 = a1.addOrReplaceChild("anim_sat_2", CubeListBuilder.create(), PartPose.offset(-1.572499348F, 6.811243075F, 0.3663517108F));
        PartDefinition p25 = a4.addOrReplaceChild("r4_t3_float_crystal_2", CubeListBuilder.create()
                .texOffs(31, 16).addBox(-0.96F, -1.315F, -0.77F, 1.92F, 2.63F, 1.54F)
                .texOffs(56, 21).addBox(-0.475F, -2.195F, -0.38F, 0.95F, 0.95F, 0.76F)
                .texOffs(0, 23).addBox(-0.43F, -0.975F, 0.71F, 0.86F, 1.95F, 0.46F), PartPose.offsetAndRotation(0F, 0F, 0F, 0.13962634F, 0F, 0.2268928F));
        PartDefinition a5 = a1.addOrReplaceChild("anim_sat_3", CubeListBuilder.create(), PartPose.offset(-6.99597707F, -1.615148551F, 0F));
        PartDefinition p26 = a5.addOrReplaceChild("r4_t3_float_crystal_3", CubeListBuilder.create()
                .texOffs(38, 16).addBox(-0.96F, -1.315F, -0.77F, 1.92F, 2.63F, 1.54F)
                .texOffs(60, 21).addBox(-0.475F, -2.195F, -0.38F, 0.95F, 0.95F, 0.76F)
                .texOffs(3, 23).addBox(-0.43F, -0.975F, 0.71F, 0.86F, 1.95F, 0.46F), PartPose.offsetAndRotation(0F, 0F, 0F, 0.1094113252F, 0.04745029076F, -0.9070456998F));
        return LayerDefinition.create(mesh,64,64);
    }
}
