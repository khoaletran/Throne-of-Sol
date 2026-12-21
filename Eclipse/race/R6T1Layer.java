package solrpg.client.model.race;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

// Mojang mappings, Minecraft Java 1.21.1; geometry only.
// Bake once; render HEAD and BODY beneath their corresponding posed player anchors.
public final class R6T1Layer {
    public static final String HEAD = "r6_t1_head";
    public static final String BODY = "r6_t1_body";
    private R6T1Layer() {}

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("r6_t1_head", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition p10 = p0.addOrReplaceChild("r6_t1_p_9_gill_l_cheek_panel", CubeListBuilder.create()
                .texOffs(54, 0).addBox(-0.78F, -0.685F, -0.295F, 1.56F, 1.37F, 0.59F), PartPose.offsetAndRotation(2.93F, -1.22F, -4.42F, 0F, 0F, 0.19198622F));
        PartDefinition p11 = p0.addOrReplaceChild("r6_t1_p_10_gill_l_0", CubeListBuilder.create()
                .texOffs(16, 4).addBox(-0.47F, -0.09F, -0.105F, 0.94F, 0.18F, 0.21F), PartPose.offsetAndRotation(2.84F, -1.63F, -4.8F, 0F, 0F, 0.2443461F));
        PartDefinition p12 = p0.addOrReplaceChild("r6_t1_p_11_gill_l_1", CubeListBuilder.create()
                .texOffs(19, 4).addBox(-0.47F, -0.09F, -0.105F, 0.94F, 0.18F, 0.21F), PartPose.offsetAndRotation(2.92F, -1.26F, -4.8F, 0F, 0F, 0.2443461F));
        PartDefinition p13 = p0.addOrReplaceChild("r6_t1_p_12_gill_l_2", CubeListBuilder.create()
                .texOffs(22, 4).addBox(-0.47F, -0.09F, -0.105F, 0.94F, 0.18F, 0.21F), PartPose.offsetAndRotation(3F, -0.89F, -4.8F, 0F, 0F, 0.2443461F));
        PartDefinition p23 = p0.addOrReplaceChild("r6_t1_p_22_gill_r_cheek_panel", CubeListBuilder.create()
                .texOffs(59, 0).addBox(-0.78F, -0.685F, -0.295F, 1.56F, 1.37F, 0.59F), PartPose.offsetAndRotation(-2.93F, -1.22F, -4.42F, 0F, 0F, -0.19198622F));
        PartDefinition p24 = p0.addOrReplaceChild("r6_t1_p_23_gill_r_0", CubeListBuilder.create()
                .texOffs(25, 4).addBox(-0.47F, -0.09F, -0.105F, 0.94F, 0.18F, 0.21F), PartPose.offsetAndRotation(-2.84F, -1.63F, -4.8F, 0F, 0F, -0.2443461F));
        PartDefinition p25 = p0.addOrReplaceChild("r6_t1_p_24_gill_r_1", CubeListBuilder.create()
                .texOffs(28, 4).addBox(-0.47F, -0.09F, -0.105F, 0.94F, 0.18F, 0.21F), PartPose.offsetAndRotation(-2.92F, -1.26F, -4.8F, 0F, 0F, -0.2443461F));
        PartDefinition p26 = p0.addOrReplaceChild("r6_t1_p_25_gill_r_2", CubeListBuilder.create()
                .texOffs(31, 4).addBox(-0.47F, -0.09F, -0.105F, 0.94F, 0.18F, 0.21F), PartPose.offsetAndRotation(-3F, -0.89F, -4.8F, 0F, 0F, -0.2443461F));
        PartDefinition a1 = p0.addOrReplaceChild("anim_ear_l", CubeListBuilder.create(), PartPose.offset(4.61F, -4.17F, 0.88F));
        PartDefinition p1 = a1.addOrReplaceChild("r6_t1_ear_fin_l", CubeListBuilder.create()
                .texOffs(44, 0).addBox(-0.485F, -0.77F, -0.65F, 1.17F, 1.76F, 1.2F), PartPose.ZERO);
        PartDefinition p2 = p1.addOrReplaceChild("r6_t1_p_1_fin_l_membrane_0", CubeListBuilder.create()
                .texOffs(14, 0).addBox(-0.73F, -1.33097258F, -0.305F, 1.46F, 2.66194515F, 0.61F), PartPose.offsetAndRotation(1.08F, -1.122F, 0.352F, 0.36251606F, 0F, -2.12224074F));
        PartDefinition p3 = p1.addOrReplaceChild("r6_t1_p_2_fin_l_ray_tip_0", CubeListBuilder.create()
                .texOffs(10, 3).addBox(-0.465F, -0.33274314F, -0.255F, 0.93F, 0.66548629F, 0.51F), PartPose.offsetAndRotation(2.405F, -1.937F, 0.942F, 0.36251606F, 0F, -2.12224074F));
        PartDefinition p4 = p1.addOrReplaceChild("r6_t1_p_3_fin_l_membrane_1", CubeListBuilder.create()
                .texOffs(0, 3).addBox(-0.73F, -1.60944214F, -0.305F, 1.46F, 3.21888428F, 0.61F), PartPose.offsetAndRotation(1.596F, -0.298F, 0.428F, 0.34743868F, 0F, -1.7220389F));
        PartDefinition p5 = p1.addOrReplaceChild("r6_t1_p_4_fin_l_ray_tip_1", CubeListBuilder.create()
                .texOffs(44, 3).addBox(-0.465F, -0.40236053F, -0.255F, 0.93F, 0.80472107F, 0.51F), PartPose.offsetAndRotation(3.466F, -0.583F, 1.113F, 0.34743868F, 0F, -1.7220389F));
        PartDefinition p6 = p1.addOrReplaceChild("r6_t1_p_5_fin_l_membrane_2", CubeListBuilder.create()
                .texOffs(5, 3).addBox(-0.73F, -1.46177974F, -0.305F, 1.46F, 2.92355947F, 0.61F), PartPose.offsetAndRotation(1.5F, 0.502F, 0.484F, 0.42595973F, 0F, -1.44122334F));
        PartDefinition p7 = p1.addOrReplaceChild("r6_t1_p_6_fin_l_ray_tip_2", CubeListBuilder.create()
                .texOffs(47, 3).addBox(-0.465F, -0.36544493F, -0.255F, 0.93F, 0.73088987F, 0.51F), PartPose.offsetAndRotation(3.15F, 0.717F, 1.239F, 0.42595973F, 0F, -1.44122334F));
        PartDefinition p8 = p1.addOrReplaceChild("r6_t1_p_7_fin_l_membrane_3", CubeListBuilder.create()
                .texOffs(19, 0).addBox(-0.73F, -1.20437868F, -0.305F, 1.46F, 2.40875736F, 0.61F), PartPose.offsetAndRotation(1.136F, 1.194F, 0.564F, 0.60398591F, 0F, -1.08368732F));
        PartDefinition p9 = p1.addOrReplaceChild("r6_t1_p_8_fin_l_ray_tip_3", CubeListBuilder.create()
                .texOffs(50, 3).addBox(-0.465F, -0.30109467F, -0.255F, 0.93F, 0.60218934F, 0.51F), PartPose.offsetAndRotation(2.231F, 1.774F, 1.419F, 0.60398591F, 0F, -1.08368732F));
        PartDefinition a2 = p0.addOrReplaceChild("anim_ear_r", CubeListBuilder.create(), PartPose.offset(-4.61F, -4.17F, 0.88F));
        PartDefinition p14 = a2.addOrReplaceChild("r6_t1_ear_fin_r", CubeListBuilder.create()
                .texOffs(49, 0).addBox(-0.685F, -0.77F, -0.65F, 1.17F, 1.76F, 1.2F), PartPose.ZERO);
        PartDefinition p15 = p14.addOrReplaceChild("r6_t1_p_14_fin_r_membrane_0", CubeListBuilder.create()
                .texOffs(24, 0).addBox(-0.73F, -1.33097258F, -0.305F, 1.46F, 2.66194515F, 0.61F), PartPose.offsetAndRotation(-1.08F, -1.122F, 0.352F, 0.36251606F, 0F, 2.12224074F));
        PartDefinition p16 = p14.addOrReplaceChild("r6_t1_p_15_fin_r_ray_tip_0", CubeListBuilder.create()
                .texOffs(53, 4).addBox(-0.465F, -0.33274314F, -0.255F, 0.93F, 0.66548629F, 0.51F), PartPose.offsetAndRotation(-2.405F, -1.937F, 0.942F, 0.36251606F, 0F, 2.12224074F));
        PartDefinition p17 = p14.addOrReplaceChild("r6_t1_p_16_fin_r_membrane_1", CubeListBuilder.create()
                .texOffs(29, 0).addBox(-0.73F, -1.60944214F, -0.305F, 1.46F, 3.21888428F, 0.61F), PartPose.offsetAndRotation(-1.596F, -0.298F, 0.428F, 0.34743868F, 0F, 1.7220389F));
        PartDefinition p18 = p14.addOrReplaceChild("r6_t1_p_17_fin_r_ray_tip_1", CubeListBuilder.create()
                .texOffs(56, 4).addBox(-0.465F, -0.40236053F, -0.255F, 0.93F, 0.80472107F, 0.51F), PartPose.offsetAndRotation(-3.466F, -0.583F, 1.113F, 0.34743868F, 0F, 1.7220389F));
        PartDefinition p19 = p14.addOrReplaceChild("r6_t1_p_18_fin_r_membrane_2", CubeListBuilder.create()
                .texOffs(34, 0).addBox(-0.73F, -1.46177974F, -0.305F, 1.46F, 2.92355947F, 0.61F), PartPose.offsetAndRotation(-1.5F, 0.502F, 0.484F, 0.42595973F, 0F, 1.44122334F));
        PartDefinition p20 = p14.addOrReplaceChild("r6_t1_p_19_fin_r_ray_tip_2", CubeListBuilder.create()
                .texOffs(59, 4).addBox(-0.465F, -0.36544493F, -0.255F, 0.93F, 0.73088987F, 0.51F), PartPose.offsetAndRotation(-3.15F, 0.717F, 1.239F, 0.42595973F, 0F, 1.44122334F));
        PartDefinition p21 = p14.addOrReplaceChild("r6_t1_p_20_fin_r_membrane_3", CubeListBuilder.create()
                .texOffs(39, 0).addBox(-0.73F, -1.20437868F, -0.305F, 1.46F, 2.40875736F, 0.61F), PartPose.offsetAndRotation(-1.136F, 1.194F, 0.564F, 0.60398591F, 0F, 1.08368732F));
        PartDefinition p22 = p14.addOrReplaceChild("r6_t1_p_21_fin_r_ray_tip_3", CubeListBuilder.create()
                .texOffs(13, 4).addBox(-0.465F, -0.30109467F, -0.255F, 0.93F, 0.60218934F, 0.51F), PartPose.offsetAndRotation(-2.231F, 1.774F, 1.419F, 0.60398591F, 0F, 1.08368732F));
        PartDefinition p27 = root.addOrReplaceChild("r6_t1_body", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition p28 = p27.addOrReplaceChild("r6_t1_p_26_gill_collar_l_shell_panel", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-1.195F, -0.63F, -0.505F, 2.39F, 1.26F, 1.01F), PartPose.offsetAndRotation(1.61F, 1.14F, -2.71F, 0F, 0F, -0.31415927F));
        PartDefinition p29 = p27.addOrReplaceChild("r6_t1_p_27_gill_collar_l_nacre_cut", CubeListBuilder.create()
                .texOffs(54, 2).addBox(-0.95F, -0.475F, -0.205F, 1.9F, 0.95F, 0.41F), PartPose.offsetAndRotation(1.66F, 1.24F, -3.3F, 0F, 0F, -0.31415927F));
        PartDefinition p30 = p27.addOrReplaceChild("r6_t1_p_28_gill_collar_r_shell_panel", CubeListBuilder.create()
                .texOffs(7, 0).addBox(-1.195F, -0.63F, -0.505F, 2.39F, 1.26F, 1.01F), PartPose.offsetAndRotation(-1.61F, 1.14F, -2.71F, 0F, 0F, 0.31415927F));
        PartDefinition p31 = p27.addOrReplaceChild("r6_t1_p_29_gill_collar_r_nacre_cut", CubeListBuilder.create()
                .texOffs(59, 2).addBox(-0.95F, -0.475F, -0.205F, 1.9F, 0.95F, 0.41F), PartPose.offsetAndRotation(-1.66F, 1.24F, -3.3F, 0F, 0F, 0.31415927F));
        PartDefinition p32 = p27.addOrReplaceChild("r6_t1_p_30_gill_collar_center_shell", CubeListBuilder.create()
                .texOffs(10, 5).addBox(-0.52F, -0.5F, -0.145F, 1.04F, 1F, 0.29F), PartPose.offsetAndRotation(0F, 1.77F, -3.63F, 0F, 0F, 0.78539816F));
        return LayerDefinition.create(mesh,64,64);
    }
}
