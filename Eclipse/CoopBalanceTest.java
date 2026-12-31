package sol;

public final class CoopBalanceTest {
    static void check(boolean ok, String msg) {
        if (!ok) throw new AssertionError(msg);
    }

    public static void main(String[] args) {
        // 1. SoulScale invariants (Solo untouched, co-op strictly scaling, config mult keeps Solo = 1.0)
        for (int rank = 0; rank <= 6; rank++) {
            check(SoulScale.hp(rank, 1) == 1.0, "solo hp rank " + rank);
            check(SoulScale.hp(rank, 1, 2.5) == 1.0, "solo hp cfg rank " + rank);
            for (int n = 2; n <= 12; n++) {
                check(SoulScale.hp(rank, n) > SoulScale.hp(rank, n - 1), "hp monotonic rank=" + rank + " n=" + n);
            }
        }
        check(Math.abs(SoulScale.hp(5, 2) - 2.85) < 1e-9, "lord 2P hp");
        check(Math.abs(SoulScale.hp(5, 3) - 5.00) < 1e-9, "lord 3P hp");
        check(Math.abs(SoulScale.hp(5, 4) - 7.40) < 1e-9, "lord 4P hp");
        check(Math.abs(SoulScale.hp(4, 4) - 6.40) < 1e-9, "guard 4P hp");
        check(Math.abs(SoulScale.hp(3, 4) - 5.75) < 1e-9, "minor 4P hp");
        check(SoulScale.attack(1) == 1.0 && SoulScale.attack(1, 3.0) == 1.0, "solo atk");
        for (int n = 2; n <= 12; n++) {
            check(SoulScale.attack(n) > SoulScale.attack(n - 1), "atk monotonic n=" + n);
            check(SoulScale.posture(n) > SoulScale.posture(n - 1), "posture monotonic n=" + n);
        }
        check(SoulScale.posture(1) == 100 && SoulScale.posture(2) == 210 && SoulScale.posture(4) == 480 && SoulScale.posture(12) == 1600, "posture values");
        check(SoulScale.rest(20, 1) == 20 && SoulScale.rest(20, 2) == 18 && SoulScale.rest(20, 4) == 16 && SoulScale.rest(20, 6) == 14 && SoulScale.rest(20, 8) == 13, "rest cadence");
        check(SoulScale.rest(3, 12) >= 3, "rest floor");

        // 2. BossBalance over-level scaling + effectivePartyLevel + Estus fatigue
        check(BossBalance.baseLevel("mercurios") == 6, "mercurios baseLv");
        check(BossBalance.baseLevel("mercury_door_keeper") == 4, "mercury guard baseLv");
        check(BossBalance.baseLevel("anulus") == 27, "anulus minor baseLv");
        check(BossBalance.baseLevel("sol_aureon") == 50, "sol_aureon baseLv");
        check(BossBalance.effectivePartyLevel(20, 20.0) == 20, "effLv uniform");
        check(BossBalance.effectivePartyLevel(30, 15.0) == 24, "effLv weighted 0.6/0.4");
        check(BossBalance.overLevelExcess("mercurios", 8) == 0, "grace buffer +2");
        check(BossBalance.overLevelExcess("mercurios", 9) == 1, "excess starts at +3");
        check(BossBalance.overLevelHpMult("mercurios", 8) == 1.0, "hp mult in grace");
        check(BossBalance.overLevelAtkMult("mercurios", 8) == 1.0, "atk mult in grace");
        check(BossBalance.overLevelPostureMult("mercurios", 8) == 1.0, "posture mult in grace");
        double hp10 = BossBalance.overLevelHpMult("mercurios", 18); // excess = 10 -> 1 + 0.8 + 0.25 = 2.05
        check(Math.abs(hp10 - 2.05) < 1e-9, "overlevel hp ex=10: " + hp10);
        double atk10 = BossBalance.overLevelAtkMult("mercurios", 18); // excess = 10 -> 1.45
        check(Math.abs(atk10 - 1.45) < 1e-9, "overlevel atk ex=10: " + atk10);
        double pos10 = BossBalance.overLevelPostureMult("mercurios", 18); // excess = 10 -> 1.20
        check(Math.abs(pos10 - 1.20) < 1e-9, "overlevel posture ex=10: " + pos10);
        check(BossBalance.overLevelHpMult("mercurios", 50) <= 4.0, "overlevel hp cap");
        check(BossBalance.overLevelAtkMult("mercurios", 50) <= 2.10, "overlevel atk cap");
        check(BossBalance.overLevelPostureMult("mercurios", 50) <= 1.40, "overlevel posture cap");
        check(BossBalance.overLevelHpMult("mercurios", 18, 1.5) > hp10, "overlevel hp cfg scale");
        check(BossBalance.overLevelAtkMult("mercurios", 18, 1.5) > atk10, "overlevel atk cfg scale");

        // Elden damage check: over-leveled player still takes meaningful damage when over-level scaling is on
        double baseAtk = BossBalance.bossAttackRating("vespera", true, false, 28, 1, false, false, false, 4, 1.0);
        double scaledAtk = BossBalance.bossAttackRating("vespera", true, false, 28, 1, false, false, false, 4, 1.0, 25, 1.0, 1.0);
        double def = BossBalance.playerFlatDef(25, 12, false);
        double neg = BossBalance.negation(20, 8, -1);
        float dmgOld = BossBalance.computeEldenBossDamage(baseAtk, def, neg, false);
        float dmgNew = BossBalance.computeEldenBossDamage(scaledAtk, def, neg, false);
        check(dmgNew > dmgOld * 1.4f, "overlevel elden damage meaningful: old=" + dmgOld + " new=" + dmgNew);

        // Soulsborne Estus fatigue
        check(Math.abs(BossBalance.estusHealFactor(0) - 1.00f) < 1e-6f, "estus 0");
        check(Math.abs(BossBalance.estusHealFactor(1) - 0.70f) < 1e-6f, "estus 1");
        check(Math.abs(BossBalance.estusHealFactor(2) - 0.45f) < 1e-6f, "estus 2");
        check(Math.abs(BossBalance.estusHealFactor(3) - 0.25f) < 1e-6f, "estus 3");
        check(Math.abs(BossBalance.estusHealFactor(9) - 0.25f) < 1e-6f, "estus 9");

        // 2b. Per-boss fair signature tactics, castTempo cap, and fair trackingEnd (>= 5t before impact)
        check(BossBalance.tactic("mercury_door_keeper") == BossBalance.Tactic.NONE, "starter guard clean");
        check(BossBalance.tactic("mercurios") == BossBalance.Tactic.GAP_DASH, "mercurios gap dash");
        check(BossBalance.tactic("vespera") == BossBalance.Tactic.SPLIT_MARK, "vespera split mark");
        check(BossBalance.tactic("ares_varkhan") == BossBalance.Tactic.AFTERSHOCK, "ares aftershock");
        check(BossBalance.tactic("sol_aureon") == BossBalance.Tactic.SOVEREIGN, "sol_aureon sovereign");
        check(BossBalance.castTempo("mercurios", 1, false, 1) < BossBalance.castTempo("mercurios", 3, false, 1), "tempo scales with phase");
        check(BossBalance.castTempo("mercurios", 3, true, 8) <= 1.42f, "tempo readable cap <= 1.42");
        check(BossBalance.trackingEnd(10, 30) == 17 && BossBalance.trackingEnd(18, 22) == 18, "tracking keeps >= 5t lock before hit");
        check(BossBalance.SPLIT_MARK_OVERLAP_CAP <= 1.35f && BossBalance.GAP_DASH_WARN_TICKS >= 12, "fair telegraph & overlap cap");

        // 3. MobBalance overLevelRatio & Overworld adaptive helpers
        var same = MobBalance.overLevelRatio(15, 15, true, 1.0, 1.0);
        check(same.hp() == 1.0 && same.damage() == 1.0, "same tier ratio 1.0");
        var under = MobBalance.overLevelRatio(20, 5, false, 1.0, 1.0);
        check(under.hp() == 1.0 && under.damage() == 1.0, "under level never nerfed");
        var mobOver = MobBalance.overLevelRatio(1, 30, false, 1.0, 1.0);
        check(mobOver.level() == 24 && mobOver.hp() > 1.8 && mobOver.damage() > 1.5, "mob over-level ratio");
        var mobOverCfg = MobBalance.overLevelRatio(1, 30, false, 1.5, 1.5);
        check(mobOverCfg.hp() > mobOver.hp() && mobOverCfg.damage() > mobOver.damage(), "mob cfg scale");
        var bossOver = MobBalance.overLevelRatio(12, 32, true, 1.0, 1.0);
        check(bossOver.level() == 32 && Math.abs(bossOver.hp() - 2.10) < 1e-9 && Math.abs(bossOver.damage() - 1.64) < 1e-9, "boss over-level ratio");
        var bossCap = MobBalance.overLevelRatio(1, 50, true, 2.0, 2.0);
        check(bossCap.hp() <= 4.0 && bossCap.damage() <= 2.20, "boss ratio caps");

        double owLv5 = MobBalance.overworldTargetHp(20, 5, 8.5, 0, false);
        double owLv20 = MobBalance.overworldTargetHp(20, 20, 15.0, 0, false);
        double owLv20Gear = MobBalance.overworldTargetHp(20, 20, 22.0, 0, false);
        double owNight = MobBalance.overworldTargetHp(20, 20, 15.0, 0, true);
        check(owLv20 > owLv5 && owLv20Gear > owLv20 && owNight > owLv20, "overworld hp adaptive");
        check(owLv20Gear / 22.0 < owLv20 / 15.0, "better gear still kills faster");
        float flWeak = MobBalance.overworldDamageFloor(60f, 4, 0, 0, false);
        float flStrong = MobBalance.overworldDamageFloor(60f, 24, 12, 0, false);
        float flNight = MobBalance.overworldDamageFloor(60f, 24, 12, 0, true);
        check(flStrong < flWeak && flStrong > 5.5f && flNight > flStrong, "overworld armor-aware floor");

        // 4. BossReviveRules invariants
        check(BossReviveRules.waitTicks(0) == 200 && BossReviveRules.waitTicks(1) == 300 && BossReviveRules.waitTicks(2) == 400, "revive timers unchanged");
        check(BossReviveRules.REVIVE_DEBUFF_TICKS == 100, "auto-revive debuff 5s");
        check(BossReviveRules.bossHealFraction(1) == 0f, "solo no heal");
        check(Math.abs(BossReviveRules.bossHealFraction(2) - 0.04f) < 1e-6f, "2P 4%");
        check(Math.abs(BossReviveRules.bossHealFraction(3) - 0.05f) < 1e-6f, "3P 5%");
        check(Math.abs(BossReviveRules.bossHealFraction(4) - 0.06f) < 1e-6f, "4P 6%");
        check(Math.abs(BossReviveRules.bossHealFraction(10) - 0.10f) < 1e-6f, "10P capped 10%");

        // 5. Co-op mob XP share curve math mirror check (mirrors CampaignXp.coopMobXpShare)
        double exp = Math.log(4.0 / 3.0) / Math.log(2.0);
        double[] expectedShare = {1.0, 0.75, Math.pow(3, -exp), 0.5625};
        for (int n = 1; n <= 4; n++) {
            double s = n <= 1 ? 1.0 : Math.max(0.35, Math.pow(n, -exp));
            check(Math.abs(s - expectedShare[n - 1]) < 1e-9, "xp share n=" + n);
        }

        System.out.println("CoopBalanceTest PASS: SoulScale, BossBalance tactics/tempo/tracking/over-level, MobBalance Overworld, BossReviveRules");
    }
}
