package sol;

import com.google.gson.JsonParser;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

public final class BossGearTest {
    private static final List<String> REQUIRED_ITEMS = List.of(
        // 17 materials
        "mat_mercury_keytooth", "mat_venus_bell_shard", "mat_mars_boar_tusk", "mat_jupiter_anvil_core",
        "mat_saturn_ember_ash", "mat_uranus_aurora_antler", "mat_neptune_claw_shell", "mat_earth_sprout_core",
        "essence_mercurios", "essence_vespera", "essence_ares", "essence_jovian", "essence_kronar",
        "essence_ourion", "essence_nereion", "essence_gaia", "essence_sol_aureon",
        // 16 armor pieces
        "war_boar_helmet", "war_boar_chestplate", "war_boar_leggings", "war_boar_boots",
        "ember_guard_helmet", "ember_guard_chestplate", "ember_guard_leggings", "ember_guard_boots",
        "dawnless_helmet", "dawnless_chestplate", "dawnless_leggings", "dawnless_boots",
        "worldroot_guard_helmet", "worldroot_guard_chestplate", "worldroot_guard_leggings", "worldroot_guard_boots",
        // 4 guardian handhelds
        "guardian_key_mace", "guardian_venom_bell", "guardian_storm_hammer", "guardian_tide_shield",
        // 5 lord weapons
        "mercurios_disc", "ares_warbanner_spear", "kronar_chrono_scythe", "nereion_abyss_trident", "sol_eclipse_blade",
        // 4 lord magic relics
        "vespera_mirror_grimoire", "jovian_storm_grimoire", "ourion_star_grimoire", "gaia_root_grimoire"
    );

    public static void main(String[] args) throws Exception {
        Path res = Path.of("Eclipse", "resources");
        var vi = JsonParser.parseString(Files.readString(res.resolve("assets/solrpg/lang/vi_vn.json"), StandardCharsets.UTF_8)).getAsJsonObject();
        var en = JsonParser.parseString(Files.readString(res.resolve("assets/solrpg/lang/en_us.json"), StandardCharsets.UTF_8)).getAsJsonObject();

        assert vi.size() == en.size() : "VI/EN lang size mismatch: " + vi.size() + " vs " + en.size();
        for (String id : REQUIRED_ITEMS) {
            String key = "item.solrpg." + id;
            assert vi.has(key) : "Missing VI key: " + key;
            assert en.has(key) : "Missing EN key: " + key;
            assert Files.exists(res.resolve("assets/solrpg/models/item/" + id + ".json")) : "Missing item model: " + id;
            assert Files.exists(res.resolve("assets/solrpg/textures/item/" + id + ".png")) : "Missing item texture: " + id;
        }

        // Verify all 29 craftable items have valid recipes
        int craftable = 0;
        for (String id : REQUIRED_ITEMS) {
            if (id.startsWith("mat_") || id.startsWith("essence_")) continue;
            Path rec = res.resolve("data/solrpg/recipe/" + id + ".json");
            assert Files.exists(rec) : "Missing recipe JSON: " + id;
            var obj = JsonParser.parseString(Files.readString(rec, StandardCharsets.UTF_8)).getAsJsonObject();
            assert obj.getAsJsonObject("result").get("id").getAsString().equals("solrpg:" + id) : "Recipe result mismatch: " + id;
            craftable++;
        }
        assert craftable == 29 : "Expected 29 craftable boss items, got " + craftable;

        // Verify rebalanced recipe budgets (armor = 6 mat per set, lord relics = 5-6 essence, single netherite sword, no bell)
        for (String[] pair : new String[][]{
            {"war_boar", "solrpg:mat_mars_boar_tusk"},
            {"ember_guard", "solrpg:mat_saturn_ember_ash"},
            {"dawnless", "solrpg:mat_uranus_aurora_antler"},
            {"worldroot_guard", "solrpg:mat_earth_sprout_core"}
        }) {
            int total = 0;
            for (String slot : new String[]{"helmet", "chestplate", "leggings", "boots"}) {
                total += countIngredient(res.resolve("data/solrpg/recipe/" + pair[0] + "_" + slot + ".json"), pair[1]);
            }
            assert total == 6 : pair[0] + " armor set should cost 6 " + pair[1] + ", got " + total;
        }
        assert countIngredient(res.resolve("data/solrpg/recipe/guardian_venom_bell.json"), "minecraft:bell") == 0 : "guardian_venom_bell must not require minecraft:bell";
        assert countIngredient(res.resolve("data/solrpg/recipe/sol_eclipse_blade.json"), "minecraft:netherite_sword") == 1 : "sol_eclipse_blade must require exactly 1 netherite_sword";
        for (String[] pair : new String[][]{
            {"mercurios_disc", "solrpg:essence_mercurios", "8"},
            {"vespera_mirror_grimoire", "solrpg:essence_vespera", "8"},
            {"ares_warbanner_spear", "solrpg:essence_ares", "9"},
            {"jovian_storm_grimoire", "solrpg:essence_jovian", "9"},
            {"kronar_chrono_scythe", "solrpg:essence_kronar", "10"},
            {"ourion_star_grimoire", "solrpg:essence_ourion", "10"},
            {"nereion_abyss_trident", "solrpg:essence_nereion", "10"},
            {"gaia_root_grimoire", "solrpg:essence_gaia", "12"},
            {"sol_eclipse_blade", "solrpg:essence_sol_aureon", "15"},
        }) {
            int got = countIngredient(res.resolve("data/solrpg/recipe/" + pair[0] + ".json"), pair[1]);
            int want = Integer.parseInt(pair[2]);
            assert got == want : pair[0] + " should cost " + want + " " + pair[1] + ", got " + got;
        }

        // Verify Dawnless 2-piece mana discount math
        assert Math.abs(BossGear.manaCostFor("dawnless", 1, 20f) - 20f) < 1e-4f : "1p dawnless should not discount";
        assert Math.abs(BossGear.manaCostFor("dawnless", 2, 20f) - 17.6f) < 1e-4f : "2p dawnless should discount 12%";
        assert Math.abs(BossGear.manaCostFor("dawnless", 4, 20f) - 17.6f) < 1e-4f : "4p dawnless should discount 12%";

        // Verify review fixes: long frost ticks, cooldown rollback, EpicFightCompat dodge/parry hooks, MagicDamage.cap
        UUID testUid = UUID.randomUUID();
        long hugeTick = 3_000_000_000L; // > Integer.MAX_VALUE
        assert BossGear.addFrostRaw(testUid, hugeTick, 1) == 1 : "Frost stack 1 at large tick failed";
        assert BossGear.addFrostRaw(testUid, hugeTick + 20L, 1) == 2 : "Frost stack 2 at large tick failed";
        assert BossGear.addFrostRaw(testUid, hugeTick + 200L, 1) == 1 : "Frost stack should reset after expiry";
        assert BossGear.isReady(testUid, "ourion_star_grimoire_rmb", 100L) : "Fresh CD should be ready";
        assert BossGear.checkCdRaw(testUid, "ourion_star_grimoire_rmb", 100L, 240) : "First checkCd should succeed";
        assert !BossGear.isReady(testUid, "ourion_star_grimoire_rmb", 200L) : "Active CD should not be ready";
        BossGear.rollbackCd(testUid, "ourion_star_grimoire_rmb");
        assert BossGear.isReady(testUid, "ourion_star_grimoire_rmb", 200L) : "Rollback CD should restore readiness";
        for(boolean storm:new boolean[]{false,true}){
            int hits=0;
            for(int tick=BossGear.fieldDelay(storm);tick<=BossGear.fieldLast(storm);tick+=BossGear.FIELD_INTERVAL){
                assert tick==(storm?30:10+12*hits);
                hits++;
            }
            assert hits==(storm?1:5);
            assert BossGear.fieldRadius(storm)==(storm?5f:4.5f);
            assert Math.abs(hits*BossGear.fieldDamage(storm,false)-(storm?28:27.5))<.001;
            assert BossGear.fieldDamage(storm,true)==(storm?34f:5.5f);
        }
        // Multi-stat scaling checks
        assert sol.magic.SolPlayerMagic.healPowerRaw(0, 0) == 1.0f;
        assert sol.magic.SolPlayerMagic.healPowerRaw(20, 10) > 1.8f;
        assert sol.magic.SolPlayerMagic.healPowerRaw(200, 200) <= 2.6f;
        float sr = sol.magic.SolPlayerMagic.shieldReductionRaw(0.40f, 30, 40f, 20, 0.72f);
        assert sr > 0.40f && sr <= 0.72f;
        assert sol.magic.SolPlayerMagic.shieldHpRaw(4f, 20, 20f) > 8f;
        assert sol.magic.SolPlayerMagic.shieldHpRaw(10f, 200, 200f) <= 24f;
        assert sol.magic.SolPlayerMagic.secondaryDamageBonus("katana_mars", 0, 10, 0, 0) < 10 * 0.04f;
        assert Math.abs(sol.magic.SolPlayerMagic.secondaryDamageBonus("sol_roc", 0, 10, 0, 0) - 0.12f) < 1e-6f;
        assert Math.abs(sol.magic.SolPlayerMagic.secondaryDamageBonus("sol_cat_khong_gian", 0, 10, 0, 0) - 0.12f) < 1e-6f;
        for (String mindSchool : new String[]{"sol_gio", "sol_loi", "sol_dich_chuyen", "sol_phan_than", "sol_to_tuyen"}) {
            assert Math.abs(sol.magic.SolPlayerMagic.secondaryDamageBonus(mindSchool, 0, 0, 0, 10) - 0.10f) < 1e-6f : mindSchool;
        }
        assert Math.abs(Sol.bowPowerBonus(40, 12f) - 6.0f) < 1e-6f;
        assert Math.abs(Sol.bowPowerBonus(40, 1.5f) - 1.5f) < 1e-6f;
        assert Math.abs(Sol.bowPowerBonus(60, 10f) - 7.5f) < 1e-6f;
        assert Sol.bowPowerBonus(0, 10f) == 0f;
        assert BossGear.insideWave(1.65,-2.65);
        assert !BossGear.insideWave(-.66,0);
        assert !BossGear.insideWave(0,2.66);
        assert BossGear.VERDICT_DELAY==14;
        assert BossGear.insideField(4.5,0,BossGear.VERDICT_RADIUS);
        assert !BossGear.insideField(3.2,3.2,BossGear.VERDICT_RADIUS);
        assert !BossGear.insideField(0,-4.51,BossGear.VERDICT_RADIUS);
        assert BossGear.insideField(3,4,5);
        assert !BossGear.insideField(4,4,5);
        BossGear.clearPlayer(testUid);

        String efSrc = Files.readString(Path.of("Eclipse", "EpicFightCompat.java"), StandardCharsets.UTF_8);
        assert efSrc.contains("BossGear.onDodge(") : "EpicFightCompat must call BossGear.onDodge";
        assert efSrc.contains("BossGear.onParry(") : "EpicFightCompat must call BossGear.onParry";
        String bgSrc = Files.readString(Path.of("Eclipse", "BossGear.java"), StandardCharsets.UTF_8);
        assert bgSrc.contains("MagicDamage.cap(") : "BossGear.deal must route through MagicDamage.cap";

        System.out.println("BossGearTest OK (46 items, 29 recipes, 7 review fixes, VI/EN=" + vi.size() + ")");
    }

    private static int countIngredient(Path recipePath, String itemId) throws Exception {
        var obj = JsonParser.parseString(Files.readString(recipePath, StandardCharsets.UTF_8)).getAsJsonObject();
        if(obj.has("ingredients")){
            int sum=0;
            for(var ingredient:obj.getAsJsonArray("ingredients")){
                String name=ingredient.getAsJsonObject().get("item").getAsString();
                if(name.equals(itemId))sum++;
                if(name.startsWith("solrpg:pressed_"))sum+=countIngredient(recipePath.resolveSibling(name.substring(7)+".json"),itemId);
            }
            return sum;
        }
        var key = obj.getAsJsonObject("key");
        int count = 0;
        for (var el : obj.getAsJsonArray("pattern")) {
            String row = el.getAsString();
            for (int i = 0; i < row.length(); i++) {
                char c = row.charAt(i);
                if (c == ' ') continue;
                var entry = key.getAsJsonObject(String.valueOf(c));
                if (entry != null && itemId.equals(entry.get("item").getAsString())) count++;
            }
        }
        return count;
    }
}
