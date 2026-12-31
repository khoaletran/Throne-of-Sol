package sol;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

public final class BossLootTest {
    private static final List<String> ALL_BOSS_IDS = List.of(
        "mercury_door_keeper", "venus_breath_counter", "mars_war_boar", "jupiter_cyclops",
        "saturn_ember_guard", "uranus_dawnless_stag", "neptune_black_tide_guard", "earth_root_guard",
        "anulus", "typhon", "aethon",
        "mercurios", "vespera", "ares_varkhan", "jovian", "kronar", "ourion", "nereion", "gaia", "sol_aureon"
    );

    private static final Set<String> JUNK_ITEMS = Set.of(
        "minecraft:bread", "minecraft:cooked_beef", "minecraft:arrow",
        "minecraft:paper", "minecraft:leather", "minecraft:torch"
    );

    private static Set<String> loadGear118Ids() throws IOException {
        Set<String> ids = new HashSet<>();
        Path p = Path.of("Eclipse", "resources", "sol", "gear118.txt");
        InputStream in = Files.exists(p) ? Files.newInputStream(p) : BossLootTest.class.getResourceAsStream("/sol/gear118.txt");
        assert in != null : "Could not locate Eclipse/resources/sol/gear118.txt or /sol/gear118.txt";
        try (var br = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.trim().split("\\s+");
                if (parts.length == 3 && !parts[0].equals("table")) {
                    ids.add(parts[2]);
                }
            }
        }
        return ids;
    }

    public static void main(String[] args) throws Exception {
        Set<String> gearIds = loadGear118Ids();
        assert BossLoot.PROFILES.size() == 20 : "Expected 20 boss profiles, got " + BossLoot.PROFILES.size();
        for (String id : ALL_BOSS_IDS) {
            var profile = BossLoot.PROFILES.get(id);
            assert profile != null : "Missing profile for boss: " + id;
            assert !profile.chase().isEmpty() : "Empty chase pool for " + id;
            assert !profile.core().isEmpty() : "Empty core pool for " + id;
            assert new HashSet<>(profile.chase()).size() == profile.chase().size() : "Duplicate in chase pool for " + id;
            assert new HashSet<>(profile.core()).size() == profile.core().size() : "Duplicate in core pool for " + id;
            for (String itemId : profile.chase()) {
                assert gearIds.contains(itemId) : "Chase item not in gear118.txt for " + id + ": " + itemId;
            }
            for (String itemId : profile.core()) {
                assert gearIds.contains(itemId) : "Core item not in gear118.txt for " + id + ": " + itemId;
            }
        }

        assert BossLoot.chestChance(BossLoot.Kind.GUARD, true) == 100;
        assert BossLoot.chestChance(BossLoot.Kind.MINOR, true) == 100;
        assert BossLoot.chestChance(BossLoot.Kind.LORD, true) == 100;
        assert BossLoot.chestChance(BossLoot.Kind.GUARD, false) == 25;
        assert BossLoot.chestChance(BossLoot.Kind.MINOR, false) == 30;
        assert BossLoot.chestChance(BossLoot.Kind.LORD, false) == 35;

        Random rng = new Random(20261229L);
        int runs = 1000;
        for (String id : ALL_BOSS_IDS) {
            var profile = BossLoot.PROFILES.get(id);
            Set<String> gearPool = new HashSet<>();
            gearPool.addAll(profile.chase());
            gearPool.addAll(profile.core());

            for (boolean firstClear : new boolean[]{true, false}) {
                int gearDrops = 0;
                int chaseHits = 0;
                int exclHits = 0;
                int maxGear = (profile.kind() == BossLoot.Kind.LORD && firstClear) ? 2 : 1;
                for (int r = 0; r < runs; r++) {
                    var entries = BossLoot.roll(id, firstClear, rng);
                    assert !entries.isEmpty() : "Empty roll for " + id;
                    int gearCount = 0;
                    Set<String> seenGear = new HashSet<>();
                    boolean hasCatalyst = false;
                    boolean hasDawnCore = false;
                    boolean hasBossMat = false;
                    for (var e : entries) {
                        assert e.count() >= 1 : "Non-positive count for " + id + ": " + e;
                        assert !JUNK_ITEMS.contains(e.itemId()) : "Junk item rolled for " + id + ": " + e.itemId();
                        if (profile.materialId().equals(e.itemId())) hasBossMat = true;
                        if (profile.exclusiveDrops().contains(e.itemId())) exclHits++;
                        if (gearPool.contains(e.itemId())) {
                            gearCount++;
                            assert seenGear.add(e.itemId()) : "Duplicate gear rolled for " + id + ": " + e.itemId();
                            if (e.isChase()) chaseHits++;
                        }
                        if ("solrpg:corona_catalyst".equals(e.itemId())) hasCatalyst = true;
                        if ("solrpg:primordial_dawn_core".equals(e.itemId())) hasDawnCore = true;
                    }
                    assert hasBossMat : "Missing boss material " + profile.materialId() + " for " + id;
                    assert gearCount <= maxGear : "Too many gear items rolled for " + id + " (firstClear=" + firstClear + "): " + gearCount;
                    if (gearCount >= 1) gearDrops++;
                    if ("sol_aureon".equals(id)) {
                        assert hasCatalyst : "sol_aureon missing corona_catalyst";
                        assert hasDawnCore : "sol_aureon missing primordial_dawn_core";
                    }
                    if (profile.kind() == BossLoot.Kind.LORD && profile.chapter() >= 4 && firstClear) {
                        assert hasDawnCore : id + " firstClear missing primordial_dawn_core";
                    }
                }
                double gearRate = gearDrops / (double) runs;
                double expectedGear = switch (profile.kind()) {
                    case GUARD -> firstClear ? 0.65 : 0.35;
                    case MINOR -> firstClear ? 0.75 : 0.45;
                    case LORD -> firstClear ? 0.85 : 0.50;
                };
                assert Math.abs(gearRate - expectedGear) < 0.08 : id + " gear rate out of range: " + gearRate + " (expected " + expectedGear + ")";

                if (!profile.exclusiveDrops().isEmpty()) {
                    double exclRate = exclHits / (double) runs;
                    double expectedExcl = profile.kind() == BossLoot.Kind.GUARD
                        ? (firstClear ? 0.08 : 0.05)
                        : (firstClear ? 0.06 : 0.04);
                    assert Math.abs(exclRate - expectedExcl) < 0.05 : id + " exclusive rate out of range: " + exclRate;
                }
                double chaseRate = chaseHits / (double) runs;
                double expectedChase = switch (profile.kind()) {
                    case GUARD -> firstClear ? (0.65 * 0.25) : (0.35 * 0.20);
                    case MINOR -> firstClear ? (0.75 * 0.30) : (0.45 * 0.22);
                    case LORD -> firstClear ? (0.85 * 0.30) : (0.50 * 0.24);
                };
                assert Math.abs(chaseRate - expectedChase) < 0.07 : id + " chase rate out of range: " + chaseRate + " (expected " + expectedChase + ")";
            }
        }
        System.out.println("BossLootTest OK (20 bosses, " + gearIds.size() + " gear118 entries)");
    }
}
