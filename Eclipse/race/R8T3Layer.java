package solrpg.client.model.race;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

// Mojang mappings, Minecraft Java 1.21.1; geometry only.
// Bake once; render HEAD and BODY beneath their corresponding posed player anchors.
public final class R8T3Layer {
    public static final String HEAD = "r8_t3_head";
    public static final String BODY = "r8_t3_body";
    private R8T3Layer() {}

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("r8_t3_head", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition p1 = p0.addOrReplaceChild("r8_t3_p_0_ram_horn_obsidian_right_1", CubeListBuilder.create()
                .texOffs(42, 8).addBox(-0.89F, -1.05186739F, -0.7387F, 1.78F, 2.10373477F, 1.4774F), PartPose.offsetAndRotation(-4.655F, -8.36F, -5.33F, 0.08566686F, 0F, 2.45418473F));
        PartDefinition p2 = p0.addOrReplaceChild("r8_t3_p_1_ram_horn_obsidian_right_2", CubeListBuilder.create()
                .texOffs(58, 10).addBox(-0.71F, -1.04730607F, -0.5893F, 1.42F, 2.09461214F, 1.1786F), PartPose.offsetAndRotation(-5.655F, -10.03F, -4.745F, 0.49228547F, 0F, 2.77014036F));
        PartDefinition p3 = p0.addOrReplaceChild("r8_t3_p_2_ram_horn_obsidian_right_3", CubeListBuilder.create()
                .texOffs(49, 20).addBox(-0.5F, -0.96065082F, -0.415F, 1F, 1.92130164F, 0.83F), PartPose.offsetAndRotation(-5.835F, -11.655F, -3.69F, 0.62234011F, 0F, -2.94168454F));
        PartDefinition p4 = p0.addOrReplaceChild("r8_t3_p_3_ram_horn_obsidian_right_4", CubeListBuilder.create()
                .texOffs(60, 25).addBox(-0.28F, -0.5823444F, -0.2324F, 0.56F, 1.1646888F, 0.4648F), PartPose.offsetAndRotation(-5.16F, -12.635F, -2.98F, 0.26051637F, 0F, -1.96285335F));
        PartDefinition p5 = p0.addOrReplaceChild("r8_t3_p_4_horn_cursed_band_rune_right", CubeListBuilder.create()
                .texOffs(49, 18).addBox(-0.68F, -0.185F, -0.505F, 1.36F, 0.37F, 1.01F), PartPose.offsetAndRotation(-5.32F, -9.17F, -5.24F, 0.31415927F, 0.29670597F, 0.33161256F));
        PartDefinition p6 = p0.addOrReplaceChild("r8_t3_p_12_ram_horn_obsidian_left_1", CubeListBuilder.create()
                .texOffs(42, 12).addBox(-0.89F, -1.05186739F, -0.7387F, 1.78F, 2.10373477F, 1.4774F), PartPose.offsetAndRotation(4.655F, -8.36F, -5.33F, 0.08566686F, 0F, -2.45418473F));
        PartDefinition p7 = p0.addOrReplaceChild("r8_t3_p_13_ram_horn_obsidian_left_2", CubeListBuilder.create()
                .texOffs(58, 14).addBox(-0.71F, -1.04730607F, -0.5893F, 1.42F, 2.09461214F, 1.1786F), PartPose.offsetAndRotation(5.655F, -10.03F, -4.745F, 0.49228547F, 0F, -2.77014036F));
        PartDefinition p8 = p0.addOrReplaceChild("r8_t3_p_14_ram_horn_obsidian_left_3", CubeListBuilder.create()
                .texOffs(53, 20).addBox(-0.5F, -0.96065082F, -0.415F, 1F, 1.92130164F, 0.83F), PartPose.offsetAndRotation(5.835F, -11.655F, -3.69F, 0.62234011F, 0F, 2.94168454F));
        PartDefinition p9 = p0.addOrReplaceChild("r8_t3_p_15_ram_horn_obsidian_left_4", CubeListBuilder.create()
                .texOffs(38, 21).addBox(-0.28F, -0.5823444F, -0.2324F, 0.56F, 1.1646888F, 0.4648F), PartPose.offsetAndRotation(5.16F, -12.635F, -2.98F, 0.26051637F, 0F, 1.96285335F));
        PartDefinition p10 = p0.addOrReplaceChild("r8_t3_p_16_horn_cursed_band_rune_left", CubeListBuilder.create()
                .texOffs(54, 18).addBox(-0.68F, -0.185F, -0.505F, 1.36F, 0.37F, 1.01F), PartPose.offsetAndRotation(5.32F, -9.17F, -5.24F, 0.31415927F, -0.29670597F, -0.33161256F));
        PartDefinition p11 = p0.addOrReplaceChild("r8_t3_p_36_eye_ember_right", CubeListBuilder.create()
                .texOffs(33, 22).addBox(-0.52F, -0.14F, -0.075F, 1.04F, 0.28F, 0.15F), PartPose.offsetAndRotation(-1.64F, -4.4F, -4.24F, 0F, 0F, -0.15707963F));
        PartDefinition p12 = p0.addOrReplaceChild("r8_t3_p_37_eye_ember_left", CubeListBuilder.create()
                .texOffs(41, 21).addBox(-0.52F, -0.14F, -0.075F, 1.04F, 0.28F, 0.15F), PartPose.offsetAndRotation(1.64F, -4.4F, -4.24F, 0F, 0F, 0.15707963F));
        PartDefinition p13 = root.addOrReplaceChild("r8_t3_body", CubeListBuilder.create()
                .texOffs(33, 0).addBox(-3.8F, 0.925F, -2.745F, 7.6F, 7.03F, 0.61F), PartPose.ZERO);
        PartDefinition p16 = p13.addOrReplaceChild("r8_t3_tail", CubeListBuilder.create(), PartPose.offset(0F, 8.85F, 2.76F));
        PartDefinition a1 = p16.addOrReplaceChild("anim_tail_0", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition p17 = a1.addOrReplaceChild("r8_t3_p_24_tail_serpent_0", CubeListBuilder.create()
                .texOffs(59, 18).addBox(-0.43F, -1.47919742F, -0.355F, 0.86F, 2.95839484F, 0.71F), PartPose.offsetAndRotation(-0.73F, 0.615F, 1.13F, 0.86937811F, 0F, 0.87069258F));
        PartDefinition a2 = a1.addOrReplaceChild("anim_tail_1", CubeListBuilder.create(), PartPose.offset(-1.460000002F, 1.23F, 2.259999998F));
        PartDefinition p18 = a2.addOrReplaceChild("r8_t3_p_25_tail_serpent_1", CubeListBuilder.create()
                .texOffs(57, 22).addBox(-0.34F, -1.41267477F, -0.31F, 0.68F, 2.82534954F, 0.62F), PartPose.offsetAndRotation(0.2750000018F, 0.1249999996F, 1.380000002F, 1.35529953F, 0F, -1.14416883F));
        PartDefinition a3 = a2.addOrReplaceChild("anim_tail_2", CubeListBuilder.create(), PartPose.offset(0.5499999997F, 0.2500000023F, 2.760000005F));
        PartDefinition p19 = a3.addOrReplaceChild("r8_t3_p_26_tail_serpent_2", CubeListBuilder.create()
                .texOffs(58, 5).addBox(-0.24F, -1.57242647F, -0.25F, 0.48F, 3.14485294F, 0.5F), PartPose.offsetAndRotation(1.130000002F, -0.4850000028F, 0.9799999976F, 0.67287971F, 0F, -1.97622202F));
        PartDefinition a4 = a3.addOrReplaceChild("anim_tail_3", CubeListBuilder.create(), PartPose.offset(2.260000003F, -0.9700000086F, 1.959999996F));
        PartDefinition p20 = a4.addOrReplaceChild("r8_t3_p_27_tail_spade_flank_0", CubeListBuilder.create()
                .texOffs(55, 15).addBox(-0.4F, -1.09217673F, -0.205F, 0.8F, 2.18435345F, 0.41F), PartPose.offsetAndRotation(-0.1700000008F, -0.1149999941F, 0.855000002F, 0.70167767F, 0F, -2.05052834F));
        PartDefinition p21 = a4.addOrReplaceChild("r8_t3_p_28_tail_spade_flank_1", CubeListBuilder.create()
                .texOffs(60, 22).addBox(-0.4F, -0.82106638F, -0.205F, 0.8F, 1.64213276F, 0.41F), PartPose.offsetAndRotation(0.7399999992F, -0.1149999941F, 0.855000002F, 1.03260946F, 0F, 2.72578086F));
        PartDefinition p22 = p13.addOrReplaceChild("r8_t3_p_30_rune_mantle_occult_shield", CubeListBuilder.create()
                .texOffs(50, 0).addBox(-2.135F, -2.205F, -0.255F, 4.27F, 4.41F, 0.51F), PartPose.offsetAndRotation(0F, 4.41F, -2.93F, 0F, 0F, 0.78539816F));
        PartDefinition p23 = p13.addOrReplaceChild("r8_t3_p_31_rune_mantle_blood_gem", CubeListBuilder.create()
                .texOffs(33, 19).addBox(-0.87F, -0.87F, -0.23F, 1.74F, 1.74F, 0.46F), PartPose.offsetAndRotation(0F, 4.41F, -3.35F, 0F, 0F, 0.78539816F));
        PartDefinition p24 = p13.addOrReplaceChild("r8_t3_p_32_rune_mantle_pauldron_right", CubeListBuilder.create()
                .texOffs(33, 8).addBox(-1.13F, -0.72F, -0.965F, 2.26F, 1.44F, 1.93F), PartPose.offsetAndRotation(-4.27F, 1.58F, -3.13F, 0F, 0F, -0.40142573F));
        PartDefinition p25 = p13.addOrReplaceChild("r8_t3_p_33_rune_mantle_barbed_border_right", CubeListBuilder.create()
                .texOffs(39, 16).addBox(-0.865F, -1.94F, -0.235F, 1.73F, 3.88F, 0.47F), PartPose.offsetAndRotation(-2.68F, 5.54F, -2.78F, 0F, 0F, 0.41887902F));
        PartDefinition p26 = p13.addOrReplaceChild("r8_t3_p_34_rune_mantle_pauldron_left", CubeListBuilder.create()
                .texOffs(33, 12).addBox(-1.13F, -0.72F, -0.965F, 2.26F, 1.44F, 1.93F), PartPose.offsetAndRotation(4.27F, 1.58F, -3.13F, 0F, 0F, 0.40142573F));
        PartDefinition p27 = p13.addOrReplaceChild("r8_t3_p_35_rune_mantle_barbed_border_left", CubeListBuilder.create()
                .texOffs(44, 16).addBox(-0.865F, -1.94F, -0.235F, 1.73F, 3.88F, 0.47F), PartPose.offsetAndRotation(2.68F, 5.54F, -2.78F, 0F, 0F, -0.41887902F));
        PartDefinition a5 = p13.addOrReplaceChild("anim_wing_r_0", CubeListBuilder.create(), PartPose.offset(-3.43F, 1.1F, 2.92F));
        PartDefinition p14 = a5.addOrReplaceChild("r8_t3_wing_right", CubeListBuilder.create()
                .texOffs(49, 15).addBox(-0.375F, -0.515F, -0.06F, 0.95F, 1.03F, 1.57F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0.13962634F, 0F));
        PartDefinition a6 = a5.addOrReplaceChild("anim_wing_r_1", CubeListBuilder.create(), PartPose.offset(0.5683607452F, 0F, 1.313684157F));
        PartDefinition a7 = a6.addOrReplaceChild("r8_t3_wing_right_piece7", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-15.62F, -5.88F, 1.29F, 16F, 14F, 0.18F), PartPose.offsetAndRotation(-0.5683607452F, 0F, -1.313684157F, 0F, 0.13962634F, 0F));
        PartDefinition a8 = p13.addOrReplaceChild("anim_wing_l_0", CubeListBuilder.create(), PartPose.offset(3.43F, 1.1F, 2.92F));
        PartDefinition p15 = a8.addOrReplaceChild("r8_t3_wing_left", CubeListBuilder.create()
                .texOffs(33, 16).addBox(-0.575F, -0.515F, -0.06F, 0.95F, 1.03F, 1.57F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, -0.13962634F, 0F));
        PartDefinition a9 = a8.addOrReplaceChild("anim_wing_l_1", CubeListBuilder.create(), PartPose.offset(-0.5683607452F, 0F, 1.313684157F));
        PartDefinition a10 = a9.addOrReplaceChild("r8_t3_wing_left_piece10", CubeListBuilder.create()
                .texOffs(0, 15).addBox(-0.38F, -5.88F, 1.29F, 16F, 14F, 0.18F), PartPose.offsetAndRotation(0.5683607452F, 0F, -1.313684157F, 0F, -0.13962634F, 0F));
        PartDefinition a11 = p13.addOrReplaceChild("anim_orbit", CubeListBuilder.create(), PartPose.offset(0F, 4.31F, 4.61F));
        PartDefinition p28 = a11.addOrReplaceChild("r8_t3_orbit_hexagram", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition p29 = p28.addOrReplaceChild("r8_t3_p_38_sigil_triangle_0_0", CubeListBuilder.create()
                .texOffs(60, 0).addBox(-0.17F, -4.63323591F, -0.12F, 0.34F, 9.26647182F, 0.24F), PartPose.offsetAndRotation(2.31661796F, -1.3375F, 0.02F, 0F, 0F, -0.52359878F));
        PartDefinition p30 = p28.addOrReplaceChild("r8_t3_p_39_sigil_triangle_0_1", CubeListBuilder.create()
                .texOffs(62, 0).addBox(-0.17F, -4.63323591F, -0.12F, 0.34F, 9.26647182F, 0.24F), PartPose.offsetAndRotation(0F, 2.675F, 0.02F, 0F, 0F, 1.57079633F));
        PartDefinition p31 = p28.addOrReplaceChild("r8_t3_p_40_sigil_triangle_0_2", CubeListBuilder.create()
                .texOffs(50, 5).addBox(-0.17F, -4.63323591F, -0.12F, 0.34F, 9.26647182F, 0.24F), PartPose.offsetAndRotation(-2.31661796F, -1.3375F, 0.02F, 0F, 0F, -2.61799388F));
        PartDefinition p32 = p28.addOrReplaceChild("r8_t3_p_41_sigil_triangle_1_0", CubeListBuilder.create()
                .texOffs(52, 5).addBox(-0.17F, -4.63323591F, -0.12F, 0.34F, 9.26647182F, 0.24F), PartPose.offsetAndRotation(2.31661796F, 1.3375F, 0.31F, 0F, 0F, 0.52359878F));
        PartDefinition p33 = p28.addOrReplaceChild("r8_t3_p_42_sigil_triangle_1_1", CubeListBuilder.create()
                .texOffs(54, 5).addBox(-0.17F, -4.63323591F, -0.12F, 0.34F, 9.26647182F, 0.24F), PartPose.offsetAndRotation(-2.31661796F, 1.3375F, 0.31F, 0F, 0F, 2.61799388F));
        PartDefinition p34 = p28.addOrReplaceChild("r8_t3_p_43_sigil_triangle_1_2", CubeListBuilder.create()
                .texOffs(56, 5).addBox(-0.17F, -4.63323591F, -0.12F, 0.34F, 9.26647182F, 0.24F), PartPose.offsetAndRotation(0F, -2.675F, 0.31F, 0F, 0F, -1.57079633F));
        return LayerDefinition.create(mesh,64,64);
    }
}
