package sol;

import com.google.gson.JsonParser;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;

public final class RealmProgressionTest {
    private static final List<String> NEW_ITEMS = List.of(
        "nether_hearth_core", "void_solar_seal",
        "shard_mercury", "shard_venus", "shard_mars", "shard_jupiter",
        "shard_saturn", "shard_uranus", "shard_neptune", "shard_earth"
    );
    private static final Set<String> NETHER_MATS = Set.of(
        "minecraft:blaze_rod", "minecraft:ghast_tear", "minecraft:magma_cream",
        "minecraft:crying_obsidian", "minecraft:nether_wart_block", "minecraft:netherite_scrap"
    );
    private static final Set<String> END_MATS = Set.of(
        "minecraft:dragon_breath", "minecraft:popped_chorus_fruit", "minecraft:shulker_shell"
    );
    private static final Set<String> T2_SHARDS = Set.of(
        "solrpg:shard_mercury", "solrpg:shard_venus", "solrpg:shard_mars"
    );
    private static final Set<String> T3_SHARDS = Set.of(
        "solrpg:shard_saturn", "solrpg:shard_uranus", "solrpg:shard_neptune", "solrpg:shard_earth"
    );
    private static final String[] RACES = {
        "human", "avian", "dwarf", "frost", "stone", "tide", "elf", "demon", "dragon"
    };

    public static void main(String[] args) throws Exception {
        Path res = Path.of("Eclipse", "resources");
        var vi = JsonParser.parseString(Files.readString(res.resolve("assets/solrpg/lang/vi_vn.json"), StandardCharsets.UTF_8)).getAsJsonObject();
        var en = JsonParser.parseString(Files.readString(res.resolve("assets/solrpg/lang/en_us.json"), StandardCharsets.UTF_8)).getAsJsonObject();
        assert vi.size() == en.size() : "VI/EN mismatch";

        for (String id : NEW_ITEMS) {
            assert vi.has("item.solrpg." + id) : "Missing VI key: " + id;
            assert en.has("item.solrpg." + id) : "Missing EN key: " + id;
            assert Files.exists(res.resolve("assets/solrpg/textures/item/" + id + ".png")) : "Missing icon: " + id;
            assert Files.exists(res.resolve("assets/solrpg/models/item/" + id + ".json")) : "Missing model: " + id;
        }

        // Verify 2 gate recipes
        var rNether = counts(res.resolve("data/solrpg/recipe/nether_hearth_core.json"));
        assert rNether.getOrDefault("minecraft:blaze_rod", 0) == 4 : "nether_hearth_core blaze_rod";
        assert rNether.getOrDefault("minecraft:netherite_scrap", 0) == 2 : "nether_hearth_core scrap";
        var rEnd = counts(res.resolve("data/solrpg/recipe/void_solar_seal.json"));
        assert rEnd.getOrDefault("minecraft:dragon_breath", 0) == 1 : "void_solar_seal breath";
        assert rEnd.getOrDefault("minecraft:shulker_shell", 0) == 2 : "void_solar_seal shulker";
        assert rEnd.getOrDefault("minecraft:nether_star", 0) == 1 : "void_solar_seal star";

        // Verify all 18 race evolution recipes
        for (String race : RACES) {
            var c2 = counts(res.resolve("data/solrpg/recipe/upg_" + race + "_t2.json"));
            assert c2.keySet().stream().anyMatch(NETHER_MATS::contains) : race + " T2 missing Nether mat";
            int s2 = T2_SHARDS.stream().mapToInt(k -> c2.getOrDefault(k, 0)).sum();
            assert s2 == 2 : race + " T2 must require 2 Ch.1-3 shards, got " + s2;

            var c3 = counts(res.resolve("data/solrpg/recipe/upg_" + race + "_t3.json"));
            assert c3.keySet().stream().anyMatch(END_MATS::contains) : race + " T3 missing End mat";
            int s3 = T3_SHARDS.stream().mapToInt(k -> c3.getOrDefault(k, 0)).sum();
            assert s3 == 2 : race + " T3 must require 2 Ch.5-8 shards, got " + s3;
        }

        // Verify external boss chest drop rates
        assert RealmProgression.externalBossChestChance(1, false) == 0 : "T1 non-native should be 0%";
        assert RealmProgression.externalBossChestChance(1, true) == 15 : "T1 native should be 15%";
        assert RealmProgression.externalBossChestChance(2, true) == 35 : "T2 should be 35%";
        assert RealmProgression.externalBossChestChance(3, true) == 65 : "T3 should be 65%";
        assert RealmProgression.externalBossChestChance(4, true) == 100 : "T4 should be 100%";

        // Verify Finds.chapterForDimension handles sol:*, bang, nether, end without triggering MC bootstrap
        String findsSrc = Files.readString(Path.of("Eclipse", "Finds.java"), StandardCharsets.UTF_8);
        assert findsSrc.contains("\"sol\".equals(dim.getNamespace())") : "Finds must check sol namespace";
        assert findsSrc.contains("case \"bang\"->5;") : "Finds must map sol:bang -> 5";
        assert findsSrc.contains("\"the_nether\".equals(dim.getPath())") : "Finds must map the_nether";
        assert findsSrc.contains("\"the_end\".equals(dim.getPath())") : "Finds must map the_end";
        assert findsSrc.contains("RealmProgression.planetIndex(") : "Finds must drop planet shards inside planet realms";

        System.out.println("RealmProgressionTest OK (10 items, 2 gates, 18 race recipes, ext boss chests 15/35/65/100%)");
    }

    private static Map<String, Integer> counts(Path p) throws Exception {
        var obj = JsonParser.parseString(Files.readString(p, StandardCharsets.UTF_8)).getAsJsonObject();
        var key = obj.getAsJsonObject("key");
        Map<String, Integer> out = new HashMap<>();
        for (var el : obj.getAsJsonArray("pattern")) {
            String row = el.getAsString();
            for (int i = 0; i < row.length(); i++) {
                char ch = row.charAt(i);
                if (ch == ' ') continue;
                String id = key.getAsJsonObject(String.valueOf(ch)).get("item").getAsString();
                out.merge(id, 1, Integer::sum);
            }
        }
        return out;
    }
}
