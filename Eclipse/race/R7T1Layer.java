package solrpg.client.model.race;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

// Mojang mappings, Minecraft Java 1.21.1; geometry only.
// Bake once; render HEAD and BODY beneath their corresponding posed player anchors.
public final class R7T1Layer {
    public static final String HEAD = "r7_t1_head";
    public static final String BODY = "r7_t1_body";
    private R7T1Layer() {}

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("r7_t1_head", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition a1 = p0.addOrReplaceChild("anim_ear_l", CubeListBuilder.create(), PartPose.offset(4.03F, -4.389999998F, -1.470000003F));
        PartDefinition p5 = a1.addOrReplaceChild("r7_t1_p_4_ear_leaf_left_1", CubeListBuilder.create()
                .texOffs(13, 2).addBox(-0.79F, -0.72973908F, -0.405F, 1.58F, 1.45947817F, 0.81F), PartPose.offsetAndRotation(1.13861115F, -0.1353600016F, 0.326148133F, 0.46333952F, 0F, -1.77966497F));
        PartDefinition p6 = a1.addOrReplaceChild("r7_t1_p_5_ear_leaf_left_2", CubeListBuilder.create()
                .texOffs(0, 3).addBox(-0.55F, -0.86764491F, -0.335F, 1.1F, 1.73528982F, 0.67F), PartPose.offsetAndRotation(2.51883524F, -0.5143680016F, 1.031048943F, 0.4517377F, 0F, -1.88822485F));
        PartDefinition p7 = a1.addOrReplaceChild("r7_t1_p_6_ear_leaf_left_3", CubeListBuilder.create()
                .texOffs(4, 5).addBox(-0.28F, -0.81936872F, -0.17F, 0.56F, 1.63873745F, 0.34F), PartPose.offsetAndRotation(3.94026004F, -1.055808002F, 1.756991563F, 0.43755777F, 0F, -1.98366882F));
        PartDefinition p8 = a1.addOrReplaceChild("r7_t1_p_7_ear_rose_cartilage_left", CubeListBuilder.create()
                .texOffs(8, 3).addBox(-0.23F, -1.22602542F, -0.11F, 0.46F, 2.45205083F, 0.22F), PartPose.offsetAndRotation(2.06562733F, -0.4075440016F, 0.474588973F, 0.49374401F, 0F, -1.8750245F));
        PartDefinition a2 = p0.addOrReplaceChild("anim_ear_r", CubeListBuilder.create(), PartPose.offset(-4.03F, -4.389999998F, -1.470000003F));
        PartDefinition p1 = a2.addOrReplaceChild("r7_t1_p_0_ear_leaf_right_1", CubeListBuilder.create()
                .texOffs(25, 0).addBox(-0.79F, -0.72973908F, -0.405F, 1.58F, 1.45947817F, 0.81F), PartPose.offsetAndRotation(-1.13861115F, -0.1353600016F, 0.326148133F, 0.46333952F, 0F, 1.77966497F));
        PartDefinition p2 = a2.addOrReplaceChild("r7_t1_p_1_ear_leaf_right_2", CubeListBuilder.create()
                .texOffs(18, 2).addBox(-0.55F, -0.86764491F, -0.335F, 1.1F, 1.73528982F, 0.67F), PartPose.offsetAndRotation(-2.51883524F, -0.5143680016F, 1.031048943F, 0.4517377F, 0F, 1.88822485F));
        PartDefinition p3 = a2.addOrReplaceChild("r7_t1_p_2_ear_leaf_right_3", CubeListBuilder.create()
                .texOffs(10, 3).addBox(-0.28F, -0.81936872F, -0.17F, 0.56F, 1.63873745F, 0.34F), PartPose.offsetAndRotation(-3.94026004F, -1.055808002F, 1.756991563F, 0.43755777F, 0F, 1.98366882F));
        PartDefinition p4 = a2.addOrReplaceChild("r7_t1_p_3_ear_rose_cartilage_right", CubeListBuilder.create()
                .texOffs(22, 2).addBox(-0.23F, -1.22602542F, -0.11F, 0.46F, 2.45205083F, 0.22F), PartPose.offsetAndRotation(-2.06562733F, -0.4075440016F, 0.474588973F, 0.49374401F, 0F, 1.8750245F));
        PartDefinition p9 = root.addOrReplaceChild("r7_t1_body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-2.74F, 1.53F, -2.67F, 5.48F, 1.62F, 0.54F), PartPose.ZERO);
        PartDefinition p10 = p9.addOrReplaceChild("r7_t1_p_9_leaf_mantle_clasp", CubeListBuilder.create()
                .texOffs(4, 3).addBox(-0.64F, -0.66F, -0.24F, 1.28F, 1.32F, 0.48F), PartPose.offsetAndRotation(0F, 2.38F, -2.91F, 0F, 0F, 0.78539816F));
        PartDefinition p11 = p9.addOrReplaceChild("r7_t1_p_10_leaf_mantle_leaf", CubeListBuilder.create()
                .texOffs(6, 5).addBox(-0.275F, -0.37F, -0.1F, 0.55F, 0.74F, 0.2F), PartPose.offsetAndRotation(0F, 2.38F, -3.24F, 0F, 0F, 0.78539816F));
        PartDefinition p12 = p9.addOrReplaceChild("r7_t1_p_11_leaf_mantle_collared_right", CubeListBuilder.create()
                .texOffs(13, 0).addBox(-1.205F, -0.235F, -0.295F, 2.41F, 0.47F, 0.59F), PartPose.offsetAndRotation(-2.25F, 1.41F, -2.52F, 0F, 0F, -0.45378561F));
        PartDefinition p13 = p9.addOrReplaceChild("r7_t1_p_12_leaf_mantle_collared_left", CubeListBuilder.create()
                .texOffs(19, 0).addBox(-1.205F, -0.235F, -0.295F, 2.41F, 0.47F, 0.59F), PartPose.offsetAndRotation(2.25F, 1.41F, -2.52F, 0F, 0F, 0.45378561F));
        return LayerDefinition.create(mesh,64,64);
    }
}
