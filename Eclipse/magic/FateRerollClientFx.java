package sol.magic;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/** Server-selected result. The reel settles on tick 38 and remains readable until tick 72. */
public final class FateRerollClientFx {
    private static final ResourceLocation TEX_FAINT_SPARK = ResourceLocation.withDefaultNamespace("textures/particle/glow.png");
    private static final ResourceLocation TEX_SEAL = ResourceLocation.parse("solrpg:textures/item/an_chuyen_menh.png");
    private static final int TOTAL_TICKS = 42;
    private static final int[] CYCLE_COLORS = {0xB56BFF, 0xE8E8F0, 0x7A5AD6, 0xE85A2A, 0x5CC8FF, 0x6888A8, 0xD89B38};

    private static final class ActiveReroll {
        final int entityId;
        final long seed;
        final List<SolMagicRegistry.PowerSpec> pool = new ArrayList<>();
        int winner;
        final int oldColor;
        final SolMagicRegistry.PowerSpec newSpec;
        final boolean isSelf;
        int age = 0;
        int lastTickSound = -1;
        boolean playedEnd = false;
        Vec3 lastPos = Vec3.ZERO;

        ActiveReroll(SolMagicNet.FateRerollFxPayload msg) {
            this.entityId = msg.entityId();
            this.seed=msg.seed();
            this.oldColor = msg.oldColor();
            this.newSpec = SolMagicRegistry.power(msg.newPowerId());
            this.isSelf = msg.isSelf();
            if(isSelf && newSpec!=null) {
                var candidates=Arrays.asList(msg.pool().split(","));
                for(var p:SolMagicRegistry.readyPowers()) if(candidates.contains(p.id())) pool.add(p);
                if(!pool.contains(newSpec)) pool.add(newSpec);
                Collections.shuffle(pool,new Random(msg.seed()));
                winner=pool.indexOf(newSpec);
            }
        }
    }

    private static final List<ActiveReroll> ACTIVE = new ArrayList<>();

    public static void start(SolMagicNet.FateRerollFxPayload msg) {
        if(msg.isSelf()) ACTIVE.removeIf(a->a.isSelf);
        ACTIVE.add(new ActiveReroll(msg));
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null && mc.player != null && msg.isSelf()) {
            mc.level.playLocalSound(mc.player.getX(), mc.player.getY(), mc.player.getZ(),
                SoundEvents.STONE_BREAK, SoundSource.PLAYERS, 0.7f, 0.85f, false);
            mc.level.playLocalSound(mc.player.getX(), mc.player.getY(), mc.player.getZ(),
                SoundEvents.AMETHYST_CLUSTER_BREAK, SoundSource.PLAYERS, 0.55f, 1.1f, false);
        }
    }

    public static boolean spinning() {
        for(var a:ACTIVE) if(a.isSelf && a.age<38) return true;
        return false;
    }
    public static void reset() { ACTIVE.clear(); }

    public static void clientTick() {
        if (ACTIVE.isEmpty()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) { ACTIVE.clear(); return; }
        Iterator<ActiveReroll> it = ACTIVE.iterator();
        while (it.hasNext()) {
            ActiveReroll a = it.next();
            a.age++;
            Entity e = mc.level.getEntity(a.entityId);
            if (e != null) a.lastPos = e.position();
            double x = a.lastPos.x, y = a.lastPos.y, z = a.lastPos.z;
            if (a.isSelf && a.age >= 8 && a.age <= 37) {
                int step = (a.age < 17) ? 2 : 4;
                if (a.age - a.lastTickSound >= step) {
                    a.lastTickSound = a.age;
                    float pitch = 1.1f + (a.age - 8) * 0.03f;
                    mc.level.playLocalSound(x, y, z, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.45f, pitch, false);
                }
            }
            if (!a.playedEnd && a.age >= 38) {
                a.playedEnd = true;
                mc.level.playLocalSound(x, y, z, SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.55f, 0.8f, false);
                mc.level.playLocalSound(x, y, z, SoundEvents.WARDEN_HEARTBEAT, SoundSource.PLAYERS, 0.7f, 0.9f, false);
            }
            if(a.age==21&&a.newSpec!=null)
                AwakenClientFx.start(new SolMagicNet.AwakenFxPayload(a.entityId,a.newSpec.id(),a.seed,a.isSelf));
            if (a.age >= TOTAL_TICKS) it.remove();
        }
    }

    public static void renderWorld(PoseStack ps, Vec3 cam, float partialTick) {
        if (ACTIVE.isEmpty()) return;
        Minecraft mc = Minecraft.getInstance();
        MultiBufferSource.BufferSource buf = SolBlockModel.spellBuffers();
        var camRot = mc.gameRenderer.getMainCamera().rotation();
        ps.pushPose();
        ps.translate(-cam.x, -cam.y, -cam.z);

        for (ActiveReroll a : ACTIVE) {
            float t = a.age + partialTick;
            if (t >= 38f) continue;
            float cx = (float) a.lastPos.x;
            float cy = (float) a.lastPos.y + 1.25f;
            float cz = (float) a.lastPos.z;

            if(t<21 && t>=1){
                Vec3 seal=a.lastPos.add(0,1.25,0);
                var ink=Ultra.open(new MagicScene(ps,buf,MagicScene.unit((21-t)/5),t,21),seal,4,a.entityId);
                if(ink!=null){
                    var draw=new MasterFx(ink,"");
                    double r=1.92*MagicScene.unit((21-t)/13);
                    for(int j=0;j<3;j++){
                        double theta=j*2.094+t*.2;
                        draw.twist(seal.add(0,-.72,0),r,.07,.72,.61,theta,.102,a.oldColor&0xffffff);
                        Vec3 dir=MagicScene.radial(theta);
                        Vec3 outer=seal.add(dir.scale(r)).add(0,.41*Math.sin(theta*2),0);
                        draw.shard(outer,outer.lerp(seal,.31),.087*r,a.oldColor&0xffffff);
                        Vec3 pos=seal.add(MagicScene.radial(theta).scale(r)).add(0,-.72,0);
                        ink.streak(pos,pos.add(pos.subtract(seal).scale(.21)),.046,a.oldColor&0xffffff);
                    }
                }
            }
            if (t < 8f) {
                // Phase 1: cracking purple core losing outer color
                float u = t / 8f;
                billboard(buf, ps, camRot, TEX_SEAL, cx, cy, cz, 0.48f + u * 0.14f, 1f, 0.65f, 1f, 1f - u * 0.2f);
            } else if (t <= 38f) {
                // Phase 2: 3 orbiting shards cycling fast -> slow
                float u = (t - 8f) / 30f;
                float spin = u * 10.5f * (1f - u * 0.42f);
                float rad = 1.25f * (1f - u * 0.25f);
                int col = CYCLE_COLORS[((int) (spin * 2.2f)) % CYCLE_COLORS.length];
                float r = ((col >> 16) & 255) / 255f;
                float g = ((col >> 8) & 255) / 255f;
                float b = (col & 255) / 255f;
                for (int i = 0; i < 3; i++) {
                    double ang = spin + i * (Math.PI * 2.0 / 3.0);
                    float px = cx + (float) Math.cos(ang) * rad;
                    float py = cy + (float) Math.sin(ang * 1.5) * 0.25f;
                    float pz = cz + (float) Math.sin(ang) * rad;
                    billboard(buf, ps, camRot, TEX_FAINT_SPARK, px, py, pz, 0.34f, r, g, b, 0.95f);
                }
            } else {
                // Phase 3: settle burst in new power's color
                float u = (t - 38f) / 10f;
                int col = a.newSpec != null ? a.newSpec.themeColor() : 0xFFD47B;
                float r = ((col >> 16) & 255) / 255f;
                float g = ((col >> 8) & 255) / 255f;
                float b = (col & 255) / 255f;
                float alpha = Math.max(0f, 1f - u);
                for (int i = 0; i < 8; i++) {
                    double ang = i * (Math.PI * 2.0 / 8.0);
                    float rad = 0.4f + u * 1.8f;
                    billboard(buf, ps, camRot, TEX_FAINT_SPARK, cx + (float) Math.cos(ang) * rad, cy, cz + (float) Math.sin(ang) * rad, 0.28f, r, g, b, alpha);
                }
            }
        }
        buf.endBatch();
        ps.popPose();
    }

    public static void renderHud(GuiGraphics g, float partialTick) {
        if (ACTIVE.isEmpty()) return;
        Minecraft mc = Minecraft.getInstance();
        if(mc.options.hideGui)return;
        int w = g.guiWidth(), h = g.guiHeight();
        for (ActiveReroll a : ACTIVE) {
            if (!a.isSelf) continue;
            float t = a.age + partialTick;
            if(a.pool.isEmpty()) continue;
            int n=a.pool.size();
            int r=Math.min(100,Math.min(w,h)/2-28),x=w/2,y=h/2;
            g.pose().pushPose();
            float slide=Math.clamp((t-18)/7,0,1);
            g.pose().translate(x*(1-.56*slide),y,0);
            g.pose().scale(1-.49f*slide,1-.49f*slide,1);
            g.pose().translate(-x,-y,0);
            double left=Math.pow(Math.max(0,1-t/38),2.4)*(SolMagicClient.reducedFlash?.25:2);
            int nearest=Math.floorMod(a.winner-(int)Math.round(left*n),n);
            var shown=a.pool.get(nearest);
            boolean settled=t>=38;
            int gold=0xffffd986;
            SolSkillWheel.dial(g,x,y,r,settled?shown.themeColor():0x945abb);
            int outer=Math.clamp((int)(Math.PI*r/n),8,11);
            for(int i=0;i<n;i++) {
                double angle=2*Math.PI*((i-a.winner)/(double)n+left)-Math.PI/2;
                int dx=x+(int)Math.round(r*Math.cos(angle)),dy=y+(int)Math.round(r*Math.sin(angle));
                SolSkillWheel.disc(g,dx,dy,i==nearest?13:outer,i==nearest?gold:0xff89613e);
                SolSkillWheel.disc(g,dx,dy,i==nearest?11:outer-1,0xff140e1a);
                g.blit(SolSkillWheel.sigil(a.pool.get(i)),dx-8,dy-8,0f,0f,16,16,16,16);
            }
            for(int k=0;k<6;k++) g.fill(x-k,y-r-16-k,x+k+1,y-r-15-k,gold);
            g.drawCenteredString(mc.font,"ẤN CHUYỂN MỆNH",x,y-40,gold);
            g.blit(settled?SolSkillWheel.sigil(shown):TEX_SEAL,x-16,y-21,32,32,0,0,16,16,16,16);
            g.drawCenteredString(mc.font,shown.name(),x,y+21,settled?gold:0xffffefd8);
            if(settled&&shown.title()!=null&&!shown.title().isEmpty())
                g.drawCenteredString(mc.font,"« "+shown.title()+" »",x,y+33,0xffd9c8ff);
            g.pose().popPose();
        }
    }

    private static void billboard(MultiBufferSource buf, PoseStack ps, org.joml.Quaternionf camRot,
                                  ResourceLocation tex, float x, float y, float z, float size,
                                  float r, float g, float b, float a) {
        if (a <= 0.02f) return;
        ps.pushPose();
        ps.translate(x, y, z);
        ps.mulPose(camRot);
        Matrix4f m = ps.last().pose();
        VertexConsumer vc = buf.getBuffer(RenderType.entityTranslucent(tex));
        float s = size * 0.5f;
        vc.addVertex(m, -s, -s, 0).setColor(r, g, b, a).setUv(0f, 1f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
        vc.addVertex(m, s, -s, 0).setColor(r, g, b, a).setUv(1f, 1f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
        vc.addVertex(m, s, s, 0).setColor(r, g, b, a).setUv(1f, 0f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
        vc.addVertex(m, -s, s, 0).setColor(r, g, b, a).setUv(0f, 0f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
        ps.popPose();
    }
}
