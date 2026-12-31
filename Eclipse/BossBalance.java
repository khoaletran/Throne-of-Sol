package sol;

import java.util.Map;

/** Effective HP before directional guard. Native HP backs the bar, saves and phase transitions. */
final class BossBalance {
    private static final Map<String,Integer> SOLO=Map.ofEntries(
        Map.entry("mercury_door_keeper",760),Map.entry("venus_breath_counter",990),
        Map.entry("mars_war_boar",1280),Map.entry("jupiter_cyclops",1670),
        Map.entry("saturn_ember_guard",1980),Map.entry("uranus_dawnless_stag",2500),
        Map.entry("neptune_black_tide_guard",3120),Map.entry("earth_root_guard",3840),
        Map.entry("anulus",2320),Map.entry("typhon",4680),Map.entry("aethon",5820),
        Map.entry("mercurios",1200),Map.entry("vespera",1580),Map.entry("ares_varkhan",2060),
        Map.entry("jovian",2680),Map.entry("kronar",3120),Map.entry("ourion",4000),
        Map.entry("nereion",5000),Map.entry("gaia",6240),Map.entry("sol_aureon",7950));
    private static final double[] STAGE_HP={1.15,1.25,1.35,1.45,1.55,1.65,1.78,1.90,2.00};
    private static final int[] LORD_LEVEL={6,11,16,22,28,34,40,47,50};
    static final int GANK_WARN_TICKS=16;
    static final int GANK_COOLDOWN_TICKS=220;
    static final int PHASE_ARMOR_TICKS=35;
    static final int PHASE_WAVE_TICKS=22;
    static final float PHASE_ARMOR_MULT=0.35f; // -65% incoming damage during phase transition
    static final int AFTERSHOCK_DELAY_TICKS=14;
    static final int SPLIT_MARK_WARN_TICKS=28;
    static final int GAP_DASH_WARN_TICKS=12;
    static final int GAP_DASH_RECOVERY_TICKS=6;
    static final float SPLIT_MARK_OVERLAP_CAP=1.35f;
    enum Tactic { NONE, AFTERSHOCK, SPLIT_MARK, GAP_DASH, SOVEREIGN }
    static Tactic tactic(String id){
        return switch(id){
            case "ares_varkhan","jupiter_cyclops","saturn_ember_guard","nereion","earth_root_guard" -> Tactic.AFTERSHOCK;
            case "vespera","jovian","anulus","kronar","ourion","gaia" -> Tactic.SPLIT_MARK;
            case "mercurios","mars_war_boar","uranus_dawnless_stag","typhon","aethon" -> Tactic.GAP_DASH;
            case "sol_aureon" -> Tactic.SOVEREIGN;
            default -> Tactic.NONE; // mercury_door_keeper, venus_breath_counter, neptune_black_tide_guard
        };
    }
    static float castTempo(String id,int phase,boolean enraged,int party){
        boolean guard=SoulScale.rank(id)==4;
        float base=guard
            ?(phase>=3||enraged?1.24f:phase==2?1.16f:1.08f)
            :(phase>=3||enraged?1.32f:phase==2?1.22f:1.12f);
        float coop=Math.min(0.12f,Math.max(0,party-1)*0.03f);
        return Math.min(1.42f,base+coop);
    }
    /** Extends aim tracking by +35% of the lock->hit gap while always locking at least 5 ticks before impact. */
    static int trackingEnd(int lock,int hit){
        if(hit<=5)return Math.min(lock,Math.max(0,hit-1));
        int extended=lock+(int)Math.round(Math.max(0,hit-lock)*0.35);
        return Math.max(lock,Math.min(hit-5,extended));
    }
    static float estusHealFactor(int recentUses){
        return switch(Math.max(0,recentUses)){
            case 0 -> 1.00f;
            case 1 -> 0.70f;
            case 2 -> 0.45f;
            default -> 0.25f;
        };
    }
    static int baseLevel(String id){
        int ch=chapterOf(id);
        int goal=LORD_LEVEL[Math.clamp(ch,0,LORD_LEVEL.length-1)];
        int rank=SoulScale.rank(id);
        if(rank==5)return goal;
        if(rank==3)return Math.max(3,goal-1);
        return Math.max(3,goal-2);
    }
    static int effectivePartyLevel(int maxLevel,double avgLevel){
        double eff=0.60*Math.clamp(maxLevel,1,50)+0.40*Math.clamp(avgLevel,1.0,50.0);
        return Math.clamp((int)Math.round(eff),1,50);
    }
    static int overLevelExcess(String id,int effectivePlayerLevel){
        return Math.max(0,Math.clamp(effectivePlayerLevel,1,50)-baseLevel(id)-2);
    }
    static double overLevelHpMult(String id,int effectivePlayerLevel){return overLevelHpMult(id,effectivePlayerLevel,1.0);}
    static double overLevelHpMult(String id,int effectivePlayerLevel,double scale){
        int ex=overLevelExcess(id,effectivePlayerLevel);
        if(ex<=0)return 1.0;
        return Math.min(4.0,1.0+(0.08*ex+0.0025*ex*ex)*Math.clamp(scale,0.25,4.0));
    }
    static double overLevelAtkMult(String id,int effectivePlayerLevel){return overLevelAtkMult(id,effectivePlayerLevel,1.0);}
    static double overLevelAtkMult(String id,int effectivePlayerLevel,double scale){
        int ex=overLevelExcess(id,effectivePlayerLevel);
        if(ex<=0)return 1.0;
        return Math.min(2.10,1.0+(0.045*ex)*Math.clamp(scale,0.25,4.0));
    }
    static double overLevelPostureMult(String id,int effectivePlayerLevel){
        int ex=overLevelExcess(id,effectivePlayerLevel);
        if(ex<=0)return 1.0;
        return Math.min(1.40,1.0+0.02*ex);
    }
    static int chapterOf(String id){
        return switch(id){
            case "mercury_door_keeper","mercurios" -> 0;
            case "venus_breath_counter","vespera" -> 1;
            case "mars_war_boar","ares_varkhan" -> 2;
            case "jupiter_cyclops","jovian" -> 3;
            case "saturn_ember_guard","anulus","kronar" -> 4;
            case "uranus_dawnless_stag","ourion" -> 5;
            case "neptune_black_tide_guard","nereion" -> 6;
            case "earth_root_guard","typhon","gaia" -> 7;
            case "aethon","sol_aureon" -> 8;
            default -> 0;
        };
    }
    static double stageHpMult(String id){return STAGE_HP[chapterOf(id)];}
    static int peak(int previous,int present){return SoulScale.size(Math.max(previous,present));}
    static double outgoing(double difficulty,int party){
        return difficulty*SoulScale.attack(party);
    }
    static double outgoing(double difficulty,int party,String id,int effectivePlayerLevel,double coopDmgMult,double overDmgMult){
        return difficulty*SoulScale.attack(party,coopDmgMult)*overLevelAtkMult(id,effectivePlayerLevel,overDmgMult);
    }
    static double health(String id,int n){return health(id,n,baseLevel(id),1.0,1.0);}
    static double health(String id,int n,int effectivePlayerLevel,double coopHpMult,double overHpMult){
        return SOLO.getOrDefault(id,1000)*stageHpMult(id)
            *SoulScale.hp(SoulScale.rank(id),n,coopHpMult)
            *overLevelHpMult(id,effectivePlayerLevel,overHpMult);
    }
    static float incoming(float hit,float maximum,double effective){
        return (float)(hit*maximum/effective);
    }
    static final int BRACE=13;
    static final int GUARD_BRACE=15;
    static final int KING_BRACE=18;
    static int braceDuration(boolean king){return king?KING_BRACE:GUARD_BRACE;}
    /**
     * Elden Ring-style two-layer stat & defense scaling:
     * 1) Flat DEF from RPG level + soft-capped shell stat (ATK/DEF curve).
     * 2) Multiplicative Negation % from Armor, Toughness, and Resistance (hard cap 65%).
     */
    static double softCap(double stat,double soft1,double soft2){
        if(stat<=0.0)return 0.0;
        if(stat<=soft1)return stat;
        if(stat<=soft2)return soft1+(stat-soft1)*0.55;
        return soft1+(soft2-soft1)*0.55+(stat-soft2)*0.25;
    }
    static double playerFlatDef(int rpgLevel,int shellStat,boolean sundered){
        double def=8.0+0.60*Math.clamp(rpgLevel,1,50)+1.10*softCap(shellStat,25.0,45.0);
        if(sundered)def*=0.75;
        return Math.max(4.0,def);
    }
    static double eldenDefenseRatio(double atk,double def){
        if(atk<=0.0)return 0.0;
        double r=atk/Math.max(1.0,def);
        if(r<0.125)return 0.10;
        if(r<1.0)return 0.10+0.35*Math.pow((r-0.125)/0.875,1.4);
        if(r<2.5)return 0.45+0.30*Math.pow((r-1.0)/1.5,0.85);
        if(r<8.0)return 0.75+0.15*((r-2.5)/5.5);
        return 0.90;
    }
    static double negation(double armor,double toughness,int resistanceAmplifier){
        double negArmor=Math.clamp(armor*0.020+toughness*0.008,0.0,0.48);
        double negRes=resistanceAmplifier>=0?Math.clamp((resistanceAmplifier+1)*0.16,0.0,0.50):0.0;
        double total=1.0-(1.0-negArmor)*(1.0-negRes);
        return Math.min(0.65,total);
    }
    private static final double[] GUARD_ATK={28,35,43,50,58,68,78,88,95};
    private static final double[] MINOR_ATK={35,44,53,63,73,83,95,108,118};
    private static final double[] KING_ATK ={40,53,63,73,85,98,113,128,144};
    static double moveMotionValue(int moveHit){
        return moveHit>=40?1.85:moveHit>=25?1.28:0.85;
    }
    static double bossAttackRating(String id,boolean king,boolean minor,int moveHit,int phase,boolean enraged,boolean counterStrike,boolean charged,int party,double worldDifficulty){
        return bossAttackRating(id,king,minor,moveHit,phase,enraged,counterStrike,charged,party,worldDifficulty,baseLevel(id),1.0,1.0);
    }
    static double bossAttackRating(String id,boolean king,boolean minor,int moveHit,int phase,boolean enraged,boolean counterStrike,boolean charged,int party,double worldDifficulty,int effectivePlayerLevel,double coopDmgMult,double overDmgMult){
        int ch=chapterOf(id);
        double base=king?KING_ATK[ch]:minor?MINOR_ATK[ch]:GUARD_ATK[ch];
        double atk=base*moveMotionValue(moveHit);
        if(phase>=3)atk*=1.15;
        if(enraged)atk*=1.15;
        if(counterStrike)atk*=1.20;
        if(charged)atk*=1.12;
        atk*=SoulScale.attack(party,coopDmgMult);
        atk*=overLevelAtkMult(id,effectivePlayerLevel,overDmgMult);
        atk*=Math.max(0.5,worldDifficulty);
        return atk;
    }
    static float computeEldenBossDamage(double bossAtk,double flatDef,double totalNegation,boolean frozenShatter){
        double postDef=bossAtk*eldenDefenseRatio(bossAtk,flatDef);
        double postNeg=postDef*(1.0-Math.clamp(totalNegation,0.0,0.65));
        if(frozenShatter)postNeg*=1.25;
        return (float)Math.max(1.0,postNeg);
    }
}
