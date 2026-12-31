package sol;

/**
 * Pure formulas and constants for sprint stamina drain, exhaustion hysteresis,
 * Dragonborn stamina penalties, HUNGER stamina drain, and bad-food heal scaling.
 * Kept free of Minecraft/EpicFight imports so unit tests run standalone.
 */
final class StaminaFoodRules {
    static final int FOOD_NORMAL = 17;
    static final int FOOD_EXHAUSTED = 6;
    static final int SPRINT_REGEN_AWAIT_TICKS = 12;
    static final int HUNGER_REGEN_AWAIT_TICKS = 20;

    static final float BASE_SPRINT_OUT_COMBAT_PER_SEC = 1.0f;
    static final float BASE_SPRINT_IN_COMBAT_PER_SEC = 1.0f;
    static final float ENDU_DISCOUNT_PER_POINT = 0.008f;
    static final float ENDU_MIN_MULT = 0.60f;
    static final float DRAGON_SPRINT_MULT = 1.20f;
    static final float DRAGON_SKILL_MULT = 1.15f;

    static final float EXHAUST_RECOVER_RATIO = 0.20f;
    static final float EXHAUST_RECOVER_MIN = 5.0f;

    static final float HUNGER_BASE_PER_SEC = 1.5f;
    static final float HUNGER_AMP_PER_SEC = 0.75f;

    static final float ROTTEN_FLESH_HEAL_MULT = 0.20f;
    static final float HARMFUL_FOOD_HEAL_MULT = 0.25f;
    static final float HUNGER_FOOD_HEAL_MULT = 0.50f;

    private StaminaFoodRules() {}

    static float sprintDrainPerTick(boolean inCombat, int endu, int race) {
        float base = (inCombat ? BASE_SPRINT_IN_COMBAT_PER_SEC : BASE_SPRINT_OUT_COMBAT_PER_SEC) / 20.0f;
        float enduMult = Math.max(ENDU_MIN_MULT, 1.0f - ENDU_DISCOUNT_PER_POINT * Math.max(0, endu));
        float raceMult = (race == 9) ? DRAGON_SPRINT_MULT : 1.0f;
        return base * enduMult * raceMult;
    }

    static float skillCostMultiplier(int race) {
        return (race == 9) ? DRAGON_SKILL_MULT : 1.0f;
    }

    static float exhaustionRecoverThreshold(float maxStamina) {
        if (maxStamina <= 0f) return 0f;
        return Math.min(maxStamina, Math.max(EXHAUST_RECOVER_MIN, maxStamina * EXHAUST_RECOVER_RATIO));
    }

    static boolean nextExhausted(boolean wasExhausted, float stamina, float maxStamina) {
        if (maxStamina <= 0f) return false;
        if (stamina <= 0.001f) return true;
        if (wasExhausted) return stamina < exhaustionRecoverThreshold(maxStamina);
        return false;
    }

    static float hungerDrainPerTick(int amplifier) {
        int amp = Math.max(0, amplifier);
        return (HUNGER_BASE_PER_SEC + HUNGER_AMP_PER_SEC * amp) / 20.0f;
    }

    static float foodHealMultiplier(boolean isRottenFlesh, boolean hasHarmfulEffect, boolean playerHasHunger) {
        float base = isRottenFlesh ? ROTTEN_FLESH_HEAL_MULT : (hasHarmfulEffect ? HARMFUL_FOOD_HEAL_MULT : 1.0f);
        return playerHasHunger ? base * HUNGER_FOOD_HEAL_MULT : base;
    }
}
