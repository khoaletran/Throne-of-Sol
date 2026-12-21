package sol.magic;

import com.google.gson.Gson;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

/**
 * Universal dual-pass Blockbench 3D renderer for all 35 baked SOL Magic V2 assets.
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

    // Both render passes share the same evaluated transforms. Root placement belongs
    // to the cast trajectory so authored motion never displaces the hit point.
    private static PoseStack.Pose[] animate(BakedMesh mesh,PoseStack stack,String action,float age){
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
            var track=clip.tracks[i];
            if(track.rotation==null&&track.position==null&&track.scale==null){poses[i]=parent;continue;}
            stack.pushPose();
            var pose=stack.last();
            pose.pose().set(parent.pose());pose.normal().set(parent.normal());
            var p=b.pivot;
            stack.translate(p[0],p[1],p[2]);
            if(b.parent>=0||isBeastClip){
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

    public static final class BakedMesh {
        Bone[] bones;
        Map<String,Clip> clips;
        public float minY;
        public float height;
        Quad[] quads;
        ResourceLocation atlas;
        ResourceLocation emissive;
        boolean hasEmissive;
        Quad[] wingCenter;
        Quad[] wingLeft;
        Quad[] wingRight;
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
        var poses=animate(mesh,ps,action,age);
        RenderType baseType = (translucent || aByte < 250)
            ? RenderType.entityTranslucent(mesh.atlas)
            : RenderType.entityCutoutNoCull(mesh.atlas);
        VertexConsumer vc = buf.getBuffer(baseType);
        emitQuads(pose, poses, vc, mesh.quads, argb, packedLight);

        if (mesh.hasEmissive && mesh.emissive != null) {
            int em = Math.clamp(Math.round(alpha * 255f), 0, 255);
            int emArgb = 0xFF000000 | (em << 16) | (em << 8) | em;
            VertexConsumer evc = buf.getBuffer(RenderType.eyes(mesh.emissive));
            emitQuads(pose, poses, evc, mesh.quads, emArgb, LightTexture.FULL_BRIGHT);
        }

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

    private static void ensureWingSplit(BakedMesh mesh) {
        if (mesh.wingLeft != null) return;
        List<Quad> center = new ArrayList<>();
        List<Quad> left = new ArrayList<>();
        List<Quad> right = new ArrayList<>();
        for (Quad q : mesh.quads) {
            float cx = (q.p[0][0] + q.p[1][0] + q.p[2][0] + q.p[3][0]) * 0.25f;
            if (cx < -0.01f) left.add(q);
            else if (cx > 0.01f) right.add(q);
            else center.add(q);
        }
        mesh.wingCenter = center.toArray(new Quad[0]);
        mesh.wingLeft = left.toArray(new Quad[0]);
        mesh.wingRight = right.toArray(new Quad[0]);
    }

    public static void renderWingPair(String name, PoseStack ps, MultiBufferSource buf,
                                      float flapDeg, float spreadDeg, float pitchDeg, int packedLight) {
        BakedMesh mesh = get(name);
        if (mesh == null || mesh.quads == null || mesh.quads.length == 0) return;
        ensureWingSplit(mesh);
        VertexConsumer baseVc = buf.getBuffer(RenderType.entityCutoutNoCull(mesh.atlas));
        VertexConsumer emVc = (mesh.hasEmissive && mesh.emissive != null)
            ? buf.getBuffer(RenderType.eyes(mesh.emissive)) : null;

        ps.pushPose();
        ps.mulPose(Axis.XP.rotationDegrees(180f));

        if (mesh.wingCenter.length > 0) {
            emitQuads(ps.last(), null, baseVc, mesh.wingCenter, 0xFFFFFFFF, packedLight);
            if (emVc != null) emitQuads(ps.last(), null, emVc, mesh.wingCenter, 0xFFFFFFFF, LightTexture.FULL_BRIGHT);
        }

        ps.pushPose();
        ps.translate(-0.14f, 1.32f, -0.15f);
        ps.mulPose(Axis.YP.rotationDegrees(spreadDeg + flapDeg));
        ps.mulPose(Axis.ZP.rotationDegrees(-flapDeg * 0.45f));
        ps.mulPose(Axis.XP.rotationDegrees(pitchDeg));
        ps.translate(0.14f, -1.32f, 0.15f);
        emitQuads(ps.last(), null, baseVc, mesh.wingLeft, 0xFFFFFFFF, packedLight);
        if (emVc != null) emitQuads(ps.last(), null, emVc, mesh.wingLeft, 0xFFFFFFFF, LightTexture.FULL_BRIGHT);
        ps.popPose();

        ps.pushPose();
        ps.translate(0.14f, 1.32f, -0.15f);
        ps.mulPose(Axis.YP.rotationDegrees(-(spreadDeg + flapDeg)));
        ps.mulPose(Axis.ZP.rotationDegrees(flapDeg * 0.45f));
        ps.mulPose(Axis.XP.rotationDegrees(pitchDeg));
        ps.translate(-0.14f, -1.32f, 0.15f);
        emitQuads(ps.last(), null, baseVc, mesh.wingRight, 0xFFFFFFFF, packedLight);
        if (emVc != null) emitQuads(ps.last(), null, emVc, mesh.wingRight, 0xFFFFFFFF, LightTexture.FULL_BRIGHT);
        ps.popPose();

        ps.popPose();
    }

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
