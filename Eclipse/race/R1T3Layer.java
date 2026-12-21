package solrpg.client.model.race;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

// Mojang mappings, Minecraft Java 1.21.1; geometry only.
// Bake once; render HEAD and BODY beneath their corresponding posed player anchors.
public final class R1T3Layer {
    public static final String HEAD = "r1_t3_head";
    public static final String BODY = "r1_t3_body";
    private R1T3Layer() {}

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("r1_t3_head", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition p1 = p0.addOrReplaceChild("r1_t3_p_0_sun_tabard_forehead_seal", CubeListBuilder.create()
                .texOffs(0, 15).addBox(-0.585F, -0.585F, -0.325F, 1.17F, 1.17F, 0.65F), PartPose.offsetAndRotation(0F, -5.81F, -4.62F, 0F, 0F, 0.78539816F));
        PartDefinition p2 = p0.addOrReplaceChild("r1_t3_p_1_sun_tabard_forehead_cloisonne", CubeListBuilder.create()
                .texOffs(11, 9).addBox(-0.315F, -0.315F, -0.155F, 0.63F, 0.63F, 0.31F), PartPose.offsetAndRotation(0F, -5.81F, -5.06F, 0F, 0F, 0.78539816F));
        PartDefinition p3 = root.addOrReplaceChild("r1_t3_body", CubeListBuilder.create()
                .texOffs(38, 0).addBox(-0.735F, 1.01F, -3.095F, 3.73F, 2.96F, 0.91F)
                .texOffs(0, 0).addBox(4.21F, -1.43F, -1.585F, 3.68F, 1.34F, 3.55F)
                .texOffs(15, 0).addBox(4.67F, -2.115F, -1.46F, 3.12F, 1.13F, 3.24F)
                .texOffs(0, 5).addBox(4.88F, -1.625F, -2.11F, 2.74F, 0.71F, 0.54F), PartPose.ZERO);
        PartDefinition p4 = p3.addOrReplaceChild("r1_t3_p_3_sun_cloak_bronze_pin", CubeListBuilder.create()
                .texOffs(21, 5).addBox(-0.845F, -0.675F, -0.275F, 1.69F, 1.35F, 0.55F), PartPose.offsetAndRotation(2.5F, 1.39F, -3.22F, 0F, 0F, 0.38397244F));
        PartDefinition p5 = p3.addOrReplaceChild("r1_t3_p_4_sun_cloak_pin_face", CubeListBuilder.create()
                .texOffs(33, 5).addBox(-0.495F, -0.445F, -0.195F, 0.99F, 0.89F, 0.39F), PartPose.offsetAndRotation(2.5F, 1.39F, -3.58F, 0F, 0F, 0.38397244F));
        PartDefinition p6 = p3.addOrReplaceChild("r1_t3_p_5_sun_cloak_cross_chest", CubeListBuilder.create()
                .texOffs(6, 9).addBox(-0.62F, -2.01457812F, -0.415F, 1.24F, 4.02915624F, 0.83F), PartPose.offsetAndRotation(1.92F, 1.93F, -2.745F, 0.00248191F, 0F, 0.95112387F));
        PartDefinition p7 = p3.addOrReplaceChild("r1_t3_p_9_sun_cloak_shoulder_roll", CubeListBuilder.create()
                .texOffs(7, 5).addBox(-0.765F, -1.20585032F, -0.55F, 1.53F, 2.41170064F, 1.1F), PartPose.offsetAndRotation(5.515F, 0.285F, 2.475F, 0.69801734F, 0F, 0.4902757F));
        PartDefinition p8 = p3.addOrReplaceChild("r1_t3_p_10_sun_cloak_shoulder_tuck", CubeListBuilder.create()
                .texOffs(0, 11).addBox(-0.74F, -1.14061387F, -0.49F, 1.48F, 2.28122774F, 0.98F), PartPose.offsetAndRotation(4.02F, 1.35F, 3.32F, 0.0701953F, 0F, 1.34926752F));
        PartDefinition p9 = p3.addOrReplaceChild("r1_t3_eclipse_cloak", CubeListBuilder.create(), PartPose.offset(2.92F, 1.52F, 3.34F));
        PartDefinition p10 = p9.addOrReplaceChild("r1_t3_p_11_sun_eclipse_cloak_fold", CubeListBuilder.create()
                .texOffs(28, 0).addBox(-1.775F, -1.60550615F, -0.53F, 3.55F, 3.2110123F, 1.06F), PartPose.offsetAndRotation(-0.945F, 1.28F, 0.265F, 0.15950389F, 0F, 0.63088348F));
        PartDefinition a1 = p9.addOrReplaceChild("anim_cloth_cloak_l_0", CubeListBuilder.create(), PartPose.offset(-1.839999997F, 2.290000008F, 0.7899999941F));
        PartDefinition p11 = a1.addOrReplaceChild("r1_t3_p_12_sun_eclipse_cloak_left_upper", CubeListBuilder.create()
                .texOffs(48, 0).addBox(-1.58F, -2.14455706F, -0.515F, 3.16F, 4.28911413F, 1.03F), PartPose.offsetAndRotation(-1.305000003F, 1.689999992F, 0.2000000059F, 0.09339507F, 0F, 0.65755171F));
        PartDefinition a2 = a1.addOrReplaceChild("anim_cloth_cloak_l_1", CubeListBuilder.create(), PartPose.offset(-2.570000008F, 3.30499999F, 0.3850000061F));
        PartDefinition p12 = a2.addOrReplaceChild("r1_t3_p_13_sun_eclipse_cloak_left_stride", CubeListBuilder.create()
                .texOffs(38, 4).addBox(-1.575F, -1.90371348F, -0.5F, 3.15F, 3.80742695F, 1F), PartPose.offsetAndRotation(-0.6899999951F, 1.650000002F, 0.3249999998F, 0.17956167F, 0F, 0.40033521F));
        PartDefinition a3 = a2.addOrReplaceChild("anim_cloth_cloak_l_2", CubeListBuilder.create(), PartPose.offset(-1.374999988F, 3.324999999F, 0.6349999972F));
        PartDefinition p13 = a3.addOrReplaceChild("r1_t3_p_14_sun_eclipse_cloak_left_curve", CubeListBuilder.create()
                .texOffs(57, 0).addBox(-1.15F, -2.19174588F, -0.445F, 2.3F, 4.38349176F, 0.89F), PartPose.offsetAndRotation(0.4199999928F, 2.020000003F, 0.5850000027F, 0.28441732F, 0F, -0.17921574F));
        PartDefinition p14 = a3.addOrReplaceChild("r1_t3_p_15_sun_eclipse_cloak_left_selvedge", CubeListBuilder.create()
                .texOffs(13, 5).addBox(-0.365F, -2.24456009F, -0.335F, 0.73F, 4.48912018F, 0.67F), PartPose.offsetAndRotation(1.294999993F, 1.935000003F, 0.9450000027F, 0.24067071F, 0F, -0.20324345F));
        PartDefinition a4 = p9.addOrReplaceChild("anim_cloth_cloak_r_0", CubeListBuilder.create(), PartPose.offset(0.1499999987F, 2.299999997F, 0.9099999938F));
        PartDefinition p15 = a4.addOrReplaceChild("r1_t3_p_16_sun_eclipse_cloak_right_upper", CubeListBuilder.create()
                .texOffs(47, 6).addBox(-1.38F, -1.81075261F, -0.525F, 2.76F, 3.62150521F, 1.05F), PartPose.offsetAndRotation(0.2900000013F, 1.775000003F, 0.2100000062F, 0.11623544F, 0F, -0.16194942F));
        PartDefinition a5 = a4.addOrReplaceChild("anim_cloth_cloak_r_1", CubeListBuilder.create(), PartPose.offset(0.5400000018F, 3.509999997F, 0.4100000107F));
        PartDefinition p16 = a5.addOrReplaceChild("r1_t3_p_17_sun_eclipse_cloak_right_stride", CubeListBuilder.create()
                .texOffs(55, 6).addBox(-1.25F, -1.86419554F, -0.455F, 2.5F, 3.72839107F, 0.91F), PartPose.offsetAndRotation(0.8149999994F, 1.570000006F, 0.3799999955F, 0.21076243F, 0F, -0.48818256F));
        PartDefinition a6 = a5.addOrReplaceChild("anim_cloth_cloak_r_2", CubeListBuilder.create(), PartPose.offset(1.624999997F, 3.145000004F, 0.7349999892F));
        PartDefinition p17 = a6.addOrReplaceChild("r1_t3_p_18_sun_eclipse_cloak_right_curve", CubeListBuilder.create()
                .texOffs(0, 7).addBox(-0.915F, -1.24991F, -0.415F, 1.83F, 2.49981999F, 0.83F), PartPose.offsetAndRotation(0.1900000025F, 1.060000002F, 0.5200000063F, 0.4600936F, 0F, -0.21140515F));
        PartDefinition p18 = a6.addOrReplaceChild("r1_t3_p_19_sun_eclipse_cloak_right_selvedge", CubeListBuilder.create()
                .texOffs(30, 5).addBox(-0.325F, -1.12348787F, -0.305F, 0.65F, 2.24697575F, 0.61F), PartPose.offsetAndRotation(0.9050000025F, 1.005000002F, 0.7900000063F, 0.39757876F, 0F, -0.2239045F));
        PartDefinition a7 = p3.addOrReplaceChild("anim_orbit", CubeListBuilder.create(), PartPose.offset(0.45F, -0.84F, 7.35F));
        PartDefinition p19 = a7.addOrReplaceChild("r1_t3_eclipse_arc", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, -0.2443461F));
        PartDefinition p20 = p19.addOrReplaceChild("r1_t3_p_20_sun_eclipse_arc_web_0", CubeListBuilder.create()
                .texOffs(5, 14).addBox(-0.33F, -1.15740772F, -0.375F, 0.66F, 2.31481543F, 0.75F), PartPose.offsetAndRotation(0.54029395F, -5.94143865F, 0F, 0F, 0F, 1.68377409F));
        PartDefinition p21 = p19.addOrReplaceChild("r1_t3_p_21_sun_eclipse_arc_web_1", CubeListBuilder.create()
                .texOffs(26, 5).addBox(-0.48F, -1.17042041F, -0.375F, 0.96F, 2.34084082F, 0.75F), PartPose.offsetAndRotation(-1.70530477F, -5.66008348F, 0F, 0F, 0F, 1.21122577F));
        PartDefinition p22 = p19.addOrReplaceChild("r1_t3_p_22_sun_eclipse_arc_light_1", CubeListBuilder.create()
                .texOffs(36, 5).addBox(-0.23F, -1.27146341F, -0.21F, 0.46F, 2.54292682F, 0.42F), PartPose.offsetAndRotation(-1.81828219F, -6.05008849F, 0.38F, 0F, 0F, 1.22032173F));
        PartDefinition p23 = p19.addOrReplaceChild("r1_t3_p_23_sun_eclipse_arc_web_2", CubeListBuilder.create()
                .texOffs(21, 7).addBox(-0.62F, -1.22071875F, -0.375F, 1.24F, 2.4414375F, 0.75F), PartPose.offsetAndRotation(-3.64628032F, -4.36765243F, 0F, 0F, 0F, 0.76501471F));
        PartDefinition p24 = p19.addOrReplaceChild("r1_t3_p_24_sun_eclipse_arc_light_2", CubeListBuilder.create()
                .texOffs(62, 6).addBox(-0.23F, -1.31165399F, -0.21F, 0.46F, 2.62330799F, 0.42F), PartPose.offsetAndRotation(-3.93394555F, -4.68011158F, 0.38F, 0F, 0F, 0.77896363F));
        PartDefinition p25 = p19.addOrReplaceChild("r1_t3_p_25_sun_eclipse_arc_web_3", CubeListBuilder.create()
                .texOffs(16, 5).addBox(-0.69F, -1.272126F, -0.375F, 1.38F, 2.54425199F, 0.75F), PartPose.offsetAndRotation(-4.93591106F, -2.29501594F, 0F, 0F, 0F, 0.35671595F));
        PartDefinition p26 = p19.addOrReplaceChild("r1_t3_p_26_sun_eclipse_arc_light_3", CubeListBuilder.create()
                .texOffs(62, 10).addBox(-0.23F, -1.35316486F, -0.21F, 0.46F, 2.70632973F, 0.42F), PartPose.offsetAndRotation(-5.33964306F, -2.48311689F, 0.38F, 0F, 0F, 0.36594468F));
        PartDefinition p27 = p19.addOrReplaceChild("r1_t3_p_27_sun_eclipse_arc_web_4", CubeListBuilder.create()
                .texOffs(16, 9).addBox(-0.625F, -1.29106805F, -0.375F, 1.25F, 2.5821361F, 0.75F), PartPose.offsetAndRotation(-5.34382678F, 0.1875854F, 0F, 0F, 0F, -0.02812706F));
        PartDefinition p28 = p19.addOrReplaceChild("r1_t3_p_28_sun_eclipse_arc_light_4", CubeListBuilder.create()
                .texOffs(0, 17).addBox(-0.23F, -1.3685632F, -0.21F, 0.46F, 2.7371264F, 0.42F), PartPose.offsetAndRotation(-5.78427119F, 0.14844053F, 0.38F, 0F, 0F, -0.02892267F));
        PartDefinition p29 = p19.addOrReplaceChild("r1_t3_p_29_sun_eclipse_arc_web_5", CubeListBuilder.create()
                .texOffs(11, 11).addBox(-0.51F, -1.26596525F, -0.375F, 1.02F, 2.53193049F, 0.75F), PartPose.offsetAndRotation(-4.79716042F, 2.63667786F, 0F, 0F, 0F, -0.41494197F));
        PartDefinition p30 = p19.addOrReplaceChild("r1_t3_p_30_sun_eclipse_arc_light_5", CubeListBuilder.create()
                .texOffs(2, 17).addBox(-0.23F, -1.34816829F, -0.21F, 0.46F, 2.69633657F, 0.42F), PartPose.offsetAndRotation(-5.18840485F, 2.74447853F, 0.38F, 0F, 0F, -0.4253351F));
        PartDefinition p31 = p19.addOrReplaceChild("r1_t3_p_31_sun_eclipse_arc_web_6", CubeListBuilder.create()
                .texOffs(8, 14).addBox(-0.35F, -1.21225204F, -0.375F, 0.7F, 2.42450408F, 0.75F), PartPose.offsetAndRotation(-3.39356444F, 4.61477349F, 0F, 0F, 0F, -0.82838792F));
        return LayerDefinition.create(mesh,64,64);
    }
}
