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
            case 0 -> new String[]{"magma_cube", "cataclysm:ignited_berserker", "blaze", "piglin"};             // Mercury (volcanic/basalt)
            case 1 -> new String[]{"cave_spider", "bogged", "blaze", "witch"};                                  // Venus (toxic/sulfur)
            case 2 -> new String[]{"husk", "cataclysm:koboleton", "pillager", "vindicator"};                    // Mars (red war desert)
            case 3 -> new String[]{"breeze", "aether:zephyr", "skeleton", "witch"};                             // Jupiter (storm/sky)
            case 4 -> new String[]{"enderman", "cataclysm:the_watcher", "husk", "vindicator"};                  // Saturn (ancient ruins/time)
            case 5 -> new String[]{"stray", "skeleton", "breeze", "aether:zephyr"};                             // Uranus (eternal frost)
            case 6 -> new String[]{"drowned", "cataclysm:deepling", "bogged", "guardian"};                      // Neptune (abyssal ocean)
            case 8 -> new String[]{"wither_skeleton", "blaze", "cataclysm:ignited_berserker", "magma_cube"};    // Sun (final solar forge)
            default -> new String[]{"zombie", "skeleton", "pillager"};
        };
    }

    /** Overworld biome-aware enemy pools so desert/snow/swamp/ocean/forest each spawn fitting mobs. */
    public static String[] overworldBiomeEnemies(String biomeId) {
        String b = biomeId == null ? "" : biomeId.toLowerCase();
        if (b.contains("desert") || b.contains("badlands") || b.contains("mesa") || b.contains("savanna")) {
            return new String[]{"husk", "cataclysm:koboleton", "pillager", "spider"};
        }
        if (b.contains("swamp") || b.contains("mangrove") || b.contains("jungle") || b.contains("bamboo")) {
            return new String[]{"bogged", "mowziesmobs:foliaath", "witch", "cave_spider"};
        }
        if (b.contains("snow") || b.contains("ice") || b.contains("frozen") || b.contains("grove") || b.contains("peaks") || b.contains("taiga")) {
            return new String[]{"stray", "skeleton", "pillager", "breeze"};
        }
        if (b.contains("ocean") || b.contains("beach") || b.contains("river")) {
            return new String[]{"drowned", "cataclysm:deepling", "skeleton", "bogged"};
        }
        return new String[]{"zombie", "skeleton", "pillager", "mowziesmobs:foliaath", "vindicator"};
    }
}
