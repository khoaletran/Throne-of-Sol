package solrpg.client.model.race;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

// Mojang mappings, Minecraft Java 1.21.1; geometry only.
// Bake once; render HEAD and BODY beneath their corresponding posed player anchors.
public final class R8T2Layer {
    public static final String HEAD = "r8_t2_head";
    public static final String BODY = "r8_t2_body";
    private R8T2Layer() {}

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("r8_t2_head", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition p1 = p0.addOrReplaceChild("r8_t2_p_0_ram_horn_obsidian_right_1", CubeListBuilder.create()
                .texOffs(16, 12).addBox(-0.8F, -0.9459519F, -0.664F, 1.6F, 1.8919038F, 1.328F), PartPose.offsetAndRotation(-4.535F, -8.2F, -5.05F, 0.07406724F, 0F, 2.52565614F));
        PartDefinition p2 = p0.addOrReplaceChild("r8_t2_p_1_ram_horn_obsidian_right_2", CubeListBuilder.create()
                .texOffs(59, 10).addBox(-0.625F, -0.91251027F, -0.51875F, 1.25F, 1.82502055F, 1.0375F), PartPose.offsetAndRotation(-5.325F, -9.765F, -4.605F, 0.42350057F, 0F, 2.84265183F));
        PartDefinition p3 = p0.addOrReplaceChild("r8_t2_p_2_ram_horn_obsidian_right_3", CubeListBuilder.create()
                .texOffs(60, 13).addBox(-0.415F, -0.70881944F, -0.34445F, 0.83F, 1.41763888F, 0.6889F), PartPose.offsetAndRotation(-5.49F, -11.035F, -3.71F, 0.82362517F, 0F, -2.97473749F));
        PartDefinition p4 = p0.addOrReplaceChild("r8_t2_p_3_ram_horn_obsidian_right_4", CubeListBuilder.create()
                .texOffs(19, 17).addBox(-0.235F, -0.54382902F, -0.19505F, 0.47F, 1.08765803F, 0.3901F), PartPose.offsetAndRotation(-5.02F, -11.565F, -2.815F, 0.76087438F, 0F, -1.71089805F));
        PartDefinition p5 = p0.addOrReplaceChild("r8_t2_p_4_horn_cursed_band_rune_right", CubeListBuilder.create()
                .texOffs(50, 13).addBox(-0.68F, -0.185F, -0.505F, 1.36F, 0.37F, 1.01F), PartPose.offsetAndRotation(-5.08F, -8.97F, -4.98F, 0.31415927F, 0.29670597F, 0.33161256F));
        PartDefinition p6 = p0.addOrReplaceChild("r8_t2_p_12_ram_horn_obsidian_left_1", CubeListBuilder.create()
                .texOffs(22, 12).addBox(-0.8F, -0.9459519F, -0.664F, 1.6F, 1.8919038F, 1.328F), PartPose.offsetAndRotation(4.535F, -8.2F, -5.05F, 0.07406724F, 0F, -2.52565614F));
        PartDefinition p7 = p0.addOrReplaceChild("r8_t2_p_13_ram_horn_obsidian_left_2", CubeListBuilder.create()
                .texOffs(40, 12).addBox(-0.625F, -0.91251027F, -0.51875F, 1.25F, 1.82502055F, 1.0375F), PartPose.offsetAndRotation(5.325F, -9.765F, -4.605F, 0.42350057F, 0F, -2.84265183F));
        PartDefinition p8 = p0.addOrReplaceChild("r8_t2_p_14_ram_horn_obsidian_left_3", CubeListBuilder.create()
                .texOffs(28, 15).addBox(-0.415F, -0.70881944F, -0.34445F, 0.83F, 1.41763888F, 0.6889F), PartPose.offsetAndRotation(5.49F, -11.035F, -3.71F, 0.82362517F, 0F, 2.97473749F));
        PartDefinition p9 = p0.addOrReplaceChild("r8_t2_p_15_ram_horn_obsidian_left_4", CubeListBuilder.create()
                .texOffs(16, 18).addBox(-0.235F, -0.54382902F, -0.19505F, 0.47F, 1.08765803F, 0.3901F), PartPose.offsetAndRotation(5.02F, -11.565F, -2.815F, 0.76087438F, 0F, 1.71089805F));
        PartDefinition p10 = p0.addOrReplaceChild("r8_t2_p_16_horn_cursed_band_rune_left", CubeListBuilder.create()
                .texOffs(55, 13).addBox(-0.68F, -0.185F, -0.505F, 1.36F, 0.37F, 1.01F), PartPose.offsetAndRotation(5.08F, -8.97F, -4.98F, 0.31415927F, -0.29670597F, -0.33161256F));
        PartDefinition p11 = p0.addOrReplaceChild("r8_t2_p_31_shadow_eye_frame_right", CubeListBuilder.create()
                .texOffs(16, 16).addBox(-0.68F, -0.275F, -0.11F, 1.36F, 0.55F, 0.22F), PartPose.offsetAndRotation(-1.64F, -4.37F, -4.2F, 0F, 0F, -0.15707963F));
        PartDefinition p12 = p0.addOrReplaceChild("r8_t2_p_32_eye_ember_right", CubeListBuilder.create()
                .texOffs(24, 16).addBox(-0.52F, -0.14F, -0.075F, 1.04F, 0.28F, 0.15F), PartPose.offsetAndRotation(-1.64F, -4.4F, -4.39F, 0F, 0F, 0.10471976F));
        PartDefinition p13 = p0.addOrReplaceChild("r8_t2_p_33_shadow_eye_frame_left", CubeListBuilder.create()
                .texOffs(20, 16).addBox(-0.68F, -0.275F, -0.11F, 1.36F, 0.55F, 0.22F), PartPose.offsetAndRotation(1.64F, -4.37F, -4.2F, 0F, 0F, 0.15707963F));
        PartDefinition p14 = p0.addOrReplaceChild("r8_t2_p_34_eye_ember_left", CubeListBuilder.create()
                .texOffs(16, 17).addBox(-0.52F, -0.14F, -0.075F, 1.04F, 0.28F, 0.15F), PartPose.offsetAndRotation(1.64F, -4.4F, -4.39F, 0F, 0F, -0.10471976F));
        PartDefinition p15 = root.addOrReplaceChild("r8_t2_body", CubeListBuilder.create()
                .texOffs(0, 12).addBox(-3.63F, 1.06F, -2.745F, 7.26F, 6.12F, 0.61F), PartPose.ZERO);
        PartDefinition p18 = p15.addOrReplaceChild("r8_t2_p_25_rune_mantle_occult_shield", CubeListBuilder.create()
                .texOffs(50, 0).addBox(-1.93F, -1.965F, -0.255F, 3.86F, 3.93F, 0.51F), PartPose.offsetAndRotation(0F, 4.41F, -2.93F, 0F, 0F, 0.78539816F));
        PartDefinition p19 = p15.addOrReplaceChild("r8_t2_p_26_rune_mantle_blood_gem", CubeListBuilder.create()
                .texOffs(45, 12).addBox(-0.775F, -0.775F, -0.23F, 1.55F, 1.55F, 0.46F), PartPose.offsetAndRotation(0F, 4.41F, -3.35F, 0F, 0F, 0.78539816F));
        PartDefinition p20 = p15.addOrReplaceChild("r8_t2_p_27_rune_mantle_pauldron_right", CubeListBuilder.create()
                .texOffs(50, 5).addBox(-1.13F, -0.72F, -0.965F, 2.26F, 1.44F, 1.93F), PartPose.offsetAndRotation(-4.27F, 1.58F, -3.13F, 0F, 0F, -0.40142573F));
        PartDefinition p21 = p15.addOrReplaceChild("r8_t2_p_28_rune_mantle_barbed_border_right", CubeListBuilder.create()
                .texOffs(59, 0).addBox(-0.865F, -1.94F, -0.235F, 1.73F, 3.88F, 0.47F), PartPose.offsetAndRotation(-2.68F, 5.54F, -2.78F, 0F, 0F, 0.41887902F));
        PartDefinition p22 = p15.addOrReplaceChild("r8_t2_p_29_rune_mantle_pauldron_left", CubeListBuilder.create()
                .texOffs(50, 9).addBox(-1.13F, -0.72F, -0.965F, 2.26F, 1.44F, 1.93F), PartPose.offsetAndRotation(4.27F, 1.58F, -3.13F, 0F, 0F, 0.40142573F));
        PartDefinition p23 = p15.addOrReplaceChild("r8_t2_p_30_rune_mantle_barbed_border_left", CubeListBuilder.create()
                .texOffs(59, 5).addBox(-0.865F, -1.94F, -0.235F, 1.73F, 3.88F, 0.47F), PartPose.offsetAndRotation(2.68F, 5.54F, -2.78F, 0F, 0F, -0.41887902F));
        PartDefinition a1 = p15.addOrReplaceChild("anim_wing_r_0", CubeListBuilder.create(), PartPose.offset(-3.43F, 1.1F, 2.92F));
        PartDefinition p16 = a1.addOrReplaceChild("r8_t2_wing_right", CubeListBuilder.create()
                .texOffs(28, 12).addBox(-0.375F, -0.515F, -0.06F, 0.95F, 1.03F, 1.57F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0.13962634F, 0F));
        PartDefinition a2 = a1.addOrReplaceChild("anim_wing_r_1", CubeListBuilder.create(), PartPose.offset(0.5683607452F, 0F, 1.313684157F));
        PartDefinition a3 = a2.addOrReplaceChild("r8_t2_wing_right_piece3", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-11.62F, -4.62F, 1.29F, 12F, 11F, 0.18F), PartPose.offsetAndRotation(-0.5683607452F, 0F, -1.313684157F, 0F, 0.13962634F, 0F));
        PartDefinition a4 = p15.addOrReplaceChild("anim_wing_l_0", CubeListBuilder.create(), PartPose.offset(3.43F, 1.1F, 2.92F));
        PartDefinition p17 = a4.addOrReplaceChild("r8_t2_wing_left", CubeListBuilder.create()
                .texOffs(34, 12).addBox(-0.575F, -0.515F, -0.06F, 0.95F, 1.03F, 1.57F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, -0.13962634F, 0F));
        PartDefinition a5 = a4.addOrReplaceChild("anim_wing_l_1", CubeListBuilder.create(), PartPose.offset(-0.5683607452F, 0F, 1.313684157F));
        PartDefinition a6 = a5.addOrReplaceChild("r8_t2_wing_left_piece6", CubeListBuilder.create()
                .texOffs(25, 0).addBox(-0.38F, -4.62F, 1.29F, 12F, 11F, 0.18F), PartPose.offsetAndRotation(0.5683607452F, 0F, -1.313684157F, 0F, -0.13962634F, 0F));
        return LayerDefinition.create(mesh,64,64);
    }
}
