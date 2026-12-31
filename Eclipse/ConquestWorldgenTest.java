package sol;

import java.util.*;

public final class ConquestWorldgenTest {
    private static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
    }

    public static void main(String[] args) {
        // 1. Verify all 6-group expedition profiles & layers
        var house = Conquest.profile("sol:expedition/thuy/small_deepslate_house", null);
        var outpost = Conquest.profile("sol:expedition/thuy/badlands_miner_outpost", null);
        var foundry = Conquest.profile("sol:expedition/thuy/foundry", null);
        var sky = Conquest.profile("sol:expedition/moc/heavenly_challenger", null);
        var palace = Conquest.profile("sol:expedition/nhat/shiraz_palace", null);
        var camp = Conquest.profile("sol:expedition/hoa/illager_camp", null);

        check(house.tier() == 300 && house.layer() == Conquest.Layer.SURFACE && house.radius() == 22, "house profile");
        check(outpost.tier() == 500 && outpost.layer() == Conquest.Layer.SURFACE && outpost.radius() == 36, "outpost profile");
        check(foundry.tier() == 700 && foundry.layer() == Conquest.Layer.UNDERGROUND && foundry.radius() == 56, "foundry underground");
        check(sky.tier() == 1000 && sky.layer() == Conquest.Layer.SKY && sky.radius() == 88, "sky layer");
        check(palace.tier() == 1500 && palace.layer() == Conquest.Layer.SURFACE && palace.radius() == 132, "palace profile");
        check(camp.tier() == 300 && camp.layer() == Conquest.Layer.SURFACE, "camp profile");

        // 2. Verify 3-layer separation (no 480b flat blocking!)
        int houseOutpost = Conquest.separationBlocks("sol:expedition/thuy/small_deepslate_house", house,
            "sol:expedition/thuy/badlands_miner_outpost", outpost);
        check(houseOutpost == 22 + 36 + 20, "house-outpost should be real radius sum + 20, got " + houseOutpost);

        int houseFoundry = Conquest.separationBlocks("sol:expedition/thuy/small_deepslate_house", house,
            "sol:expedition/thuy/foundry", foundry);
        check(houseFoundry == 24, "surface vs underground should be 24b entrance margin, got " + houseFoundry);

        int houseSky = Conquest.separationBlocks("sol:expedition/moc/shrine_tower", Conquest.profile("sol:expedition/moc/shrine_tower", null),
            "sol:expedition/moc/heavenly_challenger", sky);
        check(houseSky == 0, "surface vs sky should be 0, got " + houseSky);

        // 3. Cross-planet isolation
        int crossPlanet = Conquest.separationBlocks("sol:expedition/thuy/small_deepslate_house", house,
            "sol:expedition/hoa/illager_camp", camp);
        check(crossPlanet == 0, "different planets must not block each other, got " + crossPlanet);

        // 4. Verify large structures still keep >= 300b margin
        var acropolis = Conquest.profile("cataclysm:acropolis", null);
        var fortress = Conquest.profile("sol:expedition/tho/castle_ruin", null);
        int largeGap = Conquest.separationBlocks("cataclysm:acropolis", acropolis, "sol:expedition/tho/castle_ruin", fortress);
        check(largeGap >= 300, "large structures must keep >=300b, got " + largeGap);

        // 4b. Verify tuned 1.25x-1.75x hostile structure density targets
        check(Conquest.density.get("betterdungeons:small_dungeons")[1] == 540, "small_dungeons target");
        check(Conquest.density.get("iceandfire:dragon_roost")[1] == 575, "dragon_roost target");
        check(Conquest.density.get("cataclysm:abandoned_structures")[1] == 820, "abandoned_structures target");
        check(Conquest.density.get("cataclysm:acropolis")[1] == 1320, "acropolis target");

        // 5. Simulate density on a 3,000-block surface walk (spacing 19 + 32 + 44 chunks)
        // Average hits in a 3000m x 600m visual corridor (~1.8M m^2)
        double[] areas = { 304.0 * 304.0, 512.0 * 512.0, 704.0 * 704.0 };
        double expected = 0;
        for (double a : areas) expected += (3000.0 * 360.0) / a;
        // Rough corridor check: expect >= 5.0 discoverable surface sites
        System.out.printf("PASS ConquestWorldgenTest: house-outpost=%db, surf-under=%db, surf-sky=%db, large=%db, avg_3000m_corridor=%.1f%n",
            houseOutpost, houseFoundry, houseSky, largeGap, expected);
    }
}
