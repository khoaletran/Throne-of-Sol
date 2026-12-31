package sol;

public final class BossSpecialEffectsTest {
    private static void approx(float actual, float expected, String label) {
        if (Math.abs(actual - expected) > 1e-4f) {
            throw new AssertionError(label + ": expected " + expected + ", got " + actual);
        }
    }

    public static void main(String[] args) {
        // Stack building & decay
        assert BossSpecialEffects.nextStack(0, 0, 10, 160, 3) == 1;
        assert BossSpecialEffects.nextStack(1, 10, 50, 160, 3) == 2;
        assert BossSpecialEffects.nextStack(2, 50, 100, 160, 3) == 3;
        assert BossSpecialEffects.nextStack(2, 0, 200, 160, 3) == 1 : "expired stack must reset to 1";

        // 4s hard-CC immunity gate
        assert BossSpecialEffects.canApplyHardCc(100, 0);
        assert !BossSpecialEffects.canApplyHardCc(100, 120);
        assert BossSpecialEffects.canApplyHardCc(120, 120);

        // Wound healing reduction (50% / 60%)
        approx(BossSpecialEffects.woundHealAmount(10f, 50, 100, 0.50f), 5.0f, "wound 50%");
        approx(BossSpecialEffects.woundHealAmount(10f, 50, 100, 0.60f), 4.0f, "wound 60%");
        approx(BossSpecialEffects.woundHealAmount(10f, 120, 100, 0.50f), 10.0f, "wound expired");

        // Wound penalty resets after expiry instead of staying stuck at 60%
        approx(BossSpecialEffects.nextWoundPenalty(0.60f, 100, 50, 0.50f), 0.60f, "active wound keeps max");
        approx(BossSpecialEffects.nextWoundPenalty(0.60f, 100, 120, 0.50f), 0.50f, "expired wound resets");

        System.out.println("BossSpecialEffectsTest PASS");
    }
}
