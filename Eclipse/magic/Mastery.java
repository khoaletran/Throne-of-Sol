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
    public static String training(String slug){
        return switch(slug){
            case "cu_hoa" -> "Cự Hóa +2 • Đi 20 khối +1, tối đa 6";
            case "dai_hinh" -> "Đại Hình +4 • Đi 20 khối +1, tối đa 6";
            case "chup_troi" -> "Đấm trúng +1 • Boss +3 • Bắt đạn +3";
            case "nhay_buoc","dau_neo","quay_ve" -> "Dịch chuyển thành công +1 XP";
            case "truot_bang" -> "Băng Bộ • Đi 20 khối +1 XP";
            case "phong_bo" -> "Di chuyển +2 XP mỗi lần dùng chiêu";
            case "lang_hoa","su_hoa","ung_hoa" -> "Hóa thú thành công +2 XP";
            default -> castXp(slug)>0?"Kích hoạt thành công +2 XP":"Trúng quái +1 • Boss +3 • Hạ quái +5 XP";
        };
    }
    public static int castXp(String slug){
        return switch(slug){
            case "nhay_buoc","dau_neo","quay_ve" -> 1;
            case "phong_bo","lan_bong","mang_nuoc","vo_go","bam_dat","buoc_nhe",
                "goi_linh","che_chu","hop_linh","khai_kiem","lay_mau","doi_vo" -> 2;
            default -> 0;
        };
    }
}
