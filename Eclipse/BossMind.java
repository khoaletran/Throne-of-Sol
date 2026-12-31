package sol;

import java.util.*;
import static java.lang.Math.*;
import sol.BossArt.Move;

/** Encounter state. Tier-specific observation windows; no player inputs or persistent tags. */
final class BossMind {
    enum Style { SENTINEL, HUNTER, DUELIST, ARTILLERY, CONTROL, TITAN, SOVEREIGN }
    enum Tier {
        MEDIUM(1.18,.76,.66,40,5,160,1.32), HIGH(1.42,.85,.78,32,6,160,1.45),
        VERY_HIGH(1.70,.90,.87,26,7,260,1.58), DEMON(1.98,.94,.94,22,9,300,1.70);
        final double damage,guard,dodge,speed;
        final int cooldown,combo,memory;
        Tier(double damage,double guard,double dodge,int cooldown,int combo,int memory,double speed){
            this.damage=damage;this.guard=guard;this.dodge=dodge;this.cooldown=cooldown;
            this.combo=combo;this.memory=memory;this.speed=speed;
        }
        int braceCooldown(int party){return cooldown-Math.clamp(party-1,0,7);}
        int kingBraceCooldown(int party,boolean rooted){
            return Math.max(BossBalance.KING_BRACE+4,(int)Math.round(braceCooldown(party)*(rooted?0.65:0.80)));
        }
        int evadeCooldown(boolean king){return king?(30-4*ordinal()):(38-5*ordinal());}
        double rangedGuard(){return Math.min(0.80,guard*0.84);}
    }
    record Plan(Style style,Tier tier,double pace,int[] order){
        int limit(){return tier.combo;}
        int follow(int previous){
            for(int i=0;i<order.length;i++)if(order[i]==previous)return order[(i+1)%order.length];
            return -1;
        }
    }
    static final Map<String,Plan> plans=new LinkedHashMap<>();
    private static void add(String key,Style style,Tier tier,double pace,int... order){
        plans.put(key,new Plan(style,tier,pace*tier.speed,order));
    }
    static {
        add("mercury_door_keeper",Style.SENTINEL,Tier.MEDIUM,.24,5,3,2,1,4,6);
        add("mercurios",Style.DUELIST,Tier.HIGH,.29,10,9,7,8,11,12,13,14,15);
        add("venus_breath_counter",Style.CONTROL,Tier.MEDIUM,.22,20,16,17,18,21,19);
        add("vespera",Style.DUELIST,Tier.HIGH,.28,24,23,25,22,27,28,26,29,30);
        add("mars_war_boar",Style.HUNTER,Tier.HIGH,.32,31,34,32,33,35,36);
        add("ares_varkhan",Style.SENTINEL,Tier.VERY_HIGH,.26,40,39,37,38,42,43,41,44,45);
        add("jupiter_cyclops",Style.TITAN,Tier.HIGH,.20,49,50,46,47,48,51);
        add("jovian",Style.ARTILLERY,Tier.VERY_HIGH,.23,54,53,55,52,57,56,58,59,60);
        add("saturn_ember_guard",Style.DUELIST,Tier.HIGH,.28,61,62,63,64,65,66);
        add("anulus",Style.CONTROL,Tier.VERY_HIGH,.22,67,69,68,71,70,73,74,72);
        add("kronar",Style.CONTROL,Tier.VERY_HIGH,.22,78,76,75,77,79,81,82,80,83);
        add("uranus_dawnless_stag",Style.HUNTER,Tier.VERY_HIGH,.34,85,86,84,87,88,89);
        add("ourion",Style.ARTILLERY,Tier.VERY_HIGH,.24,93,91,90,92,95,94,96,97,98);
        add("neptune_black_tide_guard",Style.SENTINEL,Tier.VERY_HIGH,.23,99,100,101,103,102,104);
        add("nereion",Style.CONTROL,Tier.DEMON,.25,108,105,106,107,109,110,111,112,113);
        add("earth_root_guard",Style.TITAN,Tier.VERY_HIGH,.19,117,118,115,114,116,119);
        add("typhon",Style.HUNTER,Tier.DEMON,.29,122,121,120,124,123,125,126,127);
        add("gaia",Style.CONTROL,Tier.DEMON,0,128,129,130,131,132,133,134,135,136);
        add("aethon",Style.HUNTER,Tier.DEMON,.32,139,138,137,140,141,142,143,144);
        add("sol_aureon",Style.SOVEREIGN,Tier.DEMON,.31,147,145,146,148,149,151,152,150,154,155,153,156);
    }
    final Plan plan;
    final Map<UUID,History> history=new HashMap<>();
    final int[] used=new int[157];
    History target;
    boolean surrounded,elevated,enraged;
    History memory(UUID id){return history.computeIfAbsent(id,k->new History(plan.tier.memory));}
    double priority(UUID id,long tick){
        var h=history.get(id);
        if(h==null)return 0;
        return (h.shotUntil>tick?7:0)+(h.spamUntil>tick?6:0)+(h.noticedDrink(tick)?14:0);
    }
    int previous,chain,casts,misses,wallSide=1,blocked,stuckTicks,kiteTicks;
    long evadeUntil,evadeReady,stepUntil,nextScan,heavyReady,tacticReady,aftershockAt,splitMarkAt,gapDashAt;
    double stepAngle,aimFactor,aftershockX,aftershockY,aftershockZ,aftershockR;
    final List<double[]> splitMarks=new ArrayList<>();
    UUID gapDashTarget;
    boolean struck,crashed;
    final SoulFight soul;
    BossMind(String id){soul=new SoulFight(id);plan=Objects.requireNonNull(plans.get(id));target=new History(plan.tier.memory);}
    static final class History {
        static final int CLOSE=1,BLOCK=2,FAR=4,BACK=8,CIRCLE=16,RETREAT=32;
        final int[] samples;
        final int window;
        History(int window){this.window=window;samples=new int[window/5];}
        long spamUntil,lastHit=-1000;
        int streak;
        double anchorX,anchorZ;
        String previous="";
        static final class Repeat {
            long serial=-1,time=-1000;
            int count;
            float factor=1;
        }
        final Map<String,Repeat> repeats=new HashMap<>();
        // Identical pulses share one response. Changing skills winds down the other stacks.
        float spell(String skill,long serial,long tick){
            var r=repeats.computeIfAbsent(skill,k->new Repeat());
            if(r.serial==serial)return r.factor;
            if(tick-r.time>window)r.count=0;
            if(!previous.equals(skill)){
                for(var other:repeats.values())if(other!=r)other.count=max(0,other.count-2);
                previous=skill;
            }
            r.serial=serial;r.time=tick;r.count=min(6,r.count+1);
            if(r.count>=3)spamUntil=tick+60;
            return r.factor=switch(r.count){case 1,2->1f;case 3->.8f;case 4->.6f;case 5->.4f;default->.25f;};
        }
        float stationary(double px,double pz,long tick,boolean opening){
            if(opening||tick-lastHit>32||hypot(px-anchorX,pz-anchorZ)>1.35){
                streak=0;anchorX=px;anchorZ=pz;
            }
            lastHit=tick;
            if(opening)return 1;
            streak=min(6,streak+1);
            if(streak>=3)spamUntil=tick+45;
            return streak<3?1:streak<5?.65f:.35f;
        }
        int cursor;
        long last=-1000,drinkUntil,shotUntil,drinking=-1,parryAt=-1000,adaptUntil;
        void recordParry(long t){
            if(t-parryAt<=100)adaptUntil=t+100;
            parryAt=t;
        }
        boolean noticedDrink(long t){return t>=drinking+5&&t<drinkUntil;}
        boolean familiar(long t){return t>=parryAt+6&&t<adaptUntil;}
        double x,z,vx,vz,turn;
        int count(int flag){
            int n=0;for(int f:samples)if((f&flag)!=0)n++;return n;
        }
        void sample(long tick,double px,double pz,double dx,double dz,double yaw,double range,boolean shield,boolean drink){
            long elapsed=tick-last;
            if(elapsed<5)return;
            if(elapsed>window){Arrays.fill(samples,0);vx=vz=turn=0;}
            else for(int i=1;i<elapsed/5;i++)samples[cursor++%samples.length]=0;
            double dist=max(.01,hypot(dx,dz));
            if(elapsed<=10&&hypot(px-x,pz-z)<4){
                vx=.4*vx+.6*(px-x)/elapsed;vz=.4*vz+.6*(pz-z)/elapsed;
            }else vx=vz=0;
            double lateral=(vx*dz-vz*dx)/dist;
            turn=.6*turn+.4*lateral;
            int f=dist<=4*range?CLOSE:dist>8*range?FAR:0;
            if(shield)f|=BLOCK;
            if(drink){
                if(tick>=drinkUntil)drinking=tick;
                drinkUntil=tick+15;
            }
            if((vx*dx+vz*dz)/dist>.07)f|=RETREAT;
            if(abs(lateral)>.075)f|=CIRCLE;
            if((dx*sin(yaw)+dz*cos(yaw))/dist<-.3)f|=BACK;
            samples[cursor++%samples.length]=f;
            x=px;z=pz;last=tick;
        }
    }
    long now;
    void focus(UUID player,long tick){
        now=tick;
        if(tick>=nextScan){
            history.values().removeIf(h->tick-max(h.last,max(h.lastHit,h.shotUntil))>h.window&&h.repeats.values().stream().noneMatch(r->tick-r.time<=h.window));
            nextScan=tick+40;
        }
        target=memory(player);
    }
    double bonus(Move a,double dist,int phase){
        int score=0;
        if(soul.breached){
            if(a.row()==soul.weak.row())score-=soul.id.equals("jovian")&&soul.targets.used.size()<3?-12:14;
            if(a.support())score-=30;
            if(soul.id.equals("ares_varkhan"))score+=a.row()==42||a.row()==45?-500:a.rush()?30:0;
            if(soul.id.equals("jovian")&&soul.targets.used.size()>=2&&a.row()==60)score-=500;
        }
        if(a.row()==soul.weak.row())score+=now<soul.suppressed?-1000:3+phase;
        if(soul.weak.trigger()==SoulRules.Trigger.BANNER){
            if(soul.targets.banner!=null&&a.row()==41)score+=16;
            if(now<soul.suppressed&&a.row()==45)score-=1000;
        }
        if(target.familiar(now)&&a.hit()>=25)score+=7;
        String spec=a.area();
        boolean tracking=spec.startsWith("target:")||spec.startsWith("cluster:");
        boolean sweep=spec.startsWith("fan")||spec.startsWith("disk")||spec.startsWith("orbit");
        boolean spread=spec.startsWith("lanes")||spec.startsWith("rays")||spec.startsWith("petals");
        if(chain>0&&plan.follow(previous)==a.row())score+=23;
        if(used[a.row()]>0)score-=max(0,4-(casts-used[a.row()]))*4;
        else score+=6;
        if(a.support())return score+(dist>10?-30:-4);
        if(a.hit()>=40&&now<heavyReady)score-=45;
        if(dist<4.5&&a.hit()<25)score+=12;
        if(dist>=6.0&&a.hit()>=40&&now>=heavyReady)score+=10;
        if(surrounded)score+=sweep?32:spread?17:0;
        if(elevated)score+=tracking?45:a.projectile()?30:0;
        if(target.spamUntil>now)score+=dist>5?(tracking||a.rush()?26:0):(sweep||a.hit()<=24?20:0);
        if(enraged)score+=a.phase()==3?18:0;
        if(casts%4!=3){
        if(target.count(History.BACK)>=2||target.count(History.CIRCLE)>=3)score+=sweep?14:spread?7:0;
        if(target.count(History.FAR)>=3||target.shotUntil>now)score+=a.rush()?15:tracking?11:0;
        if(target.count(History.BLOCK)>=3)score+=tracking||a.hit()>=30?15:0;
        if(target.count(History.RETREAT)>=3)score+=spread||tracking?12:0;
        if(target.count(History.CLOSE)>=3&&dist<5)score+=sweep?9:0;
        if(target.noticedDrink(now))score+=(a.rush()||a.hit()<=24||tracking)?42:0;
        }
        if(misses>1)score+=tracking||sweep?8:0;
        score+=switch(plan.style()){
            case HUNTER -> dist>5&&a.rush()?11:0;
            case SENTINEL -> dist<4&&sweep?6:0;
            case CONTROL -> spread||spec.startsWith("ring:")?5:0;
            case DUELIST -> a.hit()<=23?5:0;
            case TITAN -> a.hit()>=26?6:0;
            case ARTILLERY -> tracking?7:0;
            case SOVEREIGN -> a.phase()==phase?7:0;
        };
        return score;
    }
    void begin(Move a,double roll){
        previous=a.row();used[previous]=++casts;
        struck=crashed=false;
        // One decision per cast. A misread never redirects the strike after lock.
        aimFactor=roll<.16-.04*plan.tier.ordinal()?0:plan.limit()+2;
    }
    double lead(double speed){
        return clamp(speed*aimFactor,-2.5,2.5);
    }
    int recover(Move a,int phase){
        if(!a.support())misses=struck?0:min(4,misses+1);
        int limit=enraged?plan.limit():min(plan.limit(),phase+2+plan.tier.ordinal());
        boolean punish=crashed||(!struck&&a.rush())||a.hit()>=40;
        if(punish||++chain>=limit){
            chain=0;
            return max(BossTactics.recovery(a,phase,false),crashed?28:a.hit()>=40?22:punish?18:9);
        }
        return BossTactics.recovery(a,phase,true);
    }
}
