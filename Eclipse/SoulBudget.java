package sol;

public final class SoulBudget {
    public static final int[] GOAL={6,11,16,22,28,34,40,47,50};
    static void configure(){
        // Populate the existing per-chapter schedules before the first player joins.
        for(int z=0;z<GOAL.length;z++){
            int xp=chapter(z);
            CampaignXp.BOSS[z]=(int)Math.round(.20*xp);
            if(z<8){
                CampaignXp.GUARD[z]=(int)Math.round(.10*xp);
                CampaignXp.MAIN[z]=(int)Math.round(.20*xp);
            }
        }
    }
    static int total(int level){return 45*level*(level-1)/2;}
    static int chapter(int i){return total(GOAL[i])-total(i==0?1:GOAL[i-1]);}
    public static double catchup(int best,int current){
        double extra=best>=50?.75:best>=40?.5:best>=30?.3:best>=20?.15:0;
        return 1+extra*Math.clamp((best-current)/10.0,0,1);
    }
    static int points(int pool,double damage,int perfect,int breaks,int weak,int mechanics,boolean won){
        double primary=Math.min(40,40*damage);
        double skill=Math.min(10,5*perfect)+Math.min(10,10*breaks)+Math.min(10,10*weak)+Math.min(10,5*mechanics);
        // Surplus useful support or damage can cover a role's missing opportunities.
        double flex=Math.min(70,Math.max(0,damage-1)*20+Math.max(0,mechanics-2)*5+Math.max(0,perfect-2)*2);
        return (int)Math.floor(pool*(Math.min(80,primary+skill+flex)+(won?20:0))/100+1e-6);
    }
}
