package sol.magic;

import com.google.gson.Gson;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

/**
 * Dual-pass Blockbench renderer for SOL models and folded wings.
 * Renders BOTH cube and beveled mesh geometry identically to Blockbench, with:
 *   Pass 1: Base atlas PNG (pixel-nearest cutout or translucent)
 *   Pass 2: Optional _emissive.png mask at LightTexture.FULL_BRIGHT (God Wand-style rim/core glow)
 */
public final class SolBlockModel {
    static final class Quad {
        int bone=-1;
        float[][] p;
        float[][] u;
        float[] n;
    }

    static final class Bone { int parent; float[] pivot; }
    static final class Track { float[][] rotation,position,scale; }
    static final class Clip { boolean loop; float ticks; Track[] tracks; }

    // Joint order in the supplied Roc and Nemea rigs. One cycle returns to its first pose.
    private static void addGait(BakedMesh mesh,boolean bird){
        if(mesh.bones==null||mesh.bones.length!=(bird?32:28)||mesh.clips==null)return;
        Clip clip=new Clip();clip.loop=true;clip.ticks=bird?14:9;
        clip.tracks=new Track[mesh.bones.length];
        int[] legs=bird?new int[]{17,28}:new int[]{14,21,17,24};
        for(int i=0;i<=16;i++){
            float time=i*clip.ticks/16;
            double phase=i*Math.PI/8;
            if(i==0){clip.tracks[1]=new Track();clip.tracks[1].position=new float[17][];}
            clip.tracks[1].position[i]=new float[]{time,0,(float)((bird?1.1:2.8)*(1-Math.cos(phase*2))),0};
            for(int j=0;j<legs.length;j++){
                double a=phase+(bird?j*Math.PI:(j%2)*.85+(j>=2?Math.PI:0));
                float swing=(float)Math.cos(a)*(bird?22:34), bend=(float)Math.max(0,Math.sin(a))*(bird?35:48);
                int base=legs[j],foot=bird||j<2?2:3;
                for(int b=0;b<=foot;b++){
                    if(i==0){clip.tracks[base+b]=new Track();clip.tracks[base+b].rotation=new float[17][];}
                    float x=b==0?swing:b==1?bend:b==foot?-swing-bend:0;
                    clip.tracks[base+b].rotation[i]=new float[]{time,x,0,0};
                }
            }
        }
        mesh.clips.put(bird?"walk_talon":"run_gallop",clip);
    }

    private static float sample(float[][] frames,float tick,int axis,float fallback){
        if(frames==null||frames.length==0)return fallback;
        float[] a=frames[0];
        if(tick<=a[0])return a[axis];
        for(int i=1;i<frames.length;i++){
            var b=frames[i];
            if(tick<=b[0])return a[axis]+(b[axis]-a[axis])*(tick-a[0])/Math.max(.0001f,b[0]-a[0]);
            a=b;
        }
        return a[axis];
    }

    // Per-entity local transforms. Never mutate a shared mesh or resample the socket
    // separately from the skinned geometry. Euler channels retain authored full spins.
    static final class Motion {
        private String current;
        private float changed,heading,lastClock;
        private final Track[] frame;
        private final float[][] from;
        Motion(int count){
            frame=new Track[count];from=new float[count][9];
            for(int i=0;i<count;i++){
                Track t=frame[i]=new Track();
                t.position=new float[1][4];t.rotation=new float[1][4];t.scale=new float[1][4];
            }
        }
        private static void mix(float[] dst,float[][] keys,float time,float[] start,int offset,float f){
            for(int j=1;j<=3;j++){
                float v=sample(keys,time,j,offset==6?1:0);
                if(f<1){
                    float delta=start[offset+j-1]-v;
                    if(offset==3)delta=net.minecraft.util.Mth.wrapDegrees(delta);
                    v+=delta*(1-f);
                }
                dst[j]=v;
            }
        }
        float update(BakedMesh mesh,String name,float age,float clock,float yaw,boolean attacking){
            var clip=mesh.clips.get(name);
            float time=clip.loop?age%clip.ticks:Math.min(age,clip.ticks);
            if(!name.equals(current)){
                changed=current==null?clock-6:clock;
                if(current==null)heading=yaw;
                current=name;
                for(int i=0;i<frame.length;i++){
                    var t=frame[i];
                    System.arraycopy(t.position[0],1,from[i],0,3);
                    System.arraycopy(t.rotation[0],1,from[i],3,3);
                    System.arraycopy(t.scale[0],1,from[i],6,3);
                }
            }
            float f=Math.clamp((clock-changed)/(attacking?3:5),0,1);
            f=f*f*(3-2*f);
            for(int i=0;i<frame.length;i++){
                var src=clip.tracks[i];var dst=frame[i];
                mix(dst.position[0],src.position,time,from[i],0,f);
                mix(dst.rotation[0],src.rotation,time,from[i],3,f);
                mix(dst.scale[0],src.scale,time,from[i],6,f);
            }
            float turn=Math.max(0,clock-lastClock)*(attacking?40:16);
            heading+=Math.clamp(net.minecraft.util.Mth.wrapDegrees(yaw-heading),-turn,turn);
            lastClock=clock;
            return heading;
        }
    }

    // Both render passes share the same evaluated transforms. Root placement belongs
    // to the cast trajectory so authored motion never displaces the hit point.
    private static PoseStack.Pose[] animate(BakedMesh mesh,PoseStack stack,String action,float age,Motion motion){
        if(mesh.clips==null)return null;
        Clip clip=mesh.clips.get(action);
        if(clip==null)clip=mesh.clips.get("loop");
        if(clip==null)clip=mesh.clips.get("idle");
        if(clip==null||clip.ticks<=0)return null;
        boolean looping=clip.loop||action.equals("loop")||action.equals("idle");
        float t=looping?age%clip.ticks:Math.min(clip.ticks,age);
        boolean isBeastClip=mesh.clips.containsKey("howl")||mesh.clips.containsKey("roar")||mesh.clips.containsKey("fly_flap")||action.equals("attack")||action.equals("idle");
        var poses=new PoseStack.Pose[mesh.bones.length];
        for(int i=0;i<poses.length;i++){
            var b=mesh.bones[i];
            var parent=b.parent<0?stack.last():poses[b.parent];
            if(clip.tracks==null||i>=clip.tracks.length||clip.tracks[i]==null){poses[i]=parent;continue;}
            var track=motion==null?clip.tracks[i]:motion.frame[i];
            if(track.rotation==null&&track.position==null&&track.scale==null){poses[i]=parent;continue;}
            stack.pushPose();
            var pose=stack.last();
            pose.pose().set(parent.pose());pose.normal().set(parent.normal());
            var p=b.pivot;
            stack.translate(p[0],p[1],p[2]);
            if(motion!=null||b.parent>=0||isBeastClip){
                var move=track.position;
                if(move!=null)stack.translate(sample(move,t,1,0)/16,sample(move,t,2,0)/16,sample(move,t,3,0)/16);
            }
            var rot=track.rotation;
            if(rot!=null){
                stack.mulPose(Axis.ZP.rotationDegrees(sample(rot,t,3,0)));
                stack.mulPose(Axis.YP.rotationDegrees(sample(rot,t,2,0)));
                stack.mulPose(Axis.XP.rotationDegrees(sample(rot,t,1,0)));
            }
            var scale=track.scale;
            if(scale!=null)stack.scale(Math.max(.001f,sample(scale,t,1,1)),Math.max(.001f,sample(scale,t,2,1)),Math.max(.001f,sample(scale,t,3,1)));
            stack.translate(-p[0],-p[1],-p[2]);
            poses[i]=pose.copy();
            stack.popPose();
        }
        return poses;
    }

    static Vec3 socket(BakedMesh mesh,String clip,float age,int bone,float scale,float yaw,Motion motion){
        var stack=new PoseStack();
        stack.mulPose(Axis.YP.rotationDegrees(yaw));
        stack.scale(scale,scale,scale);
        var poses=animate(mesh,stack,clip,age,motion);
        var pivot=mesh.bones[bone].pivot;
        var tip=mesh.tips.computeIfAbsent(bone,k->{
            float[] result=pivot;double best=0;
            for(var q:mesh.quads)if(q.bone==k)for(var point:q.p){
                double length=0;
                for(int i=0;i<3;i++)length+=Math.pow(point[i]-pivot[i],2);
                if(length>best){best=length;result=point;}
            }
            return result;
        });
        var point=new org.joml.Vector3f(tip);
        (poses==null?stack.last():poses[bone]).pose().transformPosition(point);
        return new Vec3(point.x,point.y,point.z);
    }
    public static final class BakedMesh {
        final Map<Integer,float[]> tips=new HashMap<>();
        Bone[] bones;
        Map<String,Clip> clips;
        public float minY;
        public float height;
        Quad[] quads;
        Quad[] katanaHilt;
        ResourceLocation atlas;
        ResourceLocation emissive;
        boolean hasEmissive;
    }

    private static final Map<String, BakedMesh> CACHE = new HashMap<>();
    private static final Gson GSON = new Gson();

    public static BakedMesh get(String name) {
        if (CACHE.containsKey(name)) return CACHE.get(name);
        BakedMesh mesh = null;
        try (InputStream is = SolBlockModel.class.getResourceAsStream("/assets/solrpg/solmodels/" + name + ".json")) {
            if (is != null) {
                mesh = GSON.fromJson(new InputStreamReader(is, StandardCharsets.UTF_8), BakedMesh.class);
                if (mesh != null) {
                    if(name.equals("roc")||name.equals("nemea"))addGait(mesh,name.equals("roc"));
                    String texture=name.equals("viem_de_animate")?"viem_de":name;
                    mesh.atlas = ResourceLocation.parse("solrpg:textures/solmagic/models/" + texture + "_atlas.png");
                    try (InputStream em = SolBlockModel.class.getResourceAsStream("/assets/solrpg/textures/solmagic/models/" + texture + "_emissive.png")) {
                        mesh.hasEmissive = em != null;
                    } catch (Throwable ignored) {}
                    if (mesh.hasEmissive) {
                        mesh.emissive = ResourceLocation.parse("solrpg:textures/solmagic/models/" + texture + "_emissive.png");
                    }
                }
            }
        } catch (Throwable t) {
            System.err.println("[SOL Magic] Failed to load solmodel " + name + ": " + t.getMessage());
        }
        CACHE.put(name, mesh);
        return mesh;
    }

    public static float heightOf(String name, float fallback) {
        BakedMesh m = get(name);
        return (m != null && m.height > 0.05f) ? m.height : fallback;
    }

    public static void render(
        String name,
        PoseStack ps,
        MultiBufferSource buf,
        float scale,
        float yawDeg,
        float pitchDeg,
        float rollDeg,
        float alpha,
        int packedLight,
        boolean translucent
    ) {
        renderClip(name,ps,buf,scale,yawDeg,pitchDeg,rollDeg,alpha,packedLight,translucent,"loop",0);
    }

    static void renderClip(String name,PoseStack ps,MultiBufferSource buf,float scale,float yawDeg,float pitchDeg,
                           float rollDeg,float alpha,int packedLight,boolean translucent,String action,float age){
        renderClip(name,ps,buf,scale,yawDeg,pitchDeg,rollDeg,alpha,packedLight,translucent,action,age,null);
    }
    static void renderClip(String name,PoseStack ps,MultiBufferSource buf,float scale,float yawDeg,float pitchDeg,
                           float rollDeg,float alpha,int packedLight,boolean translucent,String action,float age,Motion motion){
        BakedMesh mesh = get(name);
        if (scale<=.001f||mesh == null || mesh.quads == null || mesh.quads.length == 0 || alpha <= 0.02f) return;

        int aByte = Math.clamp(Math.round(alpha * 255f), 0, 255);
        int argb = (aByte << 24) | 0x00FFFFFF;

        ps.pushPose();
        if (yawDeg != 0f) ps.mulPose(Axis.YP.rotationDegrees(yawDeg));
        if (pitchDeg != 0f) ps.mulPose(Axis.XP.rotationDegrees(pitchDeg));
        if (rollDeg != 0f) ps.mulPose(Axis.ZP.rotationDegrees(rollDeg));
        if (scale != 1f) ps.scale(scale, scale, scale);

        PoseStack.Pose pose = ps.last();
        var poses=animate(mesh,ps,action,age,motion);
        RenderType baseType = ((translucent && !shaders()) || aByte < 250)
            ? RenderType.entityTranslucent(mesh.atlas)
            : RenderType.entityCutoutNoCull(mesh.atlas);
        VertexConsumer vc = buf.getBuffer(baseType);
        emitQuads(pose, poses, vc, mesh.quads, argb, packedLight);

        if (!shaders() && mesh.hasEmissive && mesh.emissive != null) {
            int em = Math.clamp(Math.round(alpha * 255f), 0, 255);
            int emArgb = 0xFF000000 | (em << 16) | (em << 8) | em;
            VertexConsumer evc = glowBuffer(buf, mesh);
            emitQuads(pose, poses, evc, mesh.quads, emArgb, LightTexture.FULL_BRIGHT);
        }

        ps.popPose();
    }

    /** Original hilt faces only; the sheath owns the pose while sheathed. */
    public static void renderKatanaHilt(String name, PoseStack ps, MultiBufferSource buf, float scale, int light) {
        BakedMesh mesh=get(name);
        if(mesh==null||mesh.quads==null)return;
        if(mesh.katanaHilt==null)mesh.katanaHilt=java.util.Arrays.stream(mesh.quads).filter(q->{
            for(float[] v:q.p)if(v[1]>.201f)return false;
            return true;
        }).toArray(Quad[]::new);
        ps.pushPose();ps.scale(scale,scale,scale);
        var pose=ps.last();
        emitQuads(pose,null,buf.getBuffer(RenderType.entityCutoutNoCull(mesh.atlas)),mesh.katanaHilt,0xFFFFFFFF,light);
        if(!shaders()&&mesh.hasEmissive&&mesh.emissive!=null)
            emitQuads(pose,null,glowBuffer(buf,mesh),mesh.katanaHilt,0xFFFFFFFF,LightTexture.FULL_BRIGHT);
        ps.popPose();
    }

    /** Convenience helper: render at world position relative to camera (cam already subtracted by caller). */
    public static void renderAt(
        String name,
        PoseStack ps,
        MultiBufferSource buf,
        Vec3 pos,
        float scale,
        float yawDeg,
        float pitchDeg,
        float rollDeg,
        float alpha,
        boolean translucent
    ) {
        ps.pushPose();
        ps.translate(pos.x, pos.y, pos.z);
        render(name, ps, buf, scale, yawDeg, pitchDeg, rollDeg, alpha, LightTexture.FULL_BRIGHT, translucent);
        ps.popPose();
    }

    /** Renders a model scaled to an exact target height in blocks, with its bottom resting at y=0. */
    public static void renderGrounded(
        String name,
        PoseStack ps,
        MultiBufferSource buf,
        float targetHeightBlocks,
        float yawDeg,
        float pitchDeg,
        float alpha,
        int packedLight,
        boolean translucent
    ) {
        BakedMesh mesh = get(name);
        if (mesh == null) return;
        float s = targetHeightBlocks / Math.max(0.1f, mesh.height);
        ps.pushPose();
        ps.translate(0.0, -mesh.minY * s, 0.0);
        render(name, ps, buf, s, yawDeg, pitchDeg, 0f, alpha, packedLight, translucent);
        ps.popPose();
    }

    private static VertexConsumer glowBuffer(MultiBufferSource buf, BakedMesh mesh) {
        // Model masks encode no light as opaque black. Add RGB so it leaves the
        // base intact. Race part masks use alpha instead and render separately.
        return buf.getBuffer(RenderType.eyes(mesh.emissive));
    }

    public static boolean hasWingRig(String name) {
        var mesh = get(name);
        return mesh != null && mesh.bones != null && mesh.bones.length == 5
            && mesh.quads != null && mesh.quads.length > 0;
    }

    public static void renderWingPair(String name, PoseStack ps, MultiBufferSource buf,
                                      float flap, float flex, float spread, float pitch, int light) {
        var mesh = get(name);
        ps.pushPose();
        try {
            ps.mulPose(Axis.XP.rotationDegrees(180f));
            var poses = new PoseStack.Pose[mesh.bones.length];
            poses[0] = ps.last();
            for (int i = 1; i < poses.length; i++) {
                Bone bone = mesh.bones[i];
                var pivot = bone.pivot;
                // Left and right labels differ between the bird and dragon exports.
                float side = Math.signum(pivot[0]);
                boolean outer = bone.parent != 0;
                ps.pushPose();
                var parent = poses[bone.parent];
                ps.last().pose().set(parent.pose());
                ps.last().normal().set(parent.normal());
                ps.translate(pivot[0], pivot[1], pivot[2]);
                float sweep = outer ? flex * .26f : spread + flap * .4f;
                float lift = outer ? flex * .42f + spread * .25f : flap * .68f + spread * .46f;
                ps.mulPose(Axis.YP.rotationDegrees(-side * sweep));
                ps.mulPose(Axis.ZP.rotationDegrees(side * lift));
                if (!outer) ps.mulPose(Axis.XP.rotationDegrees(pitch));
                ps.translate(-pivot[0], -pivot[1], -pivot[2]);
                poses[i] = ps.last().copy();
                ps.popPose();
            }
            // Complete each pass on one buffer with the same joint transforms.
            emitQuads(ps.last(), poses, buf.getBuffer(RenderType.entityCutoutNoCull(mesh.atlas)),
                      mesh.quads, 0xFFFFFFFF, light);
            if (mesh.hasEmissive&&!shaders())
                emitQuads(ps.last(), poses, glowBuffer(buf, mesh), mesh.quads, 0xFFFFFFFF, LightTexture.FULL_BRIGHT);
        } finally {
            ps.popPose();
        }
    }

    // Iris replaces additive eye blending. Opaque black in glow maps then masks the albedo.
    private static final java.util.function.BooleanSupplier SHADERS=shaderProbe("isShaderPackInUse");
    private static final java.util.function.BooleanSupplier SHADOW=shaderProbe("isRenderingShadowPass");
    static boolean shadowPass(){return SHADOW.getAsBoolean();}
    // Iris queues entity and text batches until its own pass boundary. Never drain them from spell renderers.
    private static final class SpellBuffer {
        static final MultiBufferSource.BufferSource INSTANCE=MultiBufferSource.immediate(
            new com.mojang.blaze3d.vertex.ByteBufferBuilder(1024*1024));
    }
    static MultiBufferSource.BufferSource spellBuffers(){
        return shaders()?SpellBuffer.INSTANCE:net.minecraft.client.Minecraft.getInstance().renderBuffers().bufferSource();
    }
    private static java.util.function.BooleanSupplier shaderProbe(String method){
        try{
            var api=Class.forName("net.irisshaders.iris.api.v0.IrisApi");
            var iris=api.getMethod("getInstance").invoke(null);
            var enabled=api.getMethod(method);
            return ()->{try{return Boolean.TRUE.equals(enabled.invoke(iris));}
                       catch(ReflectiveOperationException ignored){return false;}};
        }catch(ReflectiveOperationException|LinkageError unavailable){return ()->false;}
    }
    public static boolean shaders(){return SHADERS.getAsBoolean();}

    private static void emitQuads(PoseStack.Pose base, PoseStack.Pose[] poses, VertexConsumer vc, Quad[] quads, int argb, int light) {
        for (Quad q : quads) {
            var pose=poses==null||q.bone<0?base:poses[q.bone];
            float nx = q.n[0], ny = q.n[1], nz = q.n[2];
            for (int i = 0; i < 4; i++) {
                vc.addVertex(pose.pose(), q.p[i][0], q.p[i][1], q.p[i][2])
                    .setColor(argb)
                    .setUv(q.u[i][0], q.u[i][1])
                    .setOverlay(OverlayTexture.NO_OVERLAY)
                    .setLight(light)
                    .setNormal(pose, nx, ny, nz);
            }
        }
    }
}
