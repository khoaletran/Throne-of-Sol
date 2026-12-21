package solrpg.client.model.race;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

// Mojang mappings, Minecraft Java 1.21.1; geometry only.
// Bake once; render HEAD and BODY beneath their corresponding posed player anchors.
public final class R8T1Layer {
    public static final String HEAD = "r8_t1_head";
    public static final String BODY = "r8_t1_body";
    private R8T1Layer() {}

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("r8_t1_head", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition p1 = p0.addOrReplaceChild("r8_t1_p_0_ram_horn_obsidian_right_1", CubeListBuilder.create()
                .texOffs(25, 0).addBox(-0.705F, -0.75688506F, -0.58515F, 1.41F, 1.51377013F, 1.1703F), PartPose.offsetAndRotation(-4.255F, -8.205F, -4.915F, 0.09925322F, 0F, 2.78204498F));
        PartDefinition p2 = p0.addOrReplaceChild("r8_t1_p_1_ram_horn_obsidian_right_2", CubeListBuilder.create()
                .texOffs(31, 2).addBox(-0.505F, -0.76519605F, -0.41915F, 1.01F, 1.53039211F, 0.8383F), PartPose.offsetAndRotation(-4.6F, -9.575F, -4.47F, 0.50469011F, 0F, 3.02186726F));
        PartDefinition p3 = p0.addOrReplaceChild("r8_t1_p_2_ram_horn_obsidian_right_3", CubeListBuilder.create()
                .texOffs(6, 5).addBox(-0.29F, -0.44595403F, -0.2407F, 0.58F, 0.89190807F, 0.4814F), PartPose.offsetAndRotation(-4.405F, -10.555F, -3.945F, 0.3549777F, 0F, -2.42388751F));
        PartDefinition p4 = p0.addOrReplaceChild("r8_t1_p_3_horn_cursed_band_rune_right", CubeListBuilder.create()
                .texOffs(17, 2).addBox(-0.68F, -0.185F, -0.505F, 1.36F, 0.37F, 1.01F), PartPose.offsetAndRotation(-4.52F, -8.91F, -4.84F, 0.31415927F, 0.29670597F, 0.33161256F));
        PartDefinition p5 = p0.addOrReplaceChild("r8_t1_p_4_ram_horn_obsidian_left_1", CubeListBuilder.create()
                .texOffs(11, 2).addBox(-0.705F, -0.75688506F, -0.58515F, 1.41F, 1.51377013F, 1.1703F), PartPose.offsetAndRotation(4.255F, -8.205F, -4.915F, 0.09925322F, 0F, -2.78204498F));
        PartDefinition p6 = p0.addOrReplaceChild("r8_t1_p_5_ram_horn_obsidian_left_2", CubeListBuilder.create()
                .texOffs(22, 3).addBox(-0.505F, -0.76519605F, -0.41915F, 1.01F, 1.53039211F, 0.8383F), PartPose.offsetAndRotation(4.6F, -9.575F, -4.47F, 0.50469011F, 0F, -3.02186726F));
        PartDefinition p7 = p0.addOrReplaceChild("r8_t1_p_6_ram_horn_obsidian_left_3", CubeListBuilder.create()
                .texOffs(9, 5).addBox(-0.29F, -0.44595403F, -0.2407F, 0.58F, 0.89190807F, 0.4814F), PartPose.offsetAndRotation(4.405F, -10.555F, -3.945F, 0.3549777F, 0F, 2.42388751F));
        PartDefinition p8 = p0.addOrReplaceChild("r8_t1_p_7_horn_cursed_band_rune_left", CubeListBuilder.create()
                .texOffs(31, 0).addBox(-0.68F, -0.185F, -0.505F, 1.36F, 0.37F, 1.01F), PartPose.offsetAndRotation(4.52F, -8.91F, -4.84F, 0.31415927F, -0.29670597F, -0.33161256F));
        PartDefinition p9 = root.addOrReplaceChild("r8_t1_body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-2.24F, 1.4F, -2.645F, 4.48F, 3.7F, 0.53F), PartPose.ZERO);
        PartDefinition p10 = p9.addOrReplaceChild("r8_t1_tail", CubeListBuilder.create(), PartPose.offset(0F, 8.85F, 2.76F));
        PartDefinition a1 = p10.addOrReplaceChild("anim_tail_0", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition p11 = a1.addOrReplaceChild("r8_t1_p_8_tail_serpent_0", CubeListBuilder.create()
                .texOffs(36, 0).addBox(-0.43F, -1.47919742F, -0.355F, 0.86F, 2.95839484F, 0.71F), PartPose.offsetAndRotation(-0.73F, 0.615F, 1.13F, 0.86937811F, 0F, 0.87069258F));
        PartDefinition a2 = a1.addOrReplaceChild("anim_tail_1", CubeListBuilder.create(), PartPose.offset(-1.460000002F, 1.23F, 2.259999998F));
        PartDefinition p12 = a2.addOrReplaceChild("r8_t1_p_9_tail_serpent_1", CubeListBuilder.create()
                .texOffs(17, 4).addBox(-0.34F, -1.41267477F, -0.31F, 0.68F, 2.82534954F, 0.62F), PartPose.offsetAndRotation(0.2750000018F, 0.1249999996F, 1.380000002F, 1.35529953F, 0F, -1.14416883F));
        PartDefinition a3 = a2.addOrReplaceChild("anim_tail_2", CubeListBuilder.create(), PartPose.offset(0.5499999997F, 0.2500000023F, 2.760000005F));
        PartDefinition p13 = a3.addOrReplaceChild("r8_t1_p_10_tail_serpent_2", CubeListBuilder.create()
                .texOffs(20, 4).addBox(-0.24F, -1.57242647F, -0.25F, 0.48F, 3.14485294F, 0.5F), PartPose.offsetAndRotation(1.130000002F, -0.4850000028F, 0.9799999976F, 0.67287971F, 0F, -1.97622202F));
        PartDefinition a4 = a3.addOrReplaceChild("anim_tail_3", CubeListBuilder.create(), PartPose.offset(2.260000003F, -0.9700000086F, 1.959999996F));
        PartDefinition p14 = a4.addOrReplaceChild("r8_t1_p_11_tail_spade_flank_0", CubeListBuilder.create()
                .texOffs(0, 5).addBox(-0.4F, -1.09217673F, -0.205F, 0.8F, 2.18435345F, 0.41F), PartPose.offsetAndRotation(-0.1700000008F, -0.1149999941F, 0.855000002F, 0.70167767F, 0F, -2.05052834F));
        PartDefinition p15 = a4.addOrReplaceChild("r8_t1_p_12_tail_spade_flank_1", CubeListBuilder.create()
                .texOffs(3, 5).addBox(-0.4F, -0.82106638F, -0.205F, 0.8F, 1.64213276F, 0.41F), PartPose.offsetAndRotation(0.7399999992F, -0.1149999941F, 0.855000002F, 1.03260946F, 0F, 2.72578086F));
        PartDefinition p16 = a4.addOrReplaceChild("r8_t1_p_13_tail_spade_core", CubeListBuilder.create()
                .texOffs(12, 5).addBox(-0.295F, -1.21348671F, -0.18F, 0.59F, 2.42697342F, 0.36F), PartPose.offsetAndRotation(0.4149999992F, -0.2949999941F, 0.970000002F, 1.11574416F, 0F, -2.46245935F));
        PartDefinition p17 = p9.addOrReplaceChild("r8_t1_p_15_rune_mantle_clasp", CubeListBuilder.create()
                .texOffs(26, 3).addBox(-0.63F, -0.63F, -0.185F, 1.26F, 1.26F, 0.37F), PartPose.offsetAndRotation(0F, 3.69F, -2.82F, 0F, 0F, 0.78539816F));
        PartDefinition p18 = p9.addOrReplaceChild("r8_t1_p_16_rune_mantle_collar_right", CubeListBuilder.create()
                .texOffs(11, 0).addBox(-1.23F, -0.445F, -0.305F, 2.46F, 0.89F, 0.61F), PartPose.offsetAndRotation(-1.62F, 1.84F, -2.64F, 0F, 0F, -0.45378561F));
        PartDefinition p19 = p9.addOrReplaceChild("r8_t1_p_17_rune_mantle_collar_left", CubeListBuilder.create()
                .texOffs(18, 0).addBox(-1.23F, -0.445F, -0.305F, 2.46F, 0.89F, 0.61F), PartPose.offsetAndRotation(1.62F, 1.84F, -2.64F, 0F, 0F, 0.45378561F));
        return LayerDefinition.create(mesh,64,64);
    }
}
