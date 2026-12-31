package sol;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/** Pure-Java unit test for weighted anti-duplicate awakening & Fate Seal rolls. */
public final class AwakenPoolTest {
    private static void check(boolean ok, String msg) {
        if (!ok) throw new AssertionError("AwakenPoolTest failed: " + msg);
    }

    public static void main(String[] args) {
        // 1. Exact weight values and floor
        check(Math.abs(AwakenPoolRules.weight(0, 0) - 1.0) < 1e-9, "unused weight 1.0");
        check(Math.abs(AwakenPoolRules.weight(1, 0) - 0.25) < 1e-9, "1 party dupe 0.25");
        check(Math.abs(AwakenPoolRules.weight(2, 0) - 0.0625) < 1e-9, "2 party dupes 0.0625");
        check(Math.abs(AwakenPoolRules.weight(3, 0) - 0.05) < 1e-9, "3 party dupes floored at 0.05");
        check(Math.abs(AwakenPoolRules.weight(0, 1) - 0.45) < 1e-9, "1 online dupe 0.45");
        check(Math.abs(AwakenPoolRules.weight(1, 1) - 0.1125) < 1e-9, "1 party + 1 online 0.1125");

        // 2. Empty pool safety and non-zero chance of still hitting a duplicate (RNG preserved)
        check(AwakenPoolRules.pickWeightedIndex(List.of(), Map.of(), Map.of(), 0.5) == -1, "empty returns -1");
        List<String> pool22 = new ArrayList<>();
        for (int i = 0; i < 22; i++) pool22.add("sol_p" + i);
        Map<String, Integer> party3 = Map.of("sol_p0", 1, "sol_p1", 1, "sol_p2", 1);
        check(AwakenPoolRules.pickWeightedIndex(pool22, party3, Map.of(), 0.0) == 0, "dupe still rollable at 0.0");

        // 3. Deterministic Monte Carlo (100,000 rolls) on 22-power pool
        int trials = 100_000;
        Random rng = new Random(42L);

        // 4P Party: 3 teammates hold 3 distinct powers -> expected 0.75 / 19.75 ~= 3.80% (vs 13.6% uniform)
        int dup4 = 0;
        for (int t = 0; t < trials; t++) {
            int idx = AwakenPoolRules.pickWeightedIndex(pool22, party3, Map.of(), rng.nextDouble());
            if (idx < 3) dup4++;
        }
        double rate4 = dup4 / (double) trials;
        check(rate4 >= 0.032 && rate4 <= 0.045, "4P party dupe rate out of range: " + rate4);

        // 6P Party: 5 teammates hold 5 distinct powers -> expected 1.25 / 18.25 ~= 6.85% (vs 22.7% uniform)
        Map<String, Integer> party5 = new HashMap<>();
        for (int i = 0; i < 5; i++) party5.put("sol_p" + i, 1);
        int dup6 = 0;
        for (int t = 0; t < trials; t++) {
            int idx = AwakenPoolRules.pickWeightedIndex(pool22, party5, Map.of(), rng.nextDouble());
            if (idx < 5) dup6++;
        }
        double rate6 = dup6 / (double) trials;
        check(rate6 >= 0.060 && rate6 <= 0.078, "6P party dupe rate out of range: " + rate6);

        // 4P LAN without Party: 3 online players -> expected 1.35 / 20.35 ~= 6.63% (vs 13.6% uniform)
        int dupLan = 0;
        for (int t = 0; t < trials; t++) {
            int idx = AwakenPoolRules.pickWeightedIndex(pool22, Map.of(), party3, rng.nextDouble());
            if (idx < 3) dupLan++;
        }
        double rateLan = dupLan / (double) trials;
        check(rateLan >= 0.058 && rateLan <= 0.076, "4P LAN dupe rate out of range: " + rateLan);

        System.out.printf("AwakenPoolTest PASS: 4P=%.2f%% (vs 13.6%%), 6P=%.2f%% (vs 22.7%%), LAN4P=%.2f%%%n",
            rate4 * 100.0, rate6 * 100.0, rateLan * 100.0);
    }
}
