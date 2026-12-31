package sol.magic;

import java.util.Set;

public final class MasteryTest {
    private static void check(int actual,int expected){
        if(actual!=expected)throw new AssertionError(actual+" != "+expected);
    }
    public static void main(String[] args){
        for(int i=0;i<=8;i++){
            check(Mastery.killXp(Set.of("keeper"+i,"sol_chief","sol_keeper"),false,true),150);
            check(Mastery.killXp(Set.of("keyboss"+i),false,false),40);
            if(i<8)check(Mastery.killXp(Set.of("warden"+i,"sol_chief"),false,true),80);
        }
        check(Mastery.killXp(Set.of("sol_keeper"),false,false),80);
        check(Mastery.killXp(Set.of("sol_chief"),true,false),40);
        check(Mastery.killXp(Set.of(),false,true),40);
        check(Mastery.killXp(Set.of(),true,false),5);
        check(Mastery.killXp(Set.of("sol_trainer"),true,true),0);
        check(Mastery.killXp(Set.of("court1","seal0"),false,false),0);
        for(String slug:new String[]{"nhay_buoc","dau_neo"})check(Mastery.castXp(slug),1);
        check(Mastery.castXp("dot_kich_khe"),0);
        for(String slug:new String[]{"cu_hoa","dai_hinh","chup_troi","su_hoa","quay_ve","khai_kiem"})check(Mastery.castXp(slug),0);
        check(Mastery.castXp("vo_go"),0);
        check(Mastery.castXp("phong_bo"),0);
        check(Mastery.start(5),70);
        check(Mastery.start(12),196);
        check(Mastery.start(20),420);
        check(Mastery.start(30),790);
        check(Mastery.start(40),1290);
        check(Mastery.start(50),1980);
        for(int i=0;i<=50;i++)check(Mastery.level(Mastery.start(i)),i);
        for(int old=0;old<=500;old++){
            int xp=Mastery.migrate(old),level=Mastery.level(xp);
            check(level,old/10);
            check(xp-Mastery.start(level),old%10*Mastery.cost(level)/10);
        }
        if(Mastery.masteryFactor(11,3,false)!=0.1)throw new AssertionError("+8 normal");
        // Natural mob-tier & delta scaling checks
        if(Mastery.masteryFactor(0,7,false)!=1.25)throw new AssertionError("underlevel normal");
        if(Mastery.masteryFactor(3,3,false)!=1.0)throw new AssertionError("on-tier normal");
        if(Mastery.masteryFactor(7,3,false)!=0.65)throw new AssertionError("+4 normal");
        if(Mastery.masteryFactor(9,3,false)!=0.30)throw new AssertionError("+6 normal");
        if(Mastery.masteryFactor(10,3,false)!=0.10)throw new AssertionError("+7 normal");
        if(Mastery.masteryFactor(20,3,true)!=0.5)throw new AssertionError("boss floor 0.5");
        if(Math.abs(Mastery.scaledKillXpExact(5,0,3,3,false)-4.0)>1e-6)throw new AssertionError("mercury base");
        if(Math.abs(Mastery.scaledKillXpExact(5,0,3,12,false)-0.0)>1e-6)throw new AssertionError("mercury farm stop");
        if(Math.abs(Mastery.scaledKillXpExact(5,4,23,23,false)-14.0)>1e-6)throw new AssertionError("saturn base");
        if(Math.abs(Mastery.scaledKillXpExact(150,0,3,20,true)-75.0)>1e-6)throw new AssertionError("keeper boss floor");
        check(new SolMagicRegistry.SkillSpec("t0","t0",0,"t0",0,"","","","",0f,0,SolMagicRegistry.ImplStatus.COMPLETE,"","",java.util.List.of(),"","TAP",0f,0).scalingLevel(),0);
        check(new SolMagicRegistry.SkillSpec("t1z","t1z",1,"t1z",0,"","","","",0f,0,SolMagicRegistry.ImplStatus.COMPLETE,"","",java.util.List.of(),"","TAP",0f,0).scalingLevel(),0);
        check(new SolMagicRegistry.SkillSpec("t1","t1",1,"t1",5,"","","","",0f,0,SolMagicRegistry.ImplStatus.COMPLETE,"","",java.util.List.of(),"","TAP",0f,0).scalingLevel(),8);
        check(new SolMagicRegistry.SkillSpec("t2","t2",2,"t2",12,"","","","",0f,0,SolMagicRegistry.ImplStatus.COMPLETE,"","",java.util.List.of(),"","TAP",0f,0).scalingLevel(),16);
        check(new SolMagicRegistry.SkillSpec("t3","t3",3,"t3",23,"","","","",0f,0,SolMagicRegistry.ImplStatus.COMPLETE,"","",java.util.List.of(),"","TAP",0f,0).scalingLevel(),26);
        check(new SolMagicRegistry.SkillSpec("t4","t4",4,"t4",32,"","","","",0f,0,SolMagicRegistry.ImplStatus.COMPLETE,"","",java.util.List.of(),"","TAP",0f,0).scalingLevel(),35);
        // External boss 4 tiers & milestone checks (fix28)
        check(Mastery.externalBossTier(149f,false),0);
        check(Mastery.externalBossTier(150f,false),1);
        check(Mastery.externalBossTier(200f,true),1);
        check(Mastery.externalBossTier(300f,true),2);
        check(Mastery.externalBossTier(500f,false),3);
        check(Mastery.externalBossTier(800f,false),4);
        check(Mastery.externalBossMasteryXp(1),35);
        check(Mastery.externalBossMasteryXp(2),55);
        check(Mastery.externalBossMasteryXp(3),75);
        check(Mastery.externalBossMasteryXp(4),100);
        check(Mastery.externalBossMinMobTier(1),12);
        check(Mastery.externalBossMinMobTier(2),23);
        check(Mastery.externalBossMinMobTier(3),35);
        check(Mastery.externalBossMinMobTier(4),41);
        check(Mastery.killXp(Set.of(),true,false,20f),5);
        check(Mastery.killXp(Set.of(),true,false,200f),35);
        check(Mastery.killXp(Set.of(),true,true,300f),55);
        check(Mastery.killXp(Set.of(),true,false,500f),75);
        check(Mastery.killXp(Set.of(),true,false,900f),100);
        check(Mastery.killXp(Set.of("keeper0"),true,true,1000f),150);
        check(Mastery.killXp(Set.of("warden0"),true,true,1000f),80);
        check(Mastery.killXp(Set.of("keyboss0"),true,true,500f),40);
        if(Math.abs(Mastery.mobDifficultyMult(Set.of(),20f)-1.0)>1e-6)throw new AssertionError("diff 1.0");
        if(Math.abs(Mastery.mobDifficultyMult(Set.of(),35f)-1.2)>1e-6)throw new AssertionError("diff 1.2");
        if(Math.abs(Mastery.mobDifficultyMult(Set.of("sol_force"),20f)-1.2)>1e-6)throw new AssertionError("diff force");
        if(Math.abs(Mastery.mobDifficultyMult(Set.of(),60f)-1.5)>1e-6)throw new AssertionError("diff 1.5");
        if(Math.abs(Mastery.mobDifficultyMult(Set.of("sol_elite"),20f)-1.5)>1e-6)throw new AssertionError("diff elite");
        if(Math.abs(Mastery.scaledMobKillXpExact(5,0,3,3,false,1.5)-6.0)>1e-6)throw new AssertionError("scaled elite");
        check(Mastery.bossMilestonesReached(0f,500f),0);
        check(Mastery.bossMilestonesReached(49f,500f),0);
        check(Mastery.bossMilestonesReached(50f,500f),1);
        check(Mastery.bossMilestonesReached(300f,500f),6);
        check(Mastery.bossMilestonesReached(999f,500f),10);
        // Elden Ring 80% player cap Mastery floor & progression checks
        if(Math.abs(Mastery.playerScaledMasteryFactor(10,30,20,false)-1.35)>1e-6)throw new AssertionError("underlevel mastery bonus");
        if(Math.abs(Mastery.playerScaledMasteryFactor(30,24,30,false)-0.65)>1e-6)throw new AssertionError("lv30 scaled factor");
        if(Math.abs(Mastery.playerScaledMasteryFactor(50,40,50,false)-0.65)>1e-6)throw new AssertionError("lv50 cap floor");
        double m10=Mastery.scaledPlayerMobKillXpExact(5,1,8,10,10,false,1.0);
        double m30=Mastery.scaledPlayerMobKillXpExact(5,4,24,30,30,false,1.0);
        double m50=Mastery.scaledPlayerMobKillXpExact(5,6,40,50,50,false,1.0);
        if(!(m10>0&&m10<m30&&m30<m50))throw new AssertionError("mastery progression: "+m10+","+m30+","+m50);
        if(Math.abs(Mastery.playerScaledMasteryFactor(20,3,30,false)-0.0)>1e-6)throw new AssertionError("below cap keeps farm stop");
        System.out.println("MasteryTest passed");
    }
}
