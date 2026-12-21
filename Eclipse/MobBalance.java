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
}
