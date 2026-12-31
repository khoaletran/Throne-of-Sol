package sol;

import java.util.List;
import java.util.Map;

/**
 * Pure Java weighted-random rules for Near-Death Awakening and Ấn Chuyển Mệnh.
 * Keeps every power in the pool rollable (preserving RNG excitement) while reducing
 * duplicate probability with Party teammates and non-party online players.
 */
public final class AwakenPoolRules {
    private AwakenPoolRules() {}

    public static final double PARTY_DUPE_FACTOR = 0.25;
    public static final double ONLINE_DUPE_FACTOR = 0.45;
    public static final double MIN_WEIGHT = 0.05;

    public static double weight(int partyDupes, int onlineDupes) {
        double w = 1.0;
        if (partyDupes > 0) w *= Math.pow(PARTY_DUPE_FACTOR, Math.min(partyDupes, 6));
        if (onlineDupes > 0) w *= Math.pow(ONLINE_DUPE_FACTOR, Math.min(onlineDupes, 6));
        return Math.max(MIN_WEIGHT, w);
    }

    public static int pickWeightedIndex(
        List<String> poolIds,
        Map<String, Integer> partyCounts,
        Map<String, Integer> onlineCounts,
        double unitRoll
    ) {
        if (poolIds == null || poolIds.isEmpty()) return -1;
        int n = poolIds.size();
        double[] weights = new double[n];
        double total = 0.0;
        for (int i = 0; i < n; i++) {
            String id = poolIds.get(i);
            int pc = partyCounts == null ? 0 : partyCounts.getOrDefault(id, 0);
            int oc = onlineCounts == null ? 0 : onlineCounts.getOrDefault(id, 0);
            double w = weight(pc, oc);
            weights[i] = w;
            total += w;
        }
        double clamped = Math.clamp(unitRoll, 0.0, 0.999999999999);
        double target = clamped * total;
        double acc = 0.0;
        for (int i = 0; i < n; i++) {
            acc += weights[i];
            if (target < acc) return i;
        }
        return n - 1;
    }
}
