package sol;

import java.util.Set;

/** Standard mode. Each source selects exactly one row. HP means effective durability. */
final class MobBalance {
    record Stats(int level, double hp, double damage) {}
    private static final int[] LEVEL={1,3,7,12,17,23,29,35,41,50};
    // Earth wilderness, seven planets, Earth conquest, Sun.
    private static final double[][] HP={
        {1,1.10,1.25,1.45,1.65,1.90,2.15,2.40,2.65,3},
        {1.15,1.30,1.50,1.70,1.95,2.20,2.45,2.70,3,3.30},
        {1.60,1.80,2.10,2.40,2.70,3,3.30,3.60,4},
        {2.20,2.50,2.90,3.30,3.70,4.10,4.50,5,6}
    };
    private static final double[][] DAMAGE={
        {.65,.75,.85,.95,1.05,1.15,1.25,1.35,1.45,1.55},
        {.75,.85,.95,1.05,1.15,1.25,1.35,1.45,1.55,1.65},
        {.85,.95,1.05,1.15,1.25,1.35,1.45,1.55,1.65},
        {.95,1.05,1.15,1.25,1.35,1.45,1.55,1.65,1.75}
    };
    private static final double[] GUARD={.75,.80,.85,.90,.95,1,1.05,1.10};
    private static final double[] BOSS={.80,.85,.90,.95,1,1.05,1.10,1.12,1.12};

    static Stats story(int guardian, int chapter, double base, double maxHp) {
        int index=guardian>=0?guardian:chapter;
        return new Stats(LEVEL[index+1],Math.max(1,base/maxHp),guardian>=0?GUARD[index]:BOSS[index]);
    }

    static boolean cohort(Set<String> tags) {
        for(String tag:tags) if(tag.startsWith("cohort") && tag.length()==7
                && tag.charAt(6)>='0' && tag.charAt(6)<='8') return true;
        return false;
    }

    static Stats mob(int realm, Set<String> tags, String id, boolean baby, boolean neutral, boolean externalBoss) {
        // All key shrines share the Overworld. The wave carries its own chapter.
        boolean guardAdd=tags.contains("sol_guard_add");
        int zone=realm==7&&!guardAdd?0:realm+1;
        if(tags.contains("sol_sentry")||guardAdd){
            for(int i=0;i<8;i++)if(tags.contains("sol_wave_"+i)){zone=i+1;break;}
        }
        int level=LEVEL[zone];
        if(guardAdd)return new Stats(level,.80,.70);
        if(cohort(tags))return new Stats(LEVEL[realm+1],.75,.65);
        int row=tags.contains("sol_chief")?3:tags.contains("sol_elite")?2:
                tags.contains("sol_force")||tags.contains("sol_sentry")||tags.contains("sol_raider")?1:0;
        if(zone==9 && row>1)row=1; // No elite/chief roster on the Sun.
        if(row>0){
            // Older event mobs already carry the original spawn-time HP bonus.
            boolean legacy=row>1 && tags.contains("sol_force") && !tags.contains("sol_base_stats");
            return new Stats(Math.min(50,level+row),legacy?1:HP[row][zone],DAMAGE[row][zone]);
        }
        if(id.equals("minecraft:warden")||id.equals("minecraft:wither")||id.equals("minecraft:ender_dragon"))
            return new Stats(level,1,1);
        if(externalBoss)return new Stats(level,1,.9);
        if(zone!=0)return new Stats(level,HP[0][zone],DAMAGE[0][zone]);
        if(baby && id.equals("minecraft:zombie"))return new Stats(1,.85,.60);
        double damage=switch(id){
            case "minecraft:spider","minecraft:cave_spider" -> .60;
            case "minecraft:creeper","minecraft:witch","minecraft:pillager" -> .75;
            case "minecraft:enderman","minecraft:ravager" -> .85;
            default -> neutral?.80:DAMAGE[0][0];
        };
        return new Stats(1,1,damage);
    }

    static double partyDamage(int count,boolean boss,boolean ranked){
        return 1+Math.clamp(count-1,0,5)*(boss?.05:ranked?.03:0);
    }

    static final double PLAYER_CAP_RATIO=0.80;

    static int playerCapLevel(int playerLevel){
        return Math.clamp((int)Math.floor(Math.max(1,playerLevel)*PLAYER_CAP_RATIO),1,50);
    }

    static int effectiveLevel(int baseMobLevel,int playerLevel){
        return Math.max(Math.clamp(baseMobLevel,1,50),playerCapLevel(playerLevel));
    }

    static int externalBossEffectiveLevel(int baseLevel,int playerLevel){
        return Math.max(Math.clamp(baseLevel,1,50),Math.clamp(playerLevel,1,50));
    }

    static int zoneForLevel(int level){
        int z=-1;
        for(int i=0;i<=8;i++){
            if(LEVEL[i+1]<=level)z=i;
            else break;
        }
        return z;
    }

    static Stats scaleToPlayerCap(Stats base,int playerLevel,int row){
        int target=effectiveLevel(base.level(),playerLevel);
        if(target<=base.level())return base;
        int r=Math.clamp(row,0,HP.length-1);
        double frac=(target-1.0)/49.0;
        double maxHp=switch(r){case 3->6.5;case 2->4.8;case 1->4.0;default->3.4;};
        double maxDmg=switch(r){case 3->2.60;case 2->2.35;case 1->2.15;default->1.95;};
        double baseHpRow=HP[r][0];
        double baseDmgRow=DAMAGE[r][0];
        double curveHp=baseHpRow+(maxHp-baseHpRow)*Math.pow(frac,1.25);
        double curveDmg=baseDmgRow+(maxDmg-baseDmgRow)*frac;
        return new Stats(target,Math.max(base.hp(),curveHp),Math.max(base.damage(),curveDmg));
    }

    static Stats scaleExternalBoss(Stats base,int playerLevel){
        return scaleExternalBoss(base,playerLevel,1.0,1.0);
    }

    static Stats scaleExternalBoss(Stats base,int playerLevel,double overHpMult,double overDmgMult){
        int target=externalBossEffectiveLevel(base.level(),playerLevel);
        if(target<=base.level())return base;
        double extra=target-base.level();
        double hpMult=Math.max(base.hp(),base.hp()*Math.min(4.0,1.0+0.055*extra*Math.clamp(overHpMult,0.25,4.0)));
        double dmgMult=Math.max(base.damage(),base.damage()*Math.min(2.20,1.0+0.032*extra*Math.clamp(overDmgMult,0.25,4.0)));
        return new Stats(target,hpMult,dmgMult);
    }

    static Stats overLevelRatio(int baseTier,int playerLevel,boolean boss,double overHpMult,double overDmgMult){
        int baseLv=Math.clamp(baseTier,1,50);
        int pl=Math.clamp(playerLevel,1,50);
        int target=boss?externalBossEffectiveLevel(baseLv,pl):effectiveLevel(baseLv,pl);
        if(target<=baseLv)return new Stats(baseLv,1.0,1.0);
        double extra=target-baseLv;
        double hpScale=Math.clamp(overHpMult,0.25,4.0);
        double dmgScale=Math.clamp(overDmgMult,0.25,4.0);
        if(boss){
            double hp=Math.min(4.0,1.0+0.055*extra*hpScale);
            double dmg=Math.min(2.20,1.0+0.032*extra*dmgScale);
            return new Stats(target,hp,dmg);
        }
        double hp=Math.min(3.20,1.0+0.045*extra*hpScale);
        double dmg=Math.min(1.85,1.0+0.025*extra*dmgScale);
        return new Stats(target,hp,dmg);
    }

    static double overworldTargetHp(double nativeHp,int playerLevel,double playerOffense,int grade,boolean deepOrNight){
        double lvOff=6.0+Math.clamp(playerLevel,1,50)*0.45;
        double effOff=0.60*lvOff+0.40*Math.max(4.0,playerOffense);
        double hits=switch(Math.clamp(grade,0,3)){case 3->14.0;case 2->9.0;case 1->6.0;default->4.2;};
        if(deepOrNight)hits*=1.15;
        return Math.max(Math.max(1.0,nativeHp),effOff*hits);
    }

    static float overworldDamageFloor(float playerMaxHp,double armor,double toughness,int grade,boolean deepOrNight){
        double armorPct=Math.clamp(armor*0.012+toughness*0.008,0.0,0.38);
        double armorFactor=1.0-armorPct;
        double baseFrac=switch(Math.clamp(grade,0,3)){case 3->0.28;case 2->0.23;case 1->0.19;default->0.16;};
        if(deepOrNight)baseFrac*=1.20;
        return (float)Math.max(1.5,Math.max(10.0,playerMaxHp)*baseFrac*armorFactor);
    }
}
