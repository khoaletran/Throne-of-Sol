package sol;

public final class BossMinionsTest {
    public static void main(String[] args) {
        // 7 bosses support minion summoning (5 Lords + 2 Guardians)
        String[] summoners = {"vespera", "ares_varkhan", "nereion", "gaia", "sol_aureon", "mars_war_boar", "earth_root_guard"};
        for (String id : summoners) {
            assert BossMinions.supportsMinions(id) : "expected summoner: " + id;
        }
        assert !BossMinions.supportsMinions("mercurios");
        assert !BossMinions.supportsMinions("kronar");
        assert !BossMinions.supportsMinions("mercury_door_keeper");

        // Phase triggers
        assert BossMinions.triggersAtPhase("vespera", 2);
        assert !BossMinions.triggersAtPhase("vespera", 3);
        assert BossMinions.triggersAtPhase("ares_varkhan", 2);
        assert BossMinions.triggersAtPhase("ares_varkhan", 3);
        assert BossMinions.triggersAtPhase("sol_aureon", 2);
        assert BossMinions.triggersAtPhase("sol_aureon", 3);
        assert !BossMinions.triggersAtPhase("mars_war_boar", 2);

        // Wave sizes and caps
        assert BossMinions.waveSize("mars_war_boar", 1) == 2;
        assert BossMinions.waveSize("mars_war_boar", 3) == 3;
        assert BossMinions.waveSize("mars_war_boar", 10) == 5;
        assert BossMinions.waveSize("sol_aureon", 1) == 3;
        assert BossMinions.waveSize("sol_aureon", 3) == 5;
        assert BossMinions.waveSize("sol_aureon", 8) == 8;

        // Trial wave sizing
        assert BossMinions.trialWaveSize(1, 4) == 4;
        assert BossMinions.trialWaveSize(2, 4) == 5;
        assert BossMinions.trialWaveSize(4, 4) == 7;
        assert BossMinions.trialWaveSize(10, 4) == 7;

        // Guardian shield (-25% damage while minions alive)
        assert Math.abs(BossMinions.shieldedDamage(100f, 1) - 75f) < 0.001f;
        assert Math.abs(BossMinions.shieldedDamage(100f, 3) - 75f) < 0.001f;
        assert Math.abs(BossMinions.shieldedDamage(100f, 0) - 100f) < 0.001f;

        System.out.println("BossMinionsTest PASS");
    }
}
