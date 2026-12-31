package sol;

import java.nio.file.*;
import java.util.*;
import com.google.gson.*;

public final class SoulRulesTest {
    static void check(boolean b,String why){if(!b)throw new AssertionError(why);}
    public static void main(String[] args)throws Exception{
        var base=Path.of("Eclipse/resources");
        var gson=new Gson();
        var data=JsonParser.parseString(Files.readString(base.resolve("assets/solrpg/boss_moves.json"))).getAsJsonObject();
        var rows=new HashSet<Integer>();
        var parts=new HashSet<String>();
        int delayed=0;
        int[] cues=new int[4];
        for(String id:data.keySet()){
            var weak=SoulRules.weak(id);
            var moves=gson.fromJson(data.get(id),BossArt.Rig.class).moves();
            check(parts.add(weak.part())&&Arrays.stream(moves).anyMatch(a->a.row()==weak.row()&&!a.support()),id);
            for(var a:moves){
                check(rows.add(a.row()),a.id());
                cues[SoulRules.cue(a).ordinal()]++;
                int hold=SoulRules.hold(a,3,0,true);
                if(hold>0)delayed++;
                check(SoulRules.hold(a,1,1,false)==0,"intro");
                int hits=0;
                for(int i=0;i<=a.finish()+hold;i++){
                    float age=SoulRules.age(i,a.hit(),hold);
                    if(age==a.hit())hits++;
                    if(i>=a.hit()+hold)check(age==i-hold,"sync "+a.row());
                }
                check(hits==1,"duplicate contact "+a.row());
                if(!a.support())check(SoulRules.rest(a,0,false,false)>=12,"rest");
            }
        }
        check(rows.size()==156&&parts.size()==20&&delayed>0&&Arrays.stream(cues).min().orElseThrow()>0,"coverage");
        var powers=JsonParser.parseString(Files.readString(base.resolve("data/solrpg/solmagic/registry.json"))).getAsJsonObject().getAsJsonArray("powers");
        check(powers.size()==22,"powers");
        for(var power:powers){
            var obj=power.getAsJsonObject();
            check(SoulRules.art(obj.get("id").getAsString())!=SoulRules.Art.STANDARD&&obj.getAsJsonArray("skills").size()==5,"art");
            var fighter=new SoulRules.Fighter();
            int sum=0;
            for(int i=0;i<5;i++){
                sum+=fighter.charge(i,1,100,16);
                check(fighter.charge(i,1,123,16)==0,"repeat impact");
            }
            check(sum==22&&fighter.charge(1,2,125,16)==16,"budget");
        }
        for(int party=1;party<=12;party++){
            var meter=new SoulRules.Meter();
            meter.add(100,50,party);
            check(!meter.tick(100,30,false,65)&&meter.value==65,"native merge");
            meter.add(101,350,party);
            check(meter.tick(101,30,false,0),"break");
            for(int i=0;i<party+1;i++)check(meter.riposte(102,100,1000)==(i==0?155:100),"shared riposte");
            meter.add(105,1000,party);
            check(!meter.tick(105,30,true,100)&&!meter.tick(180,30,true,100),"stun lock");
            meter.tick(181,30,false,0);
            check(meter.tick(182,30,true,100),"new native break");
        }
        var h=new BossMind.History(100);
        h.sample(10,1,1,1,1,0,1,false,true);
        check(!h.noticedDrink(14)&&h.noticedDrink(15)&&!h.noticedDrink(25),"heal delay");
        h.recordParry(40);h.recordParry(60);
        check(!h.familiar(65)&&h.familiar(66)&&!h.familiar(160),"parry delay");
        check(SoulRules.weak("typhon").opens(false,false,false)&&!SoulRules.weak("typhon").opens(true,false,false),"bite");
        System.out.println("20 bosses, 156 moves "+Arrays.toString(cues)+", "+delayed+" delayable, 22 x 5 skills, party 1-12");
    }
}
