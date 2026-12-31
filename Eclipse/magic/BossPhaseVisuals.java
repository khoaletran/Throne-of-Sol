package sol.magic;

import com.google.gson.reflect.TypeToken;
import com.mojang.blaze3d.vertex.PoseStack;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import sol.BossArt;
import sol.BossArt.Cast;
import sol.BossPattern.Region;
import sol.magic.SolBlockModel.BakedMesh;

/** Optional art only. The server's Cast is the sole source of damage, movement and timing. */
final class BossPhaseVisuals {
    record Binding(int phase,String clip,float contact,String prop,String action){}
    record Patch(String[] names,Map<String,SolBlockModel.Clip> clips,int anchor,float[] point){}
    static final Map<String,Binding> bindings=read("bindings",new TypeToken<Map<String,Binding>>(){});
    static final Map<String,Patch> patches=read("body_clips",new TypeToken<Map<String,Patch>>(){});
    private static final Map<String,BakedMesh> skins=new HashMap<>();
    private static final Set<String> installed=new HashSet<>();
    private static final Map<UUID,Long> buds=new HashMap<>();

    private static <T> Map<String,T> read(String id,TypeToken<Map<String,T>> type){
        try(var in=BossPhaseVisuals.class.getResourceAsStream("/assets/solrpg/solmodels/phase/"+id+".json")){
            if(in!=null)return BossArt.JSON.fromJson(new InputStreamReader(in,StandardCharsets.UTF_8),type.getType());
        }catch(Exception ex){com.mojang.logging.LogUtils.getLogger().warn("Ignoring optional phase file {}",id,ex);}
        return Map.of();
    }
    static Binding rule(Cast c){
        if(c.index()<0)return null;
        var r=bindings.get(c.model()+"/"+c.move().id());
        return r!=null&&c.phase()>=r.phase?r:null;
    }
    static void install(String id,BakedMesh mesh){
        if(!installed.add(id))return;
        var p=patches.get(id);
        if(p==null||mesh.bones.length!=p.names.length)return;
        for(int i=0;i<p.names.length;i++)if(!p.names[i].equals(mesh.bones[i].name))return;
        for(var entry:p.clips.entrySet()){
            var clip=entry.getValue();
            if(clip.ticks>0&&clip.tracks!=null&&clip.tracks.length==mesh.bones.length&&Arrays.stream(clip.tracks).noneMatch(Objects::isNull))
                mesh.clips.putIfAbsent(entry.getKey(),clip);
        }
    }
    static BakedMesh skin(BakedMesh base,String id){
        if(id==null)return base;
        return skins.computeIfAbsent(id,key->{
            String path="textures/solmagic/models/phase/"+key;
            if(BossPhaseVisuals.class.getResource("/assets/solrpg/"+path+"_atlas.png")==null)return base;
            var view=new BakedMesh();
            view.bones=base.bones;view.quads=base.quads;view.clips=base.clips;
            view.height=base.height;view.minY=base.minY;
            view.atlas=ResourceLocation.parse("solrpg:"+path+"_atlas.png");
            view.hasEmissive=BossPhaseVisuals.class.getResource("/assets/solrpg/"+path+"_emissive.png")!=null;
            if(view.hasEmissive)view.emissive=ResourceLocation.parse("solrpg:"+path+"_emissive.png");
            return view;
        });
    }
    static BakedMesh body(Cast c,BakedMesh base){
        if(c.phase()<2)return base;
        return skin(base,switch(c.model()){
            case "venus_breath_counter"->"venus_breath_counter_cracked";
            case "saturn_ember_guard","uranus_dawnless_stag"->c.model()+"_phase_hot";
            default->null;
        });
    }
    static void clear(){buds.clear();}
    static void retain(Set<UUID> ids){buds.keySet().retainAll(ids);}
    static void bud(Cast c,PoseStack ps,MultiBufferSource buf,BakedMesh mesh,String pose,float age,float scale,float yaw,SolBlockModel.Motion motion,long clock,float pt){
        if(!c.model().equals("typhon"))return;
        if(c.phase()<3){buds.remove(c.uuid());return;}
        var patch=patches.get("typhon");
        var bud=SolBlockModel.get("phase/typhon_phase3_bud");
        if(patch==null||bud==null||patch.point==null||patch.anchor<0||patch.anchor>=mesh.bones.length||!patch.names[patch.anchor].equals(mesh.bones[patch.anchor].name))return;
        float t=clock-buds.computeIfAbsent(c.uuid(),k->clock)+pt;
        var v=SolBlockModel.attachedPoint(mesh,pose,age,patch.anchor,scale,yaw,motion,patch.point);
        ps.pushPose();ps.translate(v.x,v.y,v.z);
        SolBlockModel.renderMesh(bud,ps,buf,scale,yaw,0,0,Math.min(1,t/4),LightTexture.FULL_BRIGHT,false,
            t<32?"phase3_swell_crack":"phase3_cracked_idle",t<32?t:t-32,null);
        ps.popPose();
    }
    static void props(Cast c,List<Region> zones,float t,Vec3 camera,PoseStack ps,MultiBufferSource buf){
        var b=rule(c);
        if(b==null||b.prop==null||t>=c.move().end()||camera.distanceToSqr(c.x(),c.y(),c.z())>64*64)return;
        var mesh=SolBlockModel.get("phase/"+b.prop);
        if(mesh==null||!mesh.clips.containsKey(b.action))return;
        int cap=SpellMotion.quality()==0?2:7;
        boolean high=c.model().equals("sol_aureon");
        if(high)cap=1;
        for(int i=0;i<Math.min(cap,zones.size());i++){
            var r=zones.get(i);
            float hit=c.move().hit()+r.delay(),elapsed=t-hit;
            float alpha=Math.clamp(Math.min(t/5,(c.move().end()-t)/5),0,1);
            if(alpha<=0)continue;
            double x=r.cx(),z=r.cz(),y=c.y()+.08;
            float scale=(float)Math.min(1.45,c.range());
            float yaw=(float)Math.toDegrees(r.yaw());
            String action=b.action,state=null;
            float age=t;
            if(high){
                x=c.x();z=c.z();y+=9*scale;scale*=1.65f;
                age=Math.max(0,elapsed+mesh.clips.get(action).ticks);
            }else if(r.width()>0){
                double f=Math.clamp(t/hit,0,1);
                double along=switch(b.prop){
                    case "ares_varkhan_phase_shield_soldier"->.1+.8*f;
                    case "aethon_phase_planted_quill"->.88;
                    default->.68;
                };
                x=r.x()+Math.sin(r.yaw())*r.reach()*along;
                z=r.z()+Math.cos(r.yaw())*r.reach()*along;
                scale=Math.min(scale,(float)r.width()*.43f);
            }else if(r.arc()<360||r.inner()>0){
                x+=Math.sin(r.yaw())*(r.inner()+r.reach())*.5;
                z+=Math.cos(r.yaw())*(r.inner()+r.reach())*.5;
            }
            if(b.prop.equals("phase_mercury_sliding_gate"))age=Math.max(0,elapsed+20);
            if(b.prop.equals("prop_lightning_pylon")){
                if(elapsed>=0){action="phase_overload";state=b.prop+"_phase_overload";age=elapsed;}
                else if(elapsed< -24){action="phase_off";state=b.prop+"_phase_off";}
                else age=elapsed+24;
            }
            if(b.prop.equals("aethon_phase_planted_quill")||b.prop.equals("phase_mars_tusk_jam_rock")){
                if(elapsed<0)continue;
                age=elapsed;
            }
            if(camera.distanceToSqr(x,y,z)<4)continue;
            ps.pushPose();ps.translate(x,y-mesh.minY*scale,z);
            SolBlockModel.renderMesh(skin(mesh,state),ps,buf,scale,yaw,0,0,alpha,LightTexture.FULL_BRIGHT,true,action,age,null);
            ps.popPose();
        }
    }
}
