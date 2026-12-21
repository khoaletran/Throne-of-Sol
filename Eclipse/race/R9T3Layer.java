package solrpg.client.model.race;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

// Mojang mappings, Minecraft Java 1.21.1; geometry only.
// Bake once; render HEAD and BODY beneath their corresponding posed player anchors.
public final class R9T3Layer {
    public static final String HEAD = "r9_t3_head";
    public static final String BODY = "r9_t3_body";
    private R9T3Layer() {}

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("r9_t3_head", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition p1 = p0.addOrReplaceChild("r9_t3_p_0_horn_dragon_brass_right_1", CubeListBuilder.create()
                .texOffs(41, 16).addBox(-0.805F, -1.33547744F, -0.64F, 1.61F, 2.67095489F, 1.28F), PartPose.offsetAndRotation(-3.41F, -9.34F, -3.69F, 1.03745923F, 0F, 2.37702481F));
        PartDefinition p2 = p0.addOrReplaceChild("r9_t3_p_1_horn_dragon_brass_right_2", CubeListBuilder.create()
                .texOffs(59, 18).addBox(-0.56F, -1.30474135F, -0.49F, 1.12F, 2.60948271F, 0.98F), PartPose.offsetAndRotation(-4.35F, -10.545F, -1.555F, 0.85556094F, 0F, 2.56007294F));
        PartDefinition p3 = p0.addOrReplaceChild("r9_t3_p_2_horn_dragon_brass_right_3", CubeListBuilder.create()
                .texOffs(61, 12).addBox(-0.315F, -1.32715862F, -0.295F, 0.63F, 2.65431724F, 0.59F), PartPose.offsetAndRotation(-5.005F, -12.325F, 0.2F, 0.6189581F, 0F, 2.96959998F));
        PartDefinition p4 = p0.addOrReplaceChild("r9_t3_p_3_horn_dragon_fork_right", CubeListBuilder.create()
                .texOffs(61, 22).addBox(-0.285F, -1.51980262F, -0.245F, 0.57F, 3.03960524F, 0.49F), PartPose.offsetAndRotation(-4.72F, -10.94F, -3.15F, -0.41300984F, 0F, 2.49378123F));
        PartDefinition p5 = p0.addOrReplaceChild("r9_t3_p_14_horn_dragon_brass_left_1", CubeListBuilder.create()
                .texOffs(47, 16).addBox(-0.805F, -1.33547744F, -0.64F, 1.61F, 2.67095489F, 1.28F), PartPose.offsetAndRotation(3.41F, -9.34F, -3.69F, 1.03745923F, 0F, -2.37702481F));
        PartDefinition p6 = p0.addOrReplaceChild("r9_t3_p_15_horn_dragon_brass_left_2", CubeListBuilder.create()
                .texOffs(47, 22).addBox(-0.56F, -1.30474135F, -0.49F, 1.12F, 2.60948271F, 0.98F), PartPose.offsetAndRotation(4.35F, -10.545F, -1.555F, 0.85556094F, 0F, -2.56007294F));
        PartDefinition p7 = p0.addOrReplaceChild("r9_t3_p_16_horn_dragon_brass_left_3", CubeListBuilder.create()
                .texOffs(61, 26).addBox(-0.315F, -1.32715862F, -0.295F, 0.63F, 2.65431724F, 0.59F), PartPose.offsetAndRotation(5.005F, -12.325F, 0.2F, 0.6189581F, 0F, -2.96959998F));
        PartDefinition p8 = p0.addOrReplaceChild("r9_t3_p_17_horn_dragon_fork_left", CubeListBuilder.create()
                .texOffs(35, 28).addBox(-0.285F, -1.51980262F, -0.245F, 0.57F, 3.03960524F, 0.49F), PartPose.offsetAndRotation(4.72F, -10.94F, -3.15F, -0.41300984F, 0F, -2.49378123F));
        PartDefinition p9 = root.addOrReplaceChild("r9_t3_body", CubeListBuilder.create()
                .texOffs(35, 0).addBox(-3.53F, 0.86F, -2.74F, 7.06F, 6.1F, 0.62F)
                .texOffs(51, 0).addBox(-2.485F, 1.66F, -3.14F, 4.97F, 5.24F, 0.5F), PartPose.ZERO);
        PartDefinition p11 = p9.addOrReplaceChild("r9_t3_p_12_shoulder_dragon_scale_sun_right", CubeListBuilder.create()
                .texOffs(35, 12).addBox(-1.21F, -0.72F, -0.94F, 2.42F, 1.44F, 1.88F), PartPose.offsetAndRotation(-4.9F, 1.5F, -3.09F, 0F, 0F, -0.40142573F));
        PartDefinition p12 = p9.addOrReplaceChild("r9_t3_p_13_shoulder_dragons_fire_right", CubeListBuilder.create()
                .texOffs(53, 21).addBox(-0.4F, -1.65430499F, -0.36F, 0.8F, 3.30860998F, 0.72F), PartPose.offsetAndRotation(-4.89F, -1.475F, 3.38F, 0.20082676F, 0F, 3.05512152F));
        PartDefinition p14 = p9.addOrReplaceChild("r9_t3_p_26_shoulder_dragon_scale_sun_left", CubeListBuilder.create()
                .texOffs(44, 12).addBox(-1.21F, -0.72F, -0.94F, 2.42F, 1.44F, 1.88F), PartPose.offsetAndRotation(4.9F, 1.5F, -3.09F, 0F, 0F, 0.40142573F));
        PartDefinition p15 = p9.addOrReplaceChild("r9_t3_p_27_shoulder_dragons_fire_left", CubeListBuilder.create()
                .texOffs(57, 22).addBox(-0.4F, -1.65430499F, -0.36F, 0.8F, 3.30860998F, 0.72F), PartPose.offsetAndRotation(4.89F, -1.475F, 3.38F, 0.20082676F, 0F, -3.05512152F));
        PartDefinition p16 = p9.addOrReplaceChild("r9_t3_p_30_dragon_plastron_crest", CubeListBuilder.create()
                .texOffs(53, 18).addBox(-1.065F, -1.065F, -0.195F, 2.13F, 2.13F, 0.39F), PartPose.offsetAndRotation(0F, 3.48F, -3.23F, 0F, 0F, 0.78539816F));
        PartDefinition p17 = p9.addOrReplaceChild("r9_t3_p_31_dragon_plastron_gilded_scale_right", CubeListBuilder.create()
                .texOffs(35, 21).addBox(-1.11F, -0.74F, -0.195F, 2.22F, 1.48F, 0.39F), PartPose.offsetAndRotation(-2.31F, 2.53F, -2.92F, 0F, 0F, -0.52359878F));
        PartDefinition p18 = p9.addOrReplaceChild("r9_t3_p_32_dragon_plastron_gilded_scale_left", CubeListBuilder.create()
                .texOffs(47, 20).addBox(-1.11F, -0.74F, -0.195F, 2.22F, 1.48F, 0.39F), PartPose.offsetAndRotation(2.31F, 2.53F, -2.92F, 0F, 0F, 0.52359878F));
        PartDefinition p19 = p9.addOrReplaceChild("r9_t3_tail", CubeListBuilder.create(), PartPose.offset(0F, 8.95F, 2.95F));
        PartDefinition a1 = p19.addOrReplaceChild("anim_tail_0", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition p20 = a1.addOrReplaceChild("r9_t3_p_33_tail_dragon_scale_0", CubeListBuilder.create()
                .texOffs(51, 6).addBox(-1.345F, -1.65336778F, -1.1567F, 2.69F, 3.30673555F, 2.3134F), PartPose.offsetAndRotation(-0.315F, 0.62F, 1.5F, 1.13667308F, 0F, 0.47007839F));
        PartDefinition p21 = a1.addOrReplaceChild("r9_t3_p_34_tail_band_brass_0", CubeListBuilder.create()
                .texOffs(53, 12).addBox(-1.57365F, -1.1836F, -0.285F, 3.1473F, 2.3672F, 0.57F), PartPose.offsetAndRotation(-0.4095F, 0.806F, 1.95F, 0.17453293F, -0.2268928F, 0.12217305F));
        PartDefinition a2 = a1.addOrReplaceChild("anim_tail_1", CubeListBuilder.create(), PartPose.offset(-0.6300000006F, 1.239999995F, 2.999999998F));
        PartDefinition p22 = a2.addOrReplaceChild("r9_t3_p_35_tail_dragon_scale_1", CubeListBuilder.create()
                .texOffs(35, 7).addBox(-1.16F, -1.48816162F, -0.9976F, 2.32F, 2.97632324F, 1.9952F), PartPose.offsetAndRotation(0.2000000006F, 0.2400000049F, 1.455000002F, 1.35929281F, 0F, -0.69473828F));
        PartDefinition p23 = a2.addOrReplaceChild("r9_t3_p_36_tail_band_brass_1", CubeListBuilder.create()
                .texOffs(53, 15).addBox(-1.3572F, -1.0208F, -0.285F, 2.7144F, 2.0416F, 0.57F), PartPose.offsetAndRotation(0.2600000006F, 0.3120000049F, 1.891500002F, 0.17453293F, -0.2268928F, 0.12217305F));
        PartDefinition a3 = a2.addOrReplaceChild("anim_tail_2", CubeListBuilder.create(), PartPose.offset(0.4000000038F, 0.4800000052F, 2.91F));
        PartDefinition p24 = a3.addOrReplaceChild("r9_t3_p_37_tail_dragon_scale_2", CubeListBuilder.create()
                .texOffs(44, 7).addBox(-0.93F, -1.29408269F, -0.7998F, 1.86F, 2.58816537F, 1.5996F), PartPose.offsetAndRotation(0.5199999968F, -0.2650000003F, 1.155000002F, 1.10291125F, 0F, -2.04210662F));
        PartDefinition p25 = a3.addOrReplaceChild("r9_t3_p_38_tail_band_brass_2", CubeListBuilder.create()
                .texOffs(41, 20).addBox(-1.0881F, -0.8184F, -0.285F, 2.1762F, 1.6368F, 0.57F), PartPose.offsetAndRotation(0.6759999968F, -0.3445000003F, 1.501500002F, 0.17453293F, -0.2268928F, 0.12217305F));
        PartDefinition a4 = a3.addOrReplaceChild("anim_tail_3", CubeListBuilder.create(), PartPose.offset(1.039999995F, -0.5299999963F, 2.309999997F));
        PartDefinition p26 = a4.addOrReplaceChild("r9_t3_p_39_tail_dragon_scale_3", CubeListBuilder.create()
                .texOffs(35, 16).addBox(-0.715F, -1.58105187F, -0.6149F, 1.43F, 3.16210373F, 1.2298F), PartPose.offsetAndRotation(0.760000002F, -0.6300000041F, 1.235000005F, 0.89646647F, 0F, -2.26294058F));
        PartDefinition p27 = a4.addOrReplaceChild("r9_t3_p_40_tail_band_brass_3", CubeListBuilder.create()
                .texOffs(35, 26).addBox(-0.83655F, -0.6292F, -0.285F, 1.6731F, 1.2584F, 0.57F), PartPose.offsetAndRotation(0.988000002F, -0.8190000041F, 1.605500005F, 0.17453293F, -0.2268928F, 0.12217305F));
        PartDefinition p28 = a4.addOrReplaceChild("r9_t3_p_41_tail_dragon_scale_4", CubeListBuilder.create()
                .texOffs(40, 26).addBox(-0.435F, -1.21680935F, -0.3741F, 0.87F, 2.4336187F, 0.7482F), PartPose.offsetAndRotation(1.930000002F, -1.810000004F, 3.475000005F, 0.97185076F, 0F, -2.50100699F));
        PartDefinition p29 = a4.addOrReplaceChild("r9_t3_p_42_tail_band_brass_4", CubeListBuilder.create()
                .texOffs(60, 16).addBox(-0.50895F, -0.3828F, -0.285F, 1.0179F, 0.7656F, 0.57F), PartPose.offsetAndRotation(2.053000002F, -1.975000004F, 3.776500005F, 0.17453293F, -0.2268928F, 0.12217305F));
        PartDefinition p30 = a4.addOrReplaceChild("r9_t3_p_43_tail_flare", CubeListBuilder.create()
                .texOffs(44, 26).addBox(-0.4F, -1.25029996F, -0.29F, 0.8F, 2.50059993F, 0.58F), PartPose.offsetAndRotation(2.735000002F, -2.945000004F, 4.500000005F, 0.59422364F, 0F, -2.54154244F));
        PartDefinition a5 = p9.addOrReplaceChild("anim_wing_r_0", CubeListBuilder.create(), PartPose.offset(-3.48F, 1.04F, 2.94F));
        PartDefinition p10 = a5.addOrReplaceChild("r9_t3_wing_right", CubeListBuilder.create()
                .texOffs(35, 23).addBox(-0.375F, -0.655F, -0.06F, 0.95F, 1.03F, 1.55F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0.13962634F, 0F));
        PartDefinition a6 = a5.addOrReplaceChild("anim_wing_r_1", CubeListBuilder.create(), PartPose.offset(0.5655772832F, 0F, 1.293878795F));
        PartDefinition a7 = a6.addOrReplaceChild("r9_t3_wing_right_piece7", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-16.62F, -6.02F, 1.27F, 17F, 14F, 0.18F), PartPose.offsetAndRotation(-0.5655772832F, 0F, -1.293878795F, 0F, 0.13962634F, 0F));
        PartDefinition a8 = p9.addOrReplaceChild("anim_wing_l_0", CubeListBuilder.create(), PartPose.offset(3.48F, 1.04F, 2.94F));
        PartDefinition p13 = a8.addOrReplaceChild("r9_t3_wing_left", CubeListBuilder.create()
                .texOffs(40, 23).addBox(-0.575F, -0.655F, -0.06F, 0.95F, 1.03F, 1.55F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, -0.13962634F, 0F));
        PartDefinition a9 = a8.addOrReplaceChild("anim_wing_l_1", CubeListBuilder.create(), PartPose.offset(-0.5655772832F, 0F, 1.293878795F));
        PartDefinition a10 = a9.addOrReplaceChild("r9_t3_wing_left_piece10", CubeListBuilder.create()
                .texOffs(0, 15).addBox(-0.38F, -6.02F, 1.27F, 17F, 14F, 0.18F), PartPose.offsetAndRotation(0.5655772832F, 0F, -1.293878795F, 0F, -0.13962634F, 0F));
        return LayerDefinition.create(mesh,64,64);
    }
}
