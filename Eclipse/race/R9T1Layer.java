package solrpg.client.model.race;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

// Mojang mappings, Minecraft Java 1.21.1; geometry only.
// Bake once; render HEAD and BODY beneath their corresponding posed player anchors.
public final class R9T1Layer {
    public static final String HEAD = "r9_t1_head";
    public static final String BODY = "r9_t1_body";
    private R9T1Layer() {}

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("r9_t1_head", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition p1 = p0.addOrReplaceChild("r9_t1_p_0_horn_dragon_brass_right_1", CubeListBuilder.create()
                .texOffs(47, 0).addBox(-0.675F, -0.92524321F, -0.56F, 1.35F, 1.85048642F, 1.12F), PartPose.offsetAndRotation(-3.255F, -9.085F, -3.955F, 1.0130037F, 0F, 2.26945615F));
        PartDefinition p2 = p0.addOrReplaceChild("r9_t1_p_1_horn_dragon_brass_right_2", CubeListBuilder.create()
                .texOffs(44, 2).addBox(-0.385F, -1.00097453F, -0.315F, 0.77F, 2.00194905F, 0.63F), PartPose.offsetAndRotation(-4.095F, -9.91F, -2.445F, 0.81001013F, 0F, 2.40231561F));
        PartDefinition p3 = p0.addOrReplaceChild("r9_t1_p_2_horn_basalt_mount_right", CubeListBuilder.create()
                .texOffs(35, 0).addBox(-0.645F, -0.235F, -0.64F, 1.29F, 0.47F, 1.28F), PartPose.offsetAndRotation(-3.63F, -9.4F, -3.17F, 0.41887902F, -0.52359878F, 0.31415927F));
        PartDefinition p4 = p0.addOrReplaceChild("r9_t1_p_3_horn_dragon_brass_left_1", CubeListBuilder.create()
                .texOffs(35, 2).addBox(-0.675F, -0.92524321F, -0.56F, 1.35F, 1.85048642F, 1.12F), PartPose.offsetAndRotation(3.255F, -9.085F, -3.955F, 1.0130037F, 0F, -2.26945615F));
        PartDefinition p5 = p0.addOrReplaceChild("r9_t1_p_4_horn_dragon_brass_left_2", CubeListBuilder.create()
                .texOffs(52, 2).addBox(-0.385F, -1.00097453F, -0.315F, 0.77F, 2.00194905F, 0.63F), PartPose.offsetAndRotation(4.095F, -9.91F, -2.445F, 0.81001013F, 0F, -2.40231561F));
        PartDefinition p6 = p0.addOrReplaceChild("r9_t1_p_5_horn_basalt_mount_left", CubeListBuilder.create()
                .texOffs(41, 0).addBox(-0.645F, -0.235F, -0.64F, 1.29F, 0.47F, 1.28F), PartPose.offsetAndRotation(3.63F, -9.4F, -3.17F, 0.41887902F, 0.52359878F, -0.31415927F));
        PartDefinition p7 = root.addOrReplaceChild("r9_t1_body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-2.9F, 1.715F, -2.74F, 5.8F, 4.39F, 0.62F)
                .texOffs(21, 0).addBox(-1.68F, 2.765F, -3.14F, 3.36F, 3.03F, 0.5F), PartPose.ZERO);
        PartDefinition p8 = p7.addOrReplaceChild("r9_t1_p_8_dragon_plastron_crest", CubeListBuilder.create()
                .texOffs(52, 0).addBox(-0.665F, -0.665F, -0.195F, 1.33F, 1.33F, 0.39F), PartPose.offsetAndRotation(0F, 3.48F, -3.23F, 0F, 0F, 0.78539816F));
        PartDefinition p9 = p7.addOrReplaceChild("r9_t1_p_9_dragon_plastron_gilded_scale_right", CubeListBuilder.create()
                .texOffs(56, 0).addBox(-0.765F, -0.535F, -0.195F, 1.53F, 1.07F, 0.39F), PartPose.offsetAndRotation(-2.14F, 2.53F, -2.92F, 0F, 0F, -0.52359878F));
        PartDefinition p10 = p7.addOrReplaceChild("r9_t1_p_10_dragon_plastron_gilded_scale_left", CubeListBuilder.create()
                .texOffs(60, 0).addBox(-0.765F, -0.535F, -0.195F, 1.53F, 1.07F, 0.39F), PartPose.offsetAndRotation(2.14F, 2.53F, -2.92F, 0F, 0F, 0.52359878F));
        PartDefinition p11 = p7.addOrReplaceChild("r9_t1_tail", CubeListBuilder.create(), PartPose.offset(0F, 8.95F, 2.95F));
        PartDefinition a1 = p11.addOrReplaceChild("anim_tail_0", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition p12 = a1.addOrReplaceChild("r9_t1_p_11_tail_dragon_scale_0", CubeListBuilder.create()
                .texOffs(13, 0).addBox(-1.025F, -1.25252744F, -0.8815F, 2.05F, 2.50505489F, 1.763F), PartPose.offsetAndRotation(0F, 0.46F, 1.165F, 1.19473766F, 0F, 0F));
        PartDefinition p13 = a1.addOrReplaceChild("r9_t1_p_12_tail_spike_0", CubeListBuilder.create()
                .texOffs(47, 3).addBox(-0.23F, -0.61268268F, -0.2F, 0.46F, 1.22536535F, 0.4F), PartPose.offsetAndRotation(0.025F, -0.53975F, 1.6145F, 0.60803798F, 0F, -3.09185769F));
        PartDefinition a2 = a1.addOrReplaceChild("anim_tail_1", CubeListBuilder.create(), PartPose.offset(0F, 0.9200000009F, 2.330000002F));
        PartDefinition p14 = a2.addOrReplaceChild("r9_t1_p_13_tail_dragon_scale_1", CubeListBuilder.create()
                .texOffs(29, 0).addBox(-0.785F, -1.11969862F, -0.6751F, 1.57F, 2.23939724F, 1.3502F), PartPose.offsetAndRotation(0.2099999987F, 0.1799999991F, 1.084999998F, 1.32119408F, 0F, -0.86217005F));
        PartDefinition p15 = a2.addOrReplaceChild("r9_t1_p_14_tail_spike_1", CubeListBuilder.create()
                .texOffs(49, 3).addBox(-0.23F, -0.52065403F, -0.2F, 0.46F, 1.04130807F, 0.4F), PartPose.offsetAndRotation(0.2979999987F, -0.6373500009F, 1.510499998F, 0.73721872F, 0F, -3.07668979F));
        PartDefinition a3 = a2.addOrReplaceChild("anim_tail_2", CubeListBuilder.create(), PartPose.offset(0.4199999984F, 0.3599999985F, 2.169999999F));
        PartDefinition p16 = a3.addOrReplaceChild("r9_t1_p_15_tail_dragon_scale_2", CubeListBuilder.create()
                .texOffs(40, 2).addBox(-0.51F, -1.37976447F, -0.4386F, 1.02F, 2.75952895F, 0.8772F), PartPose.offsetAndRotation(0.4500000003F, -0.2749999994F, 1.274999999F, 1.17859724F, 0F, -2.11934573F));
        PartDefinition a4 = a3.addOrReplaceChild("anim_tail_3", CubeListBuilder.create(), PartPose.offset(0.5849999999F, -0.6736999987F, 1.4075F));
        PartDefinition p17 = a4.addOrReplaceChild("r9_t1_p_16_tail_spike_2", CubeListBuilder.create()
                .texOffs(55, 2).addBox(-0.23F, -0.43078418F, -0.2F, 0.46F, 0.86156836F, 0.4F), PartPose.offsetAndRotation(0.02500000043F, -0.2499000007F, 0.3499999991F, 0.94837947F, 0F, -3.04188438F));
        return LayerDefinition.create(mesh,64,64);
    }
}
