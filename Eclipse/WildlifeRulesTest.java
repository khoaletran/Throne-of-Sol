package solhab;

import java.util.*;

public final class WildlifeRulesTest {
    static void check(boolean ok, String msg) {
        if (!ok) throw new AssertionError(msg);
    }

    public static void main(String[] args) {
        // Tick interval must be a clean multiple of Wildlife.tick's 20-tick gate
        check(WildlifeRules.TICK_INTERVAL % 20 == 0 && WildlifeRules.TICK_INTERVAL <= 60, "tick interval aligned with 20t");
        check(WildlifeRules.PASSIVE_CAP == 8, "separate passive cap");

        // Enemy cap scales with night and nearby co-op players, capped at 24
        check(WildlifeRules.enemyCap(false, 1) == 14, "day solo cap 14");
        check(WildlifeRules.enemyCap(true, 1) == 18, "night solo cap 18");
        check(WildlifeRules.enemyCap(false, 3) == 20, "day 3P cap 20");
        check(WildlifeRules.enemyCap(true, 6) == 24, "night 6P capped 24");

        // Hostile roll chance
        check(WildlifeRules.enemyRollPct(false) == 55 && WildlifeRules.enemyRollPct(true) == 75, "hostile roll %");

        // Pack size respects remaining cap
        check(WildlifeRules.packSize(10, 5) == 3, "pack 3");
        check(WildlifeRules.packSize(80, 5) == 2, "pack 2");
        check(WildlifeRules.packSize(10, 1) == 1, "pack clamped to remaining");
        check(WildlifeRules.packSize(10, 0) == 0, "pack 0 when full");

        // Every planet (0..8) has >= 3 enemies and first entry is a vanilla fallback (no namespace colon)
        for (int i = 0; i <= 8; i++) {
            String[] pool = WildlifeRules.planetEnemies(i, "minecraft:plains");
            check(pool.length >= 3, "planet " + i + " pool too small");
            check(!pool[0].contains(":"), "planet " + i + " fallback must be vanilla: " + pool[0]);
        }

        // Overworld biome-aware rosters differ by biome
        var desert = List.of(WildlifeRules.planetEnemies(7, "minecraft:desert"));
        var snowy = List.of(WildlifeRules.planetEnemies(7, "minecraft:snowy_plains"));
        var swamp = List.of(WildlifeRules.planetEnemies(7, "minecraft:mangrove_swamp"));
        var ocean = List.of(WildlifeRules.planetEnemies(7, "minecraft:deep_ocean"));
        check(desert.contains("husk"), "desert has husk");
        check(snowy.contains("stray"), "snowy has stray");
        check(swamp.contains("bogged"), "swamp has bogged");
        check(ocean.contains("drowned"), "ocean has drowned");

        System.out.println("WildlifeRulesTest PASS: aligned 60t cadence, separate caps, pack spawn, 9 planets + Overworld biome pools");
    }
}
