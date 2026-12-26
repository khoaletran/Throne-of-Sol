package sol.magic;

/** Cumulative XP, stored independently for each power. */
public final class Mastery {
    private Mastery() {}
    private static final int[] thresholds=new int[51];
    static {
        for(int i=0;i<50;i++) thresholds[i+1]=thresholds[i]+cost(i);
    }
    public static int cost(int level){
        return level<5?15:level<12?20:level<20?30:level<30?40:level<40?55:75;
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
        return delta<=-5?1.25:delta<=2?1.0:delta<=4?0.5:delta<=6?0.2:0.0;
    }
    public static double scaledKillXpExact(int baseXp,int zone,int mobTier,int masteryLevel,boolean boss){
        if(baseXp<=0)return 0.0;
        int adjusted=(!boss&&baseXp==5)?zoneKillBase(zone):baseXp;
        return adjusted*masteryFactor(masteryLevel,mobTier,boss);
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
