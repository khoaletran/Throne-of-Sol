package solrpg.client.model.race;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Cosmetic poses for the baked race layer. All inputs come from the current
 * render pass; no player state, game mechanics, or renderer anchors are written.
 */
public final class RaceAnimator {
    private static final float LAG = 0.65F;
    private static final float TAU = (float) (2.0 * Math.PI);

    private static final Pattern TAIL = Pattern.compile("anim_tail(?:_([lr]))?_(\\d+|tip|spade)");
    private static final Pattern WING = Pattern.compile("anim_wing_([lr])_(\\d+|inner|outer|tip)");
    private static final Pattern CLOTH = Pattern.compile("anim_cloth_(.+)_(\\d+)");
    private static final Pattern BEARD = Pattern.compile("anim_beard_([lmr])_(\\d+)");
    private static final Pattern EAR = Pattern.compile("anim_ear_(?:fin_|feather_)?([lr])");
    private static final Pattern BELL = Pattern.compile("anim_bell_(l|r|strip)(?:_(\\d+))?");
    private static final Pattern SHOULDER = Pattern.compile("anim_shoulder_([lr])");
    private static final Pattern SATELLITE = Pattern.compile("anim_sat_(\\d+)");

    // Renderer-owned, render-thread only. ModelPart descendants do not hold a
    // backlink to their root, so neither value retains the weak root key.
    private static final Map<ModelPart, ModelPart[]> RESET_PARTS = new WeakHashMap<>();
    private static final Map<ModelPart, List<Joint>> RIGS = new WeakHashMap<>();

    private RaceAnimator() {}

    /** Snapshot only; never retains an entity or a mutable movement object. */
    public record AnimState(float ageInTicks, float partialTick, float limbSwing,
                            float limbSwingAmount, boolean moving, boolean sprinting,
                            boolean crouching, boolean inWater, boolean swimming,
                            boolean airborne, boolean combat, float moveSpeed,
                            boolean hurt, boolean wet, boolean gliding,
                            float headTurn, float verticalSpeed, AbstractClientPlayer owner) {
        public static final AnimState STATIC = new AnimState(0F, 0F, 0F, 0F,
                false, false, false, false, false, false, false,
                0F, false, false, false, 0F, 0F, null);

        public AnimState {
            ageInTicks = finite(ageInTicks);
            partialTick = unit(partialTick);
            limbSwing = finite(limbSwing);
            limbSwingAmount = unit(limbSwingAmount);
            moveSpeed = unit(moveSpeed);
            headTurn = Mth.clamp(finite(headTurn), -1F, 1F);
            verticalSpeed = Mth.clamp(finite(verticalSpeed), -1F, 1F);
        }

        public static AnimState from(AbstractClientPlayer player, float partialTick, float limbSwing,
                                     float limbSwingAmount, float ageInTicks) {
            return from(player, partialTick, limbSwing, limbSwingAmount, ageInTicks, false);
        }

        public static AnimState from(AbstractClientPlayer player, float partialTick, float limbSwing,
                                     float limbSwingAmount, float ageInTicks, boolean combat) {
            if (player == null) return STATIC;
            Vec3 delta = player.getDeltaMovement();
            // Limb swing remains useful for tracked remote players whose motion
            // vector is often nearly zero between packets.
            float speed = Math.max(unit(limbSwingAmount), unit((float) Math.hypot(delta.x, delta.z) / .24F));
            float turn = Mth.wrapDegrees(player.getViewYRot(1F) - player.getViewYRot(0F)) / 40F;
            boolean swimming = player.isSwimming();
            return new AnimState(ageInTicks, partialTick, limbSwing, limbSwingAmount,
                    speed > .025F, player.isSprinting(), player.isCrouching(), player.isInWater(), swimming,
                    !player.onGround() && !swimming, combat, speed, player.hurtTime > 0,
                    player.isInWaterOrRain(), player.isFallFlying(), turn, (float) delta.y, player);
        }

        /** Epic Fight's render events do not supply the vanilla limb parameters. */
        public static AnimState from(AbstractClientPlayer player, float partialTick, boolean combat) {
            if (player == null) return STATIC;
            float p = unit(partialTick);
            return from(player, p, player.walkAnimation.position(p), player.walkAnimation.speed(p),
                    player.tickCount + p, combat);
        }
    }

    /**
     * Reset the entire hierarchy before applying a pose, including unanimated
     * parts and the root. getAllParts is ModelPart's recursive traversal.
     * 1.21.1 PartPose does not store scale, so restore the baked unit scale too.
     */
    public static void resetToInitialPose(ModelPart root) {
        if (root == null) return;
        resetPart(root);
        for (ModelPart part : RESET_PARTS.computeIfAbsent(root, RaceAnimator::descendants)) {
            resetPart(part);
        }
    }

    private static ModelPart[] descendants(ModelPart root) {
        return root.getAllParts().filter(part -> part != root).toArray(ModelPart[]::new);
    }

    private static void resetPart(ModelPart part) {
        part.loadPose(part.getInitialPose());
        part.visible = true;
        part.xScale = 1F;
        part.yScale = 1F;
        part.zScale = 1F;
    }

    /** One call per draw, before both material passes. STATIC leaves the baked pose intact. */
    public static void animate(int race, int tier, ModelPart root, AnimState state) {
        if (root == null) return;
        resetToInitialPose(root);
        if (state == null || state == AnimState.STATIC || race < 1 || race > 9 || tier < 1 || tier > 3) return;
        List<Joint> joints = RIGS.computeIfAbsent(root, RaceAnimator::bind);
        if (joints.isEmpty()) return; // unrigged / legacy tree
        float drive = state.moving() ? unit(Math.max(state.moveSpeed(), state.limbSwingAmount())) : 0F;
        if (state.sprinting() && state.moving()) drive = unit(Math.max(.70F, drive));
        for (Joint joint : joints) apply(race, tier, state, drive, joint);
    }

    private enum Kind { TAIL, WING, CLOTH, BEARD, EAR, BELL, SHOULDER, FIN_BACK, ORBIT, SATELLITE }

    private record Joint(ModelPart part, Kind kind, int side, int step, String tag) {}

    /**
     * ModelPart's named children are private in 1.21.1. Its visitor exposes
     * public slash-delimited paths to cubes; prefixes walk us through empty
     * joint ancestors without inspecting private/obfuscated fields.
     */
    private static List<Joint> bind(ModelPart root) {
        Map<String, ModelPart> resolved = new HashMap<>();
        List<Joint> joints = new ArrayList<>();
        root.visit(new PoseStack(), (pose, path, index, cube) -> {
            if (index != 0 || path.indexOf("anim_") < 0) return;
            ModelPart parent = root;
            String full = "";
            for (String name : path.split("/")) {
                if (name.isEmpty()) continue;
                full += "/" + name;
                ModelPart part = resolved.get(full);
                if (part == null) {
                    // Never guess at unnamed or uninstantiated parts.
                    if (!parent.hasChild(name)) break;
                    part = parent.getChild(name);
                    resolved.put(full, part);
                    Joint joint = classify(name, part);
                    if (joint != null) joints.add(joint);
                }
                parent = part;
            }
        });
        return List.copyOf(joints);
    }

    private static Joint classify(String name, ModelPart part) {
        if (!name.startsWith("anim_")) return null; // original geometry names remain untouched
        Matcher m;
        if ((m = TAIL.matcher(name)).matches()) {
            return new Joint(part, Kind.TAIL, side(m.group(1)), step(m.group(2)), "");
        }
        if ((m = WING.matcher(name)).matches()) {
            return new Joint(part, Kind.WING, side(m.group(1)), step(m.group(2)), "");
        }
        if ((m = CLOTH.matcher(name)).matches()) {
            String tag = m.group(1);
            int side = tag.endsWith("_l") ? -1 : tag.endsWith("_r") ? 1 : 0;
            return new Joint(part, Kind.CLOTH, side, step(m.group(2)), tag);
        }
        if ((m = BEARD.matcher(name)).matches()) {
            return new Joint(part, Kind.BEARD, side(m.group(1)), step(m.group(2)), "");
        }
        if ((m = EAR.matcher(name)).matches()) {
            return new Joint(part, Kind.EAR, side(m.group(1)), 0, "");
        }
        if ((m = BELL.matcher(name)).matches()) {
            int side = side(m.group(1));
            int step = m.group(2) == null ? 0 : step(m.group(2));
            return new Joint(part, Kind.BELL, side, step, m.group(1));
        }
        if ((m = SHOULDER.matcher(name)).matches()) {
            return new Joint(part, Kind.SHOULDER, side(m.group(1)), 0, "");
        }
        if ((m = SATELLITE.matcher(name)).matches()) {
            return new Joint(part, Kind.SATELLITE, 0, step(m.group(1)), "");
        }
        return switch (name) {
            case "anim_fin_back" -> new Joint(part, Kind.FIN_BACK, 0, 0, "");
            case "anim_orbit", "anim_orbit_root" -> new Joint(part, Kind.ORBIT, 0, 0, "");
            default -> null;
        };
    }

    private static int side(String tag) {
        return "l".equals(tag) ? -1 : "r".equals(tag) ? 1 : 0;
    }

    private static int step(String value) {
        return switch (value) {
            case "inner" -> 0;
            case "outer" -> 1;
            case "tip", "spade" -> 3;
            default -> Integer.parseInt(value);
        };
    }

    private static float finite(float x) {
        return Float.isFinite(x) ? x : 0F;
    }

    private static float unit(float value) {
        return Mth.clamp(finite(value), 0F, 1F);
    }

    private static float loop(float t, float speed) {
        return (t * speed) % TAU;
    }

    private static void apply(int race, int tier, AnimState s, float drive, Joint j) {
        ModelPart p = j.part();
        float t = s.ageInTicks();
        float walk = s.limbSwing() * .6662F;
        float phase = j.step() * LAG;
        float side = j.side();
        float fall = s.airborne() ? unit(-s.verticalSpeed() * 2.2F) : 0F;
        switch (j.kind()) {
            case TAIL -> {
                if (race == 2 && tier == 2 && side == 0F) {
                    // C2 uses three sibling feathers around one quạt, not a
                    // serial tail. Keep their middle blade centered and mirror
                    // fan-out from near-zero on land to an airborne spread.
                    int feather = j.step() - 1;
                    float lift = s.airborne() || s.gliding() ? 1F : drive * .35F;
                    float breathing = Mth.sin(loop(t, .155F) - phase);
                    p.yRot += feather * Mth.lerp(lift, .05F, .32F) +
                            .055F * Mth.sin(loop(t, .16F) - phase);
                    p.xRot += breathing * Mth.lerp(lift, .06F, .14F) - .10F * lift;
                    p.zRot += feather * .07F * lift;
                    break;
                }
                float idle = race == 9 ? .16F : race == 6 ? .26F : .22F;
                float strong = race == 9 ? .32F : race == 6 ? .52F : .44F;
                float blend = race == 6 && s.swimming() ? 1F : drive;
                if (race == 8 && s.combat()) blend = Math.max(blend, .68F);
                if (race == 2 && s.airborne()) blend = Math.max(blend, .72F);
                float clockSlow = race == 9 ? .13F : .16F;
                float clockFast = race == 9 ? .24F : race == 6 ? .42F : .34F;
                float fan = side * .40F;
                // Blend two carriers instead of re-multiplying absolute time by
                // a speed-dependent frequency (which would pop when sprint starts).
                float wave = Mth.lerp(blend, idle * Mth.sin(loop(t, clockSlow) - phase + fan),
                        strong * Mth.sin(loop(t, clockFast) - phase + fan));
                p.yRot += wave * (1F - Math.min(j.step(), 3) * .05F) - s.headTurn() * .06F;
                p.xRot += .065F * Mth.cos(walk - phase + fan) * drive +
                        .035F * Mth.sin(loop(t, clockSlow * .85F) - phase) - .07F * fall;
                if (race == 8 && s.crouching() && j.step() == 0) p.xRot -= .17F;
                if (race == 2 && s.airborne() && j.step() == 0) p.xRot -= .11F;
                if (race == 6) p.zRot += wave * .19F;
            }
            case WING -> {
                if (side == 0F) return;
                boolean airborne = s.airborne() || s.gliding();
                float stage = j.step() == 0 ? 1F : j.step() == 1 ? .58F : .40F;
                float flap = airborne ? (s.gliding() ? .18F : .47F) : Mth.lerp(drive, .022F, .115F);
                if (race == 8 && s.sprinting() && !airborne) flap += .052F;
                if (s.crouching() && !airborne) flap *= .44F;
                float spread = airborne ? (j.step() == 0 ? .37F : .16F) : j.step() == 0 ? -.052F : -.024F;
                if (s.crouching() && !airborne) spread -= j.step() == 0 ? .16F : .075F;
                float frequency = race == 9 ? .22F : race == 8 ? .30F : .34F;
                float motion = airborne ? Mth.sin(loop(t, frequency) - phase) :
                        Mth.lerp(drive, Mth.sin(loop(t, .10F) - phase), Mth.sin(walk - phase));
                p.yRot += side * (spread + .24F * stage * flap * motion);
                p.zRot += side * stage * flap * motion;
                p.xRot += .040F * stage * Mth.cos(loop(t, .14F) - phase) + .032F * fall;
            }
            case CLOTH -> {
                float skew = j.tag().contains("short") ? 1.16F : side * .59F;
                float gust = Mth.sin(loop(t, .155F) - phase + skew);
                float stride = Mth.sin(walk - phase + skew);
                float flutter = Mth.lerp(drive, gust, stride);
                // In the vanilla model convention +X rotation lifts downward
                // fabric toward player-back (+Z), rather than through the chest.
                p.xRot += (j.step() == 0 ? .22F : .090F) * drive +
                        (j.step() == 0 ? .16F : .07F) * fall + .047F * flutter;
                p.yRot += Mth.lerp(drive, .026F, .091F) * flutter;
                p.zRot += .034F * Mth.cos(loop(t, .13F) - phase + skew);
            }
            case BEARD -> {
                float offset = side * .52F;
                float sway = Mth.lerp(drive, .010F * Mth.sin(loop(t, .11F) - phase + offset),
                        .049F * Mth.sin(walk - phase + offset));
                p.xRot += sway + .055F * fall;
                p.zRot += sway * .59F - s.headTurn() * (.031F + j.step() * .010F);
            }
            case EAR -> {
                if (race == 6) {
                    float alert = s.swimming() ? 1F : s.wet() ? .73F : .0F;
                    float wetWave = Mth.sin(loop(t, .31F) + side * .38F);
                    float landWave = Mth.sin(loop(t, .135F) + side * .38F);
                    p.yRot += side * (.047F * alert + Mth.lerp(alert, .037F * landWave, .18F * wetWave));
                    p.zRot += side * (.022F + .032F * alert) * wetWave;
                } else if (race == 7) {
                    float recoil = s.hurt() ? .061F * Mth.sin(loop(t, .76F) + side * .28F) : 0F;
                    p.zRot += side * (.026F * Mth.sin(loop(t, .14F) + side * .63F) +
                            .049F * drive * Mth.sin(walk + side * .34F) + recoil);
                    p.yRot += .028F * s.headTurn();
                } else {
                    p.zRot += side * Mth.lerp(drive, .024F, .081F) *
                            Mth.sin(loop(t, .18F) + side * .51F);
                }
            }
            case BELL -> {
                float shift = side > 0F ? (float) Math.PI : side < 0F ? 0F : .52F;
                p.xRot += .021F * Mth.sin(loop(t, .12F) + shift) +
                        .077F * drive * Mth.sin(walk + shift - phase) + .041F * fall;
                p.zRot += .036F * drive * Mth.cos(walk + shift - phase);
            }
            case SHOULDER -> {
                if (race == 4 && tier < 3) p.zRot += side * .013F * Mth.sin(loop(t, .12F));
            }
            case FIN_BACK -> p.xRot += Mth.lerp(s.swimming() ? 1F : drive, .032F, .094F) *
                    Mth.sin(loop(t, .22F));
            case ORBIT -> {
                if (race == 1) {
                    p.zRot += loop(t, .005F);
                    float breath = 1F + .019F * Mth.sin(loop(t, .12F));
                    p.xScale *= breath;
                    p.yScale *= breath;
                } else if (race == 4) {
                    p.zRot += loop(t, .014F);
                } else if (race == 5) {
                    p.zRot += loop(t, .007F);
                } else if (race == 8) {
                    p.zRot += loop(t, .016F);
                    p.xRot += .066F * drive * Mth.sin(walk) - .036F * fall;
                }
            }
            case SATELLITE -> {
                if (race != 4 && race != 5) return;
                float speed = race == 4 ? .145F : .090F;
                // Last six/two nodes remain independently phased; local Y is
                // model units (sixteenths of a block), not world teleport motion.
                p.y += (race == 4 ? .31F : .16F) *
                        Mth.sin(loop(t, speed) - j.step() * (TAU / (race == 4 ? 4F : 6F)));
                p.yRot += race == 4 ? loop(t, .021F) + .12F * Mth.sin(phase) :
                        .075F * Mth.sin(loop(t, speed * .8F) - phase);
            }
        }
    }
}
