package sol;

public final class StaminaFoodRulesTest {
    private static void approx(float actual, float expected, String label) {
        assert Math.abs(actual - expected) < 1e-4f : label + ": expected " + expected + " but got " + actual;
    }

    public static void main(String[] args) {
        // Sprint drain: in-combat equals out-of-combat
        approx(StaminaFoodRules.sprintDrainPerTick(false, 0, 1), 1.0f / 20f, "out-of-combat base");
        approx(StaminaFoodRules.sprintDrainPerTick(true, 0, 1), 1.0f / 20f, "in-combat base");

        // Endurance discount and -40% cap
        approx(StaminaFoodRules.sprintDrainPerTick(false, 25, 1), (1.0f / 20f) * 0.80f, "endu 25 discount");
        approx(StaminaFoodRules.sprintDrainPerTick(false, 50, 1), (1.0f / 20f) * 0.60f, "endu 50 cap");
        approx(StaminaFoodRules.sprintDrainPerTick(false, 99, 1), (1.0f / 20f) * 0.60f, "endu 99 cap");
        approx(StaminaFoodRules.sprintDrainPerTick(false, -5, 1), 1.0f / 20f, "negative endu clamped");

        // Dragonborn (race 9) sprint +20% and skill +15%
        approx(StaminaFoodRules.sprintDrainPerTick(false, 0, 9), (1.0f / 20f) * 1.20f, "dragon out-combat");
        approx(StaminaFoodRules.sprintDrainPerTick(true, 50, 9), (1.0f / 20f) * 0.60f * 1.20f, "dragon in-combat endu 50");
        for (int endu : new int[]{0, 25, 50, 99}) {
            for (int race : new int[]{0, 1, 9}) {
                approx(
                    StaminaFoodRules.sprintDrainPerTick(true, endu, race),
                    StaminaFoodRules.sprintDrainPerTick(false, endu, race),
                    "combat equals normal endu=" + endu + " race=" + race
                );
            }
        }
        approx(StaminaFoodRules.skillCostMultiplier(9), 1.15f, "dragon skill cost");
        approx(StaminaFoodRules.skillCostMultiplier(1), 1.0f, "human skill cost");
        approx(StaminaFoodRules.skillCostMultiplier(0), 1.0f, "no-race skill cost");

        // Exhaustion recovery threshold and hysteresis
        approx(StaminaFoodRules.exhaustionRecoverThreshold(25f), 5.0f, "threshold 25");
        approx(StaminaFoodRules.exhaustionRecoverThreshold(40f), 8.0f, "threshold 40");
        approx(StaminaFoodRules.exhaustionRecoverThreshold(15f), 5.0f, "threshold min 5");
        approx(StaminaFoodRules.exhaustionRecoverThreshold(3f), 3.0f, "threshold clamp max");

        assert StaminaFoodRules.nextExhausted(false, 0.0f, 25f) : "trigger at 0";
        assert StaminaFoodRules.nextExhausted(false, 0.0005f, 25f) : "trigger near 0";
        assert !StaminaFoodRules.nextExhausted(false, 1.0f, 25f) : "no trigger at 1";
        assert StaminaFoodRules.nextExhausted(true, 4.9f, 25f) : "stay exhausted below threshold";
        assert !StaminaFoodRules.nextExhausted(true, 5.0f, 25f) : "recover at threshold";
        assert !StaminaFoodRules.nextExhausted(true, 8.0f, 40f) : "recover at 20% of 40";
        assert StaminaFoodRules.nextExhausted(true, 7.9f, 40f) : "stay exhausted below 20% of 40";

        // HUNGER drain scaling
        approx(StaminaFoodRules.hungerDrainPerTick(0), 1.5f / 20f, "hunger amp 0");
        approx(StaminaFoodRules.hungerDrainPerTick(1), 2.25f / 20f, "hunger amp 1");
        approx(StaminaFoodRules.hungerDrainPerTick(2), 3.0f / 20f, "hunger amp 2");
        approx(StaminaFoodRules.hungerDrainPerTick(-1), 1.5f / 20f, "hunger amp negative clamped");

        // Food heal multipliers
        approx(StaminaFoodRules.foodHealMultiplier(false, false, false), 1.0f, "normal food");
        approx(StaminaFoodRules.foodHealMultiplier(false, false, true), 0.50f, "normal food with hunger");
        approx(StaminaFoodRules.foodHealMultiplier(false, true, false), 0.25f, "harmful food");
        approx(StaminaFoodRules.foodHealMultiplier(false, true, true), 0.125f, "harmful food with hunger");
        approx(StaminaFoodRules.foodHealMultiplier(true, true, false), 0.20f, "rotten flesh");
        approx(StaminaFoodRules.foodHealMultiplier(true, false, true), 0.10f, "rotten flesh with hunger");

        System.out.println("StaminaFoodRulesTest OK");
    }
}
