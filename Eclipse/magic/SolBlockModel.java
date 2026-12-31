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

    static final class Bone { String name; int parent; float[] pivot; }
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
            if(clip==null||clip.ticks<=0)return yaw;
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
    static PoseStack.Pose[] animate(BakedMesh mesh,PoseStack stack,String action,float age,Motion motion){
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
            if(motion!=null||b.parent>=0||isBeastClip||mesh.localRootMotion){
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

    static Vec3 attachedPoint(BakedMesh mesh,String clip,float age,int bone,float scale,float yaw,Motion motion,float[] point){
        if(mesh.bones==null||bone<0||bone>=mesh.bones.length)return Vec3.ZERO;
        var stack=new PoseStack();
        stack.mulPose(Axis.YP.rotationDegrees(yaw));
        stack.scale(scale,scale,scale);
        var poses=animate(mesh,stack,clip,age,motion);
        var v=new org.joml.Vector3f(point);
        (poses==null?stack.last():poses[bone]).pose().transformPosition(v);
        return new Vec3(v.x,v.y,v.z);
    }
    static Vec3 socket(BakedMesh mesh,String clip,float age,int bone,float scale,float yaw,Motion motion){
        if(mesh.bones==null||bone<0||bone>=mesh.bones.length)return Vec3.ZERO;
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
        boolean localRootMotion, forest;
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
                    mesh.forest=name.equals("hoa_rung_thuc")||name.equals("re_moc_troi");
                    mesh.localRootMotion=name.equals("3d156/v3d_vespera_porcelain_mask")||name.equals("3d156/ember_ash_plate_v063");
                    String texture=name.equals("viem_de_animate")?"viem_de":name;
                    if(texture.startsWith("equipment/armor/")){
                        for(String suf:new String[]{"_helmet","_chestplate","_leggings","_boots","_overlay"}){
                            if(texture.endsWith(suf)){
                                texture=texture.substring(0,texture.length()-suf.length());
                                break;
                            }
                        }
                    }
                    mesh.atlas = ResourceLocation.parse("solrpg:textures/solmagic/models/" + texture + "_atlas.png");
                    try (InputStream em = SolBlockModel.class.getResourceAsStream("/assets/solrpg/textures/solmagic/models/" + texture + "_emissive.png")) {
                        mesh.hasEmissive = em != null;
                    } catch (Throwable ignored) {}
                    if (mesh.hasEmissive) {
                        mesh.emissive = ResourceLocation.parse("solrpg:textures/solmagic/models/" + texture + "_emissive.png");
                    } else {
                        try (InputStream emMask = SolBlockModel.class.getResourceAsStream("/assets/solrpg/textures/solmagic/models/" + texture + "_emissive_mask.png")) {
                            mesh.hasEmissive = emMask != null;
                        } catch (Throwable ignored) {}
                        if (mesh.hasEmissive) {
                            mesh.emissive = ResourceLocation.parse("solrpg:textures/solmagic/models/" + texture + "_emissive_mask.png");
                        }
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

    public static void renderClip(String name,PoseStack ps,MultiBufferSource buf,float scale,float yawDeg,float pitchDeg,
                           float rollDeg,float alpha,int packedLight,boolean translucent,String action,float age){
        renderClip(name,ps,buf,scale,yawDeg,pitchDeg,rollDeg,alpha,packedLight,translucent,action,age,null);
    }
    public static void renderClip(String name,PoseStack ps,MultiBufferSource buf,float scale,float yawDeg,float pitchDeg,
                           float rollDeg,float alpha,int packedLight,boolean translucent,String action,float age,Motion motion){
        renderMesh(get(name),ps,buf,scale,yawDeg,pitchDeg,rollDeg,alpha,packedLight,translucent,action,age,motion);
    }
    // Only set while submitting player spell geometry, never for bosses or equipment.
    // Only this player spell uses the blue palette. Retain original geometry, UVs,
    // lighting relief, emissive mask and rig, including the twelve-tick expansion.
    private static BakedMesh cloud;
    static BakedMesh fissionCloud(){
        if(cloud!=null){
            loadCloudGlow(cloud);
            return cloud;
        }
        BakedMesh m=get("nam_hat_nhan_3d");
        if(m==null)return null;
        BakedMesh view=new BakedMesh();
        view.quads=cloudLod(m.quads);view.bones=m.bones;view.clips=m.clips;view.minY=m.minY;view.height=m.height;
        view.atlas=m.atlas;view.emissive=m.emissive;view.hasEmissive=false;
        try{
            view.atlas=coldRamp(m.atlas,false);
            loadCloudGlow(view);
        }catch(Exception ex){
            System.err.println("[SOL Magic] using original cloud material: "+ex);
        }
        return cloud=view;
    }
    // Weld neighbouring vertices within each animated lobe for FPS while keeping UV seams & bones.
    private record Cell(int bone,int x,int y,int z){}
    private static Quad[] cloudLod(Quad[] src){
        for(float grid=.9f;;grid*=1.1f){
            var bins=new java.util.HashMap<Cell,float[]>();
            var result=new java.util.ArrayList<Quad>();
            for(var q:src){
                var v=new Quad();
                v.p=new float[4][];v.u=q.u;v.n=q.n;v.bone=q.bone;
                int unique=0;
                for(int i=0;i<4;i++){
                    var p=q.p[i];
                    var key=new Cell(q.bone,Math.round(p[0]/grid),Math.round(p[1]/grid),Math.round(p[2]/grid));
                    var sum=bins.computeIfAbsent(key,k->new float[4]);
                    for(int j=0;j<3;j++)sum[j]+=p[j];
                    sum[3]++;
                    int j=0;while(j<i&&v.p[j]!=sum)j++;
                    if(j==i)unique++;
                    v.p[i]=sum;
                }
                if(unique>=3)result.add(v);
            }
            if(result.size()>4000)continue;
            for(var v:bins.values())for(int i=0;i<3;i++)v[i]/=v[3];
            return result.toArray(Quad[]::new);
        }
    }
    private static void loadCloudGlow(BakedMesh view){
        if(view.emissive==null||view.hasEmissive||shaders()||SpellMotion.quality()<2||
            FxOptions.detail(FxOptions.Layer.GLOW,2)==0)return;
        try{
            view.emissive=coldRamp(view.emissive,true);
            view.hasEmissive=true;
        }catch(java.io.IOException ex){
            view.emissive=null;
            System.err.println("[SOL Magic] fission veins unavailable: "+ex);
        }
    }
    private static ResourceLocation coldRamp(ResourceLocation src,boolean glow)throws java.io.IOException{
        var mc=net.minecraft.client.Minecraft.getInstance();
        var key=ResourceLocation.parse("solrpg:dynamic/fission_"+(glow?"veins":"base"));
        try(var in=mc.getResourceManager().open(src)){
            var im=com.mojang.blaze3d.platform.NativeImage.read(in);
            int[] ramp=new int[256];
            for(int i=0;i<256;i++){
                double f=i/255.;
                int col=glow?Sculpt.mix(0,0xc1edff,f):f<.62?Sculpt.mix(0x0b1939,0x579bdd,f/.62):Sculpt.mix(0x579bdd,0xe8faff,(f-.62)/.38);
                ramp[i]=((col&255)<<16)|(col&0xff00)|(col>>16);
            }
            for(int y=0;y<im.getHeight();y++)for(int x=0;x<im.getWidth();x++){
                int px=im.getPixelRGBA(x,y);
                if((px>>>24)==0)continue;
                int r=px&255,g=(px>>8)&255,b=(px>>16)&255;
                im.setPixelRGBA(x,y,(px&0xff000000)|ramp[(r*36+g*47+b*17)/100]);
            }
            mc.getTextureManager().register(key,new net.minecraft.client.renderer.texture.DynamicTexture(im));
        }
        return key;
    }
    /** Controls Pass 2 emissive intensity for no-bloom / reduced-flash / Low quality modes. */
    public static float emissiveScale() {
        if (FxOptions.Layer.GLOW.value == 0) return 0f;
        if (SolMagicClient.reducedFlash || SpellMotion.quality() == 0) return 0.50f;
        if (FxOptions.Layer.GLOW.value == 1) return 0.75f;
        return 1.0f;
    }

    /** Softly fades VFX geometry crossing the camera -> local player eye segment. */
    public static float sightlineFade(Vec3 pos, double radius) {
        if (!Double.isFinite(pos.x) || !Double.isFinite(pos.y) || !Double.isFinite(pos.z)) return 1.0f;
        var mc = net.minecraft.client.Minecraft.getInstance();
        if (mc.options == null || !mc.options.getCameraType().isFirstPerson()) return 1.0f;
        var player = mc.player;
        if (player == null || mc.gameRenderer == null || mc.gameRenderer.getMainCamera() == null) return 1.0f;
        Vec3 cam = mc.gameRenderer.getMainCamera().getPosition();
        double distSq = cam.distanceToSqr(pos);
        if (distSq > 100.0) return 1.0f;
        Vec3 eye = player.getEyePosition();
        double vx = eye.x - cam.x, vy = eye.y - cam.y, vz = eye.z - cam.z;
        double lenSq = vx * vx + vy * vy + vz * vz;
        if (lenSq < 1e-4) {
            double r = Math.max(0.45, radius);
            return (float) Math.clamp(Math.sqrt(distSq) / (r * 1.6), 0.18, 1.0);
        }
        double f = Math.clamp(((pos.x - cam.x) * vx + (pos.y - cam.y) * vy + (pos.z - cam.z) * vz) / lenSq, 0.0, 1.0);
        double dx = pos.x - (cam.x + vx * f);
        double dy = pos.y - (cam.y + vy * f);
        double dz = pos.z - (cam.z + vz * f);
        double perp = Math.sqrt(dx * dx + dy * dy + dz * dz);
        double r = Math.clamp(radius, 0.45, 2.2);
        return (float) Math.clamp(0.18 + 0.82 * ((perp - r * 0.55) / (r * 0.95)), 0.18, 1.0);
    }

    private static float emissiveScale(int detail){
        if(detail==0)return 0;
        float max=switch(SpellMotion.quality()){case 0->.48f;case 1->.85f;default->1f;};
        if(SpellMotion.reduced())max=Math.min(.35f,max);
        return Math.min(max,switch(detail){case 1->.48f;case 2->.85f;default->1f;});
    }
    static boolean playerPass;
    static void playerPass(Runnable draw){
        boolean prev=playerPass;
        playerPass=true;
        try{draw.run();}finally{playerPass=prev;}
    }
    static void renderMesh(BakedMesh mesh,PoseStack ps,MultiBufferSource buf,float scale,float yawDeg,float pitchDeg,
                           float rollDeg,float alpha,int packedLight,boolean translucent,String action,float age,Motion motion){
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

        boolean limit=playerPass&&!mesh.forest;
        int glow=limit?FxOptions.detail(FxOptions.Layer.GLOW,SpellMotion.quality()):3;
        if (!shaders() && mesh.hasEmissive && mesh.emissive != null && glow>0 && (mesh!=cloud||SpellMotion.quality()==2)) {
            float gain=!limit?1f:emissiveScale(glow);
            int em = Math.clamp(Math.round(alpha * gain * 255f), 0, 255);
            int emArgb = 0xFF000000 | (em << 16) | (em << 8) | em;
            VertexConsumer evc = glowBuffer(buf, mesh);
            emitQuads(pose, poses, evc, mesh.quads, emArgb, LightTexture.FULL_BRIGHT);
        }

        ps.popPose();
    }

    /** Original hilt faces only; the sheath owns the pose while sheathed. */
    static void silverEcho(Ultra u,Vec3 foot,float yaw,double opacity){
        var mesh=get("phan_than_du_than");
        if(mesh==null||opacity<.02||Ultra.models+mesh.quads.length>6400)return;
        var ps=u.s.ps();
        ps.pushPose();
        ps.translate(foot.x,foot.y,foot.z);
        ps.mulPose(Axis.YP.rotationDegrees(yaw));
        var type=RenderType.entityTranslucent(ResourceLocation.withDefaultNamespace("textures/block/white_concrete.png"));
        emitQuads(ps.last(),null,u.s.buf().getBuffer(type),mesh.quads,
            ((int)(255*u.a*opacity)<<24)|0xc3ddff,LightTexture.FULL_BRIGHT);
        ps.popPose();Ultra.models+=mesh.quads.length;
    }

    // Inventory projection has no Iris world pass. Composite the real luminous mask here.
    static void presentSword(BakedMesh mesh,PoseStack ps,MultiBufferSource buf,float scale,float age){
        ps.pushPose();
        ps.scale(scale,scale,scale);
        var pose=ps.last();
        // Unlit atlas keeps the metal visible independently of world lighting.
        emitQuads(pose,null,buf.getBuffer(RenderType.entityTranslucentEmissive(mesh.atlas)),mesh.quads,0xffffffff,LightTexture.FULL_BRIGHT);
        int glow=FxOptions.detail(FxOptions.Layer.GLOW,SpellMotion.quality());
        if(age>18&&glow>0&&mesh.hasEmissive&&mesh.emissive!=null){
            int alpha=(int)(255*Math.min(1,(age-18)/6)*emissiveScale(glow));
            // Black texels in this mask mean zero added light, not opaque paint.
            emitQuads(pose,null,glowBuffer(buf,mesh),mesh.quads,0xff000000|alpha*0x010101,LightTexture.FULL_BRIGHT);
        }
        ps.popPose();
    }

    public static void renderKatanaHilt(String name, PoseStack ps, MultiBufferSource buf, float scale, int light) {
        renderKatanaHilt(name, ps, buf, scale, light, .201f);
    }

    public static void renderKatanaHilt(String name, PoseStack ps, MultiBufferSource buf, float scale, int light, float maxY) {
        BakedMesh mesh=get(name);
        if(mesh==null||mesh.quads==null)return;
        Quad[] hilt=java.util.Arrays.stream(mesh.quads).filter(q->{
            for(float[] v:q.p)if(v[1]>maxY)return false;
            return true;
        }).toArray(Quad[]::new);
        if(Math.abs(maxY-.201f)<1e-4f){
            if(mesh.katanaHilt==null)mesh.katanaHilt=hilt;
            hilt=mesh.katanaHilt;
        }
        ps.pushPose();ps.scale(scale,scale,scale);
        var pose=ps.last();
        emitQuads(pose,null,buf.getBuffer(RenderType.entityCutoutNoCull(mesh.atlas)),hilt,0xFFFFFFFF,light);
        if(!shaders()&&mesh.hasEmissive&&mesh.emissive!=null)
            emitQuads(pose,null,glowBuffer(buf,mesh),hilt,0xFFFFFFFF,LightTexture.FULL_BRIGHT);
        ps.popPose();
    }

    /** Renders only the quads belonging to a single bone index of a 3D armor piece. */
    private static int armorJoint(int bone,float height){
        return switch(bone){
            case 2 -> height<.90f?0:height<1.115f?11:2;
            case 3,4 -> height<1.094f?bone+4:bone;
            case 5,6 -> height<.386f?bone+4:bone;
            default -> bone;
        };
    }

    // Assign shared vertices identically on adjacent faces so the shell bends without gaps.
    public static void renderRigArmor(String name,PoseStack.Pose[] palette,MultiBufferSource buf,int light){
        var mesh=get(name);
        if(mesh==null||mesh.quads==null||mesh.atlas==null)return;
        int passes=!shaders()&&mesh.hasEmissive&&mesh.emissive!=null?2:1;
        for(int pass=0;pass<passes;pass++){
            var vc=pass==0?buf.getBuffer(RenderType.entityCutoutNoCull(mesh.atlas)):glowBuffer(buf,mesh);
            for(var q:mesh.quads){
                for(int i=0;i<4;i++){
                    var p=q.p[i];
                    var pose=palette[armorJoint(q.bone,p[1])];
                    vc.addVertex(pose.pose(),p[0],p[1],p[2]).setColor(0xffffffff)
                        .setUv(q.u[i][0],q.u[i][1]).setOverlay(OverlayTexture.NO_OVERLAY)
                        .setLight(pass==0?light:LightTexture.FULL_BRIGHT).setNormal(pose,q.n[0],q.n[1],q.n[2]);
                }
            }
        }
    }

    public static void renderArmorBone(String name, int boneIdx, PoseStack ps, MultiBufferSource buf, int light) {
        BakedMesh mesh = get(name);
        if (mesh == null || mesh.quads == null || mesh.atlas == null) return;
        Quad[] subset = java.util.Arrays.stream(mesh.quads).filter(q -> q.bone == boneIdx).toArray(Quad[]::new);
        if (subset.length == 0) return;
        var pose = ps.last();
        emitQuads(pose, null, buf.getBuffer(RenderType.entityCutoutNoCull(mesh.atlas)), subset, 0xFFFFFFFF, light);
        if (!shaders() && mesh.hasEmissive && mesh.emissive != null) {
            emitQuads(pose, null, glowBuffer(buf, mesh), subset, 0xFFFFFFFF, LightTexture.FULL_BRIGHT);
        }
    }

    /** Renders a SolBlockModel prop with per-bone overrides in block units and degrees: {tx, ty, tz, rx, ry, rz}. */
    static void renderProp(String name, PoseStack ps, MultiBufferSource buf, float scale,
                           float yawDeg, float alpha, boolean translucent, float[][] boneOverrides) {
        BakedMesh mesh = get(name);
        if (scale <= 0.001f || mesh == null || mesh.quads == null || mesh.quads.length == 0 || alpha <= 0.02f) return;
        int aByte = Math.clamp(Math.round(alpha * 255f), 0, 255);
        int argb = (aByte << 24) | 0x00FFFFFF;

        ps.pushPose();
        if (yawDeg != 0f) ps.mulPose(Axis.YP.rotationDegrees(yawDeg));
        if (scale != 1f) ps.scale(scale, scale, scale);

        PoseStack.Pose base = ps.last();
        PoseStack.Pose[] poses = null;
        if (mesh.bones != null && boneOverrides != null) {
            poses = new PoseStack.Pose[mesh.bones.length];
            for (int i = 0; i < poses.length; i++) {
                Bone b = mesh.bones[i];
                PoseStack.Pose parent = b.parent < 0 ? base : poses[b.parent];
                float[] ov = i < boneOverrides.length ? boneOverrides[i] : null;
                if (ov == null) {
                    poses[i] = parent;
                    continue;
                }
                ps.pushPose();
                PoseStack.Pose cur = ps.last();
                cur.pose().set(parent.pose());
                cur.normal().set(parent.normal());
                float[] p = b.pivot;
                ps.translate(p[0] + ov[0], p[1] + ov[1], p[2] + ov[2]);
                if (ov[5] != 0f) ps.mulPose(Axis.ZP.rotationDegrees(ov[5]));
                if (ov[4] != 0f) ps.mulPose(Axis.YP.rotationDegrees(ov[4]));
                if (ov[3] != 0f) ps.mulPose(Axis.XP.rotationDegrees(ov[3]));
                ps.translate(-p[0], -p[1], -p[2]);
                poses[i] = cur.copy();
                ps.popPose();
            }
        }
        RenderType baseType = ((translucent && !shaders()) || aByte < 250)
            ? RenderType.entityTranslucent(mesh.atlas)
            : RenderType.entityCutoutNoCull(mesh.atlas);
        emitQuads(base, poses, buf.getBuffer(baseType), mesh.quads, argb, LightTexture.FULL_BRIGHT);
        if (!shaders() && mesh.hasEmissive && mesh.emissive != null) {
            int emArgb = 0xFF000000 | (aByte << 16) | (aByte << 8) | aByte;
            emitQuads(base, poses, glowBuffer(buf, mesh), mesh.quads, emArgb, LightTexture.FULL_BRIGHT);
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
    private static long shaderCacheNs;
    private static boolean shaderCacheVal;
    public static boolean shaders(){
        long now=System.nanoTime();
        if(now-shaderCacheNs>16_000_000L){
            shaderCacheNs=now;
            shaderCacheVal=SHADERS.getAsBoolean();
        }
        return shaderCacheVal;
    }

    private static void emitQuads(PoseStack.Pose base, PoseStack.Pose[] poses, VertexConsumer vc, Quad[] quads, int argb, int light) {
        boolean guard=cloud!=null&&quads==cloud.quads&&Fields.first();
        var v=guard?new org.joml.Vector3f():null;
        for (Quad q : quads) {
            var pose=poses==null||q.bone<0?base:poses[q.bone];
            if(guard){
                // Hybrid F1 rule: keep Tâm Bạo visible, only skip faces within 3.0m of camera eye.
                boolean tooClose=false;
                for(var p:q.p){
                    pose.pose().transformPosition(v.set(p[0],p[1],p[2]));
                    if(v.lengthSquared()<9f){tooClose=true;break;}
                }
                if(tooClose)continue;
            }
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
