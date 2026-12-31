package sol;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public final class BossArt {
    public static final Gson JSON=new Gson();
    public record Move(String id,String pose,float length,int bone,String area,String label,String kind,
                       float[] size,int lock,int hit,int end,boolean support,int row,int phase,String effect,
                       int[] beats,float contact,float[][] volumes,int active){
        int stagger(){return id.equals("rain")?6:id.equals("lightning_punishment")?10:0;}
        public int finish(){return end+stagger()*(id.equals("rain")?5:2);}
        public boolean rush(){return switch(id){case "charge","dash","glide","gallop","v035","v036","v087","v139" -> true;default -> false;};}
        public boolean projectile(){return row==8||row==22;}
        public double travel(double elapsed){return Math.clamp(elapsed/(end-hit),0,1);}
        public double propOffset(BossPattern.Region r){
            return r.width()>0?r.reach()*.5:r.inner()>0?(r.inner()+r.reach())*.5:r.arc()<360?r.reach()*.58:0;
        }
        public List<BossPattern.Region> regions(double x,double z,double angle,double tx,double tz){
            var out=BossPattern.make(area,x,z,angle,tx,tz,stagger());
            if(beats!=null)for(int i=0;i<out.size();i++){
                var r=out.get(i);
                out.set(i,new BossPattern.Region(r.x(),r.z(),r.yaw(),r.reach(),r.width(),r.inner(),r.arc(),beats[i]));
            }
            return out;
        }
    }
    public record Rig(Move[] moves,Map<String,Float> clips){}
    public record Cast(UUID uuid,String model,long start,int index,double x,double y,double z,double angle,
                       double tx,double tz,int phase,double range,int hold,float tempo){
        public Cast(UUID uuid,String model,long start,int index,double x,double y,double z,double angle,
                    double tx,double tz,int phase,double range){
            this(uuid,model,start,index,x,y,z,angle,tx,tz,phase,range,0,1.0f);
        }
        public Cast(UUID uuid,String model,long start,int index,double x,double y,double z,double angle,
                    double tx,double tz,int phase,double range,int hold){
            this(uuid,model,start,index,x,y,z,angle,tx,tz,phase,range,hold,1.0f);
        }
        public float age(float elapsed){
            float rate=tempo>0.01f?tempo:1.0f;
            float scaled=elapsed*rate;
            if(hold<=0||index<0)return scaled;
            return SoulRules.age(scaled,move().hit(),hold);
        }
        public Move move(){return rigs.get(model).moves[index];}
        public List<BossPattern.Region> zones(){
            var a=move();
            return BossPattern.expand(a.regions(x,z,angle,tx,tz),a.area,x,z,tx,tz,range);
        }
    }
    public record Evidence(double x,double y,double z,String item,boolean found,int flow,double direction,
                           String label,String hint,int state,int idx){}
    public record PuzzleState(int kind,double ox,double oy,double oz,int a,int b,int target,long timer,boolean active){}
    public record Shrine(String model,double x,double y,double z,int progress,boolean waking){}
    public record RitualEntry(String name,String text,boolean found,String where){}
    public record RitualPayload(String title,String objective,int done,int total,String next,List<RitualEntry> entries){}
    public record CardPayload(String badge,String title,String story,String clue,String footer){}
    public static final Map<String,Rig> rigs;
    static{
        try(var in=new InputStreamReader(Objects.requireNonNull(BossArt.class.getResourceAsStream(
                "/assets/solrpg/boss_moves.json")), StandardCharsets.UTF_8)){
            rigs=JSON.fromJson(in,new TypeToken<Map<String,Rig>>(){}.getType());
        }catch(IOException ex){throw new UncheckedIOException(ex);}
    }
}
