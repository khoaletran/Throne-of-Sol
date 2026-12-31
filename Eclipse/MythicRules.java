package sol;

public final class MythicRules {
    private MythicRules(){}
    private static final String[] IDS="mercury venus mars jupiter saturn uranus neptune earth".split(" ");
    private static final int[] MANA={50,60,70,70,75,65,70,80};
    private static final int[] CD={440,600,700,640,800,640,720,900};
    public static float skillScale(int power){return 1f+.015f*Math.clamp(power,0,50);}
    private static final double[] POWER={.70,.80,1.10,.90,.85,1,.90,.85};
    static double weight(int k,String gear){
        if(k>=0)return POWER[k];
        if(gear==null)return 1;
        return switch(gear){
            case "guardian_key_mace","ares_warbanner_spear" -> 1.05;
            case "guardian_storm_hammer" -> 1.10;
            case "mercurios_disc" -> .75;
            case "kronar_chrono_scythe" -> .95;
            case "nereion_abyss_trident","sol_eclipse_blade" -> .90;
            case "guardian_venom_bell","vespera_mirror_grimoire","jovian_storm_grimoire",
                 "ourion_star_grimoire","gaia_root_grimoire" -> .65;
            default -> 1;
        };
    }
    static float budget(float scaled,float hp,int k,boolean critical,float spent){
        return Math.max(0f,Math.min(scaled,hp*limit(k,critical)-spent));
    }
    static float limit(int k,boolean critical){
        return switch(k){
            case 0 -> .04f;
            case 1 -> .05f;
            case 2 -> critical?.07f:.05f;
            case 7 -> .02f;
            default -> .04f;
        };
    }
    public static int index(String id){
        for(int i=0;i<8;i++)if(IDS[i].equals(id)||("katana_"+IDS[i]).equals(id))return i;
        return -1;
    }
    public static String id(int i){return IDS[i];}
    public static int mana(int i){return MANA[i];}
    public static int cooldown(int i){return CD[i];}
    public static int warTier(float fraction){return fraction>.75?0:fraction>.5?1:fraction>=.25?2:3;}
    static int warDamage(float fraction){return switch(warTier(fraction)){case 0->22;case 1->26;case 2->32;default->38;};}
    static float warBreak(float fraction){return switch(warTier(fraction)){case 0->1.5f;case 1->1.75f;case 2->2;default->2.5f;};}
    public static int shieldPixels(double value,double pool){return pool<=0||value<=0?0:Math.clamp(Math.round(86*value/pool),1,86);}
    static boolean shouldRewind(float hp,float max,float damage){
        return damage>0&&hp>0&&hp-damage<max*.20f;
    }
    static float rewindHealth(float initial,float hp,float max,float damage){
        float left=Math.max(0,hp-damage);
        return Math.min(max,Math.max(Math.min(1,hp),left+recover(initial,left,max)));
    }
    static float recover(float initial,float current,float max){return Math.min(.25f*max,Math.max(0,initial-current)*.7f);}
    static int shield(int count,boolean boss){return count==0?0:Math.max(boss?8:6,Math.min(10,4+2*count));}
    static int bolt(int count,int index){return count==1?(index==0?12:index==1?8:6):15-index*3;}
    static boolean pulse(long age){return age>0&&age<=160&&age%40==0;}
    static int step(int previous,int increment,int maximum,boolean ready){
        int sum=previous+increment;
        return ready&&sum>=maximum?0:Math.min(maximum-1,sum);
    }
    static int flowerCount(int current){return Math.max(0,current-1);}

}
