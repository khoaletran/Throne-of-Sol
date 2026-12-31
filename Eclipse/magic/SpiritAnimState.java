package sol.magic;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import sol.EpicFightClientCompat;

/**
 * Shared client-side animation state machine for Hộ Linh Stand (Combat R2)
 * and Thần Giáp Hợp Linh S5 (Combat R4) — maps player attacks, Epic Fight
 * combos, guard holds, parries, and skill casts across all 11 clips.
 */
final class SpiritAnimState {
    record Frame(String clip, float age, boolean attacking) {}

    private static final class State {
        String clip;
        float start;
        float duration;
        boolean loop;
        boolean prevGuard;
        boolean prevSwing;
        int prevAnimKey;
        int prevMode;
        int comboIndex;
        int counterQueued;
        boolean guardTapQueued;
    }

    private static final Map<Integer, State> STAND = new HashMap<>();
    private static final Map<Integer, State> MERGED = new HashMap<>();

    private SpiritAnimState() {}

    static void reset() {
        STAND.clear();
        MERGED.clear();
    }

    /** Called client-side when the server confirms an Epic Fight parry or ward counter. */
    static void triggerCounter(int playerId) {
        STAND.computeIfAbsent(playerId, k -> new State()).counterQueued = 1;
        MERGED.computeIfAbsent(playerId, k -> new State()).counterQueued = 1;
    }

    static void triggerGuardTap(int playerId) {
        STAND.computeIfAbsent(playerId, k -> new State()).guardTapQueued = true;
        MERGED.computeIfAbsent(playerId, k -> new State()).guardTapQueued = true;
    }

    private static float clipLen(String model, String clip, float fallback) {
        var mesh = SolBlockModel.get(model);
        if (mesh != null && mesh.clips != null && mesh.clips.containsKey(clip)) {
            float t = mesh.clips.get(clip).ticks;
            if (t > 0f) return t;
        }
        return fallback;
    }

    private static void play(State st, String model, String clip, float life, boolean loop, float fallbackLen) {
        st.clip = clip;
        st.start = life;
        st.loop = loop;
        st.duration = clipLen(model, clip, fallbackLen);
    }

    private static boolean isAttackClip(String c) {
        return c != null && (c.startsWith("attack") || c.equals("counter"));
    }

    private static Frame step(Map<Integer, State> map, int entityId, String model, String idleClip,
                              float enterLen, float exitLen, LivingEntity owner, boolean forceFlurry,
                              boolean forceWardImpact, boolean forceGuard, float life) {
        State st = map.computeIfAbsent(entityId, k -> {
            State s = new State();
            play(s, model, idleClip, life, true, idleClip.equals("loop") ? 64f : 52f);
            return s;
        });

        boolean guarding = forceGuard || (owner instanceof Player pl && EpicFightClientCompat.isGuarding(pl));
        boolean swinging = owner != null && owner.swinging;
        int animKey = owner instanceof Player pl ? EpicFightClientCompat.attackAnimKey(pl) : 0;
        boolean heavy = owner instanceof Player pl && EpicFightClientCompat.isHeavyAttack(pl);

        boolean newGuard = guarding && !st.prevGuard;
        boolean dropGuard = !guarding && st.prevGuard;
        boolean newSwing = (swinging && !st.prevSwing) || (animKey != 0 && animKey != st.prevAnimKey);
        st.prevGuard = guarding;
        st.prevSwing = swinging;
        st.prevAnimKey = animKey;

        float elapsed = Math.max(0f, life - st.start);
        boolean finished = !st.loop && elapsed >= st.duration;

        // 1. Highest priority: Counter (parry / ward block)
        if (st.counterQueued > 0 || forceWardImpact) {
            st.counterQueued = 0;
            play(st, model, "counter", life, false, 24f);
        }
        // 2. S2 Liên Hoàn Linh Quyền flurry
        else if (forceFlurry) {
            if (!"attack_combo".equals(st.clip) || finished) {
                play(st, model, "attack_combo", life, false, 36f);
            }
        }
        // 3. Guard tap (projectile block / brief shield pulse)
        else if (st.guardTapQueued) {
            st.guardTapQueued = false;
            play(st, model, "guard", life, false, 22f);
        }
        // 4. Player attack (normal swing or Epic Fight combo step)
        else if (newSwing && !guarding) {
            if (heavy) {
                play(st, model, "attack_double", life, false, 22f);
            } else {
                int c = st.comboIndex++ % 3;
                String next = c == 0 ? "attack_right" : c == 1 ? "attack_left" : "attack_double";
                play(st, model, next, life, false, next.equals("attack_double") ? 22f : 15f);
            }
        }
        // 5. Three-phase guard transitions (enter -> hold -> exit)
        else if (newGuard && !isAttackClip(st.clip)) {
            play(st, model, "guard_enter", life, false, enterLen);
        } else if (guarding && finished && "guard_enter".equals(st.clip)) {
            play(st, model, "guard_hold", life, true, 40f);
        } else if (guarding && !"guard_enter".equals(st.clip) && !"guard_hold".equals(st.clip) && !"counter".equals(st.clip) && !isAttackClip(st.clip)) {
            play(st, model, "guard_enter", life, false, enterLen);
        } else if (dropGuard && ("guard_enter".equals(st.clip) || "guard_hold".equals(st.clip))) {
            play(st, model, "guard_exit", life, false, exitLen);
        } else if (finished) {
            if (guarding) play(st, model, "guard_hold", life, true, 40f);
            else play(st, model, idleClip, life, true, idleClip.equals("loop") ? 64f : 52f);
        }

        float age = Math.max(0f, life - st.start);
        return new Frame(st.clip, age, isAttackClip(st.clip));
    }

    static Frame resolveStand(SolSpiritEntity spirit, LivingEntity owner, int mode, float life) {
        int id = owner != null ? owner.getId() : spirit.getId();
        boolean ward = mode == 2 || mode == 5;
        boolean wardImpact = mode == 5;
        boolean flurry = mode == 8;
        State st = STAND.computeIfAbsent(id, k -> new State());
        boolean hitMode = mode == 6 && st.prevMode != 6;
        st.prevMode = mode;
        if (hitMode) {
            int c = st.comboIndex++ % 3;
            String next = c == 0 ? "attack_right" : c == 1 ? "attack_left" : "attack_double";
            play(st, "ho_linh_stand", next, life, false, next.equals("attack_double") ? 22f : 15f);
        }
        return step(STAND, id, "ho_linh_stand", "idle", 8f, 7f, owner, flurry, wardImpact, ward, life);
    }

    static Frame resolveMerged(LivingEntity caster, float life) {
        return step(MERGED, caster.getId(), "than_giap_hop_linh", "loop", 10f, 10f, caster, false, false, false, life);
    }

    /** True near authored visual contact ticks from ANIMATION-CUES.csv (for strike arcs & afterimages). */
    static boolean nearContact(String clip, float age) {
        return switch (clip) {
            case "attack", "attack_right", "attack_left" -> age >= 6.0f && age <= 10.5f;
            case "attack_double" -> age >= 9.0f && age <= 13.5f;
            case "counter" -> age >= 12.0f && age <= 16.5f;
            case "attack_combo" -> (age >= 6.0f && age <= 10.0f) || (age >= 15.0f && age <= 19.0f) || (age >= 24.0f && age <= 28.5f);
            default -> false;
        };
    }
}
