package sol;
final class SoulScale {
    // Rows: common, elite, mini, dungeon, guardian, lord, mythical.
    private static final double[][] POOL={
        {1,1.20,1.40,1.60,1.80,2.00},
        {1,1.60,2.25,2.95,3.65,4.35},
        {1,2.10,3.30,4.60,5.95,7.30},
        {1,2.25,3.65,5.20,6.80,8.45},
        {1,2.40,4.00,5.80,7.60,9.50},
        {1,2.60,4.50,6.60,8.80,11.00},
        {1,2.80,4.90,7.20,9.60,12.00}};
    static int size(int n){return Math.clamp(n,1,12);}
    static double hp(int tier,int count){
        double[] row=POOL[tier];int n=size(count);
        return n<=6?row[n-1]:row[5]+(n-6)*(row[5]-row[4]);
    }
    static double hp(int tier,int count,double coopHpMult){
        double base=hp(tier,count);
        return size(count)<=1?base:1.0+(base-1.0)*Math.clamp(coopHpMult,0.25,4.0);
    }
    static double attack(int n){return new double[]{1.00,1.18,1.35,1.50,1.62,1.72,1.80,1.88,1.95,2.02,2.09,2.15}[size(n)-1];}
    static double attack(int n,double coopDmgMult){
        double base=attack(n);
        return size(n)<=1?base:1.0+(base-1.0)*Math.clamp(coopDmgMult,0.25,4.0);
    }
    static int posture(int count){int n=size(count);return n==1?100:n==2?210:340+140*(n-3);}
    static int band(int n){return n<=1?0:n==2?1:n<=4?2:n<=6?3:4;}
    static int rest(int ticks,int n){return Math.max(3,(int)Math.round(ticks*new double[]{1.00,0.90,0.80,0.72,0.65}[band(n)]));}
    static int wave(int base,int n){return (int)Math.round(base*new double[]{1,1.3,1.6,2,2.5}[band(n)]);}
    static int rank(String id){return switch(id){
        case "mercurios","vespera","ares_varkhan","jovian","kronar","ourion","nereion","gaia","sol_aureon" -> 5;
        case "anulus","typhon","aethon" -> 3;
        default -> 4;
    };}
}
