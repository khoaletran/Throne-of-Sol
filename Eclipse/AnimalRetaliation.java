package sol;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.AnimalTameEvent;

/**
 * Makes wild passive animals retaliate against their attacker instead of panicking.
 * Baby animals keep fleeing, and only the attacked animal retaliates (no pack aggro).
 */
final class AnimalRetaliation {
    static final double AGGRO_RANGE_SQR = 24.0 * 24.0;
    static final int AGGRO_TIMEOUT_TICKS = 400;

    private static final Set<String> EXCLUDED_SPECIES = Set.of(
        "minecraft:wolf",
        "minecraft:polar_bear",
        "minecraft:bee",
        "minecraft:llama",
        "minecraft:trader_llama",
        "minecraft:panda",
        "minecraft:fox",
        "minecraft:goat",
        "minecraft:hoglin"
    );

    private AnimalRetaliation() {}

    static boolean isExcludedTypeId(String entityId) {
        return EXCLUDED_SPECIES.contains(entityId);
    }

    static float computeDamage(double maxHealth, double attackAttribute) {
        if (attackAttribute > 0.0) {
            return (float) attackAttribute;
        }
        return Math.clamp((float) (maxHealth * 0.25), 2.0f, 5.0f);
    }

    static boolean shouldRetaliate(boolean baby, boolean tamed, boolean npcOrTrainer, boolean excludedSpecies) {
        return !baby && !tamed && !npcOrTrainer && !excludedSpecies;
    }

    static boolean isTamed(Animal a) {
        return (a instanceof TamableAnimal t && t.isTame())
            || (a instanceof AbstractHorse h && h.isTamed());
    }

    static boolean isNpcOrTrainer(Animal a) {
        var tags = a.getTags();
        return tags.contains("sol_trainer") || tags.contains("astra_npc") || tags.contains("guide");
    }

    private static boolean validTarget(Animal animal, LivingEntity target) {
        if (target == null || !target.isAlive() || target == animal) {
            return false;
        }
        if (target instanceof Player p && (p.isCreative() || p.isSpectator())) {
            return false;
        }
        return animal.distanceToSqr(target) <= AGGRO_RANGE_SQR;
    }

    static final class BabyOnlyPanicGoal extends PanicGoal {
        BabyOnlyPanicGoal(Animal mob, double speedModifier) {
            super(mob, speedModifier);
        }

        @Override
        public boolean canUse() {
            return this.mob.isBaby() && super.canUse();
        }

        @Override
        public boolean canContinueToUse() {
            return this.mob.isBaby() && super.canContinueToUse();
        }
    }

    static final class AnimalRetaliateGoal extends MeleeAttackGoal {
        private final Animal animal;
        private long aggroUntil;

        AnimalRetaliateGoal(Animal animal, double speedModifier) {
            super(animal, speedModifier, true);
            this.animal = animal;
        }

        @Override
        public boolean canUse() {
            if (!shouldRetaliate(animal.isBaby(), isTamed(animal), isNpcOrTrainer(animal), false)) {
                return false;
            }
            if (!validTarget(animal, animal.getTarget())) {
                return false;
            }
            return super.canUse();
        }

        @Override
        public void start() {
            aggroUntil = animal.level().getGameTime() + AGGRO_TIMEOUT_TICKS;
            super.start();
        }

        @Override
        public boolean canContinueToUse() {
            LivingEntity target = animal.getTarget();
            if (animal.isBaby()
                || isTamed(animal)
                || isNpcOrTrainer(animal)
                || !validTarget(animal, target)
                || animal.level().getGameTime() > aggroUntil) {
                animal.setTarget(null);
                return false;
            }
            return super.canContinueToUse();
        }

        @Override
        protected void checkAndPerformAttack(LivingEntity target) {
            if (this.canPerformAttack(target)) {
                this.resetAttackCooldown();
                this.mob.swing(InteractionHand.MAIN_HAND);
                double attr = this.mob.getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE)
                    ? this.mob.getAttributeValue(Attributes.ATTACK_DAMAGE)
                    : 0.0;
                float dmg = computeDamage(this.mob.getMaxHealth(), attr);
                target.hurt(this.mob.damageSources().mobAttack(this.mob), dmg);
                aggroUntil = this.mob.level().getGameTime() + AGGRO_TIMEOUT_TICKS;
            }
        }
    }

    private static final Field GOAL_SELECTOR_FIELD = findField("goalSelector");
    private static final Field TARGET_SELECTOR_FIELD = findField("targetSelector");

    private static Field findField(String name) {
        try {
            Field f = Mob.class.getDeclaredField(name);
            f.setAccessible(true);
            return f;
        } catch (ReflectiveOperationException ex) {
            return null;
        }
    }

    private static GoalSelector selector(Animal a, Field f) {
        if (f == null) return null;
        try {
            return (GoalSelector) f.get(a);
        } catch (ReflectiveOperationException ex) {
            return null;
        }
    }

    static void attach(Animal a) {
        if (isTamed(a) || isNpcOrTrainer(a)) {
            return;
        }
        String typeId = BuiltInRegistries.ENTITY_TYPE.getKey(a.getType()).toString();
        if (isExcludedTypeId(typeId)) {
            return;
        }
        GoalSelector goals = selector(a, GOAL_SELECTOR_FIELD);
        GoalSelector targets = selector(a, TARGET_SELECTOR_FIELD);
        if (goals == null || targets == null) {
            return;
        }
        for (WrappedGoal wg : goals.getAvailableGoals()) {
            if (wg.getGoal() instanceof AnimalRetaliateGoal) {
                return;
            }
        }
        List<Goal> toRemove = new ArrayList<>();
        for (WrappedGoal wg : goals.getAvailableGoals()) {
            Goal g = wg.getGoal();
            if (g instanceof PanicGoal && !(g instanceof BabyOnlyPanicGoal)) {
                toRemove.add(g);
            }
        }
        for (Goal g : toRemove) {
            goals.removeGoal(g);
        }
        goals.addGoal(1, new BabyOnlyPanicGoal(a, 1.25D));
        goals.addGoal(1, new AnimalRetaliateGoal(a, 1.25D));
        targets.addGoal(1, new HurtByTargetGoal(a));
    }

    static void install() {
        var bus = NeoForge.EVENT_BUS;
        bus.addListener((EntityJoinLevelEvent e) -> {
            if (!e.getLevel().isClientSide() && e.getEntity() instanceof Animal a) {
                attach(a);
            }
        });
        bus.addListener((AnimalTameEvent e) -> {
            if (!e.getEntity().level().isClientSide() && e.getEntity() instanceof Animal a) {
                a.setTarget(null);
                a.setLastHurtByMob(null);
            }
        });
    }
}
