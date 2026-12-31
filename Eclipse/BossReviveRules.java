package sol;

final class BossReviveRules {
    static final int DOWN=400, SAVE=80, GIVE_UP=40, RESET=6000, SHIELD=60;
    static final int REVIVE_DEBUFF_TICKS=100; // 5s Slowness I + Weakness I on auto-revive only (not manual rescue)
    static int waitTicks(int previous){return 200+100*Math.clamp(previous,0,2);}
    static int count(int previous){return Math.min(2,previous+1);}
    static boolean reset(int alive,boolean ended){return ended||alive>=RESET;}
    static int next(int current,int delta,int size){return Math.floorMod(current+delta,size);}
    static float bossHealFraction(int partySize){
        if(partySize<2)return 0f;
        return Math.min(0.10f,0.03f+0.01f*(partySize-1)); // 2P:4%, 3P:5%, 4P:6%, 5P:7%, 6P:8%, 7P:9%, 8P+:10%
    }
}
