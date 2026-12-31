package sol;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Pure-Java unit test for BeastRideRules and the upgraded Ấn Chuyển Mệnh recipe. */
public final class BeastRideTest {
    private static void check(boolean ok, String msg) {
        if (!ok) throw new AssertionError("BeastRideTest failed: " + msg);
    }

    public static void main(String[] args) throws Exception {
        // 1. Rebalanced sustained mana/tick (20 ticks/sec)
        check(Math.abs(BeastRideRules.manaPerTick("sol_fenrir", false, false) - 0.175f) < 1e-6f, "fenrir solo 3.5/s");
        check(Math.abs(BeastRideRules.manaPerTick("sol_fenrir", true, false) - 0.175f) < 1e-6f, "fenrir air still 3.5/s");
        check(Math.abs(BeastRideRules.manaPerTick("sol_fenrir", false, true) - 0.225f) < 1e-6f, "fenrir carrying 4.5/s");
        check(Math.abs(BeastRideRules.manaPerTick("sol_nemea", false, false) - 0.175f) < 1e-6f, "nemea solo 3.5/s");
        check(Math.abs(BeastRideRules.manaPerTick("sol_nemea", false, true) - 0.225f) < 1e-6f, "nemea carrying 4.5/s");
        check(Math.abs(BeastRideRules.manaPerTick("sol_roc", false, false) - 0.175f) < 1e-6f, "roc ground solo 3.5/s");
        check(Math.abs(BeastRideRules.manaPerTick("sol_roc", false, true) - 0.225f) < 1e-6f, "roc ground carrying 4.5/s");
        check(Math.abs(BeastRideRules.manaPerTick("sol_roc", true, false) - 0.275f) < 1e-6f, "roc air solo 5.5/s");
        check(Math.abs(BeastRideRules.manaPerTick("sol_roc", true, true) - 0.325f) < 1e-6f, "roc air carrying 6.5/s");
        check(BeastRideRules.ROC_SAFE_FALL_TICKS == 100, "roc safe fall 5s");

        // 2. Back-seat attachment geometry across the 3 beasts
        double hNemea = BeastRideRules.seatHeight("sol_nemea", 1.24f);
        double hRoc = BeastRideRules.seatHeight("sol_roc", 1.14f);
        double hFenrir = BeastRideRules.seatHeight("sol_fenrir", 1.16f);
        check(hNemea > hRoc && hRoc > hFenrir && hFenrir > 1.0, "seat height order: " + hNemea + ", " + hRoc + ", " + hFenrir);
        check(BeastRideRules.seatBackOffset("sol_nemea", 1.24f) < 0.0, "nemea back offset");
        check(BeastRideRules.seatBackOffset("sol_roc", 1.14f) < 0.0, "roc back offset");
        check(BeastRideRules.seatBackOffset("sol_fenrir", 1.16f) < 0.0, "fenrir back offset");

        // 3. Party-only mounting guards
        check(BeastRideRules.canMount(true, true, false, false, false, false, false, false, true), "valid mount");
        check(!BeastRideRules.canMount(false, true, false, false, false, false, false, false, true), "reject not beast");
        check(!BeastRideRules.canMount(true, false, false, false, false, false, false, false, true), "reject non-party");
        check(!BeastRideRules.canMount(true, true, true, false, false, false, false, false, true), "reject occupied");
        check(!BeastRideRules.canMount(true, true, false, true, false, false, false, false, true), "reject rider riding");
        check(!BeastRideRules.canMount(true, true, false, false, true, false, false, false, true), "reject rider beast");
        check(!BeastRideRules.canMount(true, true, false, false, false, true, false, false, true), "reject rider giant");
        check(!BeastRideRules.canMount(true, true, false, false, false, false, true, false, true), "reject busy");
        check(!BeastRideRules.canMount(true, true, false, false, false, false, false, true, true), "reject training");
        check(!BeastRideRules.canMount(true, true, false, false, false, false, false, false, false), "reject item without sneak");

        // 4. Verify Ấn Chuyển Mệnh recipe uses only Vanilla + solrpg ingredients
        Path recipePath = Path.of("Eclipse/resources/data/solrpg/recipe/an_chuyen_menh.json");
        if (Files.exists(recipePath)) {
            String json = Files.readString(recipePath);
            Matcher m = Pattern.compile("\"item\"\\s*:\\s*\"([^\"]+)\"").matcher(json);
            Set<String> items = new HashSet<>();
            while (m.find()) {
                String id = m.group(1);
                check(id.startsWith("minecraft:") || id.startsWith("solrpg:"), "non-vanilla/sol ingredient: " + id);
                items.add(id);
            }
            check(items.equals(Set.of(
                "minecraft:crying_obsidian",
                "solrpg:forge_flux",
                "solrpg:corona_catalyst",
                "minecraft:netherite_ingot"
            )), "exact Option A ingredients: " + items);
            check(json.contains("\"id\": \"solrpg:an_chuyen_menh\""), "recipe output is solrpg:an_chuyen_menh");
        }

        System.out.println("BeastRideTest PASS: mana/s rebalance, 3-beast seat geometry, party mount guards, Fate Seal Option A recipe");
    }
}
