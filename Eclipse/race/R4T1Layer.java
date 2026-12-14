package solrpg.client.model.race;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

// Mojang mappings, Minecraft Java 1.21.1; geometry only.
// Bake once; render HEAD and BODY beneath their corresponding posed player anchors.
public final class R4T1Layer {
    public static final String HEAD = "r4_t1_head";
    public static final String BODY = "r4_t1_body";
    private R4T1Layer() {}

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("r4_t1_head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.36F, -5.475F, -4.84F, 6.72F, 1.21F, 0.76F)
                .texOffs(15, 0).addBox(-3.12F, -5.175F, -5.16F, 6.24F, 0.67F, 0.42F)
                .texOffs(41, 0).addBox(-2.785F, -4.835F, -5.315F, 5.57F, 0.27F, 0.19F)
                .texOffs(29, 0).addBox(-2.415F, -6.455F, -4.755F, 4.83F, 0.79F, 0.69F)
                .texOffs(53, 0).addBox(-1.85F, -6.25F, -4.99F, 3.7F, 0.28F, 0.26F), PartPose.ZERO);
        PartDefinition p1 = p0.addOrReplaceChild("r4_t1_p_3_frost_visor_l_bevel", CubeListBuilder.create()
                .texOffs(41, 1).addBox(-0.625F, -0.515F, -0.395F, 1.25F, 1.03F, 0.79F), PartPose.offsetAndRotation(3.09F, -3.78F, -4.5F, 0F, 0F, 0.34906585F));
        PartDefinition p2 = p0.addOrReplaceChild("r4_t1_p_4_frost_visor_l_cheek_panel", CubeListBuilder.create()
                .texOffs(61, 0).addBox(-0.46F, -0.295F, -0.215F, 0.92F, 0.59F, 0.43F), PartPose.offsetAndRotation(3.13F, -3.86F, -5.03F, 0F, 0F, 0.34906585F));
        PartDefinition p3 = p0.addOrReplaceChild("r4_t1_p_5_frost_visor_r_bevel", CubeListBuilder.create()
                .texOffs(46, 1).addBox(-0.625F, -0.515F, -0.395F, 1.25F, 1.03F, 0.79F), PartPose.offsetAndRotation(-3.09F, -3.78F, -4.5F, 0F, 0F, -0.34906585F));
        PartDefinition p4 = p0.addOrReplaceChild("r4_t1_p_6_frost_visor_r_cheek_panel", CubeListBuilder.create()
                .texOffs(51, 1).addBox(-0.46F, -0.295F, -0.215F, 0.92F, 0.59F, 0.43F), PartPose.offsetAndRotation(-3.13F, -3.86F, -5.03F, 0F, 0F, -0.34906585F));
        PartDefinition p5 = root.addOrReplaceChild("r4_t1_body", CubeListBuilder.create(), PartPose.ZERO);
        return LayerDefinition.create(mesh,64,64);
    }
}
