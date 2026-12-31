package sol;

public final class AnimalRetaliationTest {
    private static void approx(float actual, float expected, String label) {
        if (Math.abs(actual - expected) > 1e-5f) {
            throw new AssertionError(label + ": expected " + expected + ", got " + actual);
        }
    }

    public static void main(String[] args) {
        // Damage calculation: explicit attribute wins; missing attribute clamps maxHealth * 0.25 to [2, 5]
        approx(AnimalRetaliation.computeDamage(10.0, 3.5), 3.5f, "explicit attribute");
        approx(AnimalRetaliation.computeDamage(4.0, 0.0), 2.0f, "chicken 4HP floor");
        approx(AnimalRetaliation.computeDamage(8.0, 0.0), 2.0f, "sheep 8HP");
        approx(AnimalRetaliation.computeDamage(10.0, 0.0), 2.5f, "cow 10HP");
        approx(AnimalRetaliation.computeDamage(24.0, 0.0), 5.0f, "horse 24HP cap");

        // Excluded species with dedicated combat AI
        assert AnimalRetaliation.isExcludedTypeId("minecraft:wolf") : "wolf excluded";
        assert AnimalRetaliation.isExcludedTypeId("minecraft:bee") : "bee excluded";
        assert AnimalRetaliation.isExcludedTypeId("minecraft:polar_bear") : "polar_bear excluded";
        assert AnimalRetaliation.isExcludedTypeId("minecraft:llama") : "llama excluded";
        assert AnimalRetaliation.isExcludedTypeId("minecraft:hoglin") : "hoglin excluded";
        assert !AnimalRetaliation.isExcludedTypeId("minecraft:cow") : "cow included";
        assert !AnimalRetaliation.isExcludedTypeId("minecraft:pig") : "pig included";
        assert !AnimalRetaliation.isExcludedTypeId("minecraft:sheep") : "sheep included";
        assert !AnimalRetaliation.isExcludedTypeId("minecraft:chicken") : "chicken included";

        // Retaliation eligibility matrix
        assert AnimalRetaliation.shouldRetaliate(false, false, false, false) : "adult wild retaliates";
        assert !AnimalRetaliation.shouldRetaliate(true, false, false, false) : "baby stays fleeing";
        assert !AnimalRetaliation.shouldRetaliate(false, true, false, false) : "tamed excluded";
        assert !AnimalRetaliation.shouldRetaliate(false, false, true, false) : "npc/trainer excluded";
        assert !AnimalRetaliation.shouldRetaliate(false, false, false, true) : "excluded species skipped";

        System.out.println("AnimalRetaliationTest PASS");
    }
}
