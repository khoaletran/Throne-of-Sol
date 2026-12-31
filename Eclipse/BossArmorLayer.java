package sol;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import sol.magic.SolBlockModel;

/**
 * Renders Bò Sữa's 3D sculpted armor SolBlockModels (war_boar, ember_guard, dawnless, worldroot_guard)
 * on top of vanilla and Epic Fight player models so they never appear flat.
 */
public class BossArmorLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    // Bone order in every equipment/armor/<set>/<steve|alex>_<slot>.json:
    // 1: bipedHead, 2: bipedBody, 3: bipedRightArm, 4: bipedLeftArm, 5: bipedRightLeg, 6: bipedLeftLeg
    static final float[][] PIVOTS = {
        {0f, 0f, 0f},        // 0 root (unused)
        {0f, 1.5f, 0f},      // 1 head
        {0f, 1.5f, 0f},      // 2 body
        {-0.3125f, 1.375f, 0f},// 3 rightArm
        {0.3125f, 1.375f, 0f}, // 4 leftArm
        {-0.125f, 0.75f, 0f},// 5 rightLeg
        {0.125f, 0.75f, 0f}  // 6 leftLeg
    };

    private static final EquipmentSlot[] SLOTS = {
        EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };
    private static final String[] SLOT_NAMES = {"helmet", "chestplate", "leggings", "boots"};

    public BossArmorLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
        super(parent);
    }

    static String modelPath(AbstractClientPlayer player, int slotIdx) {
        ItemStack stack = player.getItemBySlot(SLOTS[slotIdx]);
        String setId = SolItems.bossArmorSet(stack);
        if (setId == null) return null;
        String rig = player.getSkin().model() == PlayerSkin.Model.SLIM ? "alex" : "steve";
        return "equipment/armor/" + setId + "/" + rig + "_" + SLOT_NAMES[slotIdx];
    }

    @Override
    public void render(PoseStack ps, MultiBufferSource buf, int light, AbstractClientPlayer player,
                       float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        if (player == null || player.isInvisible()) return;
        PlayerModel<AbstractClientPlayer> model = getParentModel();
        ModelPart[] parts = {null, model.head, model.body, model.rightArm, model.leftArm, model.rightLeg, model.leftLeg};
        for (int s = 0; s < SLOTS.length; s++) {
            String path = modelPath(player, s);
            if (path == null) continue;
            for (int bone = 1; bone <= 6; bone++) {
                ModelPart part = parts[bone];
                if (part == null) continue;
                ps.pushPose();
                part.translateAndRotate(ps);
                ps.scale(1f, -1f, -1f);
                ps.translate(-PIVOTS[bone][0], -PIVOTS[bone][1], -PIVOTS[bone][2]);
                SolBlockModel.renderArmorBone(path, bone, ps, buf, light);
                ps.popPose();
            }
        }
    }
}
