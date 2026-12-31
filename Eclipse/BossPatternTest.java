package sol;

import java.nio.file.*;
import java.util.*;
import com.google.gson.*;

public final class BossPatternTest {
    static void check(boolean ok,String detail){if(!ok)throw new AssertionError(detail);}
    public static void main(String[] args) throws Exception{
        var dir=Path.of("Eclipse/resources/assets/solrpg");
        var rigs=JsonParser.parseString(Files.readString(dir.resolve("boss_moves.json"))).getAsJsonObject();
        check(BossTactics.brace(150,164,100,3),"queued pressure");
        check(!BossTactics.brace(150,164,175,3)&&!BossTactics.brace(164,164,100,3),"brace duration");
        check(BossTactics.phase(.7,1)==2&&BossTactics.phase(.35,1)==3,"phase boundaries");
        check(BossMind.plans.keySet().equals(rigs.keySet()),"incomplete AI profiles");
        var types=Files.readString(Path.of("Eclipse/SolBossEntity.java"));
        for(String lang:List.of("vi_vn","en_us")){
            var names=JsonParser.parseString(Files.readString(dir.resolve("lang/"+lang+".json"))).getAsJsonObject();
            for(String id:rigs.keySet()){
                check(types.contains("add(\"" +id+"\","),id+" missing type");
                check(names.has("entity.solrpg."+id)&&names.has("item.solrpg."+id+"_spawn_egg"),lang+" "+id);
                check(Files.isRegularFile(dir.resolve("models/item/"+id+"_spawn_egg.json")),id+" egg model");
            }
        }
        check(BossBalance.peak(5,2)==5&&BossBalance.peak(1,12)==12,"party peak");
        check(BossBalance.braceDuration(true)==BossBalance.KING_BRACE&&BossBalance.braceDuration(false)==BossBalance.GUARD_BRACE,"brace durations");
        check(Math.abs(BossPattern.combatReach(3.2,3.2,true)-1.45)<1e-9,"king combat reach");
        check(Math.abs(BossPattern.combatReach(1.85,1.85,false)-1.32)<1e-9,"guardian combat reach");
        check(Math.abs(BossPattern.moveReachScale(1.0,16,true)-0.88)<1e-9,"light reach tight");
        check(Math.abs(BossPattern.moveReachScale(1.0,30,true)-1.20)<1e-9,"med reach balanced");
        check(Math.abs(BossPattern.moveReachScale(1.0,52,true)-1.55)<1e-9,"heavy reach wide");
        check(BossBalance.moveMotionValue(16)==0.75&&BossBalance.moveMotionValue(30)==1.15&&BossBalance.moveMotionValue(52)==1.75,"mv tiers");
        check(BossBalance.stageHpMult("sol_aureon")>BossBalance.stageHpMult("mercurios"),"stage hp progression");
        // Elden Ring 2-layer scaling checks (no race/element hardcoding)
        check(Math.abs(BossBalance.softCap(20,25,45)-20.0)<1e-9,"softCap linear");
        check(Math.abs(BossBalance.softCap(35,25,45)-30.5)<1e-9,"softCap tier1");
        check(Math.abs(BossBalance.softCap(65,25,45)-41.0)<1e-9,"softCap tier2");
        double r05=BossBalance.eldenDefenseRatio(50,100);
        double r10=BossBalance.eldenDefenseRatio(100,100);
        double r20=BossBalance.eldenDefenseRatio(200,100);
        double r40=BossBalance.eldenDefenseRatio(400,100);
        check(r05<r10&&Math.abs(r10-0.45)<1e-9&&r10<r20&&r20<r40&&r40<=0.90,"elden atk/def curve");
        check(BossBalance.negation(40,20,4)==0.72,"negation hard cap 72%");
        double defNormal=BossBalance.playerFlatDef(30,20,false);
        double defSunder=BossBalance.playerFlatDef(30,20,true);
        check(Math.abs(defSunder-defNormal*0.75)<1e-9,"sunder reduces flat def 25%");
        double sunAtk=BossBalance.bossAttackRating("sol_aureon",true,false,50,1,false,false,false,1,1.0);
        double mercAtk=BossBalance.bossAttackRating("mercurios",true,false,20,1,false,false,false,1,1.0);
        check(sunAtk>mercAtk*3.0,"sun heavy >> mercury light");
        float dpsHit=BossBalance.computeEldenBossDamage(sunAtk,BossBalance.playerFlatDef(40,5,false),BossBalance.negation(16,4,-1),false);
        float tankHit=BossBalance.computeEldenBossDamage(sunAtk,BossBalance.playerFlatDef(40,40,false),BossBalance.negation(22,12,0),false);
        check(tankHit<dpsHit*0.65f,"tank naturally takes much less without hardcode");
        check(Math.abs(BossPattern.combatReach(3.2,3.2,true)-1.45)<1e-9,"king combat reach");
        check(Math.abs(BossPattern.combatReach(1.85,1.85,false)-1.32)<1e-9,"guardian combat reach");
        check(Math.abs(BossPattern.moveReachScale(1.0,16,true)-0.88)<1e-9,"light reach tight");
        check(Math.abs(BossPattern.moveReachScale(1.0,30,true)-1.20)<1e-9,"med reach balanced");
        check(Math.abs(BossPattern.moveReachScale(1.0,52,true)-1.55)<1e-9,"heavy reach wide");
        check(BossBalance.moveMotionValue(16)==0.75&&BossBalance.moveMotionValue(30)==1.15&&BossBalance.moveMotionValue(52)==1.75,"mv tiers");
        double[] expected={1,1,1.18,1.35,1.50,1.62,1.72,1.80,1.88,1.95,2.02,2.09,2.15};
        for(double difficulty:new double[]{.78,1,1.22,1.42}){
            for(int count=0;count<expected.length;count++)
                check(Math.abs(BossBalance.outgoing(difficulty,count)-difficulty*expected[count])<1e-9,
                    "encounter damage "+count);
            check(Math.abs(BossBalance.outgoing(difficulty,BossBalance.peak(8,1))-difficulty*1.88)<1e-9,"party leave");
        }
        int baseLvM=BossBalance.baseLevel("mercurios");
        check(BossBalance.overLevelHpMult("mercurios",baseLvM+2)==1.0,"grace buffer hp");
        check(BossBalance.overLevelAtkMult("mercurios",baseLvM+2)==1.0,"grace buffer atk");
        check(BossBalance.health("mercurios",1,baseLvM+12,1.0,1.0)>BossBalance.health("mercurios",1)*1.7,"overlevel hp +10");
        check(BossBalance.bossAttackRating("mercurios",true,false,28,1,false,false,false,1,1.0,baseLvM+12,1.0,1.0)
            >BossBalance.bossAttackRating("mercurios",true,false,28,1,false,false,false,1,1.0)*1.4,"overlevel atk +10");
        check(BossBalance.overLevelHpMult("mercurios",50)<=4.0&&BossBalance.overLevelAtkMult("mercurios",50)<=2.10,"overlevel caps");
        for(String id:rigs.keySet())for(int n=1;n<=12;n++){
            double pool=BossBalance.health(id,n);
            check(pool>=320&&(n==1||pool>BossBalance.health(id,n-1)),"HP progression "+id);
            for(double mode:new double[]{.8,1,1.3,1.65}){
                float max=(float)Math.min(1024,Math.min(1024,pool)*mode);
                check(Math.abs(BossBalance.incoming(6,max,pool*mode)/max-6/(pool*mode))<1e-8,"HP cap "+id);
            }
        }
        int moves=0,defenses=0,support=0;
        var ids=new HashSet<Integer>();
        var patches=JsonParser.parseString(Files.readString(dir.resolve("solmodels/3d156/body.json"))).getAsJsonObject();
        for(var key:rigs.keySet()){
            var rig=rigs.getAsJsonObject(key);
            var kit=new Gson().fromJson(rig,BossArt.Rig.class).moves();
            var mind=new BossMind(key);
            var plan=mind.plan;
            var tier=plan.tier();
            check(Math.abs(BossTactics.guarded(10,0,0,2,tier)-10*(1-tier.guard))<.001
                &&BossTactics.guarded(10,0,0,-2,tier)==10,"front only");
            check(Math.abs(BossTactics.guarded(10,0,0,2,tier,false)-10*(1-tier.rangedGuard()))<.001
                &&BossTactics.guarded(10,0,0,-2,tier,false)==10,"ranged front guard");
            check(tier.kingBraceCooldown(8,false)>BossBalance.KING_BRACE,"king guard loop");
            check(tier.evadeCooldown(true)<tier.evadeCooldown(false),"king dodge faster");
            var h=mind.memory(new UUID(2,1));
            float[] factors={1,1,.8f,.6f,.4f,.25f};
            for(int k=0;k<6;k++){
                check(h.spell("fire",k,k*20)==factors[k],"spam "+key);
                check(h.spell("fire",k,k*20+3)==factors[k],"pulse "+key);
            }
            check(mind.memory(new UUID(2,2)).spell("fire",6,110)==1,"shared resistance");
            check(h.spell("ice",1,115)==1&&h.spell("fire",6,120)==.4f,"skill rotation");
            check(h.spell("fire",7,120+tier.memory+1)==1,"resistance expiry");
            for(int k=0;k<6;k++)h.stationary(1,2,k*13,false);
            check(h.stationary(1,2,80,false)==.35f&&h.stationary(3,2,90,false)==1,"stationary");
            check(h.stationary(3,2,93,true)==1,"opening");
            check(tier.braceCooldown(8)>BossBalance.BRACE,"guard loop");
            var rows=new HashSet<Integer>();
            for(int id:plan.order())check(rows.add(id),key+" duplicate route");
            check(rows.size()==kit.length,key+" route size");
            for(var a:kit)check(rows.contains(a.row()),key+" wrong route "+a.row());
            var first=new UUID(1,1);var second=new UUID(1,2);
            for(int tick=0;tick<=50;tick+=5){
                mind.focus(first,tick);
                mind.target.sample(tick,tick*.19,2,tick*.19,2,0,1,true,tick==50);
            }
            check(mind.target.count(BossMind.History.BLOCK)==11&&mind.target.vx>.17,key+" habits");
            mind.begin(kit[0],.9);
            check(mind.lead(mind.target.vx)>0&&mind.lead(5)<=1.55,key+" lead cap");
            mind.focus(second,55);
            check(mind.target.count(BossMind.History.BLOCK)==0,key+" shared habits");
            mind.focus(first,60);
            check(mind.target.drinkUntil>60,key+" drink");
            mind.target.sample(510,0,0,0,1,0,1,false,false);
            check(mind.target.count(BossMind.History.BLOCK)==0&&mind.target.vx==0,key+" expired");
            mind.begin(kit[0],.01);
            check(mind.lead(.23)==0,key+" misread");
            mind.crashed=true;
            check(mind.recover(kit[0],3)>=32&&mind.chain==0,key+" wall stun");
            mind=new BossMind(key);
            for(int phase=1;phase<=3;phase++){
                int previous=-1;
                for(int turn=0;turn<90;turn++){
                    double dist=new double[]{2.5,4,8,11,6,3}[turn%6];
                    mind.enraged=phase==3&&turn>=45;
                    mind.surrounded=turn%7==0; mind.elevated=turn%11==0;
                    var pick=BossTactics.choose(kit,phase,turn,previous,dist,turn%8==1,turn%5==0,mind);
                    if(pick==null)continue;
                    var a=kit[pick.index()];
                    check(a.phase()<=phase,key+" phase bypass");
                    check(!a.support()||previous<0||!kit[previous].support(),key+" support loop");
                    mind.begin(a,.8);
                    mind.struck=turn%4!=0;
                    int rest=mind.recover(a,phase);
                    check(rest>=3&&mind.chain<plan.limit(),key+" endless combo");
                    if(a.rush()&&!mind.struck)check(rest>=21,key+" rush punish");
                    previous=pick.index();
                }
            }
            var available=new HashSet<Integer>();
            for(int phase=1;phase<=3;phase++)for(double dist=.5;dist<24;dist+=.5)
                for(int turn=1;turn<=kit.length;turn++){
                    var pick=BossTactics.choose(kit,phase,turn,-1,dist,false,true);
                    if(pick==null)continue;
                    var a=kit[pick.index()];
                    check(a.phase()<=phase,key+" early phase");
                    available.add(a.row());
                }
            for(var a:kit){
                check(ids.add(a.row())&&a.row()>0&&a.row()<=156,"duplicate ID "+a.row());
                check(available.contains(a.row()),key+" unreachable "+a.row());
                var regions=a.regions(0,0,0,0,8);
                check(a.beats()==null||regions.size()==a.beats().length,key+" beat count "+a.row());
                for(var r:regions)check(r.delay()+a.hit()<a.finish(),key+" missed beat "+a.row());
                if(a.support()){
                    support++;
                    check(a.volumes()==null&&(a.id().equals("life_protection")||a.effect()!=null),"support "+a.row());
                }
                if(a.volumes()!=null)for(var box:a.volumes()){
                    check(box.length==8&&box[0]>=0&&box[0]+a.hit()<a.finish(),"volume "+a.row());
                    for(int j=2;j<5;j++)check(box[j]<=box[j+3],"invalid bounds");
                }
            }
            for(int phase=1;phase<=3;phase++)for(double dist:new double[]{1.5,3,5,8,12,16}){
                var pick=BossTactics.choose(kit,phase,0,-1,dist,true,false);
                if(pick==null){
                    check(!key.equals("gaia"),"rooted without answer");
                    continue;
                }
                var a=kit[pick.index()];
                double yaw=pick.offset();
                var aimed=BossPattern.make(a.area(),0,0,yaw,-Math.sin(yaw)*pick.shift(),dist-Math.cos(yaw)*pick.shift(),a.stagger());
                check(!a.support()&&aimed.stream().anyMatch(z->z.contains(0,dist)),key+" bad aim "+dist);
            }
            check(BossTactics.phase(.69,2)==2&&BossTactics.phase(.15,1)==3,"phase regression");
            if(key.equals("mercury_door_keeper")){
                int hp=20,time=42,last=-1;
                for(int turn=0;hp>0&&turn<10;turn++){
                    int phase=BossTactics.phase(1-time*6./(13*BossBalance.health(key,1)),1);
                    var pick=BossTactics.choose(kit,phase,turn,last,2,true,false);
                    last=pick.index();
                    var strike=kit[last];
                    time+=strike.end()+BossTactics.recovery(strike,phase,false)+BossBalance.BRACE;
                    hp-=Math.floor(BossTactics.power(strike,phase));
                }
                check(hp<=0&&time*6./13<BossBalance.health(key,1)*.3,"plain sword standing DPS baseline");
            }
            var model=JsonParser.parseString(Files.readString(dir.resolve("solmodels/boss/"+key+".json"))).getAsJsonObject();
            var clips=patches.getAsJsonObject(key).getAsJsonObject("clips");
            if(clips.has("guard_react")&&clips.has("exposed_recover"))defenses++;
            for(var entry:clips.entrySet())check(entry.getValue().getAsJsonObject().getAsJsonArray("tracks").size()==model.getAsJsonArray("bones").size(),key+" tracks");
            for(String suffix:List.of("","_statue","_altar"))
                check(Files.exists(dir.resolve("solmodels/boss/"+key+suffix+".json")),key);
            for(var move:rig.getAsJsonArray("moves")){
                moves++;
                var a=move.getAsJsonObject();
                String spec=a.get("area").getAsString();
                String pose=a.get("pose").getAsString();
                check(clips.has(pose)||model.getAsJsonObject("clips").has(pose),key+" missing "+pose);
                var joint=model.getAsJsonArray("bones").get(a.get("bone").getAsInt()).getAsJsonObject();
                check(joint.get("name").equals(a.get("anchor")),key+" socket");
                int lock=a.get("lock").getAsInt(),hit=a.get("hit").getAsInt(),end=a.get("end").getAsInt();
                check(lock>=0&&lock<hit&&hit<end,key+spec);
                if(!a.get("support").getAsBoolean()&&hit>=40)check(hit-lock>=12,key+" heavy read window "+a.get("id").getAsString());
                var zones=BossPattern.make(spec,1600,-107,1.17,1595,-99,6);
                for(var z:zones){
                    int strike=hit+z.delay();
                    check(sol.magic.BossWarning.progress(strike-1,hit,z.delay())<1,spec+" early");
                    check(sol.magic.BossWarning.progress(strike,hit,z.delay())==1,spec+" late");
                    for(double f:new double[]{.1,.5,.9}){
                        boolean fan=z.width()==0&&z.arc()<360;
                        double yaw=z.yaw()+(fan?Math.toRadians(z.arc())*(f-.5):0);
                        double dist=z.inner()+(fan?.5:f)*(z.reach()-z.inner());
                        float sweep=sol.magic.BossWarning.position(z,z.x()+Math.sin(yaw)*dist,z.z()+Math.cos(yaw)*dist);
                        check(Math.abs(sweep-f)<.001,spec+" sweep "+sweep);
                    }
                    check(!z.contains(1800,-107),"off arena "+spec);
                    double r=z.width()>0?z.reach()/2:(z.inner()+z.reach())/2;
                    check(z.contains(z.x()+Math.sin(z.yaw())*r,z.z()+Math.cos(z.yaw())*r),spec);
                    if(z.inner()>0)check(!z.contains(z.x(),z.z()),"unsafe hole "+spec);
                }
            }
        }
        check(rigs.size()==20&&moves==156&&defenses==8&&support==21,"incomplete package");
        float[] unit={0,0,-1,0,-1,1,1,1};
        check(BossContact.intersects(unit,1,4,0,0,-4,0,0,.3,1.8),"crossing");
        check(!BossContact.intersects(unit,1,4,0,3,-4,0,3,.3,1.8),"outside");
        for(double base:new double[]{1.85,2.5,3.2}){
            double previous=0;
            for(int n=1;n<=12;n++){
                double size=BossPattern.body(base,n);
                check(size>=base&&(n<=8?size>previous:size==previous)&&size<=8,"party size");
                previous=size;
                double scale=BossPattern.reachScale(size,base);
                for(var rig:rigs.entrySet())for(var move:rig.getValue().getAsJsonObject().getAsJsonArray("moves")){
                    String spec=move.getAsJsonObject().get("area").getAsString();
                    var raw=BossPattern.make(spec,0,0,1,10,16,6);
                    var big=BossPattern.expand(raw,spec,0,0,10,16,scale);
                    for(int j=0;j<raw.size();j++){
                        var z=big.get(j);var orig=raw.get(j);
                        check(z.reach()==orig.reach()*scale&&z.delay()==orig.delay()&&z.arc()==orig.arc(),spec);
                        if(spec.startsWith("target:"))check(z.contains(10,16),spec);
                    }
                }
            }
        }
        var lanes=BossPattern.make("lanes:3:12:2:7",0,0,0,0,0,0);
        check(lanes.stream().noneMatch(z->z.contains(0,6)),"lane gap");
        var lane=BossPattern.make("line:4:16",0,0,0,0,0,0).getFirst();
        check(BossTactics.crosses(lane,3.2,0,4,0,6,-4,5,4,5),"rush crossing");
        check(!BossTactics.crosses(lane,3.2,0,10,0,12,-4,5,4,5),"rush past");
        check(!BossTactics.crosses(lane,3.2,0,4,0,6,2.1,5,2.1,5),"outside lane");
        var petals=BossPattern.make("petals:17:32:8:4",0,0,0,0,0,0);
        check(petals.stream().noneMatch(z->z.contains(4,10)),"solar wedge");
        var burst=BossPattern.make("cluster:2.5:6:6",0,0,0,0,0,6);
        check(burst.getLast().delay()==30,"stagger");
        for(int[] wh:new int[][]{{160,200},{219,200},{430,275},{800,450}}){
            var box=BossHud.layout(wh[0],wh[1]);
            check(box.scale()>0&&box.scale()<=1&&box.width()>0&&box.start()>=0,"hud layout "+wh[0]);
        }
        System.out.println("20 AI profiles, 5400 tactical decisions, 156 selectable moves, 21 support, 8 defense pairs, timelines, footprints, gaps and stagger");
    }
}
