package sol;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.EntityType;
import yesman.epicfight.api.client.event.EpicFightClientEventHooks;
import yesman.epicfight.api.client.input.action.EpicFightInputAction;
import yesman.epicfight.api.utils.math.MathUtils;
import yesman.epicfight.api.utils.math.OpenMatrix4f;
import yesman.epicfight.api.utils.math.Vec3f;
import yesman.epicfight.client.renderer.patched.entity.PatchedLivingEntityRenderer;
import yesman.epicfight.client.renderer.patched.layer.PatchedLayer;
import yesman.epicfight.client.world.capabilites.entitypatch.player.AbstractClientPlayerPatch;

/**
 * Client-only bridge to Epic Fight.
 * Split from EpicFightCompat so Dedicated Server never loads client-only classes.
 */
public final class EpicFightClientCompat {
    private static boolean bridgedGuard;

    public static boolean inBattleMode(net.minecraft.world.entity.player.Player p) {
        if (p == null) return false;
        try {
            var patch = yesman.epicfight.world.capabilities.EpicFightCapabilities.getEntityPatch(
                p, yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch.class);
            return patch != null && patch.isEpicFightMode();
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static boolean isGuarding(net.minecraft.world.entity.player.Player p) {
        if (p == null) return false;
        if (p.isBlocking()) return true;
        try {
            var patch = yesman.epicfight.world.capabilities.EpicFightCapabilities.getEntityPatch(
                p, yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch.class);
            if (patch != null && patch.isEpicFightMode()) {
                var guard = patch.getSkill(yesman.epicfight.skill.SkillSlots.GUARD);
                if (guard != null && guard.isActivated()) return true;
            }
        } catch (Throwable ignored) {}
        return false;
    }

    public static int attackAnimKey(net.minecraft.world.entity.player.Player p) {
        if (p == null) return 0;
        try {
            var patch = yesman.epicfight.world.capabilities.EpicFightCapabilities.getEntityPatch(
                p, yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch.class);
            if (patch == null || !patch.isEpicFightMode()) return 0;
            var anim = patch.getAnimator().getPlayerFor(null);
            if (anim != null && anim.getAnimation() != null
                    && anim.getAnimation().get() instanceof yesman.epicfight.api.animation.types.AttackAnimation a) {
                return System.identityHashCode(a);
            }
        } catch (Throwable ignored) {}
        return 0;
    }

    public static boolean isHeavyAttack(net.minecraft.world.entity.player.Player p) {
        if (p == null) return false;
        if (p.isSprinting() || p.fallDistance > 0.35f) return true;
        try {
            var patch = yesman.epicfight.world.capabilities.EpicFightCapabilities.getEntityPatch(
                p, yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch.class);
            if (patch != null && patch.isEpicFightMode()) {
                var anim = patch.getAnimator().getPlayerFor(null);
                if (anim != null && anim.getAnimation() != null
                        && anim.getAnimation().get() instanceof yesman.epicfight.api.animation.types.AttackAnimation a) {
                    String n = a.getClass().getSimpleName();
                    return n.contains("Special") || n.contains("Dash") || n.contains("AirSlash") || n.contains("Heavy");
                }
            }
        } catch (Throwable ignored) {}
        return false;
    }

    public static int katanaState(net.minecraft.world.entity.player.Player p) {
        try {
            var patch = yesman.epicfight.world.capabilities.EpicFightCapabilities.getEntityPatch(
                p, yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch.class);
            if (patch == null || !patch.isEpicFightMode()) return 0;
            int flags = 0;
            var skill = patch.getSkill(yesman.epicfight.skill.SkillSlots.WEAPON_PASSIVE);
            if (skill != null && skill.getDataManager().getDataValueOptional(
                    yesman.epicfight.registry.entries.EpicFightSkillDataKeys.SHEATH).orElse(false)) {
                flags |= 1;
            }
            var anim = patch.getAnimator().getPlayerFor(null);
            if (anim != null && anim.getAnimation() != null
                    && anim.getAnimation().get() instanceof yesman.epicfight.api.animation.types.AttackAnimation) {
                flags |= 2;
            }
            return flags;
        } catch (Throwable ignored) {
            return 0;
        }
    }

    static void installClientScaleHook() {
        EpicFightClientEventHooks.Render.PREPARE_MODEL_TO_RENDER.registerEvent(event -> {
            if (event.getEntityPatch().getOriginal() instanceof AbstractClientPlayer player) {
                float scale = player.getScale();
                if (scale != 1.0F) event.getPoseStack().scale(scale, scale, scale);
            }
        });
    }

    static void registerRaceLayer() {
        try {
            EpicFightClientEventHooks.Registry.MODIFY_PATCHED_ENTITY.registerEvent(ev -> {
                if (ev.get(EntityType.PLAYER) instanceof PatchedLivingEntityRenderer plr) {
                    plr.addPatchedLayerAlways(RaceVisualLayer.class, new EpicFightLayer());
                    plr.addPatchedLayerAlways(BossArmorLayer.class, new EpicFightArmorLayer());
                }
            });
        } catch (Throwable ignored) {}
    }

    static void practiceGuard(Minecraft m) {
        var key = EpicFightInputAction.GUARD.keyMapping();
        boolean held = m.player != null && m.level != null && m.screen == null && m.isWindowActive()
            && (m.options.keyUse.isDown() || org.lwjgl.glfw.GLFW.glfwGetMouseButton(m.getWindow().getWindow(), 1) == 1);
        if (held && (!key.isDown() || bridgedGuard)) {
            String name = "Phân Thân Thầy Kael • " + m.player.getScoreboardName();
            if (!m.level.getEntitiesOfClass(
                net.minecraft.world.entity.monster.Zombie.class,
                m.player.getBoundingBox().inflate(8),
                z -> z.hasCustomName() && z.getCustomName().getString().endsWith(name)
            ).isEmpty()) {
                key.setDown(true);
                bridgedGuard = true;
                return;
            }
        }
        if (bridgedGuard) {
            key.setDown(false);
            bridgedGuard = false;
        }
    }

    public static class EpicFightLayer extends PatchedLayer<AbstractClientPlayer, AbstractClientPlayerPatch<AbstractClientPlayer>, PlayerModel<AbstractClientPlayer>, RaceVisualLayer> {
        @Override
        protected void renderLayer(AbstractClientPlayerPatch<AbstractClientPlayer> patch, AbstractClientPlayer player,
                                   RaceVisualLayer originalLayer, PoseStack ps, MultiBufferSource buf, int light,
                                   OpenMatrix4f[] poses, float bob, float yRot, float xRot, float partialTicks) {
            int[] rt = RaceVisualLayer.getRaceTier(player);
            if (rt == null || poses == null || poses.length < 10) return;
            int race = rt[0], tier = rt[1];

            OpenMatrix4f headMat = new OpenMatrix4f()
                .scale(new Vec3f(-1.0f, -1.0f, 1.0f))
                .mulFront(poses[9])
                .translate(0.0f, 0.014f, 0.0f);
            OpenMatrix4f bodyMat = new OpenMatrix4f()
                .scale(new Vec3f(-1.0f, -1.0f, 1.0f))
                .translate(new Vec3f(0.0f, -0.386f, 0.0f))
                .mulFront(poses[8]);

            solrpg.client.model.race.RaceAssets.Entry entry = solrpg.client.model.race.RaceAssets.entry(race, tier);
            solrpg.client.model.race.RaceAssets.render(
                entry,
                RaceVisualLayer.baked(race, tier),
                ps,
                buf,
                light,
                OverlayTexture.NO_OVERLAY,
                pose -> MathUtils.mulStack(pose, headMat),
                pose -> MathUtils.mulStack(pose, bodyMat),
                RaceVisualLayer.previewRace != 0
                    ? solrpg.client.model.race.RaceAnimator.AnimState.STATIC
                    : solrpg.client.model.race.RaceAnimator.AnimState.from(
                        player, partialTicks,
                        player.walkAnimation.position(partialTicks),
                        player.walkAnimation.speed(partialTicks),
                        player.tickCount + partialTicks,
                        patch != null && patch.isEpicFightMode()
                    )
            );
        }
    }

    public static class EpicFightArmorLayer extends PatchedLayer<AbstractClientPlayer, AbstractClientPlayerPatch<AbstractClientPlayer>, PlayerModel<AbstractClientPlayer>, BossArmorLayer> {
        // Slot indices here are local palette entries, never Epic Fight joint IDs.
        private static final String[] JOINTS = {"Root","Head","Chest","Arm_R","Arm_L",
                "Thigh_R","Thigh_L","Hand_R","Hand_L","Leg_R","Leg_L","Torso"};

        @Override
        protected void renderLayer(AbstractClientPlayerPatch<AbstractClientPlayer> patch, AbstractClientPlayer player,
                                   BossArmorLayer originalLayer, PoseStack ps, MultiBufferSource buf, int light,
                                   OpenMatrix4f[] poses, float bob, float yRot, float xRot, float partialTicks) {
            if (player == null || player.isInvisible() || poses == null || poses.length < 10) return;
            PoseStack.Pose[] palette=null;
            var rig=patch.getArmature();
            for (int s=0;s<4;s++){
                String path=BossArmorLayer.modelPath(player,s);
                if(path==null)continue;
                if(palette==null){
                    palette=new PoseStack.Pose[JOINTS.length];
                    for(int i=0;i<JOINTS.length;i++){
                        var joint=rig.searchJointByName(JOINTS[i]);
                        if(joint==null||joint.getId()<0||joint.getId()>=poses.length||poses[joint.getId()]==null)return;
                        // Source vertices are in full-body bind space, not joint-local coordinates.
                        var skin=new OpenMatrix4f(poses[joint.getId()]).mulBack(joint.getToOrigin());
                        ps.pushPose();
                        MathUtils.mulStack(ps,skin);
                        ps.scale(-1,1,-1);
                        palette[i]=ps.last().copy();
                        ps.popPose();
                    }
                }
                sol.magic.SolBlockModel.renderRigArmor(path,palette,buf,light);
            }
        }
    }
}
