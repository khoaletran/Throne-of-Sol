package solrpg.client.model.race;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

// Mojang mappings, Minecraft Java 1.21.1; geometry only.
// Bake once; render HEAD and BODY beneath their corresponding posed player anchors.
public final class R1T1Layer {
    public static final String HEAD = "r1_t1_head";
    public static final String BODY = "r1_t1_body";
    private R1T1Layer() {}

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("r1_t1_head", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition p1 = p0.addOrReplaceChild("r1_t1_p_0_sun_tabard_forehead_seal", CubeListBuilder.create()
                .texOffs(60, 5).addBox(-0.585F, -0.585F, -0.325F, 1.17F, 1.17F, 0.65F), PartPose.offsetAndRotation(0F, -5.81F, -4.62F, 0F, 0F, 0.78539816F));
        PartDefinition p2 = p0.addOrReplaceChild("r1_t1_p_1_sun_tabard_forehead_cloisonne", CubeListBuilder.create()
                .texOffs(57, 4).addBox(-0.315F, -0.315F, -0.155F, 0.63F, 0.63F, 0.31F), PartPose.offsetAndRotation(0F, -5.81F, -5.06F, 0F, 0F, 0.78539816F));
        PartDefinition p3 = root.addOrReplaceChild("r1_t1_body", CubeListBuilder.create()
                .texOffs(37, 0).addBox(-0.58F, 1.01F, -3.095F, 3.42F, 2.96F, 0.91F)
                .texOffs(0, 0).addBox(4.21F, -1.43F, -1.585F, 3.68F, 1.34F, 3.55F)
                .texOffs(15, 0).addBox(4.67F, -2.115F, -1.46F, 3.12F, 1.13F, 3.24F)
                .texOffs(46, 0).addBox(4.88F, -1.625F, -2.11F, 2.74F, 0.71F, 0.54F), PartPose.ZERO);
        PartDefinition p4 = p3.addOrReplaceChild("r1_t1_p_3_sun_cloak_bronze_pin", CubeListBuilder.create()
                .texOffs(37, 4).addBox(-0.845F, -0.675F, -0.275F, 1.69F, 1.35F, 0.55F), PartPose.offsetAndRotation(2.5F, 1.39F, -3.22F, 0F, 0F, 0.38397244F));
        PartDefinition p5 = p3.addOrReplaceChild("r1_t1_p_4_sun_cloak_pin_face", CubeListBuilder.create()
                .texOffs(60, 7).addBox(-0.495F, -0.445F, -0.195F, 0.99F, 0.89F, 0.39F), PartPose.offsetAndRotation(2.5F, 1.39F, -3.58F, 0F, 0F, 0.38397244F));
        PartDefinition p6 = p3.addOrReplaceChild("r1_t1_p_5_sun_cloak_cross_chest", CubeListBuilder.create()
                .texOffs(59, 0).addBox(-0.62F, -2.01457812F, -0.415F, 1.24F, 4.02915624F, 0.83F), PartPose.offsetAndRotation(1.92F, 1.93F, -2.745F, 0.00248191F, 0F, 0.95112387F));
        PartDefinition p7 = p3.addOrReplaceChild("r1_t1_p_9_sun_cloak_shoulder_roll", CubeListBuilder.create()
                .texOffs(53, 0).addBox(-0.765F, -1.20585032F, -0.55F, 1.53F, 2.41170064F, 1.1F), PartPose.offsetAndRotation(5.515F, 0.285F, 2.475F, 0.69801734F, 0F, 0.4902757F));
        PartDefinition p8 = p3.addOrReplaceChild("r1_t1_p_10_sun_cloak_shoulder_tuck", CubeListBuilder.create()
                .texOffs(52, 4).addBox(-0.74F, -1.14061387F, -0.49F, 1.48F, 2.28122774F, 0.98F), PartPose.offsetAndRotation(4.02F, 1.35F, 3.32F, 0.0701953F, 0F, 1.34926752F));
        PartDefinition p9 = p3.addOrReplaceChild("r1_t1_scarf", CubeListBuilder.create(), PartPose.offset(2.85F, 1.58F, 3.18F));
        PartDefinition a1 = p9.addOrReplaceChild("anim_cloth_scarf_0", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition p10 = a1.addOrReplaceChild("r1_t1_p_11_sun_cloak_scarf_upper", CubeListBuilder.create()
                .texOffs(28, 0).addBox(-1.505F, -1.72187398F, -0.51F, 3.01F, 3.44374796F, 1.02F), PartPose.offsetAndRotation(-0.635F, 1.57F, 0.295F, 0.16039658F, 0F, 0.40836802F));
        PartDefinition p12 = a1.addOrReplaceChild("r1_t1_p_13_sun_cloak_scarf_selvedge", CubeListBuilder.create()
                .texOffs(57, 5).addBox(-0.38F, -1.71024852F, -0.33F, 0.76F, 3.42049704F, 0.66F), PartPose.offsetAndRotation(0.335F, 1.69F, 0.525F, 0.17335655F, 0F, 0.43178589F));
        PartDefinition a2 = a1.addOrReplaceChild("anim_cloth_scarf_1", CubeListBuilder.create(), PartPose.offset(-1.330000001F, 3.099999999F, 0.5799999939F));
        PartDefinition p11 = a2.addOrReplaceChild("r1_t1_p_12_sun_cloak_scarf_short_tail", CubeListBuilder.create()
                .texOffs(46, 2).addBox(-1.05F, -1.21992828F, -0.42F, 2.1F, 2.43985655F, 0.84F), PartPose.offsetAndRotation(-0.2799999987F, 1.145000001F, 0.2100000061F, 0.1646875F, 0F, 0.21776764F));
        return LayerDefinition.create(mesh,64,64);
    }
}
