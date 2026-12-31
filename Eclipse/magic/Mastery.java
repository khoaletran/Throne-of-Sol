package sol.magic;

/** Cumulative XP, stored independently for each power. */
public final class Mastery {
    private Mastery() {}
    private static final int[] thresholds=new int[51];
    static {
        for(int i=0;i<50;i++) thresholds[i+1]=thresholds[i]+cost(i);
    }
    public static int cost(int level){
        return level<5?14:level<12?18:level<20?28:level<30?37:level<40?50:69;
    }
    static int start(int level){return thresholds[Math.clamp(level,0,50)];}
    static int level(int xp){
        int pos=java.util.Arrays.binarySearch(thresholds,Math.max(0,xp));
        return pos>=0?pos:-pos-2;
    }
    static int migrate(int old){
        old=Math.clamp(old,0,500);
        return start(old/10)+old%10*cost(old/10)/10;
    }
    // Story ranks take precedence over generic boss flags and dungeon ranks.
    static int killXp(java.util.Set<String> tags,boolean enemy,boolean nativeBoss){
        if(tags.contains("sol_trainer"))return 0;
        int reward=tags.contains("sol_keeper")?80:tags.contains("sol_chief")||nativeBoss?40:enemy?5:0;
        for(String tag:tags){
            if(tag.matches("keeper[0-8]"))return 150;
            if(tag.matches("warden[0-7]"))reward=80;
            if(tag.matches("keyboss[0-8]")||tag.equals("sol_boss")||tag.equals("miniboss"))
                reward=Math.max(reward,40);
        }
        return reward;
    }
    public static int externalBossTier(float maxHealth,boolean nativeBoss){
        if(!nativeBoss&&maxHealth<150f)return 0;
        if(maxHealth>=800f)return 4;
        if(maxHealth>=500f)return 3;
        if(maxHealth>=300f)return 2;
        return 1;
    }
    public static int externalBossMasteryXp(int tier){
        return switch(tier){
            case 1 -> 35;
            case 2 -> 55;
            case 3 -> 75;
            case 4 -> 100;
            default -> 0;
        };
    }
    public static int externalBossMinMobTier(int tier){
        return switch(tier){
            case 1 -> 12;
            case 2 -> 23;
            case 3 -> 35;
            case 4 -> 41;
            default -> 1;
        };
    }
    public static boolean isBossXp(int xp){
        return xp>=35;
    }
    public static int killXp(java.util.Set<String> tags,boolean enemy,boolean nativeBoss,float maxHealth){
        if(tags.contains("sol_trainer"))return 0;
        int solReward=0;
        if(tags.contains("sol_keeper"))solReward=80;
        else if(tags.contains("sol_chief"))solReward=40;
        for(String tag:tags){
            if(tag.matches("keeper[0-8]"))return 150;
            if(tag.matches("warden[0-7]"))solReward=Math.max(solReward,80);
            if(tag.matches("keyboss[0-8]")||tag.equals("sol_boss")||tag.equals("miniboss"))
                solReward=Math.max(solReward,40);
        }
        if(solReward>0)return solReward;
        int extTier=externalBossTier(maxHealth,nativeBoss);
        if(extTier>0&&(nativeBoss||enemy))return externalBossMasteryXp(extTier);
        return enemy?5:0;
    }
    public static double mobDifficultyMult(java.util.Set<String> tags,float maxHealth){
        if(maxHealth>=50f||tags.contains("sol_raider")||tags.contains("sol_elite"))return 1.5;
        if(maxHealth>=30f||tags.contains("sol_force"))return 1.2;
        return 1.0;
    }
    public static int bossMilestonesReached(float powerDmg,float maxHealth){
        if(maxHealth<=0f||powerDmg<=0f)return 0;
        return Math.clamp((int)Math.floor((powerDmg/maxHealth)*10.0),0,10);
    }
    public static int zoneTier(int zone){
        return switch(zone){
            case 0 -> 3;
            case 1 -> 7;
            case 2 -> 12;
            case 3 -> 17;
            case 4 -> 23;
            case 5 -> 29;
            case 6 -> 35;
            case 7 -> 41;
            case 8 -> 50;
            default -> 1;
        };
    }
    public static int zoneKillBase(int zone){
        return switch(zone){
            case 0 -> 4;
            case 1 -> 6;
            case 2 -> 8;
            case 3 -> 11;
            case 4 -> 14;
            case 5 -> 18;
            case 6 -> 22;
            case 7 -> 26;
            case 8 -> 32;
            default -> 3;
        };
    }
    public static double masteryFactor(int masteryLevel,int mobTier,boolean boss){
        int delta=masteryLevel-mobTier;
        if(boss)return delta<=-5?1.25:delta<=2?1.0:delta<=6?0.75:0.5;
        return delta<=-5?1.25:delta<=2?1.0:delta<=4?0.65:delta<=6?0.30:delta<=8?0.10:0.0;
    }
    public static double scaledKillXpExact(int baseXp,int zone,int mobTier,int masteryLevel,boolean boss){
        return scaledMobKillXpExact(baseXp,zone,mobTier,masteryLevel,boss,1.0);
    }
    public static double scaledMobKillXpExact(int baseXp,int zone,int mobTier,int masteryLevel,boolean boss,double difficultyMult){
        if(baseXp<=0)return 0.0;
        double adjusted=(!boss&&baseXp==5)?zoneKillBase(zone)*difficultyMult:baseXp;
        return adjusted*masteryFactor(masteryLevel,mobTier,boss);
    }
    public static double playerScaledMasteryFactor(int masteryLevel,int effectiveMobTier,int playerLevel,boolean boss){
        if(boss)return masteryFactor(masteryLevel,effectiveMobTier,true);
        if(masteryLevel-effectiveMobTier<=-5)return 1.35;
        double f=masteryFactor(masteryLevel,effectiveMobTier,false);
        int cap=Math.clamp((int)Math.floor(Math.max(1,playerLevel)*0.80),1,50);
        return effectiveMobTier>=cap?Math.max(0.65,f):f;
    }
    public static double scaledPlayerMobKillXpExact(int baseXp,int effectiveZone,int effectiveMobTier,int masteryLevel,int playerLevel,boolean boss,double difficultyMult){
        if(baseXp<=0)return 0.0;
        double scaledDiff=difficultyMult>=1.5?1.85:difficultyMult>=1.2?1.35:1.0;
        int zBase=effectiveZone>=6?zoneKillBase(effectiveZone)+4:zoneKillBase(effectiveZone);
        double adjusted=(!boss&&baseXp==5)?zBase*scaledDiff:baseXp;
        return adjusted*playerScaledMasteryFactor(masteryLevel,effectiveMobTier,playerLevel,boss);
    }
    public static String trainingKey(String slug){
        return switch(slug){
            case "cu_hoa","dai_hinh","truot_bang","phong_bo","buoc_nhe" -> "solrpg.training.move";
            case "chup_troi" -> "solrpg.training.catch";
            case "nhay_buoc","dau_neo" -> "solrpg.training.blink";
            default -> "solrpg.training.default";
        };
    }
    public static String training(String slug){
        return switch(slug){
            case "cu_hoa","dai_hinh","truot_bang","phong_bo","buoc_nhe" -> "Đi 20 khối: +1 điểm (tối đa 6/phút)";
            case "chup_troi" -> "Đấm trúng +1 • Boss +3 • Bắt đạn +2 điểm";
            case "nhay_buoc","dau_neo" -> "Dịch chuyển từ 6 khối trở lên: +1 điểm";
            default -> "Trúng quái +1 • Boss +3 • Hạ quái +5 điểm";
        };
    }
    public static int castXp(String slug){
        return switch(slug){
            case "nhay_buoc","dau_neo" -> 1;
            default -> 0;
        };
    }
}
