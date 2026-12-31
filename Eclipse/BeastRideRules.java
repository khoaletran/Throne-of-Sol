package sol;

/** Pure Java rules for Beast Form sustained mana drain and party-only riding. */
public final class BeastRideRules {
    private BeastRideRules() {}

    public static final float GROUND_MANA_PER_TICK = 0.175f; // 3.5 mana/s (Fenrir, Nemea, Roc grounded)
    public static final float ROC_AIR_MANA_PER_TICK = 0.275f; // 5.5 mana/s (Roc airborne)
    public static final float RIDER_EXTRA_MANA_PER_TICK = 0.05f; // +1.0 mana/s when carrying a teammate
    public static final int ROC_SAFE_FALL_TICKS = 100; // 5s Slow Falling on mid-air dismount/revert

    public static float manaPerTick(String powerId, boolean airborne, boolean carrying) {
        float base = ("sol_roc".equals(powerId) && airborne) ? ROC_AIR_MANA_PER_TICK : GROUND_MANA_PER_TICK;
        return carrying ? base + RIDER_EXTRA_MANA_PER_TICK : base;
    }

    public static double seatHeight(String powerId, float scale) {
        double s = Math.clamp(scale, 0.5f, 3.0f);
        if ("sol_nemea".equals(powerId)) return 1.50 * s;
        if ("sol_roc".equals(powerId)) return 1.42 * s;
        return 1.38 * s; // sol_fenrir default
    }

    public static double seatBackOffset(String powerId, float scale) {
        double s = Math.clamp(scale, 0.5f, 3.0f);
        if ("sol_nemea".equals(powerId)) return -0.28 * s;
        if ("sol_roc".equals(powerId)) return -0.20 * s;
        return -0.24 * s; // sol_fenrir default
    }

    public static boolean canMount(
        boolean beastTransformed,
        boolean sameParty,
        boolean beastHasPassenger,
        boolean riderPassenger,
        boolean riderTransformed,
        boolean riderEnlarged,
        boolean eitherBusy,
        boolean eitherTraining,
        boolean emptyHandOrSneak
    ) {
        return beastTransformed
            && sameParty
            && !beastHasPassenger
            && !riderPassenger
            && !riderTransformed
            && !riderEnlarged
            && !eitherBusy
            && !eitherTraining
            && emptyHandOrSneak;
    }
}
