package solrpg.client.model.race;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

// Mojang mappings, Minecraft Java 1.21.1; geometry only.
// Bake once; render HEAD and BODY beneath their corresponding posed player anchors.
public final class R9T2Layer {
    public static final String HEAD = "r9_t2_head";
    public static final String BODY = "r9_t2_body";
    private R9T2Layer() {}

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("r9_t2_head", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition p1 = p0.addOrReplaceChild("r9_t2_p_0_horn_dragon_brass_right_1", CubeListBuilder.create()
                .texOffs(27, 12).addBox(-0.7F, -1.16220695F, -0.565F, 1.4F, 2.3244139F, 1.13F), PartPose.offsetAndRotation(-3.4F, -9.105F, -3.81F, 1.03611676F, 0F, 2.27850685F));
        PartDefinition p2 = p0.addOrReplaceChild("r9_t2_p_1_horn_dragon_brass_right_2", CubeListBuilder.create()
                .texOffs(60, 15).addBox(-0.51F, -1.00222253F, -0.43F, 1.02F, 2.00444506F, 0.86F), PartPose.offsetAndRotation(-4.185F, -9.95F, -1.985F, 0.96697248F, 0F, 2.51215037F));
        PartDefinition p3 = p0.addOrReplaceChild("r9_t2_p_2_horn_dragon_brass_right_3", CubeListBuilder.create()
                .texOffs(62, 6).addBox(-0.24F, -0.90786838F, -0.19F, 0.48F, 1.81573677F, 0.38F), PartPose.offsetAndRotation(-4.455F, -11.07F, -0.54F, 0.75175028F, 0F, -3.04342438F));
        PartDefinition p4 = p0.addOrReplaceChild("r9_t2_p_3_horn_basalt_mount_right", CubeListBuilder.create()
                .texOffs(45, 12).addBox(-0.645F, -0.235F, -0.64F, 1.29F, 0.47F, 1.28F), PartPose.offsetAndRotation(-3.85F, -9.49F, -2.81F, 0.41887902F, -0.52359878F, 0.31415927F));
        PartDefinition p5 = p0.addOrReplaceChild("r9_t2_p_4_horn_dragon_fork_right", CubeListBuilder.create()
                .texOffs(51, 12).addBox(-0.23F, -1.13888103F, -0.245F, 0.46F, 2.27776206F, 0.49F), PartPose.offsetAndRotation(-4.37F, -10.385F, -3.285F, -0.43022581F, 0F, 2.61525673F));
        PartDefinition p6 = p0.addOrReplaceChild("r9_t2_p_13_horn_dragon_brass_left_1", CubeListBuilder.create()
                .texOffs(33, 12).addBox(-0.7F, -1.16220695F, -0.565F, 1.4F, 2.3244139F, 1.13F), PartPose.offsetAndRotation(3.4F, -9.105F, -3.81F, 1.03611676F, 0F, -2.27850685F));
        PartDefinition p7 = p0.addOrReplaceChild("r9_t2_p_14_horn_dragon_brass_left_2", CubeListBuilder.create()
                .texOffs(56, 16).addBox(-0.51F, -1.00222253F, -0.43F, 1.02F, 2.00444506F, 0.86F), PartPose.offsetAndRotation(4.185F, -9.95F, -1.985F, 0.96697248F, 0F, -2.51215037F));
        PartDefinition p8 = p0.addOrReplaceChild("r9_t2_p_15_horn_dragon_brass_left_3", CubeListBuilder.create()
                .texOffs(60, 18).addBox(-0.24F, -0.90786838F, -0.19F, 0.48F, 1.81573677F, 0.38F), PartPose.offsetAndRotation(4.455F, -11.07F, -0.54F, 0.75175028F, 0F, 3.04342438F));
        PartDefinition p9 = p0.addOrReplaceChild("r9_t2_p_16_horn_basalt_mount_left", CubeListBuilder.create()
                .texOffs(39, 15).addBox(-0.645F, -0.235F, -0.64F, 1.29F, 0.47F, 1.28F), PartPose.offsetAndRotation(3.85F, -9.49F, -2.81F, 0.41887902F, 0.52359878F, -0.31415927F));
        PartDefinition p10 = p0.addOrReplaceChild("r9_t2_p_17_horn_dragon_fork_left", CubeListBuilder.create()
                .texOffs(62, 18).addBox(-0.23F, -1.13888103F, -0.245F, 0.46F, 2.27776206F, 0.49F), PartPose.offsetAndRotation(4.37F, -10.385F, -3.285F, -0.43022581F, 0F, -2.61525673F));
        PartDefinition p11 = p0.addOrReplaceChild("r9_t2_p_39_eye_ember_right", CubeListBuilder.create()
                .texOffs(50, 19).addBox(-0.18F, -0.48F, -0.075F, 0.36F, 0.96F, 0.15F), PartPose.offsetAndRotation(-1.64F, -4.4F, -4.24F, 0F, 0F, -0.15707963F));
        PartDefinition p12 = p0.addOrReplaceChild("r9_t2_p_40_eye_ember_left", CubeListBuilder.create()
                .texOffs(52, 19).addBox(-0.18F, -0.48F, -0.075F, 0.36F, 0.96F, 0.15F), PartPose.offsetAndRotation(1.64F, -4.4F, -4.24F, 0F, 0F, 0.15707963F));
        PartDefinition p13 = root.addOrReplaceChild("r9_t2_body", CubeListBuilder.create()
                .texOffs(0, 12).addBox(-3.53F, 0.86F, -2.74F, 7.06F, 6.1F, 0.62F)
                .texOffs(16, 12).addBox(-2.485F, 1.66F, -3.14F, 4.97F, 5.24F, 0.5F), PartPose.ZERO);
        PartDefinition p15 = p13.addOrReplaceChild("r9_t2_p_12_shoulder_dragon_scale_0_right", CubeListBuilder.create()
                .texOffs(45, 14).addBox(-0.835F, -0.295F, -0.58F, 1.67F, 0.59F, 1.16F), PartPose.offsetAndRotation(-5.28F, -0.45F, 2.89F, 0F, -0.34906585F, -0.50614548F));
        PartDefinition p17 = p13.addOrReplaceChild("r9_t2_p_25_shoulder_dragon_scale_0_left", CubeListBuilder.create()
                .texOffs(27, 16).addBox(-0.835F, -0.295F, -0.58F, 1.67F, 0.59F, 1.16F), PartPose.offsetAndRotation(5.28F, -0.45F, 2.89F, 0F, 0.34906585F, 0.50614548F));
        PartDefinition p18 = p13.addOrReplaceChild("r9_t2_p_28_dragon_plastron_crest", CubeListBuilder.create()
                .texOffs(39, 12).addBox(-1.065F, -1.065F, -0.195F, 2.13F, 2.13F, 0.39F), PartPose.offsetAndRotation(0F, 3.48F, -3.23F, 0F, 0F, 0.78539816F));
        PartDefinition p19 = p13.addOrReplaceChild("r9_t2_p_29_dragon_plastron_gilded_scale_right", CubeListBuilder.create()
                .texOffs(33, 16).addBox(-1.11F, -0.74F, -0.195F, 2.22F, 1.48F, 0.39F), PartPose.offsetAndRotation(-2.31F, 2.53F, -2.92F, 0F, 0F, -0.52359878F));
        PartDefinition p20 = p13.addOrReplaceChild("r9_t2_p_30_dragon_plastron_gilded_scale_left", CubeListBuilder.create()
                .texOffs(45, 16).addBox(-1.11F, -0.74F, -0.195F, 2.22F, 1.48F, 0.39F), PartPose.offsetAndRotation(2.31F, 2.53F, -2.92F, 0F, 0F, 0.52359878F));
        PartDefinition p21 = p13.addOrReplaceChild("r9_t2_tail", CubeListBuilder.create(), PartPose.offset(0F, 8.95F, 2.95F));
        PartDefinition a1 = p21.addOrReplaceChild("anim_tail_0", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition p22 = a1.addOrReplaceChild("r9_t2_p_31_tail_dragon_scale_0", CubeListBuilder.create()
                .texOffs(54, 0).addBox(-1.225F, -1.48574897F, -1.0535F, 2.45F, 2.97149794F, 2.107F), PartPose.offsetAndRotation(-0.125F, 0.64F, 1.335F, 1.11642406F, 0F, 0.19288431F));
        PartDefinition p23 = a1.addOrReplaceChild("r9_t2_p_32_tail_spike_0", CubeListBuilder.create()
                .texOffs(62, 9).addBox(-0.265F, -0.69528776F, -0.2F, 0.53F, 1.39057551F, 0.4F), PartPose.offsetAndRotation(-0.1375F, -0.52775F, 1.8355F, 0.52751615F, 0F, -3.0999674F));
        PartDefinition a2 = a1.addOrReplaceChild("anim_tail_1", CubeListBuilder.create(), PartPose.offset(-0.2499999983F, 1.280000002F, 2.669999998F));
        PartDefinition p24 = a2.addOrReplaceChild("r9_t2_p_33_tail_dragon_scale_1", CubeListBuilder.create()
                .texOffs(54, 6).addBox(-0.975F, -1.35987132F, -0.8385F, 1.95F, 2.71974263F, 1.677F), PartPose.offsetAndRotation(0.2449999983F, 0.3149999983F, 1.300000002F, 1.27295709F, 0F, -0.66104317F));
        PartDefinition p25 = a2.addOrReplaceChild("r9_t2_p_34_tail_spike_1", CubeListBuilder.create()
                .texOffs(44, 18).addBox(-0.265F, -0.59276476F, -0.2F, 0.53F, 1.18552952F, 0.4F), PartPose.offsetAndRotation(0.3434999983F, -0.6727500017F, 1.790000002F, 0.63162057F, 0F, -3.08931172F));
        PartDefinition a3 = a2.addOrReplaceChild("anim_tail_2", CubeListBuilder.create(), PartPose.offset(0.4899999978F, 0.6299999956F, 2.599999999F));
        PartDefinition p26 = a3.addOrReplaceChild("r9_t2_p_35_tail_dragon_scale_2", CubeListBuilder.create()
                .texOffs(54, 11).addBox(-0.725F, -1.44615006F, -0.6235F, 1.45F, 2.89230012F, 1.247F), PartPose.offsetAndRotation(0.4100000006F, -0.2449999974F, 1.365000003F, 1.23420353F, 0F, -2.1094205F));
        PartDefinition p27 = a3.addOrReplaceChild("r9_t2_p_36_tail_spike_2", CubeListBuilder.create()
                .texOffs(46, 18).addBox(-0.265F, -0.49932711F, -0.2F, 0.53F, 0.99865422F, 0.4F), PartPose.offsetAndRotation(0.5580000006F, -1.123249997F, 1.874500003F, 0.77671926F, 0F, -3.0713355F));
        PartDefinition a4 = a3.addOrReplaceChild("anim_tail_3", CubeListBuilder.create(), PartPose.offset(0.8199999976F, -0.4899999962F, 2.730000003F));
        PartDefinition p28 = a4.addOrReplaceChild("r9_t2_p_37_tail_dragon_scale_3", CubeListBuilder.create()
                .texOffs(60, 11).addBox(-0.505F, -1.34358662F, -0.4343F, 1.01F, 2.68717324F, 0.8686F), PartPose.offsetAndRotation(0.575000003F, -0.6100000011F, 1.05F, 0.89705098F, 0F, -2.38572177F));
        PartDefinition p29 = a4.addOrReplaceChild("r9_t2_p_38_tail_spike_3", CubeListBuilder.create()
                .texOffs(48, 18).addBox(-0.265F, -0.42936756F, -0.2F, 0.53F, 0.85873512F, 0.4F), PartPose.offsetAndRotation(0.772500003F, -1.353550001F, 1.465F, 0.95299226F, 0F, -3.0409038F));
        PartDefinition a5 = p13.addOrReplaceChild("anim_wing_r_0", CubeListBuilder.create(), PartPose.offset(-3.48F, 1.04F, 2.94F));
        PartDefinition p14 = a5.addOrReplaceChild("r9_t2_wing_right", CubeListBuilder.create()
                .texOffs(39, 17).addBox(-0.375F, -0.625F, -0.06F, 0.95F, 1.03F, 1.55F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0.13962634F, 0F));
        PartDefinition a6 = a5.addOrReplaceChild("anim_wing_r_1", CubeListBuilder.create(), PartPose.offset(0.5655772832F, 0F, 1.293878795F));
        PartDefinition a7 = a6.addOrReplaceChild("r9_t2_wing_right_piece7", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-12.62F, -4.73F, 1.27F, 13F, 11F, 0.18F), PartPose.offsetAndRotation(-0.5655772832F, 0F, -1.293878795F, 0F, 0.13962634F, 0F));
        PartDefinition a8 = p13.addOrReplaceChild("anim_wing_l_0", CubeListBuilder.create(), PartPose.offset(3.48F, 1.04F, 2.94F));
        PartDefinition p16 = a8.addOrReplaceChild("r9_t2_wing_left", CubeListBuilder.create()
                .texOffs(51, 16).addBox(-0.575F, -0.625F, -0.06F, 0.95F, 1.03F, 1.55F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, -0.13962634F, 0F));
        PartDefinition a9 = a8.addOrReplaceChild("anim_wing_l_1", CubeListBuilder.create(), PartPose.offset(-0.5655772832F, 0F, 1.293878795F));
        PartDefinition a10 = a9.addOrReplaceChild("r9_t2_wing_left_piece10", CubeListBuilder.create()
                .texOffs(27, 0).addBox(-0.38F, -4.73F, 1.27F, 13F, 11F, 0.18F), PartPose.offsetAndRotation(0.5655772832F, 0F, -1.293878795F, 0F, -0.13962634F, 0F));
        return LayerDefinition.create(mesh,64,64);
    }
}
