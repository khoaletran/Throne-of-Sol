package sol;

import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.core.BlockPos;

public final class ExplorerMapGuardTest {
    public static void main(String[] args) {
        ExplorerMapGuard.clearCache();

        // clampRadius
        assert ExplorerMapGuard.clampRadius(-5) == 1 : "negative radius clamped to 1";
        assert ExplorerMapGuard.clampRadius(0) == 1 : "zero radius clamped to 1";
        assert ExplorerMapGuard.clampRadius(25) == 25 : "mid radius preserved";
        assert ExplorerMapGuard.clampRadius(50) == 50 : "max radius preserved";
        assert ExplorerMapGuard.clampRadius(100) == 50 : "excessive radius capped at 50";

        // cacheKey groups same 512x512 region and separates different dimensions/tags/seeds/flags
        String k1 = ExplorerMapGuard.cacheKey(42L, "minecraft:overworld", "mod:ruin", 10, 20, false);
        String k2 = ExplorerMapGuard.cacheKey(42L, "minecraft:overworld", "mod:ruin", 500, 511, false);
        String k3 = ExplorerMapGuard.cacheKey(42L, "minecraft:overworld", "mod:ruin", 512, 0, false);
        String k4 = ExplorerMapGuard.cacheKey(43L, "minecraft:overworld", "mod:ruin", 10, 20, false);
        String k5 = ExplorerMapGuard.cacheKey(42L, "minecraft:the_nether", "mod:ruin", 10, 20, false);
        String k6 = ExplorerMapGuard.cacheKey(42L, "minecraft:overworld", "mod:other", 10, 20, false);
        String k7 = ExplorerMapGuard.cacheKey(42L, "minecraft:overworld", "mod:ruin", 10, 20, true);
        assert k1.equals(k2) : "same 512x512 region must share key";
        assert !k1.equals(k3) : "adjacent region must differ";
        assert !k1.equals(k4) : "seed must differ";
        assert !k1.equals(k5) : "dimension must differ";
        assert !k1.equals(k6) : "tag must differ";
        assert !k1.equals(k7) : "skipKnown must differ";

        // Positive caching + radius clamp passed to finder
        AtomicInteger calls = new AtomicInteger();
        AtomicInteger seenRadius = new AtomicInteger();
        BlockPos expected = new BlockPos(123, 64, -456);
        BlockPos r1 = ExplorerMapGuard.findCachedOrCompute("pos-key", 120, r -> {
            calls.incrementAndGet();
            seenRadius.set(r);
            return expected;
        }, ExplorerMapGuard.BUDGET_NS, "test-pos");
        BlockPos r2 = ExplorerMapGuard.findCachedOrCompute("pos-key", 120, r -> {
            calls.incrementAndGet();
            return new BlockPos(0, 0, 0);
        }, ExplorerMapGuard.BUDGET_NS, "test-pos");
        assert expected.equals(r1) && expected.equals(r2) : "positive cache hit";
        assert calls.get() == 1 : "finder should execute once for positive cache";
        assert seenRadius.get() == 50 : "radius passed to finder should be clamped to 50";

        // Negative caching (null result)
        AtomicInteger negCalls = new AtomicInteger();
        BlockPos n1 = ExplorerMapGuard.findCachedOrCompute("neg-key", 10, r -> {
            negCalls.incrementAndGet();
            return null;
        }, ExplorerMapGuard.BUDGET_NS, "test-neg");
        BlockPos n2 = ExplorerMapGuard.findCachedOrCompute("neg-key", 10, r -> {
            negCalls.incrementAndGet();
            return expected;
        }, ExplorerMapGuard.BUDGET_NS, "test-neg");
        assert n1 == null && n2 == null : "negative cache hit";
        assert negCalls.get() == 1 : "finder should execute once for negative cache";

        // Deadline expiration and ThreadLocal cleanup
        assert !ExplorerMapGuard.isExpired() : "not expired outside budget";
        boolean[] timedOut = {false};
        boolean expiredInside = ExplorerMapGuard.runWithBudget(1_000_000L, () -> {
            long waitUntil = System.nanoTime() + 5_000_000L;
            while (System.nanoTime() < waitUntil) {
                Thread.onSpinWait();
            }
            return ExplorerMapGuard.isExpired();
        }, timedOut);
        assert expiredInside : "must expire once budget elapses";
        assert timedOut[0] : "timedOut flag must be set";
        assert !ExplorerMapGuard.isExpired() : "ThreadLocal must clear after runWithBudget";

        // ThreadLocal cleanup on exception
        boolean caught = false;
        try {
            ExplorerMapGuard.runWithBudget(1_000_000L, () -> {
                throw new RuntimeException("boom");
            }, null);
        } catch (RuntimeException ex) {
            caught = "boom".equals(ex.getMessage());
        }
        assert caught : "exception should propagate";
        assert !ExplorerMapGuard.isExpired() : "ThreadLocal must clear even on exception";

        // LRU cap at MAX_CACHE_ENTRIES
        ExplorerMapGuard.clearCache();
        for (int i = 0; i < 600; i++) {
            ExplorerMapGuard.findCachedOrCompute("lru-" + i, 5, r -> null, ExplorerMapGuard.BUDGET_NS, "lru");
        }
        assert ExplorerMapGuard.cacheSize() == ExplorerMapGuard.MAX_CACHE_ENTRIES
            : "LRU cache must stay capped at " + ExplorerMapGuard.MAX_CACHE_ENTRIES + ", got " + ExplorerMapGuard.cacheSize();

        ExplorerMapGuard.clearCache();
        System.out.println("ExplorerMapGuardTest PASS");
    }
}
