package sol;
final class SoulScale {
    // Rows: common, elite, mini, dungeon, guardian, lord, mythical.
    private static final double[][] POOL={
        {1,1.15,1.3,1.45,1.6,1.75},{1,1.5,2,2.5,3,3.5},
        {1,1.85,2.75,3.7,4.65,5.6},{1,2,3.2,4.5,5.75,7},
        {1,2.1,3.4,4.8,6.2,7.6},{1,2.3,3.8,5.5,7.2,9},
        {1,2.5,4.2,6,8,10}};
    static int size(int n){return Math.clamp(n,1,12);}
    static double hp(int tier,int count){
        double[] row=POOL[tier];int n=size(count);
        return n<=6?row[n-1]:row[5]+(n-6)*(row[5]-row[4]);
    }
    static double attack(int n){return new double[]{1,1.12,1.22,1.32,1.4,1.48,1.54,1.6,1.65,1.7,1.75,1.8}[size(n)-1];}
    static int posture(int count){int n=size(count);return n==1?100:n==2?165:240+70*(n-3);}
    static int band(int n){return n<=1?0:n==2?1:n<=4?2:n<=6?3:4;}
    static int rest(int ticks,int n){return (int)Math.round(ticks*new double[]{1,.97,.93,.9,.85}[band(n)]);}
    static int wave(int base,int n){return (int)Math.round(base*new double[]{1,1.3,1.6,2,2.5}[band(n)]);}
    static int rank(String id){return switch(id){
        case "mercurios","vespera","ares_varkhan","jovian","kronar","ourion","nereion","gaia","sol_aureon" -> 5;
        case "anulus","typhon","aethon" -> 3;
        default -> 4;
    };}
}
