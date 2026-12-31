package sol;

import java.util.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/**
 * Dedicated weapon, armor, accessory, and progression-item drop tables for all 20 campaign bosses & guardians.
 * Replaces junk chest rolls (sol:conquest/3..6) and ensures both first-clear and rematch/free-boss kills are rewarding.
 */
final class BossLoot {
    enum Kind { GUARD, MINOR, LORD }

    record Profile(String id, Kind kind, int chapter, int fallbackTier, String materialId, List<String> exclusiveDrops, List<String> chase, List<String> core) {}

    record RollEntry(String itemId, int count, boolean isChase) {}

    static final Map<String, Profile> PROFILES = new LinkedHashMap<>();

    private static void add(String id, Kind kind, int chapter, int fallbackTier, String materialId, List<String> exclusiveDrops, List<String> chase, List<String> core) {
        PROFILES.put(id, new Profile(id, kind, chapter, fallbackTier, materialId, List.copyOf(exclusiveDrops), List.copyOf(chase), List.copyOf(core)));
    }

    static {
        // 8 Guardians (Hộ Vệ giữ chìa, chapters 0..7)
        add("mercury_door_keeper", Kind.GUARD, 0, 2, "solrpg:mat_mercury_keytooth",
            List.of("solrpg:guardian_key_mace"),
            List.of("fantasy_armor:old_knight_chestplate", "fantasy_armor:old_knight_helmet", "magistuarmory:iron_heavymace"),
            List.of("magistuarmory:iron_bastardsword", "magistuarmory:iron_heatershield", "simplyswords:iron_glaive", "simplyswords:iron_katana", "fantasy_armor:old_knight_leggings", "fantasy_armor:old_knight_boots", "artifacts:lucky_scarf", "aether:golden_ring"));

        add("venus_breath_counter", Kind.GUARD, 1, 3, "solrpg:mat_venus_bell_shard",
            List.of("solrpg:guardian_venom_bell"),
            List.of("simplyswords:diamond_scythe", "artifacts:antidote_vessel", "iceandfire:amphithere_macuahuitl"),
            List.of("simplyswords:diamond_twinblade", "iceandfire:silver_sword", "twilightforest:ironwood_helmet", "twilightforest:ironwood_chestplate", "twilightforest:ironwood_leggings", "twilightforest:ironwood_boots", "artifacts:panic_necklace", "too_many_bows:torchbearer"));

        add("mars_war_boar", Kind.GUARD, 2, 3, "solrpg:mat_mars_boar_tusk",
            List.of("solrpg:war_boar_helmet", "solrpg:war_boar_chestplate", "solrpg:war_boar_leggings", "solrpg:war_boar_boots"),
            List.of("wom:diamond_greataxe", "artifacts:feral_claws", "artifacts:power_glove"),
            List.of("magistuarmory:diamond_claymore", "simplyswords:diamond_greathammer", "simplyswords:diamond_halberd", "iceandfire:deathworm_yellow_helmet", "iceandfire:deathworm_yellow_chestplate", "iceandfire:deathworm_yellow_leggings", "iceandfire:deathworm_yellow_boots", "too_many_bows:hunter_bow"));

        add("jupiter_cyclops", Kind.GUARD, 3, 4, "solrpg:mat_jupiter_anvil_core",
            List.of("solrpg:guardian_storm_hammer"),
            List.of("aether:gravitite_sword", "artifacts:shock_pendant", "artifacts:cloud_in_a_bottle"),
            List.of("wom:diamond_staff", "aether:zanite_helmet", "aether:zanite_chestplate", "aether:zanite_leggings", "aether:zanite_boots", "too_many_bows:wind_bow", "too_many_bows:aethers_call", "fantasy_armor:silver_knight_chestplate"));

        add("saturn_ember_guard", Kind.GUARD, 4, 4, "solrpg:mat_saturn_ember_ash",
            List.of("solrpg:ember_guard_helmet", "solrpg:ember_guard_chestplate", "solrpg:ember_guard_leggings", "solrpg:ember_guard_boots"),
            List.of("cataclysm:black_steel_sword", "simplyswords:netherite_longsword", "artifacts:obsidian_skull"),
            List.of("twilightforest:steeleaf_helmet", "twilightforest:steeleaf_chestplate", "twilightforest:steeleaf_leggings", "twilightforest:steeleaf_boots", "fantasy_armor:ronin_chestplate", "artifacts:flame_pendant", "too_many_bows:flame_bow", "wom:obsidian_bracelet"));

        add("uranus_dawnless_stag", Kind.GUARD, 5, 5, "solrpg:mat_uranus_aurora_antler",
            List.of("solrpg:dawnless_helmet", "solrpg:dawnless_chestplate", "solrpg:dawnless_leggings", "solrpg:dawnless_boots"),
            List.of("simplyswords:frostfall", "simplybows:ice_bow/ice_bow", "too_many_bows:auroras_grace"),
            List.of("too_many_bows:cyroheart_bow", "twilightforest:arctic_helmet", "twilightforest:arctic_chestplate", "twilightforest:arctic_leggings", "twilightforest:arctic_boots", "aether:ice_ring", "aether:ice_pendant", "fantasy_armor:eclipse_soldier_chestplate"));

        add("neptune_black_tide_guard", Kind.GUARD, 6, 5, "solrpg:mat_neptune_claw_shell",
            List.of("solrpg:guardian_tide_shield"),
            List.of("cataclysm:coral_spear", "minecraft:trident", "wom:diamond_armbracelet"),
            List.of("simplybows:bubble_bow/bubble_bow", "too_many_bows:tidal_bow", "twilightforest:knightmetal_helmet", "twilightforest:knightmetal_chestplate", "twilightforest:knightmetal_leggings", "twilightforest:knightmetal_boots", "artifacts:charm_of_sinking", "artifacts:flippers"));

        add("earth_root_guard", Kind.GUARD, 7, 5, "solrpg:mat_earth_sprout_core",
            List.of("solrpg:worldroot_guard_helmet", "solrpg:worldroot_guard_chestplate", "solrpg:worldroot_guard_leggings", "solrpg:worldroot_guard_boots"),
            List.of("simplyswords:bramblethorn", "simplybows:earth_bow/earth_bow", "artifacts:cross_necklace"),
            List.of("simplybows:vine_bow/vine_bow", "simplybows:blossom_bow/blossom_bow", "too_many_bows:vitality_weaver", "artifacts:thorn_pendant", "fantasy_armor:dragonslayer_helmet", "fantasy_armor:dragonslayer_boots", "fantasy_armor:dragonslayer_leggings"));

        // 3 Seal Keepers (Kẻ Giữ Ấn, chapters 4, 7, 8 — share planet essence)
        add("anulus", Kind.MINOR, 4, 5, "solrpg:essence_kronar",
            List.of(),
            List.of("wom:blackstar", "too_many_bows:astral_bound"),
            List.of("simplyswords:netherite_glaive", "simplyswords:netherite_rapier", "wom:obsidian_bracelet", "fantasy_armor:eclipse_soldier_helmet", "fantasy_armor:eclipse_soldier_chestplate", "fantasy_armor:eclipse_soldier_leggings", "fantasy_armor:eclipse_soldier_boots", "artifacts:cross_necklace"));

        add("typhon", Kind.MINOR, 7, 6, "solrpg:essence_gaia",
            List.of(),
            List.of("wom:antitheus", "artifacts:vampiric_glove", "artifacts:withered_bracelet"),
            List.of("simplyswords:bramblethorn", "iceandfire:dragonbone_sword", "too_many_bows:dark_bow", "fantasy_armor:dragonslayer_helmet", "fantasy_armor:dragonslayer_chestplate", "fantasy_armor:dragonslayer_leggings", "fantasy_armor:dragonslayer_boots"));

        add("aethon", Kind.MINOR, 8, 6, "solrpg:essence_sol_aureon",
            List.of(),
            List.of("cataclysm:bulwark_of_the_flame", "simplyswords:emberblade", "aether:phoenix_bow"),
            List.of("too_many_bows:solar_bow", "iceandfire:dragonbone_sword_fire", "artifacts:fire_gauntlet", "artifacts:crystal_heart", "fantasy_armor:dragonslayer_chestplate"));

        // 9 Planet Lords (Chúa Tể, chapters 0..8)
        add("mercurios", Kind.LORD, 0, 3, "solrpg:essence_mercurios",
            List.of("solrpg:mercurios_disc"),
            List.of("cataclysm:gauntlet_of_guard", "wom:gesetz"),
            List.of("fantasy_armor:silver_knight_helmet", "fantasy_armor:silver_knight_chestplate", "fantasy_armor:silver_knight_leggings", "fantasy_armor:silver_knight_boots", "magistuarmory:diamond_claymore", "magistuarmory:diamond_estoc", "simplyswords:diamond_katana", "artifacts:power_glove", "wom:celerity_bracelet"));

        add("vespera", Kind.LORD, 1, 4, "solrpg:essence_vespera",
            List.of("solrpg:vespera_mirror_grimoire"),
            List.of("cataclysm:infernal_forge", "simplyswords:emberblade"),
            List.of("fantasy_armor:ronin_helmet", "fantasy_armor:ronin_chestplate", "fantasy_armor:ronin_leggings", "fantasy_armor:ronin_boots", "simplyswords:diamond_scythe", "too_many_bows:flame_bow", "artifacts:fire_gauntlet", "artifacts:antidote_vessel", "iceandfire:dragonbone_sword"));

        add("ares_varkhan", Kind.LORD, 2, 4, "solrpg:essence_ares",
            List.of("solrpg:ares_warbanner_spear"),
            List.of("cataclysm:gauntlet_of_bulwark", "wom:herrscher"),
            List.of("twilightforest:knightmetal_helmet", "twilightforest:knightmetal_chestplate", "twilightforest:knightmetal_leggings", "twilightforest:knightmetal_boots", "simplyswords:netherite_longsword", "simplyswords:netherite_glaive", "wom:diamond_greataxe", "artifacts:feral_claws", "too_many_bows:dragons_breath"));

        add("jovian", Kind.LORD, 3, 5, "solrpg:essence_jovian",
            List.of("solrpg:jovian_storm_grimoire"),
            List.of("cataclysm:astrape", "simplyswords:mjolnir", "simplyswords:thunderbrand"),
            List.of("aether:gravitite_sword", "iceandfire:dragonbone_sword_lightning", "too_many_bows:arc_heavens", "artifacts:shock_pendant", "artifacts:cloud_in_a_bottle", "fantasy_armor:eclipse_soldier_helmet", "fantasy_armor:eclipse_soldier_chestplate"));

        add("kronar", Kind.LORD, 4, 5, "solrpg:essence_kronar",
            List.of("solrpg:kronar_chrono_scythe"),
            List.of("cataclysm:wrath_of_the_desert", "wom:blackstar", "cataclysm:final_fractal"),
            List.of("simplybows:cosmic_bow/cosmic_bow", "too_many_bows:astral_bound", "too_many_bows:eventide", "fantasy_armor:eclipse_soldier_leggings", "fantasy_armor:eclipse_soldier_boots", "artifacts:obsidian_skull", "artifacts:cross_necklace"));

        add("ourion", Kind.LORD, 5, 6, "solrpg:essence_ourion",
            List.of("solrpg:ourion_star_grimoire"),
            List.of("cataclysm:cursed_bow", "iceandfire:dragonbone_sword_ice", "simplyswords:frostfall"),
            List.of("simplybows:ice_bow/ice_bow", "too_many_bows:auroras_grace", "aether:ice_ring", "aether:ice_pendant", "fantasy_armor:dragonslayer_helmet", "fantasy_armor:dragonslayer_boots", "artifacts:crystal_heart"));

        add("nereion", Kind.LORD, 6, 6, "solrpg:essence_nereion",
            List.of("solrpg:nereion_abyss_trident"),
            List.of("cataclysm:tidal_claws", "cataclysm:gauntlet_of_maelstrom"),
            List.of("cataclysm:coral_spear", "minecraft:trident", "too_many_bows:tidal_bow", "simplybows:bubble_bow/bubble_bow", "twilightforest:knightmetal_chestplate", "artifacts:vampiric_glove"));

        add("gaia", Kind.LORD, 7, 6, "solrpg:essence_gaia",
            List.of("solrpg:gaia_root_grimoire"),
            List.of("cataclysm:void_forge", "wom:antitheus", "too_many_bows:worldeater"),
            List.of("simplyswords:bramblethorn", "simplybows:earth_bow/earth_bow", "fantasy_armor:dragonslayer_chestplate", "fantasy_armor:dragonslayer_leggings", "artifacts:thorn_pendant", "artifacts:withered_bracelet", "artifacts:crystal_heart"));

        add("sol_aureon", Kind.LORD, 8, 6, "solrpg:essence_sol_aureon",
            List.of("solrpg:sol_eclipse_blade"),
            List.of("cataclysm:the_incinerator", "wom:solar", "cataclysm:bulwark_of_the_flame", "too_many_bows:godsplitter"),
            List.of("iceandfire:dragonbone_sword_fire", "aether:phoenix_bow", "simplyswords:emberblade", "minecraft:mace", "fantasy_armor:dragonslayer_chestplate", "artifacts:crystal_heart", "artifacts:vampiric_glove"));
    }

    static String pickDistinct(List<String> pool, Set<String> used, Random rng) {
        if (pool.isEmpty()) return null;
        int start = rng.nextInt(pool.size());
        for (int i = 0; i < pool.size(); i++) {
            String candidate = pool.get((start + i) % pool.size());
            if (used.add(candidate)) return candidate;
        }
        return null;
    }

    static int chestChance(Kind kind, boolean firstClear) {
        if (firstClear) return 100;
        return switch (kind) {
            case GUARD -> 25;
            case MINOR -> 30;
            case LORD -> 35;
        };
    }

    static List<RollEntry> roll(String bossId, boolean firstClear, Random rng) {
        Profile profile = PROFILES.get(bossId);
        if (profile == null) return List.of();
        List<RollEntry> out = new ArrayList<>();
        Set<String> used = new HashSet<>();

        switch (profile.kind()) {
            case GUARD -> {
                int matCount = firstClear ? 2 : (1 + rng.nextInt(2));
                out.add(new RollEntry(profile.materialId(), matCount, false));
                // 8% first / 5% rematch direct exclusive solrpg drop (paired with Reward Chest!)
                if (!profile.exclusiveDrops().isEmpty() && rng.nextInt(100) < (firstClear ? 8 : 5)) {
                    String excl = pickDistinct(profile.exclusiveDrops(), used, rng);
                    if (excl != null) out.add(new RollEntry(excl, 1, true));
                }
                int gearChance = firstClear ? 65 : 35;
                if (rng.nextInt(100) < gearChance) {
                    boolean gotChase = rng.nextInt(100) < (firstClear ? 25 : 20);
                    String first = pickDistinct(gotChase ? profile.chase() : profile.core(), used, rng);
                    if (first != null) out.add(new RollEntry(first, 1, gotChase));
                }
                if (profile.chapter() >= 4 || rng.nextInt(100) < 55) {
                    out.add(new RollEntry("solrpg:corona_catalyst", 1, false));
                }
                if (rng.nextInt(100) < 20) {
                    out.add(new RollEntry("solrpg:stat_reset_ash", 1, false));
                }
            }
            case MINOR -> {
                out.add(new RollEntry(profile.materialId(), 1, false));
                int gearChance = firstClear ? 75 : 45;
                if (rng.nextInt(100) < gearChance) {
                    boolean gotChase = rng.nextInt(100) < (firstClear ? 30 : 22);
                    String first = pickDistinct(gotChase ? profile.chase() : profile.core(), used, rng);
                    if (first != null) out.add(new RollEntry(first, 1, gotChase));
                }
                out.add(new RollEntry("solrpg:corona_catalyst", 1, false));
                if (rng.nextInt(100) < 60) {
                    out.add(new RollEntry("solrpg:primordial_dawn_core", 1, false));
                }
                if (rng.nextInt(100) < 30) {
                    out.add(new RollEntry("solrpg:stat_reset_ash", 1, false));
                }
                if (rng.nextInt(100) < 15) {
                    out.add(new RollEntry("solrpg:an_chuyen_menh", 1, false));
                }
            }
            case LORD -> {
                int matCount = firstClear ? 2 : (1 + rng.nextInt(2));
                out.add(new RollEntry(profile.materialId(), matCount, false));
                // 6% first / 4% rematch direct exclusive solrpg divine relic/weapon drop (paired with Reward Chest!)
                if (!profile.exclusiveDrops().isEmpty() && rng.nextInt(100) < (firstClear ? 6 : 4)) {
                    String excl = pickDistinct(profile.exclusiveDrops(), used, rng);
                    if (excl != null) out.add(new RollEntry(excl, 1, true));
                }
                int gearChance = firstClear ? 85 : 50;
                if (rng.nextInt(100) < gearChance) {
                    boolean gotChase = rng.nextInt(100) < (firstClear ? 30 : 24);
                    String first = pickDistinct(gotChase ? profile.chase() : profile.core(), used, rng);
                    if (first != null) out.add(new RollEntry(first, 1, gotChase));
                    if (firstClear && rng.nextInt(100) < 20) {
                        String extra = pickDistinct(profile.core(), used, rng);
                        if (extra != null) out.add(new RollEntry(extra, 1, false));
                    }
                }
                int catalysts = profile.chapter() >= 4 ? 2 : (1 + rng.nextInt(2));
                out.add(new RollEntry("solrpg:corona_catalyst", catalysts, false));
                if ("sol_aureon".equals(profile.id())) {
                    out.add(new RollEntry("solrpg:primordial_dawn_core", 1 + rng.nextInt(2), false));
                } else if (profile.chapter() >= 4 && (firstClear || rng.nextInt(100) < 60)) {
                    out.add(new RollEntry("solrpg:primordial_dawn_core", 1, false));
                }
                if (rng.nextInt(100) < 35) {
                    out.add(new RollEntry("solrpg:stat_reset_ash", 1, false));
                }
                int sealChance = "sol_aureon".equals(profile.id()) ? 25 : (profile.chapter() >= 3 ? 15 : 0);
                if (sealChance > 0 && rng.nextInt(100) < sealChance) {
                    out.add(new RollEntry("solrpg:an_chuyen_menh", 1, false));
                }
            }
        }
        return out;
    }

    static String resolveBossId(Mob m) {
        if (m instanceof SolBossEntity sb) {
            String model = sb.getModel();
            if (model != null && !model.isEmpty()) return model;
            if (sb.typeModel != null && !sb.typeModel.isEmpty()) return sb.typeModel;
        }
        String art = Conquest.persistent(m).getString("art");
        return art == null ? "" : art;
    }

    private static ItemStack materialize(RollEntry entry, Profile profile, Mob m, Set<Item> usedFallback) {
        ResourceLocation rl = ResourceLocation.tryParse(entry.itemId());
        if (rl != null) {
            Optional<Item> opt = BuiltInRegistries.ITEM.getOptional(rl);
            if (opt.isPresent() && opt.get() != net.minecraft.world.item.Items.AIR) {
                Item item = opt.get();
                usedFallback.add(item);
                return new ItemStack(item, Math.max(1, entry.count()));
            }
        }
        if (!entry.itemId().startsWith("solrpg:") && Finds.Loaded.READY) {
            Item fallback = Finds.pick(m.getRandom(), Math.clamp(profile.fallbackTier(), 1, 6), Finds.Site.BOSS, usedFallback);
            if (fallback != null) {
                usedFallback.add(fallback);
                return new ItemStack(fallback, 1);
            }
        }
        return ItemStack.EMPTY;
    }

    private static void grantStack(ServerPlayer p, ItemStack stack) {
        if (!p.getInventory().add(stack)) {
            ItemEntity drop = p.drop(stack, false);
            if (drop != null) {
                drop.setNoPickUpDelay();
                drop.setGlowingTag(true);
            }
        }
    }

    private static void notifyLoot(ServerPlayer p, List<ItemStack> stacks, boolean gotChase) {
        if (stacks.isEmpty()) return;
        MutableComponent msg = Component.literal("§6✦ Chiến lợi phẩm: ");
        int shown = Math.min(stacks.size(), 4);
        for (int i = 0; i < shown; i++) {
            if (i > 0) msg.append(Component.literal(" §7· "));
            ItemStack st = stacks.get(i);
            int grade = Finds.grade(st);
            int color = grade >= 0 && grade < Finds.COLOR.length ? Finds.COLOR[grade] : 0xFFE28A;
            MutableComponent name = st.getHoverName().copy().withColor(color);
            if (st.getCount() > 1) name.append(Component.literal(" x" + st.getCount()).withColor(0xE0E0E0));
            msg.append(name);
        }
        if (stacks.size() > shown) {
            msg.append(Component.literal(" §7(+" + (stacks.size() - shown) + ")"));
        }
        p.displayClientMessage(msg, true);
        p.playNotifySound(
            gotChase ? SoundEvents.UI_TOAST_CHALLENGE_COMPLETE : SoundEvents.AMETHYST_BLOCK_CHIME,
            SoundSource.PLAYERS, 0.9f, gotChase ? 1.0f : 1.15f
        );
    }

    static void award(Mob m, ServerLevel l, boolean firstClear) {
        String bossId = resolveBossId(m);
        Profile profile = PROFILES.get(bossId);
        if (profile == null) return;
        var d = Conquest.persistent(m);
        if (d.getBoolean("solLootPaid")) return;
        d.putBoolean("solLootPaid", true);

        List<ServerPlayer> recipients = new ArrayList<>();
        for (String key : d.getAllKeys()) {
            if (key.startsWith("in") && key.length() == 38) {
                try {
                    UUID uid = UUID.fromString(key.substring(2));
                    ServerPlayer q = l.getServer().getPlayerList().getPlayer(uid);
                    if (q != null && !q.isCreative() && !q.isSpectator()) recipients.add(q);
                } catch (IllegalArgumentException ignored) {}
            }
        }

        if (recipients.isEmpty() && m.getTags().contains("sol_free_boss")) {
            List<ServerPlayer> nearby = l.getEntitiesOfClass(ServerPlayer.class,
                new AABB(m.blockPosition()).inflate(48),
                q -> !q.isCreative() && !q.isSpectator());
            nearby.sort(Comparator.comparingDouble(q -> q.distanceToSqr(m)));
            if (!nearby.isEmpty()) {
                recipients.add(nearby.getFirst());
            } else {
                Random rng = new Random(m.getRandom().nextLong());
                Set<Item> used = new HashSet<>();
                for (RollEntry entry : roll(bossId, false, rng)) {
                    ItemStack st = materialize(entry, profile, m, used);
                    if (!st.isEmpty()) {
                        ItemEntity entity = new ItemEntity(l, m.getX(), m.getY() + 0.5, m.getZ(), st);
                        entity.setGlowingTag(true);
                        entity.setInvulnerable(true);
                        l.addFreshEntity(entity);
                    }
                }
                return;
            }
        }

        for (ServerPlayer p : recipients) {
            Random rng = new Random(m.getRandom().nextLong() ^ p.getUUID().getLeastSignificantBits());
            Set<Item> used = new HashSet<>();
            List<ItemStack> granted = new ArrayList<>();
            boolean gotChase = false;
            for (RollEntry entry : roll(bossId, firstClear, rng)) {
                ItemStack st = materialize(entry, profile, m, used);
                if (st.isEmpty()) continue;
                if (entry.isChase()) gotChase = true;
                grantStack(p, st);
                granted.add(st);
            }
            // Reward Chest goes straight into each participating player's inventory:
            // First clear: 100% | Rematch: 25% Guardian / 30% Minor / 35% Lord
            int chestChance = chestChance(profile.kind(), firstClear);
            if (rng.nextInt(100) < chestChance) {
                ItemStack chest = PlanetaryKatanas.makeChest(profile.chapter(), bossId);
                grantStack(p, chest);
                granted.add(chest);
                gotChase = true;
            }
            notifyLoot(p, granted, gotChase);
        }
    }
}
