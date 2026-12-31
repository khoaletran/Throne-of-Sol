package sol;

final class BossReviveRules {
    static final int DOWN=400, SAVE=80, GIVE_UP=40, RESET=6000, SHIELD=60;
    static int waitTicks(int previous){return 200+100*Math.clamp(previous,0,2);}
    static int count(int previous){return Math.min(2,previous+1);}
    static boolean reset(int alive,boolean ended){return ended||alive>=RESET;}
    static int next(int current,int delta,int size){return Math.floorMod(current+delta,size);}
}
