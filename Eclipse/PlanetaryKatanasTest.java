package sol;

import com.google.gson.JsonParser;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

public final class PlanetaryKatanasTest {
    public static void main(String[] args) throws Exception {
        Path res = Path.of("Eclipse", "resources");
        String[] planets = {"mercury", "venus", "mars", "jupiter", "saturn", "uranus", "neptune", "earth"};

        for(boolean left:new boolean[]{false,true})for(boolean reduced:new boolean[]{false,true})
            for(int width:new int[]{320,427,640,853}){
                var hand=new sol.magic.ChestFlight.Hand(left?.18f:.82f,.8f,.45f,left);
                float gap=width;
                for(int i=0;i<=280;i++){
                    float t=i*.25f;
                    var pose=sol.magic.ChestFlight.at(hand,width,241,t,reduced);
                    if(i==0)assert pose.x()==width*hand.x()&&pose.y()==241*hand.y();
                    float d=Math.abs(pose.x()-width*.5f);
                    assert d<=gap+.001f&&pose.size()>0;
                    gap=d;
                    if(t>=20)assert d==0&&pose.yaw()==0&&pose.pitch()==0;
                    if(t==20||t==40||t>=48)assert pose.y()==120.5f;
                }
            }
        String code=Files.readString(Path.of("Eclipse/MythicCombat.java"));
        assert MythicRules.skillScale(0)==1&&MythicRules.skillScale(50)==1.75f&&MythicRules.skillScale(99)==1.75f;
        double[] basics={10,11,15,12,11,14,12,11}, sharp={21.75,24,31.75,26.25,24.625,29.5,26.25,24.625};
        for(int k=0;k<8;k++)assert Math.abs(basics[k]+3+12.5*MythicRules.weight(k,null)-sharp[k])<.001;
        assert MythicRules.weight(-1,null)==1&&MythicRules.weight(-1,"mercurios_disc")==.75;
        assert MythicRules.limit(2,true)==.07f&&MythicRules.limit(3,false)==.04f;
        assert MythicRules.shieldPixels(30,30)==86&&MythicRules.shieldPixels(20,30)==57;
        assert MythicRules.shieldPixels(50,50)==86&&MythicRules.shieldPixels(40,50)==69;
        assert MythicRules.shieldPixels(0,0)==0&&MythicRules.shieldPixels(0,30)==0;
        assert MythicRules.cooldown(4)==800;
        assert !MythicRules.shouldRewind(40,100,20)&&MythicRules.shouldRewind(40,100,21);
        assert !MythicRules.shouldRewind(15,100,0)&&MythicRules.shouldRewind(10,100,50);
        assert MythicRules.rewindHealth(100,40,100,21)==44&&MythicRules.rewindHealth(100,10,100,50)==25;
        assert MythicRules.recover(80,70,100)==7&&MythicRules.recover(80,90,100)==0;
        float spent=0;
        for(int i=0;i<3;i++)spent+=MythicRules.budget(MythicRules.bolt(1,i)*1.75f,500,3,false,spent);
        assert spent==20f;
        assert MythicRules.budget(50,500,2,true,0)==35f;
        assert MythicRules.budget(10,500,3,false,20)==0f;
        String stats=Files.readString(Path.of("Eclipse/magic/SolPlayerMagic.java"));
        String weapon=stats.substring(stats.indexOf("public static float weaponPower"),stats.indexOf("}",stats.indexOf("public static float weaponPower")));
        assert weapon.contains("skillScale(get(p).powerPoints)")&&!weapon.contains("mastery")&&!weapon.contains("activeSlot");
        assert code.contains("SolPlayerMagic.weaponPower(p)")&&Files.readString(Path.of("Eclipse/BossGear.java")).contains("SolPlayerMagic.weaponPower(p)");
        assert Files.readString(Path.of("Eclipse/magic/SolMagicBootstrap.java")).contains("if(!weapon)Training.damage(event)");
        int start=code.indexOf("look=dest.subtract(origin)");
        String blink=code.substring(start,code.indexOf("case 1->",start));
        assert blink.contains("p.teleportTo(")&&blink.indexOf("p.teleportTo(")==blink.lastIndexOf("p.teleportTo(");
        assert !blink.contains("deal(")&&blink.contains("s.slashAt=now+5")&&code.contains("s.enhanced?28:22");
        assert code.indexOf("dest==null")<code.indexOf("consumeMana")&&!code.contains("dodgeRefund");
        assert code.contains("p.swing(InteractionHand.MAIN_HAND,true)")&&!code.contains("playWeaponAnim");
        assert MythicRules.mana(0)==50&&MythicRules.cooldown(0)==440;
        assert MythicRules.warDamage(.76f)==22&&MythicRules.warDamage(.75f)==26&&MythicRules.warDamage(.25f)==32&&MythicRules.warDamage(.24f)==38;
        assert MythicRules.warBreak(.2f)==2.5f&&Math.abs(MythicRules.recover(100,40,100)-25)<.001&&MythicRules.recover(50,60,100)==0;
        assert MythicRules.shield(0,false)==0&&MythicRules.shield(1,true)==8&&MythicRules.shield(9,false)==10;
        assert MythicRules.bolt(1,2)==6&&MythicRules.bolt(4,3)==6&&MythicRules.bolt(1,0)==12;
        assert java.util.stream.IntStream.rangeClosed(0,200).filter(MythicRules::pulse).count()==4;
        int charges=6;for(int i=0;i<8;i++)charges=MythicRules.flowerCount(charges);assert charges==0;
        for(int i=0;i<8;i++)assert MythicRules.index(planets[i])==i&&MythicRules.mana(i)>0&&MythicRules.cooldown(i)>100;
        assert code.contains("now+16,null,at,12");
        int flowers=0,procs=0;
        for(int i=1;i<=6;i++){
            flowers=MythicRules.step(flowers,2,4,true);
            if(flowers==0)procs++;
        }
        assert procs==3&&MythicRules.step(3,2,4,false)==3;
        assert MythicRules.step(2,1,3,false)==2&&MythicRules.step(2,1,3,true)==0;
        assert java.util.stream.IntStream.range(0,3).map(i->MythicRules.bolt(1,i)).sum()==26;
        assert java.util.stream.IntStream.range(0,4).map(i->MythicRules.bolt(4,i)).sum()==42;
        assert MythicRules.shield(2,false)==8&&MythicRules.shield(3,false)==10;
        assert MythicRules.pulse(40)&&MythicRules.pulse(80)&&MythicRules.pulse(120)&&MythicRules.pulse(160);
        System.out.println("V7.2: single Mercury, combo, war thresholds, chain, rewind, shields, tree pulses, eight cooldowns OK");

        // 1. Verify all 8 planetary katanas + 8 sayas + capabilities + item_skins + models + textures
        for (String p : planets) {
            for (String prefix : new String[]{"katana", "saya"}) {
                String base = prefix + "_" + p;
                assert Files.exists(res.resolve("assets/solrpg/solmodels/" + base + ".json")) : "Missing solmodel: " + base;
                assert Files.exists(res.resolve("assets/solrpg/textures/solmagic/models/" + base + "_atlas.png")) : "Missing atlas: " + base;
                assert Files.exists(res.resolve("assets/solrpg/textures/solmagic/models/" + base + "_emissive.png")) : "Missing emissive: " + base;
                assert Files.exists(res.resolve("assets/solrpg/models/item/" + base + ".json")) : "Missing item model: " + base;
            }
            assert Files.exists(res.resolve("data/solrpg/capabilities/weapons/katana_" + p + ".json")) : "Missing capability: katana_" + p;
            assert Files.exists(res.resolve("assets/solrpg/item_skins/katana_" + p + ".json")) : "Missing item_skin: katana_" + p;
        }

        // 2. Verify R3 reward chest + R2 opening VFX assets
        assert Files.exists(res.resolve("assets/solrpg/solmodels/equipment/sol_reward_chest.json")) : "Missing sol_reward_chest.json";
        assert Files.exists(res.resolve("assets/solrpg/solmodels/equipment/reward_chest_open_vfx.json")) : "Missing reward_chest_open_vfx.json";
        assert Files.exists(res.resolve("assets/solrpg/textures/solmagic/models/equipment/sol_reward_chest_atlas.png")) : "Missing chest atlas";
        assert Files.exists(res.resolve("assets/solrpg/textures/solmagic/models/equipment/sol_reward_chest_emissive_mask.png")) : "Missing chest emissive mask";
        assert Files.exists(res.resolve("assets/solrpg/textures/item/sol_reward_chest.png")) : "Missing chest icon";

        // 3. Verify VI/EN lang parity
        var vi = JsonParser.parseString(Files.readString(res.resolve("assets/solrpg/lang/vi_vn.json"), StandardCharsets.UTF_8)).getAsJsonObject();
        var en = JsonParser.parseString(Files.readString(res.resolve("assets/solrpg/lang/en_us.json"), StandardCharsets.UTF_8)).getAsJsonObject();
        assert vi.size() == en.size() : "VI/EN mismatch: " + vi.size() + " vs " + en.size();

        // 4. Simulate 10,000 chest rolls and verify 6-tier CS2 distribution + sub-rates
        Random rng = new Random(20261229L);
        int[] tiers = new int[6];
        int katanas = 0, lordRelics = 0, guardArmor = 0, guardWeapon = 0, accessories = 0, modpack = 0;
        Random display=new Random(7623),base=new Random(177),boost=new Random(177);
        int near=0;
        for(int n=0;n<100000;n++){
            if(PlanetaryKatanas.tease(45,46,0,display))near++;
            assert !PlanetaryKatanas.tease(46,46,0,display);
            assert !PlanetaryKatanas.tease(47,46,5,display);
            int seed=base.nextInt();
            boost.setSeed(seed);
            int boosted=PlanetaryKatanas.pityRoll(boost,4,14,29,0);
            boost.setSeed(seed);
            int raw=boost.nextInt(100); assert boosted<6&&(boosted==0)==(raw==0||raw>=98);
        }
        assert near>59000&&near<61000;
        System.out.println("Visual neighbour "+near+"/100000, lower tiers preserve Mythic");
        for(int m=0;m<30;m++){
            int hits=0;
            for(int n=0;n<100;n++){
                final int raw=n;
                Random fixed=new Random(){public int nextInt(int bound){return raw%bound;}};
                if(PlanetaryKatanas.pityRoll(fixed,0,0,0,m)==0)hits++;
            }
            assert hits==(m<10?3:m<15?5:m<20?8:m<25?12:m<29?20:100);
        }
        for(int ch=0;ch<9;ch++)for(int mask=0;mask<256;mask++){
            int pool=(1<<8)-1;
            int chosen=1<<PlanetaryKatanas.chooseSword(boost,ch,mask);
            assert (chosen&pool)!=0&&((pool&~mask)==0||(chosen&mask)==0);
        }
        System.out.println("30 pity boundaries and 2304 unlock/collection masks OK");
        int trials = 1_000_000;
        for (int i = 0; i < trials; i++) {
            int ch = i % 9;
            var r = PlanetaryKatanas.rollReward(ch, "", rng);
            assert r != null && r.itemId() != null && !r.itemId().isEmpty() : "Null/empty reward roll";
            assert r.count() >= 1 : "Reward count must be >= 1";
            tiers[r.tier()]++;
            switch (r.subKind()) {
                case "katana" -> katanas++;
                case "lord_relic" -> lordRelics++;
                case "guard_armor" -> guardArmor++;
                case "guard_weapon" -> guardWeapon++;
                case "accessory" -> accessories++;
                case "modpack_gear" -> modpack++;
                default -> {}
            }
        }
        double[] expected = {15.0, 30.0, 31.0, 16.0, 5.0, 3.0};
        for (int t = 0; t < 6; t++) {
            double pct = tiers[t] * 100.0 / trials;
            assert Math.abs(pct - expected[t]) < 1.5 : "Tier " + t + " drift: " + pct + "% vs " + expected[t] + "%";
        }
        assert Math.abs(katanas * 100.0 / trials - 3.0) < 0.05 : "Katana rate drift: " + katanas;
        assert Math.abs(lordRelics * 100.0 / trials - 4.0) < 1.0 : "Lord relic rate drift: " + lordRelics;
        assert Math.abs(guardArmor * 100.0 / trials - 10.0) < 1.5 : "Guard armor rate drift: " + guardArmor;
        assert Math.abs(guardWeapon * 100.0 / trials - 6.0) < 1.2 : "Guard weapon rate drift: " + guardWeapon;
        assert Math.abs(accessories * 100.0 / trials - 15.0) < 1.5 : "Accessory rate drift: " + accessories;
        assert Math.abs(modpack * 100.0 / trials - 16.0) < 1.5 : "Modpack rate drift: " + modpack;

        System.out.println(String.format(Locale.ROOT,
            "PlanetaryKatanasTest OK (8 katanas, 8 sayas, R3 chest, 1M sim: %.2f/%.2f/%.2f/%.2f/%.2f/%.2f%%)",
            tiers[5]*100.0/trials, tiers[4]*100.0/trials, tiers[3]*100.0/trials,
            tiers[2]*100.0/trials, tiers[1]*100.0/trials, tiers[0]*100.0/trials));
    }
}
