package sol;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Pure-Java unit test for GuardFxRules and 20-boss blockable move coverage. */
public final class GuardFxTest {
    private static void check(boolean ok, String msg) {
        if (!ok) throw new AssertionError("GuardFxTest failed: " + msg);
    }

    public static void main(String[] args) throws Exception {
        // 1. Distinct state IDs and priority ordering
        check(GuardFxRules.BLOCK != GuardFxRules.PARRY
            && GuardFxRules.PARRY != GuardFxRules.BREAK
            && GuardFxRules.BLOCK != GuardFxRules.BREAK, "distinct ids");
        check(GuardFxRules.priority(GuardFxRules.BREAK) > GuardFxRules.priority(GuardFxRules.PARRY)
            && GuardFxRules.priority(GuardFxRules.PARRY) > GuardFxRules.priority(GuardFxRules.BLOCK), "priority order");

        // 2. Same-tick dedup / upgrade rules
        check(!GuardFxRules.shouldEmit(10, GuardFxRules.BLOCK, 10, GuardFxRules.BLOCK), "dup block same tick");
        check(!GuardFxRules.shouldEmit(10, GuardFxRules.PARRY, 10, GuardFxRules.BLOCK), "downgrade parry->block");
        check(!GuardFxRules.shouldEmit(10, GuardFxRules.BREAK, 10, GuardFxRules.PARRY), "downgrade break->parry");
        check(GuardFxRules.shouldEmit(10, GuardFxRules.BLOCK, 10, GuardFxRules.PARRY), "upgrade block->parry");
        check(GuardFxRules.shouldEmit(10, GuardFxRules.BLOCK, 10, GuardFxRules.BREAK), "upgrade block->break");
        check(GuardFxRules.shouldEmit(10, GuardFxRules.PARRY, 10, GuardFxRules.BREAK), "upgrade parry->break");
        check(GuardFxRules.shouldEmit(10, GuardFxRules.BREAK, 11, GuardFxRules.BLOCK), "new tick always emits");

        // 3. Anti-glare muted/warm palette (no pure white)
        for (byte kind : new byte[]{GuardFxRules.BLOCK, GuardFxRules.PARRY, GuardFxRules.BREAK}) {
            check(GuardFxRules.primaryColor(kind) != 0xFFFFFF, "primary not pure white");
            check(GuardFxRules.secondaryColor(kind) != 0xFFFFFF, "secondary not pure white");
            check(GuardFxRules.sparkAltColor(kind) != 0xFFFFFF, "sparkAlt not pure white");
            check(GuardFxRules.shapeLife(kind) < GuardFxRules.totalLife(kind), "shape ends before spark totalLife");
        }
        check(GuardFxRules.baseAlpha(GuardFxRules.BLOCK) < GuardFxRules.baseAlpha(GuardFxRules.PARRY), "block softer than parry");
        check(GuardFxRules.baseAlpha(GuardFxRules.PARRY) <= 0.70f, "parry alpha capped");
        check(GuardFxRules.endRadius(GuardFxRules.BLOCK) < GuardFxRules.endRadius(GuardFxRules.PARRY), "block smaller than parry");
        check(GuardFxRules.endRadius(GuardFxRules.PARRY) <= 0.75f, "parry radius compact");

        // 4. Spark budget scaling for quality & reducedFlash
        for (byte kind : new byte[]{GuardFxRules.BLOCK, GuardFxRules.PARRY, GuardFxRules.BREAK}) {
            int low = GuardFxRules.sparkCount(kind, 0, false);
            int std = GuardFxRules.sparkCount(kind, 1, false);
            int high = GuardFxRules.sparkCount(kind, 2, false);
            int flash = GuardFxRules.sparkCount(kind, 2, true);
            check(low >= 2 && low <= std && std <= high, "spark monotonicity " + kind);
            check(flash >= 2 && flash < std, "reducedFlash lowers sparks " + kind);
        }

        // 5. Subtle Parry FOV micro-snap bounds & profile
        check(GuardFxRules.parryFovDelta(-0.1) == 0.0, "fov pre");
        check(GuardFxRules.parryFovDelta(4.0) == 0.0 && GuardFxRules.parryFovDelta(10.0) == 0.0, "fov post");
        check(GuardFxRules.parryFovDelta(1.0) < -0.5, "fov initial dip");
        check(GuardFxRules.parryFovDelta(2.4) > 0.4, "fov small rebound");
        for (int i = 0; i <= 80; i++) {
            double d = GuardFxRules.parryFovDelta(i * 0.05);
            check(d >= -1.0 && d <= 1.3, "fov bounded: " + d);
        }

        // 6. Verify all 20 campaign bosses exist and each has >= 1 blockable non-support move
        Path movesPath = Path.of("Eclipse/resources/assets/solrpg/boss_moves.json");
        if (Files.exists(movesPath)) {
            String json = Files.readString(movesPath);
            Matcher bm = Pattern.compile("\"([a-z_]+)\"\\s*:\\s*\\{\\s*\"moves\"\\s*:").matcher(json);
            Set<String> bosses = new HashSet<>();
            while (bm.find()) bosses.add(bm.group(1));
            check(bosses.size() == 20, "expected 20 bosses in boss_moves.json, got " + bosses.size());

            // Split by top-level boss blocks safely enough to inspect moves per boss.
            Set<Integer> evadeRows = Set.of(15, 30, 60, 72, 83, 98, 113, 136, 153, 155, 156);
            String[] parts = json.split("(?=\"[a-z_]+\"\\s*:\\s*\\{\\s*\"moves\"\\s*:)");
            int checkedBosses = 0;
            Pattern movePat = Pattern.compile("\\{[^\\{\\}]*?\"support\"\\s*:\\s*(true|false)[^\\{\\}]*?\"row\"\\s*:\\s*(\\d+)[^\\{\\}]*?\\}");
            Pattern movePatAlt = Pattern.compile("\\{[^\\{\\}]*?\"row\"\\s*:\\s*(\\d+)[^\\{\\}]*?\"support\"\\s*:\\s*(true|false)[^\\{\\}]*?\\}");
            for (String part : parts) {
                Matcher nameM = Pattern.compile("^\"([a-z_]+)\"\\s*:\\s*\\{\\s*\"moves\"\\s*:").matcher(part.trim());
                if (!nameM.find()) continue;
                String id = nameM.group(1);
                int blockable = 0;
                Matcher m1 = movePat.matcher(part);
                while (m1.find()) {
                    if (!Boolean.parseBoolean(m1.group(1)) && !evadeRows.contains(Integer.parseInt(m1.group(2)))) blockable++;
                }
                if (blockable == 0) {
                    Matcher m2 = movePatAlt.matcher(part);
                    while (m2.find()) {
                        if (!Boolean.parseBoolean(m2.group(2)) && !evadeRows.contains(Integer.parseInt(m2.group(1)))) blockable++;
                    }
                }
                check(blockable >= 1, "boss has >=1 blockable move: " + id);
                checkedBosses++;
            }
            check(checkedBosses == 20, "checked all 20 bosses, got " + checkedBosses);
        }

        System.out.println("GuardFxTest PASS: 3-state palette, dedup, spark budgets, Parry FOV snap, 20-boss blockable coverage");
    }
}
