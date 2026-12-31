package sol.magic;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

/**
 * 3D volumetric shader-independent renderer for all 5 Trọng Lực (Gravity) skills,
 * featuring the Ø14 jagged descending meteor with a burst of molten debris.
 */
public final class GravityRenderer {
    private static final ResourceLocation TEX_SURFACE = SolLayers.texture("trong_luc",true);
    private static final ResourceLocation TEX_STONE = SolLayers.texture("trong_luc",true);
    private static final ResourceLocation TEX_DUST = SolLayers.texture("trong_luc",true);
    private static final ResourceLocation TEX_SPARK = ResourceLocation.withDefaultNamespace("textures/particle/glow.png");
    private static final int FULL_BRIGHT = LightTexture.FULL_BRIGHT;

    private static final class ActiveFx {
        final SolMagicNet.GravityVfxPayload d;
        final NaturalPowersRenderer.ActiveFx atlas;
        int age = 0;
        ActiveFx(SolMagicNet.GravityVfxPayload d) {
            this.d=d;
            atlas=new NaturalPowersRenderer.ActiveFx(SolMagicRegistry.power("sol_trong_luc"),d.seed());
        }
    }

    private static final List<ActiveFx> ACTIVE = new ArrayList<>();

    public static void addCast(SolMagicNet.GravityVfxPayload msg) {
        if(msg.skillIndex()==3){
            ACTIVE.removeIf(f->f.d.skillIndex()==3&&f.d.castId()==msg.castId());
        }
        ACTIVE.add(new ActiveFx(msg));
    }

    static void reset(){ACTIVE.clear();}
    public static void clientTick() {
        Iterator<ActiveFx> it = ACTIVE.iterator();
        while (it.hasNext()) {
            ActiveFx fx = it.next();
            fx.age++;
            var d=fx.d;
            Vec3 c=new Vec3(d.x(),d.y(),d.z());
            if(d.skillIndex()!=2&&d.skillIndex()!=5&&fx.age%2==0)SolVfxEngine.spawnSchoolParticles("sol_trong_luc",c,d.skillIndex()==3?1.2:Math.min(6.0,d.rHit()*0.5),d.skillIndex()==5?5:3,false);
            if(fx.age==1&&(d.skillIndex()==4||d.skillIndex()==3))MagicAudio.cue("gravity_hum_fujitora",c,1);
            if(d.skillIndex()==4&&fx.age==40){
                SolVfxEngine.spawnImpactDebris(c,14,1);
                SolVfxEngine.shakeNear(c,1.5f,14,40);
            }
            if(d.skillIndex()==5&&fx.age==impact(d)-4)Afterglow.focus(c,4);
            if(d.skillIndex()==5&&fx.age==impact(d)-4)MagicAudio.cue("silence_drop",c,1);
            if(d.skillIndex()==5&&fx.age==24)MagicAudio.cue("meteor_whistle",c,1);
            if (d.skillIndex() == 5 && fx.age == impact(d)) {
                Vec3 hitPos = new Vec3(fx.d.x(), fx.d.y(), fx.d.z());
                SolVfxEngine.shakeNear(hitPos, 2.8f, 18, 48.0);
            }
            if (fx.age > fx.d.durationTicks()) it.remove();
        }
    }

    static void preview(PoseStack ps,Vec3 cam,SolMagicNet.GravityVfxPayload packet,int tick){
        var sample=new ActiveFx(packet);
        sample.age=tick;
        ACTIVE.add(sample);
        try{render(ps,cam,0);}finally{ACTIVE.remove(sample);}
    }
    public static void render(PoseStack ps, Vec3 cam, float partialTick) {
        if (ACTIVE.isEmpty()) return;
        Minecraft mc = Minecraft.getInstance();
        MultiBufferSource.BufferSource buf = SolBlockModel.spellBuffers();
        Quaternionf camRot = mc.gameRenderer.getMainCamera().rotation();

        ps.pushPose();
        ps.translate(-cam.x, -cam.y, -cam.z);
        Matrix4f mat = ps.last().pose();

        for (ActiveFx fx : ACTIVE) {
            float t = fx.age + partialTick;
            var d = fx.d;
            Vec3 c=new Vec3(d.x(),d.y(),d.z());
            Vec3 groundC=c;
            var scene=new MagicScene(ps,buf,Math.clamp((d.durationTicks()-t)/8f,0,1),t,0);
            if(d.skillIndex()==2||d.skillIndex()==5){
                pilot(scene,d,c);
                continue;
            }
            Accents.gravity(scene,d,c,partialTick);
            if(d.skillIndex()!=3)SkillLayers.gravity(scene,d,c,0);
            switch(d.skillIndex()){
                case 1->{
                    String mid="tam_ep_trong_luc_3d";
                    double s=d.rHit()/5;
                    var mesh=SolBlockModel.get(mid);
                    double off=mesh!=null?-mesh.minY*s:0;
                    scene.model(mid,groundC.add(0,off,0),s,t,0);
                }
                case 3->{
                    var e=mc.level.getEntity(d.castId());if(e==null)continue;
                    float time=e.tickCount+partialTick;
                    var base=e.getPosition(partialTick).add(0,-.08+.04*Math.sin(time*.10),0);
                    scene.model("be_da_trong_luc",base,1.65f,time*.35f,0);
                    scene.ring(base.add(0,-.35,0),2.2,true);
                    scene.ring(base.add(0,-.55,0),1.5,true);
                    SkillLayers.gravity(scene,d,base,0);
                    rocks(scene,base,time,6,1.85,0);
                }
                case 4->{
                    double lift=MagicScene.unit(t/9)*MagicScene.unit((40-t)/7);
                    new MagicScene(ps,buf,scene.alpha(),t,d.durationTicks()).model("gong_dao_trong",groundC,1.5,0,0);
                    scene.ring(groundC,11,true);
                    if(t<40)rocks(scene,groundC,t,16,8,lift);
                }
            }
        }
        buf.endBatch();ps.popPose();
    }
    static void pilot(MagicScene s,SolMagicNet.GravityVfxPayload d,Vec3 c){
        boolean pull=d.skillIndex()==2;
        var u=Ultra.open(s,c,pull?d.rHit():64,-1);
        if(u==null)return;
        if(pull){
            u.gravity_accretion_disk_3d(c,d.rHit());
            var disk=new MasterFx(u,"trong_luc");
            disk.spiral(c.add(0,d.rHit()*.29,0),d.rHit(),2.14,.037,16);
            if(s.age()<18)disk.rim(c.add(0,.14,0),MagicScene.radial(0),MagicScene.radial(Math.PI/2),d.rHit()*(1-MagicScene.unit(s.age()/18)),.12,.1,6.28,disk.skin,.6);
        }
        else u.meteor(c,d.startY()-c.y,d.rHit(),impact(d));
    }
    static int impact(SolMagicNet.GravityVfxPayload d){return d.rHit()==18?68:d.rHit()==14?74:82;}
    static void rocks(MagicScene scene,Vec3 center,float t,int count,double radius,double lift){
        for(int i=0;i<count;i++){
            var ray=MagicScene.radial(i*2*Math.PI/count+t*.011);
            scene.model("manh_vo_dat",center.add(ray.scale(radius*(1-.11*(i%3)))).add(0,lift*(3+i%6),0),count==5?.32:.85,i*47+t,0);
        }
    }
}
