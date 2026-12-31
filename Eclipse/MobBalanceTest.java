package sol;

import java.util.Set;

final class MobBalanceTest {
    static void check(MobBalance.Stats a,int level,double hp,double dmg){
        assert a.equals(new MobBalance.Stats(level,hp,dmg)):a;
    }
    static MobBalance.Stats earth(String id,String... tags){
        return MobBalance.mob(7,Set.of(tags),"minecraft:"+id,false,false,false);
    }
    public static void main(String[] args){
        var a=new java.util.UUID(0,1);
        var b=new java.util.UUID(0,2);
        var c=new java.util.UUID(0,3);
        var party=Set.of(a,b,c);
        assert PartyProtection.blocks(a,b,party)&&PartyProtection.blocks(b,a,party);
        assert PartyProtection.blocks(c,a,party);
        assert !PartyProtection.blocks(a,a,party);
        assert !PartyProtection.blocks(null,b,party);
        assert !PartyProtection.blocks(c,b,Set.of(a,b));
        assert !PartyProtection.blocks(b,c,Set.of(c));
        System.out.println("PASS: friendly fire, third member, self, no attacker, party leave");
        check(earth("zombie"),1,1,.65);
        check(earth("skeleton"),1,1,.65);
        check(earth("spider"),1,1,.6);
        check(earth("creeper"),1,1,.75);
        check(earth("warden"),1,1,1);
        check(MobBalance.mob(7,Set.of(),"minecraft:zombie",true,false,false),1,.85,.60);
        check(earth("zombie","sol_raider"),2,1.15,.75);
        check(earth("zombie","sol_elite"),3,1.6,.85);
        check(earth("zombie","sol_chief"),4,2.2,.95);
        check(earth("skeleton","sol_force"),2,1.15,.75);
        check(earth("skeleton","sol_force","sol_sentry","sol_wave_0"),4,1.30,.85);
        check(earth("skeleton","sol_force","sol_sentry","sol_wave_7"),42,3,1.55);
        check(earth("evoker","sol_force","sol_chief","sol_base_stats"),4,2.2,.95);
        check(earth("evoker","sol_force","sol_chief","sol_base_stats","sol_sentry","sol_wave_7"),44,6,1.75);
        check(earth("evoker","sol_force","sol_chief"),4,1,.95);
        check(earth("vindicator","sol_force","sol_elite","sol_guard_add"),41,.8,.7);
        check(earth("husk","sol_force","sol_elite","sol_guard_add","sol_wave_1"),7,.8,.7);
        check(earth("vindicator","cohort7"),41,.75,.65);
        check(MobBalance.mob(8,Set.of(),"minecraft:husk",false,false,false),50,3,1.55);
        check(MobBalance.mob(8,Set.of("sol_chief"),"minecraft:husk",false,false,false),50,3.3,1.65);
        check(MobBalance.mob(0,Set.of("sol_force","sol_chief","sol_base_stats"),"cataclysm:ignited_berserker",false,false,true),6,2.5,1.05);
        int[] levels={3,7,12,17,23,29,35,41,50};
        for(int i=0;i<9;i++){
            check(MobBalance.story(-1,i,400,100),levels[i],4,new double[]{.8,.85,.9,.95,1,1.05,1.1,1.12,1.12}[i]);
            if(i<8)check(MobBalance.story(i,-1,280,140),levels[i],2,new double[]{.75,.8,.85,.9,.95,1,1.05,1.1}[i]);
            for(String tier:new String[]{"sol_force","sol_elite","sol_chief"}){
                var s=MobBalance.mob(i,Set.of(tier,"sol_force".equals(tier)?"sol_sentry":"sol_force","sol_base_stats"),"minecraft:husk",false,false,false);
                assert s.level()<=50 && s.hp()>1 && s.damage()>0;
            }
        }
        assert MobBalance.partyDamage(6,false,false)==1;
        assert MobBalance.partyDamage(2,false,true)==1.03;
        assert MobBalance.partyDamage(12,true,false)==1.25;
        assert MobBalance.playerCapLevel(10)==8;
        assert MobBalance.playerCapLevel(25)==20;
        assert MobBalance.playerCapLevel(40)==32;
        assert MobBalance.playerCapLevel(50)==40;
        assert MobBalance.effectiveLevel(1,30)==24;
        assert MobBalance.effectiveLevel(50,30)==50;
        assert MobBalance.zoneForLevel(1)==-1;
        assert MobBalance.zoneForLevel(3)==0;
        assert MobBalance.zoneForLevel(24)==4;
        assert MobBalance.zoneForLevel(50)==8;
        var scaledZombie=MobBalance.scaleToPlayerCap(earth("zombie"),30,0);
        assert scaledZombie.level()==24 && scaledZombie.hp()>1.0 && scaledZombie.damage()>0.65:scaledZombie;
        var sunMob=MobBalance.mob(8,Set.of(),"minecraft:husk",false,false,false);
        assert MobBalance.scaleToPlayerCap(sunMob,30,0).equals(sunMob);
        var extBoss=MobBalance.mob(2,Set.of(),"twilightforest:naga",false,false,true);
        var extScaled=MobBalance.scaleExternalBoss(extBoss,45);
        assert extScaled.level()==45 && extScaled.hp()>extBoss.hp() && extScaled.damage()>extBoss.damage();
        var lvSame=MobBalance.overLevelRatio(15,15,true,1.0,1.0);
        assert lvSame.level()==15 && lvSame.hp()==1.0 && lvSame.damage()==1.0;
        var lvMob=MobBalance.overLevelRatio(1,30,false,1.0,1.0);
        assert lvMob.level()==24 && lvMob.hp()>1.0 && lvMob.damage()>1.0;
        var lvBoss=MobBalance.overLevelRatio(12,32,true,1.0,1.0);
        assert lvBoss.level()==32 && lvBoss.hp()>2.0 && lvBoss.damage()>1.5;
        assert MobBalance.overworldTargetHp(20,40,24,0,false)>MobBalance.overworldTargetHp(20,5,8.5,0,false);
        assert MobBalance.overworldDamageFloor(100f,24,12,0,false)>MobBalance.overworldDamageFloor(30f,12,0,0,false);
        assert Sol.dimensionZone("minecraft:the_nether")==2;
        assert Sol.dimensionZone("twilightforest:twilight_forest")==3;
        assert Sol.dimensionZone("aether:the_aether")==4;
        assert Sol.dimensionZone("deeperdarker:otherside")==6;
        assert Sol.dimensionZone("minecraft:the_end")==7;
        assert Sol.dimensionZone("sol:nhat")==8;
        System.out.println("PASS: Standard Earth, tiers, summons, legacy, 8 guardians, 9 bosses, co-op, over-level ratio, Overworld adaptive mobs");
    }
}
