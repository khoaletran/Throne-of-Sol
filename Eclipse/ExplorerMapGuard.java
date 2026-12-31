package sol;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.IntFunction;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.levelgen.structure.Structure;

/**
 * Bounds synchronous exploration-map structure searches triggered by loot chests
 * (e.g. Lootr + ExplorationMapFunction) with a hard wall-clock budget, capped
 * search radius, and a bounded region-keyed LRU cache (including negative hits).
 */
public final class ExplorerMapGuard {
    public static final long BUDGET_NS = 1_500_000_000L;
    public static final int MAX_SEARCH_RADIUS = 50;
    public static final int MAX_CACHE_ENTRIES = 512;

    private static final ThreadLocal<Long> DEADLINE_NS = new ThreadLocal<>();
    private static final ThreadLocal<Boolean> TIMED_OUT = new ThreadLocal<>();

    private static final Map<String, Optional<BlockPos>> CACHE =
        new LinkedHashMap<>(64, 0.75f, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<String, Optional<BlockPos>> eldest) {
                return size() > MAX_CACHE_ENTRIES;
            }
        };

    private ExplorerMapGuard() {}

    static int clampRadius(int radius) {
        return Math.max(1, Math.min(radius, MAX_SEARCH_RADIUS));
    }

    static String cacheKey(
        long seed,
        String dimensionId,
        String destinationTag,
        int blockX,
        int blockZ,
        boolean skipKnown
    ) {
        return seed + "|" + dimensionId + "|" + destinationTag + "|" + (blockX >> 9) + "," + (blockZ >> 9) + "|" + skipKnown;
    }

    public static boolean isExpired() {
        Long dl = DEADLINE_NS.get();
        if (dl == null) {
            return false;
        }
        if (System.nanoTime() > dl) {
            TIMED_OUT.set(Boolean.TRUE);
            return true;
        }
        return false;
    }

    static <T> T runWithBudget(long budgetNs, Supplier<T> action, boolean[] timedOutOut) {
        Long prevDeadline = DEADLINE_NS.get();
        Boolean prevTimedOut = TIMED_OUT.get();
        DEADLINE_NS.set(System.nanoTime() + Math.max(0L, budgetNs));
        TIMED_OUT.set(Boolean.FALSE);
        try {
            return action.get();
        } finally {
            if (timedOutOut != null && timedOutOut.length > 0 && Boolean.TRUE.equals(TIMED_OUT.get())) {
                timedOutOut[0] = true;
            }
            if (prevDeadline == null) {
                DEADLINE_NS.remove();
            } else {
                DEADLINE_NS.set(prevDeadline);
            }
            if (prevTimedOut == null) {
                TIMED_OUT.remove();
            } else {
                TIMED_OUT.set(prevTimedOut);
            }
        }
    }

    static void clearCache() {
        synchronized (CACHE) {
            CACHE.clear();
        }
    }

    static int cacheSize() {
        synchronized (CACHE) {
            return CACHE.size();
        }
    }

    static BlockPos findCachedOrCompute(
        String key,
        int searchRadius,
        IntFunction<BlockPos> finder,
        long budgetNs,
        String logContext
    ) {
        synchronized (CACHE) {
            Optional<BlockPos> cached = CACHE.get(key);
            if (cached != null) {
                return cached.orElse(null);
            }
        }
        int clamped = clampRadius(searchRadius);
        boolean[] timedOut = {false};
        BlockPos found = runWithBudget(budgetNs, () -> finder.apply(clamped), timedOut);
        synchronized (CACHE) {
            CACHE.put(key, Optional.ofNullable(found));
        }
        if (timedOut[0]) {
            System.out.println("[solrpg] ExplorationMap search timed out (>" + (budgetNs / 1_000_000L) + "ms) for " + logContext);
        }
        return found;
    }

    public static BlockPos findNearest(
        ServerLevel level,
        TagKey<Structure> destination,
        BlockPos origin,
        int searchRadius,
        boolean skipKnownStructures
    ) {
        String dim = level.dimension().location().toString();
        String tag = destination.location().toString();
        String key = cacheKey(level.getSeed(), dim, tag, origin.getX(), origin.getZ(), skipKnownStructures);
        String ctx = tag + " in " + dim + " near " + origin.toShortString();
        return findCachedOrCompute(
            key,
            searchRadius,
            r -> level.findNearestMapStructure(destination, origin, r, skipKnownStructures),
            BUDGET_NS,
            ctx
        );
    }
}
