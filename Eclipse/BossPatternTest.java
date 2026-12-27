package sol;

import java.nio.file.*;
import java.util.*;
import com.google.gson.*;

public final class BossPatternTest {
    static void check(boolean ok,String detail){if(!ok)throw new AssertionError(detail);}
    public static void main(String[] args) throws Exception{
        var dir=Path.of("Eclipse/resources/assets/solrpg");
        var rigs=JsonParser.parseString(Files.readString(dir.resolve("boss_moves.json"))).getAsJsonObject();
        int moves=0;
        for(var key:rigs.keySet()){
            var rig=rigs.getAsJsonObject(key);
            var model=JsonParser.parseString(Files.readString(dir.resolve("solmodels/boss/"+key+".json"))).getAsJsonObject();
            for(String suffix:List.of("","_statue","_altar"))
                check(Files.exists(dir.resolve("solmodels/boss/"+key+suffix+".json")),key);
            for(var move:rig.getAsJsonArray("moves")){
                moves++;
                var a=move.getAsJsonObject();
                String spec=a.get("area").getAsString();
                check(rig.getAsJsonObject("clips").has(a.get("id").getAsString()),key+spec);
                var joint=model.getAsJsonArray("bones").get(a.get("bone").getAsInt()).getAsJsonObject();
                check(joint.get("name").equals(a.get("anchor")),key+" socket");
                int lock=a.get("lock").getAsInt(),hit=a.get("hit").getAsInt(),end=a.get("end").getAsInt();
                check(lock>=0&&lock<hit&&hit<end,key+spec);
                var zones=BossPattern.make(spec,1600,-107,1.17,1595,-99,6);
                for(var z:zones){
                    check(!z.contains(1800,-107),"off arena "+spec);
                    double r=z.width()>0?z.reach()/2:(z.inner()+z.reach())/2;
                    check(z.contains(z.x()+Math.sin(z.yaw())*r,z.z()+Math.cos(z.yaw())*r),spec);
                    if(z.inner()>0)check(!z.contains(z.x(),z.z()),"unsafe hole "+spec);
                }
            }
        }
        check(rigs.size()==20&&moves==91,"incomplete package");
        for(double base:new double[]{1.85,2.5,3.2}){
            double previous=0;
            for(int n=1;n<=8;n++){
                double size=BossPattern.body(base,n);
                check(size>=base*3&&size>=previous&&size<=16,"party size");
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
        var petals=BossPattern.make("petals:17:32:8:4",0,0,0,0,0,0);
        check(petals.stream().noneMatch(z->z.contains(4,10)),"solar wedge");
        var burst=BossPattern.make("cluster:2.5:6:6",0,0,0,0,0,6);
        check(burst.getLast().delay()==30,"stagger");
        System.out.println("20 rigs, 91 poses, timelines, footprints, safe gaps and stagger");
    }
}
