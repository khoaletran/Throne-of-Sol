package solhab;

/** Pure-Java spawn density and planet/biome roster rules for Wildlife (unit-testable offline). */
public final class WildlifeRules {
    public static final int TICK_INTERVAL = 60; // 3.0s per spawn attempt (clean multiple of 20t gate, was 100t / 5s)
    public static final int PASSIVE_CAP = 8;    // quiet + defensive separate cap so they never starve enemies
    public static final int MIN_SUPPORT_BLOCKS = 2; // relaxed from 3 so hills/forests spawn reliably
    public static final int MIN_DIST = 20;
    public static final int MAX_DIST = 42;
    public static final int ENEMY_RADIUS = 56;
    public static final int ELITE_CHANCE_PCT = 12;

    /** Separate enemy cap in 56-block radius: 14 day, 18 night, +3 per extra nearby player (cap 24). */
    public static int enemyCap(boolean night, int nearbyPlayers) {
        int base = night ? 18 : 14;
        int extra = Math.max(0, nearbyPlayers - 1) * 3;
        return Math.min(24, base + extra);
    }

    /** Hostile roll chance %: 55% day, 75% night (was 30% flat). */
    public static int enemyRollPct(boolean night) {
        return night ? 75 : 55;
    }

    /** Pack size for hostile spawns: 2-3 mobs per encounter (never exceeds remaining cap). */
    public static int packSize(int roll0to99, int remainingCap) {
        if (remainingCap <= 0) return 0;
        int wanted = roll0to99 < 45 ? 3 : 2;
        return Math.min(wanted, remainingCap);
    }

    /** Planet-themed enemy pools (index 0..8 matching Habitats.worlds + sol:nhat). First entry is always vanilla fallback. */
    public static String[] planetEnemies(int planetIndex, String biomeId) {
        if (planetIndex == 7) return overworldBiomeEnemies(biomeId);
        return switch (planetIndex) {
            case 0 -> new String[]{ // Mercury (volcanic/basalt forge)
                "magma_cube", "cataclysm:ignited_berserker", "cataclysm:ignited_revenant",
                "twilightforest:fire_beetle", "twilightforest:carminite_ghastling", "blaze", "piglin"
            };
            case 1 -> new String[]{ // Venus (toxic/sulfur/copper)
                "cave_spider", "twilightforest:slime_beetle", "twilightforest:pinch_beetle",
                "twilightforest:swarm_spider", "mowziesmobs:naga", "aether:aechor_plant", "bogged", "blaze"
            };
            case 2 -> new String[]{ // Mars (red war desert)
                "husk", "cataclysm:koboleton", "mowziesmobs:umvuthana", "mowziesmobs:umvuthana_raptor",
                "iceandfire:deathworm", "twilightforest:minotaur", "twilightforest:redcap", "pillager"
            };
            case 3 -> new String[]{ // Jupiter (storm/sky)
                "breeze", "aether:zephyr", "aether:cockatrice", "aether:blue_swet",
                "aether:golden_swet", "aether:sentry", "iceandfire:stymphalian_bird", "twilightforest:wraith"
            };
            case 4 -> new String[]{ // Saturn (ancient ruins/time/dread)
                "enderman", "cataclysm:the_watcher", "cataclysm:draugr", "cataclysm:elite_draugr",
                "iceandfire:dread_thrall", "iceandfire:dread_ghoul", "twilightforest:death_tome", "twilightforest:carminite_golem"
            };
            case 5 -> new String[]{ // Uranus (eternal frost)
                "stray", "twilightforest:winter_wolf", "twilightforest:yeti",
                "twilightforest:stable_ice_core", "twilightforest:unstable_ice_core",
                "iceandfire:dread_beast", "cataclysm:draugr", "cataclysm:aptrgangr"
            };
            case 6 -> new String[]{ // Neptune (abyssal ocean)
                "drowned", "cataclysm:deepling", "cataclysm:deepling_brute", "cataclysm:deepling_angler",
                "cataclysm:deepling_priest", "cataclysm:coralssus", "iceandfire:siren", "guardian"
            };
            case 8 -> new String[]{ // Sun (final solar forge)
                "wither_skeleton", "cataclysm:ignited_berserker", "cataclysm:ignited_revenant",
                "twilightforest:fire_beetle", "twilightforest:carminite_golem", "blaze", "magma_cube"
            };
            default -> new String[]{"zombie", "skeleton", "pillager"};
        };
    }

    /** Overworld biome-aware enemy pools using all 5 mob mods + vanilla fallback. */
    public static String[] overworldBiomeEnemies(String biomeId) {
        String b = biomeId == null ? "" : biomeId.toLowerCase();
        if (b.contains("desert") || b.contains("badlands") || b.contains("mesa") || b.contains("savanna")) {
            return new String[]{
                "husk", "cataclysm:koboleton", "mowziesmobs:umvuthana", "mowziesmobs:umvuthana_raptor",
                "iceandfire:deathworm", "iceandfire:cockatrice", "pillager"
            };
        }
        if (b.contains("swamp") || b.contains("mangrove") || b.contains("jungle") || b.contains("bamboo")) {
            return new String[]{
                "bogged", "mowziesmobs:foliaath", "mowziesmobs:naga", "twilightforest:slime_beetle",
                "twilightforest:skeleton_druid", "twilightforest:pinch_beetle", "iceandfire:stymphalian_bird"
            };
        }
        if (b.contains("snow") || b.contains("ice") || b.contains("frozen") || b.contains("grove") || b.contains("peaks") || b.contains("taiga")) {
            return new String[]{
                "stray", "twilightforest:winter_wolf", "twilightforest:yeti", "twilightforest:stable_ice_core",
                "iceandfire:dread_thrall", "cataclysm:draugr", "breeze"
            };
        }
        if (b.contains("ocean") || b.contains("beach") || b.contains("river")) {
            return new String[]{
                "drowned", "cataclysm:deepling", "cataclysm:deepling_brute", "cataclysm:deepling_angler",
                "iceandfire:siren", "bogged"
            };
        }
        return new String[]{
            "zombie", "mowziesmobs:foliaath", "twilightforest:redcap", "twilightforest:kobold",
            "twilightforest:skeleton_druid", "iceandfire:troll", "aether:blue_swet", "pillager", "vindicator"
        };
    }

    /** Flying/hovering mobs spawn elevated so they don't clip into terrain. */
    public static int aerialLift(String id) {
        return switch (id) {
            case "aether:aerwhale", "aether:zephyr" -> 10;
            case "mowziesmobs:naga", "iceandfire:stymphalian_bird", "twilightforest:carminite_ghastling", "twilightforest:wraith" -> 6;
            default -> 0;
        };
    }
}
