package solrpg.client.model.race;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

// Mojang mappings, Minecraft Java 1.21.1; geometry only.
// Bake once; render HEAD and BODY beneath their corresponding posed player anchors.
public final class R6T2Layer {
    public static final String HEAD = "r6_t2_head";
    public static final String BODY = "r6_t2_body";
    private R6T2Layer() {}

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition p0 = root.addOrReplaceChild("r6_t2_head", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition a1 = p0.addOrReplaceChild("anim_ear_l", CubeListBuilder.create(), PartPose.offset(4.61F, -4.17F, 0.88F));
        PartDefinition p1 = a1.addOrReplaceChild("r6_t2_ear_fin_l", CubeListBuilder.create()
                .texOffs(5, 9).addBox(-0.485F, -0.77F, -0.65F, 1.17F, 1.76F, 1.2F), PartPose.ZERO);
        PartDefinition p2 = p1.addOrReplaceChild("r6_t2_p_1_fin_l_membrane_0", CubeListBuilder.create()
                .texOffs(0, 15).addBox(-0.845F, -1.73340258F, -0.305F, 1.69F, 3.46680517F, 0.61F), PartPose.offsetAndRotation(1.37792F, -1.36952F, 0.47296F, 0.3491281F, 0F, -2.15585656F));
        PartDefinition p3 = p1.addOrReplaceChild("r6_t2_p_2_fin_l_ray_tip_0", CubeListBuilder.create()
                .texOffs(5, 19).addBox(-0.565F, -0.43335065F, -0.255F, 1.13F, 0.86670129F, 0.51F), PartPose.offsetAndRotation(3.07532F, -2.49392F, 1.21416F, 0.3491281F, 0F, -2.15585656F));
        PartDefinition p4 = p1.addOrReplaceChild("r6_t2_p_3_fin_l_membrane_1", CubeListBuilder.create()
                .texOffs(0, 20).addBox(-0.845F, -2.06863391F, -0.305F, 1.69F, 4.13726782F, 0.61F), PartPose.offsetAndRotation(2.02496F, -0.382F, 0.57024F, 0.34019347F, 0F, -1.73148027F));
        PartDefinition p5 = p1.addOrReplaceChild("r6_t2_p_4_fin_l_ray_tip_1", CubeListBuilder.create()
                .texOffs(5, 21).addBox(-0.565F, -0.51715848F, -0.255F, 1.13F, 1.03431696F, 0.51F), PartPose.offsetAndRotation(4.43116F, -0.772F, 1.43304F, 0.34019347F, 0F, -1.73148027F));
        PartDefinition p6 = p1.addOrReplaceChild("r6_t2_p_5_fin_l_membrane_2", CubeListBuilder.create()
                .texOffs(0, 25).addBox(-0.845F, -1.88676967F, -0.305F, 1.69F, 3.77353933F, 0.61F), PartPose.offsetAndRotation(1.88864F, 0.5748F, 0.64192F, 0.41569132F, 0F, -1.42849289F));
        PartDefinition p7 = p1.addOrReplaceChild("r6_t2_p_6_fin_l_ray_tip_2", CubeListBuilder.create()
                .texOffs(5, 23).addBox(-0.565F, -0.47169242F, -0.255F, 1.13F, 0.94338483F, 0.51F), PartPose.offsetAndRotation(4.02444F, 0.8808F, 1.59432F, 0.41569132F, 0F, -1.42849289F));
        PartDefinition p8 = p1.addOrReplaceChild("r6_t2_p_7_fin_l_membrane_3", CubeListBuilder.create()
                .texOffs(0, 45).addBox(-0.845F, -1.58364771F, -0.305F, 1.69F, 3.16729542F, 0.61F), PartPose.offsetAndRotation(1.40928F, 1.39336F, 0.74432F, 0.57731725F, 0F, -1.04731314F));
        PartDefinition p9 = p1.addOrReplaceChild("r6_t2_p_8_fin_l_ray_tip_3", CubeListBuilder.create()
                .texOffs(5, 25).addBox(-0.565F, -0.39591193F, -0.255F, 1.13F, 0.79182386F, 0.51F), PartPose.offsetAndRotation(2.84588F, 2.22256F, 1.82472F, 0.57731725F, 0F, -1.04731314F));
        PartDefinition p10 = p1.addOrReplaceChild("r6_t2_p_9_fin_l_bio_rib", CubeListBuilder.create()
                .texOffs(5, 37).addBox(-0.115F, -1.11123805F, -0.11F, 0.23F, 2.2224761F, 0.22F), PartPose.offsetAndRotation(1.295F, -0.88F, 0.015F, 0.35379518F, 0F, -2.00655417F));
        PartDefinition a2 = p0.addOrReplaceChild("anim_ear_r", CubeListBuilder.create(), PartPose.offset(-4.61F, -4.17F, 0.88F));
        PartDefinition p11 = a2.addOrReplaceChild("r6_t2_ear_fin_r", CubeListBuilder.create()
                .texOffs(0, 53).addBox(-0.685F, -0.77F, -0.65F, 1.17F, 1.76F, 1.2F), PartPose.ZERO);
        PartDefinition p12 = p11.addOrReplaceChild("r6_t2_p_11_fin_r_membrane_0", CubeListBuilder.create()
                .texOffs(0, 30).addBox(-0.845F, -1.73340258F, -0.305F, 1.69F, 3.46680517F, 0.61F), PartPose.offsetAndRotation(-1.37792F, -1.36952F, 0.47296F, 0.3491281F, 0F, 2.15585656F));
        PartDefinition p13 = p11.addOrReplaceChild("r6_t2_p_12_fin_r_ray_tip_0", CubeListBuilder.create()
                .texOffs(5, 27).addBox(-0.565F, -0.43335065F, -0.255F, 1.13F, 0.86670129F, 0.51F), PartPose.offsetAndRotation(-3.07532F, -2.49392F, 1.21416F, 0.3491281F, 0F, 2.15585656F));
        PartDefinition p14 = p11.addOrReplaceChild("r6_t2_p_13_fin_r_membrane_1", CubeListBuilder.create()
                .texOffs(0, 35).addBox(-0.845F, -2.06863391F, -0.305F, 1.69F, 4.13726782F, 0.61F), PartPose.offsetAndRotation(-2.02496F, -0.382F, 0.57024F, 0.34019347F, 0F, 1.73148027F));
        PartDefinition p15 = p11.addOrReplaceChild("r6_t2_p_14_fin_r_ray_tip_1", CubeListBuilder.create()
                .texOffs(5, 29).addBox(-0.565F, -0.51715848F, -0.255F, 1.13F, 1.03431696F, 0.51F), PartPose.offsetAndRotation(-4.43116F, -0.772F, 1.43304F, 0.34019347F, 0F, 1.73148027F));
        PartDefinition p16 = p11.addOrReplaceChild("r6_t2_p_15_fin_r_membrane_2", CubeListBuilder.create()
                .texOffs(0, 40).addBox(-0.845F, -1.88676967F, -0.305F, 1.69F, 3.77353933F, 0.61F), PartPose.offsetAndRotation(-1.88864F, 0.5748F, 0.64192F, 0.41569132F, 0F, 1.42849289F));
        PartDefinition p17 = p11.addOrReplaceChild("r6_t2_p_16_fin_r_ray_tip_2", CubeListBuilder.create()
                .texOffs(5, 31).addBox(-0.565F, -0.47169242F, -0.255F, 1.13F, 0.94338483F, 0.51F), PartPose.offsetAndRotation(-4.02444F, 0.8808F, 1.59432F, 0.41569132F, 0F, 1.42849289F));
        PartDefinition p18 = p11.addOrReplaceChild("r6_t2_p_17_fin_r_membrane_3", CubeListBuilder.create()
                .texOffs(0, 49).addBox(-0.845F, -1.58364771F, -0.305F, 1.69F, 3.16729542F, 0.61F), PartPose.offsetAndRotation(-1.40928F, 1.39336F, 0.74432F, 0.57731725F, 0F, 1.04731314F));
        PartDefinition p19 = p11.addOrReplaceChild("r6_t2_p_18_fin_r_ray_tip_3", CubeListBuilder.create()
                .texOffs(5, 33).addBox(-0.565F, -0.39591193F, -0.255F, 1.13F, 0.79182386F, 0.51F), PartPose.offsetAndRotation(-2.84588F, 2.22256F, 1.82472F, 0.57731725F, 0F, 1.04731314F));
        PartDefinition p20 = p11.addOrReplaceChild("r6_t2_p_19_fin_r_bio_rib", CubeListBuilder.create()
                .texOffs(5, 40).addBox(-0.115F, -1.11123805F, -0.11F, 0.23F, 2.2224761F, 0.22F), PartPose.offsetAndRotation(-1.295F, -0.88F, 0.015F, 0.35379518F, 0F, 2.00655417F));
        PartDefinition p21 = root.addOrReplaceChild("r6_t2_body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-0.51F, 0.36F, 2.105F, 1.02F, 10.2F, 1.03F), PartPose.ZERO);
        PartDefinition p22 = p21.addOrReplaceChild("r6_t2_p_20_gill_collar_l_shell_panel", CubeListBuilder.create()
                .texOffs(0, 12).addBox(-1.635F, -0.96F, -0.505F, 3.27F, 1.92F, 1.01F), PartPose.offsetAndRotation(1.61F, 1.56F, -2.71F, 0F, 0F, -0.31415927F));
        PartDefinition p23 = p21.addOrReplaceChild("r6_t2_p_21_gill_collar_l_nacre_cut", CubeListBuilder.create()
                .texOffs(5, 3).addBox(-1.39F, -0.805F, -0.205F, 2.78F, 1.61F, 0.41F), PartPose.offsetAndRotation(1.66F, 1.66F, -3.3F, 0F, 0F, -0.31415927F));
        PartDefinition p24 = p21.addOrReplaceChild("r6_t2_p_22_gill_collar_l_pearl_rivet", CubeListBuilder.create()
                .texOffs(5, 47).addBox(-0.305F, -0.29F, -0.17F, 0.61F, 0.58F, 0.34F), PartPose.offsetAndRotation(2.47F, 1.41F, -3.61F, 0F, 0F, 0.78539816F));
        PartDefinition p25 = p21.addOrReplaceChild("r6_t2_p_23_gill_collar_r_shell_panel", CubeListBuilder.create()
                .texOffs(5, 0).addBox(-1.635F, -0.96F, -0.505F, 3.27F, 1.92F, 1.01F), PartPose.offsetAndRotation(-1.61F, 1.56F, -2.71F, 0F, 0F, 0.31415927F));
        PartDefinition p26 = p21.addOrReplaceChild("r6_t2_p_24_gill_collar_r_nacre_cut", CubeListBuilder.create()
                .texOffs(5, 6).addBox(-1.39F, -0.805F, -0.205F, 2.78F, 1.61F, 0.41F), PartPose.offsetAndRotation(-1.66F, 1.66F, -3.3F, 0F, 0F, 0.31415927F));
        PartDefinition p27 = p21.addOrReplaceChild("r6_t2_p_25_gill_collar_r_pearl_rivet", CubeListBuilder.create()
                .texOffs(5, 48).addBox(-0.305F, -0.29F, -0.17F, 0.61F, 0.58F, 0.34F), PartPose.offsetAndRotation(-2.47F, 1.41F, -3.61F, 0F, 0F, 0.78539816F));
        PartDefinition p28 = p21.addOrReplaceChild("r6_t2_p_26_gill_collar_center_shell", CubeListBuilder.create()
                .texOffs(5, 35).addBox(-0.52F, -0.5F, -0.145F, 1.04F, 1F, 0.29F), PartPose.offsetAndRotation(0F, 1.77F, -3.63F, 0F, 0F, 0.78539816F));
        PartDefinition a3 = p21.addOrReplaceChild("anim_fin_back", CubeListBuilder.create(), PartPose.offset(0F, 5.12F, 2.98F));
        PartDefinition p29 = a3.addOrReplaceChild("r6_t2_p_28_dorsal_web_0", CubeListBuilder.create()
                .texOffs(0, 56).addBox(-0.52F, -1.55949511F, -0.43F, 1.04F, 3.11899022F, 0.86F), PartPose.offsetAndRotation(0F, -3.43F, 1.085F, 0.80580349F, 0F, -3.14159265F));
        PartDefinition p30 = a3.addOrReplaceChild("r6_t2_p_29_dorsal_tip_0", CubeListBuilder.create()
                .texOffs(5, 43).addBox(-0.25F, -0.28861739F, -0.225F, 0.5F, 0.57723479F, 0.45F), PartPose.offsetAndRotation(0F, -4.79F, 2.28F, 0.24497866F, 0F, -3.14159265F));
        PartDefinition p31 = a3.addOrReplaceChild("r6_t2_p_30_dorsal_web_1", CubeListBuilder.create()
                .texOffs(0, 60).addBox(-0.52F, -1.45835524F, -0.43F, 1.04F, 2.91671048F, 0.86F), PartPose.offsetAndRotation(0F, -1.13F, 0.94F, 0.73689255F, 0F, -3.14159265F));
        PartDefinition p32 = a3.addOrReplaceChild("r6_t2_p_31_dorsal_tip_1", CubeListBuilder.create()
                .texOffs(6, 37).addBox(-0.25F, -0.28861739F, -0.225F, 0.5F, 0.57723479F, 0.45F), PartPose.offsetAndRotation(0F, -2.49F, 1.99F, 0.24497866F, 0F, -3.14159265F));
        PartDefinition p33 = a3.addOrReplaceChild("r6_t2_p_32_dorsal_web_2", CubeListBuilder.create()
                .texOffs(4, 56).addBox(-0.52F, -1.34700594F, -0.43F, 1.04F, 2.69401188F, 0.86F), PartPose.offsetAndRotation(0F, 1.06F, 0.765F, 0.64053156F, 0F, -3.14159265F));
        PartDefinition p34 = a3.addOrReplaceChild("r6_t2_p_33_dorsal_tip_2", CubeListBuilder.create()
                .texOffs(6, 39).addBox(-0.25F, -0.28861739F, -0.225F, 0.5F, 0.57723479F, 0.45F), PartPose.offsetAndRotation(0F, -0.3F, 1.64F, 0.24497866F, 0F, -3.14159265F));
        PartDefinition p35 = a3.addOrReplaceChild("r6_t2_p_34_dorsal_web_3", CubeListBuilder.create()
                .texOffs(4, 60).addBox(-0.52F, -1.24036285F, -0.43F, 1.04F, 2.4807257F, 0.86F), PartPose.offsetAndRotation(0F, 3.18F, 0.57F, 0.51414616F, 0F, -3.14159265F));
        PartDefinition p36 = a3.addOrReplaceChild("r6_t2_p_35_dorsal_tip_3", CubeListBuilder.create()
                .texOffs(6, 41).addBox(-0.25F, -0.28861739F, -0.225F, 0.5F, 0.57723479F, 0.45F), PartPose.offsetAndRotation(0F, 1.82F, 1.25F, 0.24497866F, 0F, -3.14159265F));
        PartDefinition p37 = a3.addOrReplaceChild("r6_t2_p_36_dorsal_web_4", CubeListBuilder.create()
                .texOffs(5, 15).addBox(-0.52F, -1.16061406F, -0.43F, 1.04F, 2.32122812F, 0.86F), PartPose.offsetAndRotation(0F, 4.87F, 0.385F, 0.37490644F, 0F, -3.14159265F));
        PartDefinition p38 = a3.addOrReplaceChild("r6_t2_p_37_dorsal_tip_4", CubeListBuilder.create()
                .texOffs(5, 45).addBox(-0.25F, -0.28861739F, -0.225F, 0.5F, 0.57723479F, 0.45F), PartPose.offsetAndRotation(0F, 3.51F, 0.88F, 0.24497866F, 0F, -3.14159265F));
        return LayerDefinition.create(mesh,64,64);
    }
}
