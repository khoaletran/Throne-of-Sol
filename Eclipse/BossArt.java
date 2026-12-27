package sol;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public final class BossArt {
    public static final Gson JSON=new Gson();
    public record Move(String id,String pose,float length,int bone,String area,String label,String kind,
                       float[] size,int lock,int hit,int end,boolean support){
        int stagger(){return id.equals("rain")?6:id.equals("lightning_punishment")?10:0;}
    }
    public record Rig(Move[] moves,Map<String,Float> clips){}
    public record Cast(UUID uuid,String model,long start,int index,double x,double y,double z,double angle,
                       double tx,double tz,int phase,double range){
        public Move move(){return rigs.get(model).moves[index];}
        public List<BossPattern.Region> zones(){
            var a=move();
            return BossPattern.expand(BossPattern.make(a.area,x,z,angle,tx,tz,a.stagger()),a.area,x,z,tx,tz,range);
        }
    }
    public record Evidence(double x,double y,double z,String item,boolean found,int flow,double direction){}
    public record Shrine(String model,double x,double y,double z,int progress,boolean waking){}
    public static final Map<String,Rig> rigs;
    static{
        try(var in=new InputStreamReader(Objects.requireNonNull(BossArt.class.getResourceAsStream(
                "/assets/solrpg/boss_moves.json")), StandardCharsets.UTF_8)){
            rigs=JSON.fromJson(in,new TypeToken<Map<String,Rig>>(){}.getType());
        }catch(IOException ex){throw new UncheckedIOException(ex);}
    }
}
