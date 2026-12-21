package solrpg.client.model.race;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

// Mojang mappings, Minecraft Java 1.21.1; geometry only.
// Bake once; render HEAD and BODY beneath their corresponding posed player anchors.
public final class R2T3Layer {
    public static final String HEAD = "r2_t3_head";
    public static final String BODY = "r2_t3_body";
    private R2T3Layer() {}

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("r2_t3_head", CubeListBuilder.create()
                .texOffs(35, 8).addBox(-2.89F, -9.51F, -0.045F, 5.78F, 1.38F, 2.25F), PartPose.ZERO);
        PartDefinition p5 = p0.addOrReplaceChild("r2_t3_p_35_valkyrie_crest_0", CubeListBuilder.create()
                .texOffs(40, 17).addBox(-0.6F, -1.88388561F, -0.52F, 1.2F, 3.76777122F, 1.04F), PartPose.offsetAndRotation(-1.82F, -10.115F, 2.34F, 0.77634941F, 0F, 2.87044668F));
        PartDefinition p6 = p0.addOrReplaceChild("r2_t3_p_36_valkyrie_crest_1", CubeListBuilder.create()
                .texOffs(52, 9).addBox(-0.69F, -2.23212903F, -0.52F, 1.38F, 4.46425806F, 1.04F), PartPose.offsetAndRotation(0F, -10.62F, 2.34F, 0.63274884F, 0F, -3.14159265F));
        PartDefinition p7 = p0.addOrReplaceChild("r2_t3_p_37_valkyrie_crest_2", CubeListBuilder.create()
                .texOffs(45, 17).addBox(-0.6F, -1.88388561F, -0.52F, 1.2F, 3.76777122F, 1.04F), PartPose.offsetAndRotation(1.82F, -10.115F, 2.34F, 0.77634941F, 0F, -2.87044668F));
        PartDefinition a1 = p0.addOrReplaceChild("anim_ear_l", CubeListBuilder.create(), PartPose.offset(-4.685F, -3.880000002F, 1.640000003F));
        PartDefinition p1 = a1.addOrReplaceChild("r2_t3_p_4_ear_feather_outer_l", CubeListBuilder.create()
                .texOffs(50, 21).addBox(-0.52F, -1.69585524F, -0.435F, 1.04F, 3.39171048F, 0.87F), PartPose.offsetAndRotation(-1.325F, -1.024999998F, 0.7099999971F, 0.51143435F, 0F, 2.06771456F));
        PartDefinition p2 = a1.addOrReplaceChild("r2_t3_p_5_ear_feather_blue_l", CubeListBuilder.create()
                .texOffs(44, 22).addBox(-0.405F, -1.44059016F, -0.35F, 0.81F, 2.88118031F, 0.7F), PartPose.offsetAndRotation(-1.135F, -0.06999999787F, 0.8799999971F, 0.55572762F, 0F, 1.89513085F));
        PartDefinition a5 = p0.addOrReplaceChild("anim_ear_r", CubeListBuilder.create(), PartPose.offset(4.685F, -3.880000002F, 1.640000003F));
        PartDefinition p3 = a5.addOrReplaceChild("r2_t3_p_19_ear_feather_outer_r", CubeListBuilder.create()
                .texOffs(40, 22).addBox(-0.52F, -1.69585524F, -0.435F, 1.04F, 3.39171048F, 0.87F), PartPose.offsetAndRotation(1.325F, -1.024999998F, 0.7099999971F, 0.51143435F, 0F, -2.06771456F));
        PartDefinition p4 = a5.addOrReplaceChild("r2_t3_p_20_ear_feather_blue_r", CubeListBuilder.create()
                .texOffs(54, 21).addBox(-0.405F, -1.44059016F, -0.35F, 0.81F, 2.88118031F, 0.7F), PartPose.offsetAndRotation(1.135F, -0.06999999787F, 0.8799999971F, 0.55572762F, 0F, -1.89513085F));
        PartDefinition p8 = root.addOrReplaceChild("r2_t3_body", CubeListBuilder.create()
                .texOffs(35, 0).addBox(-3.765F, 0.175F, -3.16F, 7.53F, 6.49F, 0.98F)
                .texOffs(35, 12).addBox(-3.155F, 0.535F, 2.075F, 6.31F, 3.03F, 1.37F)
                .texOffs(53, 0).addBox(-2.155F, 0.595F, 3.21F, 4.31F, 2.55F, 0.68F), PartPose.ZERO);
        PartDefinition p9 = p8.addOrReplaceChild("r2_t3_p_1_bird_storm_harness_badge", CubeListBuilder.create()
                .texOffs(53, 4).addBox(-1.745F, -1.765F, -0.375F, 3.49F, 3.53F, 0.75F), PartPose.offsetAndRotation(0F, 3.29F, -3.42F, 0F, 0F, 0.17453293F));
        PartDefinition p12 = p8.addOrReplaceChild("r2_t3_tail", CubeListBuilder.create(), PartPose.offset(0F, 9.81F, 3.18F));
        PartDefinition a9 = p12.addOrReplaceChild("anim_tail_l_0", CubeListBuilder.create(), PartPose.offset(-0.6000000022F, 0.009999997814F, 0F));
        PartDefinition p13 = a9.addOrReplaceChild("r2_t3_p_38_phoenix_tail_upper_l", CubeListBuilder.create()
                .texOffs(57, 9).addBox(-0.67F, -1.94168741F, -0.575F, 1.34F, 3.88337482F, 1.15F), PartPose.offsetAndRotation(-0.2749999978F, 1.750000002F, 0.7949999948F, 0.42183763F, 0F, 0.1558682F));
        PartDefinition a10 = a9.addOrReplaceChild("anim_tail_l_1", CubeListBuilder.create(), PartPose.offset(-0.5399999913F, 3.480000003F, 1.574999997F));
        PartDefinition p14 = a10.addOrReplaceChild("r2_t3_p_39_phoenix_tail_streamer_l", CubeListBuilder.create()
                .texOffs(51, 15).addBox(-0.605F, -2.53701104F, -0.44F, 1.21F, 5.07402207F, 0.88F), PartPose.offsetAndRotation(-0.4600000066F, 2.284999999F, 0.9349999981F, 0.38381044F, 0F, 0.20114711F));
        PartDefinition a11 = a10.addOrReplaceChild("anim_tail_l_2", CubeListBuilder.create(), PartPose.offset(-1.017762673F, 3.830503748F, 1.984999998F));
        PartDefinition p15 = a11.addOrReplaceChild("r2_t3_p_40_phoenix_tail_ocellus_l", CubeListBuilder.create()
                .texOffs(61, 15).addBox(-0.445F, -0.455F, -0.255F, 0.89F, 0.91F, 0.51F), PartPose.offsetAndRotation(0.1177626665F, 0.4394962507F, 0F, 0F, 0F, -0.26179939F));
        PartDefinition a12 = p12.addOrReplaceChild("anim_tail_r_0", CubeListBuilder.create(), PartPose.offset(0.6000000022F, 0.009999997814F, 0F));
        PartDefinition p16 = a12.addOrReplaceChild("r2_t3_p_41_phoenix_tail_upper_r", CubeListBuilder.create()
                .texOffs(56, 15).addBox(-0.67F, -1.94168741F, -0.575F, 1.34F, 3.88337482F, 1.15F), PartPose.offsetAndRotation(0.2749999978F, 1.750000002F, 0.7949999948F, 0.42183763F, 0F, -0.1558682F));
        PartDefinition a13 = a12.addOrReplaceChild("anim_tail_r_1", CubeListBuilder.create(), PartPose.offset(0.5399999913F, 3.480000003F, 1.574999997F));
        PartDefinition p17 = a13.addOrReplaceChild("r2_t3_p_42_phoenix_tail_streamer_r", CubeListBuilder.create()
                .texOffs(35, 17).addBox(-0.605F, -2.53701104F, -0.44F, 1.21F, 5.07402207F, 0.88F), PartPose.offsetAndRotation(0.4600000066F, 2.284999999F, 0.9349999981F, 0.38381044F, 0F, -0.20114711F));
        PartDefinition a14 = a13.addOrReplaceChild("anim_tail_r_2", CubeListBuilder.create(), PartPose.offset(1.017762673F, 3.830503748F, 1.984999998F));
        PartDefinition p18 = a14.addOrReplaceChild("r2_t3_p_43_phoenix_tail_ocellus_r", CubeListBuilder.create()
                .texOffs(61, 17).addBox(-0.445F, -0.455F, -0.255F, 0.89F, 0.91F, 0.51F), PartPose.offsetAndRotation(-0.1177626665F, 0.4394962507F, 0F, 0F, 0F, 0.26179939F));
        PartDefinition a2 = p8.addOrReplaceChild("anim_wing_l_0", CubeListBuilder.create(), PartPose.offset(-3.15F, 1.75F, 3.4F));
        PartDefinition p10 = a2.addOrReplaceChild("r2_t3_wing_l", CubeListBuilder.create()
                .texOffs(35, 23).addBox(-0.375F, 0.655F, -0.06F, 0.95F, 1.03F, 1.09F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0.08726646F, 0F));
        PartDefinition a3 = a2.addOrReplaceChild("anim_wing_l_1", CubeListBuilder.create(), PartPose.offset(0.07844016614F, 1.17F, 0.8965752285F));
        PartDefinition a4 = a3.addOrReplaceChild("r2_t3_wing_l_piece4", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-16.62F, -4.29F, 0.81F, 17F, 13F, 0.18F), PartPose.offsetAndRotation(-0.07844016614F, -1.17F, -0.8965752285F, 0F, 0.08726646F, 0F));
        PartDefinition a6 = p8.addOrReplaceChild("anim_wing_r_0", CubeListBuilder.create(), PartPose.offset(3.15F, 1.75F, 3.4F));
        PartDefinition p11 = a6.addOrReplaceChild("r2_t3_wing_r", CubeListBuilder.create()
                .texOffs(35, 26).addBox(-0.575F, 0.655F, -0.06F, 0.95F, 1.03F, 1.09F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, -0.08726646F, 0F));
        PartDefinition a7 = a6.addOrReplaceChild("anim_wing_r_1", CubeListBuilder.create(), PartPose.offset(-0.07844016614F, 1.17F, 0.8965752285F));
        PartDefinition a8 = a7.addOrReplaceChild("r2_t3_wing_r_piece8", CubeListBuilder.create()
                .texOffs(0, 14).addBox(-0.38F, -4.29F, 0.81F, 17F, 13F, 0.18F), PartPose.offsetAndRotation(0.07844016614F, -1.17F, -0.8965752285F, 0F, -0.08726646F, 0F));
        return LayerDefinition.create(mesh,64,64);
    }
}
