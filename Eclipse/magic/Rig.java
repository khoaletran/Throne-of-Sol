package sol.magic;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;

public final class Rig {
    record Bone(String name,float[] pivot,float[] points,Bone[] kids,Map<String,Map<String,float[][]>> clips){}
    static final Map<String,Bone> cache=new HashMap<>();
    static ResourceLocation path(String id){return ResourceLocation.parse("solrpg:textures/solmagic/rig/"+id);}
    static float sample(float[][] keys,float t,int axis){
        int i=0;
        while(i<keys.length-1&&keys[i+1][0]<=t)i++;
        float[] a=keys[i],b=keys[Math.min(i+1,keys.length-1)];
        return a[axis]+(b[axis]-a[axis])*Math.clamp((t-a[0])/Math.max(.00001f,b[0]-a[0]),0,1);
    }
    static void draw(Bone bone,PoseStack ps,VertexConsumer vc,String clip,float time,boolean ward,int light,int color){
        if(bone.name.equals(ward?"spirit_form":"ward_form"))return;
        ps.pushPose();
        var keys=bone.clips.get(clip);
        if(keys!=null){
            var p=bone.pivot;
            ps.translate(p[0],p[1],p[2]);
            var pos=keys.get("position");
            if(pos!=null)ps.translate(sample(pos,time,1),sample(pos,time,2),sample(pos,time,3));
            var r=keys.get("rotation");
            if(r!=null){
                ps.mulPose(Axis.ZP.rotationDegrees(sample(r,time,3)));
                ps.mulPose(Axis.YP.rotationDegrees(sample(r,time,2)));
                ps.mulPose(Axis.XP.rotationDegrees(sample(r,time,1)));
            }
            var k=keys.get("scale");
            if(k!=null)ps.scale(sample(k,time,1),sample(k,time,2),sample(k,time,3));
            ps.translate(-p[0],-p[1],-p[2]);
        }
        float[] v=bone.points;
        for(int i=0;i<v.length;i+=5)
            vc.addVertex(ps.last().pose(),v[i],v[i+1],v[i+2]).setColor(color).setUv(v[i+3],v[i+4]).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(0,1,0);
        for(var kid:bone.kids)draw(kid,ps,vc,clip,time,ward,light,color);
        ps.popPose();
    }
    public static void render(String model,PoseStack ps,MultiBufferSource buf,String clip,float time,boolean ward,float size,int light){
        Bone root=cache.computeIfAbsent(model,id->{
            try(var in=Minecraft.getInstance().getResourceManager().openAsReader(path(id+".json"))){
                return new com.google.gson.Gson().fromJson(in,Bone.class);
            }catch(Exception e){throw new IllegalStateException(id,e);}
        });
        ps.pushPose();ps.scale(size,size,size);
        boolean near=false;
        if(model.equals("blade")&&size>.5f&&Minecraft.getInstance().player!=null){
            var tip=new org.joml.Vector3f(0,20.22f,0);
            ps.last().pose().transformPosition(tip);
            near=tip.length()<6;
        }
        var tex=path(model+".png");
        draw(root,ps,buf.getBuffer(near?RenderType.entityTranslucent(tex):RenderType.entityCutoutNoCull(tex)),clip,time,ward,light,near?0x53ffffff:-1);
        ps.popPose();
    }
    static final Map<Integer,Long> merge=new HashMap<>();
    static void armor(net.neoforged.neoforge.client.event.RenderPlayerEvent.Post event){
        var e=event.getEntity();
        if(merge.getOrDefault(e.getId(),0L)<=e.level().getGameTime()||!e.isAlive()||
            e==Minecraft.getInstance().player&&!"sol_ho_linh".equals(SolMagicClientState.powerId())){
            merge.remove(e.getId());return;
        }
        var ps=event.getPoseStack();
        ps.pushPose();ps.mulPose(Axis.YP.rotationDegrees(-e.yBodyRot));
        render("armor",ps,event.getMultiBufferSource(),"",0,false,.066f,LightTexture.FULL_BRIGHT);
        ps.popPose();
    }
}