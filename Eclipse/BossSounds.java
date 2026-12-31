package sol;

import java.util.Set;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Mob;

/**
 * Unified boss audio helper for all 20 V11 campaign bosses using Bò Sữa's
 * 130 original OGG assets (Wave 1: 101 core + planet cues; Wave 2: 29 signature moves).
 * Strictly one main cue per beat (no duplicate vanilla layering on dedicated OGGs).
 * Safe on both dedicated server and client.
 */
public final class BossSounds {
    private BossSounds() {}

    private static final Set<String> KNOWN_MODELS = Set.of(
        "mercurios", "vespera", "ares_varkhan", "jovian", "kronar", "ourion", "nereion", "gaia", "sol_aureon",
        "anulus", "typhon", "aethon",
        "mercury_door_keeper", "venus_breath_counter", "mars_war_boar", "jupiter_cyclops",
        "saturn_ember_guard", "uranus_dawnless_stag", "neptune_black_tide_guard", "earth_root_guard"
    );

    public static SoundEvent custom(String name) {
        return SoundEvent.createVariableRangeEvent(ResourceLocation.parse("solrpg:boss." + name));
    }

    private static String openKey(String model) {
        return switch (model) {
            case "ares_varkhan" -> "ares_roar";
            case "sol_aureon" -> "sol_p1_roar";
            default -> KNOWN_MODELS.contains(model) ? model + "_roar" : "guard_abyss_roar";
        };
    }

    private static boolean isGuard(String model) {
        return model.endsWith("_guard") || model.equals("mercury_door_keeper")
            || model.equals("venus_breath_counter") || model.equals("mars_war_boar")
            || model.equals("jupiter_cyclops") || model.equals("uranus_dawnless_stag");
    }

    public static void playOpen(ServerLevel l, Mob m, String model) {
        l.playSound(null, m.blockPosition(), custom(openKey(model)),
            SoundSource.HOSTILE, isGuard(model) ? 1.2f : 1.55f, 1.0f);
    }

    public static void playPhase(ServerLevel l, Mob m, String model, int phase) {
        if (model.equals("sol_aureon")) {
            l.playSound(null, m.blockPosition(), custom(phase >= 3 ? "sol_p3_roar" : "sol_p2_roar"),
                SoundSource.HOSTILE, 1.75f, 1.0f);
            return;
        }
        float pShift = phase >= 3 ? 0.88f : 1.06f;
        l.playSound(null, m.blockPosition(), custom(openKey(model)),
            SoundSource.HOSTILE, 1.55f, pShift);
    }

    public static SoundEvent hurtCustom(String model) {
        return KNOWN_MODELS.contains(model) ? custom(model + "_hurt") : SoundEvents.IRON_GOLEM_HURT;
    }

    public static SoundEvent deathCustom(String model) {
        return switch (model) {
            case "ares_varkhan" -> custom("ares_death");
            case "sol_aureon" -> custom("sol_death");
            default -> KNOWN_MODELS.contains(model) ? custom(model + "_death") : SoundEvents.IRON_GOLEM_DEATH;
        };
    }

    public static String planet(String model) {
        return switch (model) {
            case "mercurios", "mercury_door_keeper" -> "mercury";
            case "vespera", "venus_breath_counter" -> "venus";
            case "ares_varkhan", "mars_war_boar" -> "mars";
            case "jovian", "jupiter_cyclops" -> "jupiter";
            case "kronar", "anulus", "saturn_ember_guard" -> "saturn";
            case "ourion", "uranus_dawnless_stag" -> "uranus";
            case "nereion", "neptune_black_tide_guard" -> "neptune";
            case "gaia", "typhon", "earth_root_guard" -> "earth";
            default -> "sun";
        };
    }

    public static SoundEvent cue(String model, String beat) {
        return custom("cue_" + planet(model) + "_" + beat);
    }

    public static SoundEvent signatureStrike(String model, String moveId) {
        String key = switch (model + ":" + moveId) {
            case "mercurios:feathers" -> "v008_feather_release";
            case "mercurios:disc" -> "v011_black_disc";
            case "mercurios:eclipse" -> "v015_total_eclipse";
            case "vespera:attack" -> "v022_glass_shards";
            case "vespera:nhap_hon" -> "v026_porcelain_possession";
            case "vespera:van_anh" -> "v030_mirror_echo";
            case "ares_varkhan:spear_thrust" -> "v037_spear_pierce";
            case "ares_varkhan:shield_slam" -> "v039_shield_slam";
            case "ares_varkhan:legion" -> "v045_legion_chariot";
            case "jupiter_cyclops:anvil_smash" -> "v046_anvil_impact";
            case "jovian:staff_slam" -> "v052_thunder_staff";
            case "jovian:storm" -> "v055_storm_eye";
            case "jovian:judgment" -> "v060_heaven_judgment";
            case "kronar:heavy_scythe_sweep" -> "v075_epoch_scythe";
            case "kronar:break_chain" -> "v077_time_chain_break";
            case "kronar:epoch" -> "v083_epoch_collapse";
            case "ourion:constellation" -> "v091_constellation_link";
            case "ourion:meteor" -> "v094_meteor_frost";
            case "ourion:collapse_sky" -> "v098_sky_collapse";
            case "nereion:trident_thrust" -> "v105_trident_thrust";
            case "nereion:vortex" -> "v109_abyss_vortex";
            case "nereion:rage" -> "v113_ocean_rage";
            case "typhon:multibite" -> "v121_triple_jaw";
            case "gaia:branch_smash" -> "v129_branch_smash";
            case "gaia:thorn" -> "v130_thorn_eruption";
            case "gaia:bloom" -> "v136_world_bloom";
            case "sol_aureon:solar_slash" -> "v145_solar_slash";
            case "sol_aureon:beam" -> "v155_eclipse_beam";
            case "sol_aureon:final_sun_eruption" -> "v156_final_sun_impact";
            default -> null;
        };
        return key == null ? null : custom(key);
    }

    public static SoundEvent strikeCustom(String model) {
        return switch (model) {
            case "mercurios" -> custom("mercurios_strike");
            case "vespera" -> custom("vespera_strike");
            case "ares_varkhan" -> custom("ares_strike");
            case "jovian" -> custom("jovian_strike");
            case "kronar" -> custom("kronar_strike");
            case "ourion" -> custom("ourion_strike");
            case "nereion" -> custom("nereion_strike");
            case "gaia" -> custom("gaia_strike");
            case "sol_aureon" -> custom("sol_beam");
            default -> null;
        };
    }
}
