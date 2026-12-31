package sol;

import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import sol.magic.SolBlockModel;
import static java.lang.Math.*;
import static sol.MythicStageTrack.*;

/**
 * Real 3D stage props powered by SolBlockModel + sleek translucent ribbons.
 * Replaces legacy white_concrete box props (crosses, grey lightning columns, flat walls).
 */
final class MythicStageSet {
    static final ResourceLocation TEX = ResourceLocation.parse("minecraft:textures/block/white_concrete.png");
    final PoseStack ps;
    final MultiBufferSource buf;

    final MythicStageTrack f;
    final int c, k;
    final double t, b;
    final int fullLight = LightTexture.FULL_BRIGHT;

    MythicStageSet(PoseStack ps, MultiBufferSource buf, MythicStageTrack f, int color) {
        this.ps = ps;
        this.buf = buf;
        this.f = f;
        c = color;
        k = f.k;
        t = f.t;
        b = f.burst;

    }

    static int mix(int a, int d, double r) {
        double q = clamp(r, 0, 1);
        return ((int) ((a >> 16 & 255) * (1 - q) + (d >> 16 & 255) * q) << 16)
            | ((int) ((a >> 8 & 255) * (1 - q) + (d >> 8 & 255) * q) << 8)
            | (int) ((a & 255) * (1 - q) + (d & 255) * q);
    }

    private void vtx(float x, float y, float z, int col, int alpha) {
        int a = Math.clamp(alpha, 0, 255);
        buf.getBuffer(RenderType.entityTranslucent(TEX)).addVertex(ps.last().pose(), x, y, z)
            .setColor((a << 24) | (col & 0xffffff))
            .setUv(0.5f, 0.5f)
            .setOverlay(OverlayTexture.NO_OVERLAY)
            .setLight(fullLight)
            .setNormal(0, 1, 0);
    }

    private void quad(float x0, float y0, float z0, float x1, float y1, float z1,
                      float x2, float y2, float z2, float x3, float y3, float z3,
                      int col, int alpha) {
        vtx(x0, y0, z0, col, alpha);
        vtx(x1, y1, z1, col, alpha);
        vtx(x2, y2, z2, col, alpha);
        vtx(x3, y3, z3, col, alpha);
    }

    private void ribbonRing(double radius, double y, double height, int segments, int col, int alpha, double rot) {
        for (int i = 0; i < segments; i++) {
            double a0 = rot + 2.0 * PI * i / segments;
            double a1 = rot + 2.0 * PI * (i + 1) / segments;
            float x0 = (float) (cos(a0) * radius), z0 = (float) (sin(a0) * radius);
            float x1 = (float) (cos(a1) * radius), z1 = (float) (sin(a1) * radius);
            quad(x0, (float) y, z0, x1, (float) y, z1,
                 x1, (float) (y + height), z1, x0, (float) (y + height), z0,
                 col, alpha);
        }
    }

    private void flatRing(double rInner, double rOuter, double y, int segments, int col, int alpha, double rot) {
        for (int i = 0; i < segments; i++) {
            double a0 = rot + 2.0 * PI * i / segments;
            double a1 = rot + 2.0 * PI * (i + 1) / segments;
            quad((float) (cos(a0) * rInner), (float) y, (float) (sin(a0) * rInner),
                 (float) (cos(a0) * rOuter), (float) y, (float) (sin(a0) * rOuter),
                 (float) (cos(a1) * rOuter), (float) y, (float) (sin(a1) * rOuter),
                 (float) (cos(a1) * rInner), (float) y, (float) (sin(a1) * rInner),
                 col, alpha);
        }
    }

    private void mote(double x, double y, double z, double size, int col, int alpha) {
        float s = (float) size;
        quad((float) x - s, (float) y - s, (float) z, (float) x + s, (float) y - s, (float) z,
             (float) x + s, (float) y + s, (float) z, (float) x - s, (float) y + s, (float) z,
             col, alpha);
    }

    private void prop(String modelId, double x, double y, double z, double scale,
                      double yawDeg, double pitchDeg, double rollDeg, double alpha, boolean translucent) {
        if (scale <= 0.01 || alpha <= 0.02) return;
        ps.pushPose();
        ps.translate(x, y, z);
        SolBlockModel.render(modelId, ps, buf, (float) scale,
            (float) yawDeg, (float) pitchDeg, (float) rollDeg,
            (float) clamp(alpha, 0, 1), fullLight, translucent);
        ps.popPose();
    }

    private void propClip(String modelId, double x, double y, double z, double scale,
                          double yawDeg, double pitchDeg, double rollDeg, double alpha,
                          boolean translucent, String clip, double age) {
        if (scale <= 0.01 || alpha <= 0.02) return;
        ps.pushPose();
        ps.translate(x, y, z);
        SolBlockModel.renderClip(modelId, ps, buf, (float) scale,
            (float) yawDeg, (float) pitchDeg, (float) rollDeg,
            (float) clamp(alpha, 0, 1), fullLight, translucent, clip, (float) age);
        ps.popPose();
    }

    void render() {
        int base = switch (k) {
            case 1 -> 0x2c142e;
            case 2 -> 0x281216;
            case 5 -> 0x162b42;
            case 6 -> 0x072034;
            case 7 -> 0x182b1e;
            default -> 0x141628;
        };
        // Sleek dark obsidian mirror floor plane
        quad(-14f, -0.02f, -14f, 14f, -0.02f, -14f, 14f, -0.02f, 14f, -14f, -0.02f, 14f, base, 220);
        // Inner counter-rotating magic circles anchored beneath the sword & actor
        flatRing(1.15, 1.32, 0.015, 48, c, 130, t * 0.015);
        flatRing(2.15, 2.26, 0.012, 48, mix(c, 0xffffff, 0.35), 90, -t * 0.011);
        if (t >= 165) {
            double wave = 1.2 + 9.5 * b;
            flatRing(wave - 0.25, wave, 0.03, 48, mix(c, 0xffffff, 0.45), (int) (190 * (1 - b * 0.85)), 0);
        }

        // Background ambient floating energy motes
        for (int i = 0; i < 48; i++) {
            double a = i * 2.39996;
            double r = 1.1 + (i % 10) * 0.52;
            double u = (i * 0.371 + t * 0.0045) % 1.0;
            if (k == 5) u = 1.0 - u;
            if (k == 4) u = (i * 0.371 + abs(136 - t) * 0.003) % 1.0;
            double x = r * cos(a + t * 0.006);
            double z = r * sin(a + t * 0.006);
            double y = 0.2 + 4.2 * u;
            int ma = (int) (sin(PI * u) * 185);
            mote(x, y, z, 0.025 + (i % 3) * 0.012, mix(c, 0xffffff, (i % 4) * 0.18), ma);
        }

        scenery();
    }

    private static final String[][] SET={
        "arch mirror obelisk broken_bridge silver_pool".split(" "),
        "torii cherry_tree stone_lamp pond_bridge fallen_branch".split(" "),
        "ruined_wall torn_banner buried_blades wrecked_helm lava_vent".split(" "),
        "sky_pillar storm_cloud floating_rock temple_stair conductor".split(" "),
        "clock_tower archway pendulum hanging_chain star_map".split(" "),
        "frozen_arch glacial_throne cavern_wall ice_pool aurora_ribbon".split(" "),
        "sunken_arch sea_statue kelp reef coral_fan".split(" "),
        "moss_arch old_trunk shrine vine_bridge fern".split(" ")
    };
    static final double[][] SITES={{0,-4.8,0},{-3.5,-3,23},{3.3,-2.6,-26},{-2.2,-1.7,18},{2.2,-1.5,-20}};
    private void scenery(){
        String prefix="my6_"+MythicStageTrack.KEYS[k]+"_";
        for(int i=0;i<5;i++){
            var site=SITES[i];
            double x=site[0],z=site[1],angle=toRadians(f.yaw);
            double alpha=1-s(z*cos(angle)-(x-f.focus)*sin(angle),-.6,.35);
            String id=SET[k][i];
            double y=switch(id){
                case "storm_cloud","aurora_ribbon"->2.55;
                case "pendulum","hanging_chain"->1.15;
                case "floating_rock"->1.4+.22*sin(t*.05);
                default->0;
            };
            propClip(prefix+id,x,y,z,i==0?1.17:i<3?.9:.69,site[2],0,0,alpha,alpha<.98,"loop",t);
        }
        String stand=prefix+"pedestal";
        var mesh=SolBlockModel.get(stand);
        if(mesh!=null){
            double size=min(1,.72*f.scale/max(.1,mesh.height));
            propClip(stand,0,-mesh.minY*size,-.1,size,0,0,0,1,false,"loop",t);
        }
        if(t>153){
            double a=s(t,153,168)*(1-s(t,186,208));
            String burst=switch(k){
                case 0->"speed_gate";case 1->"blossom";case 2->"lava_fissure";case 3->"lightning_fork";
                case 4->"time_anchor";case 5->"crystal_break";case 6->"maelstrom";default->"healing_bloom";
            };
            propClip(prefix+burst,-.6,0,-.65,1,0,0,0,a,true,"attack",t-153);
        }
    }

}
