package sol.magic;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public final class AwakenClientFx {
    private static final class ActiveAwaken {
        final int entityId;
        final String powerId;
        final SolMagicRegistry.PowerSpec spec;
        final long seed;
        final boolean isSelf;
        final SpellMotion.Action motion;
        final CineBorder border;
        final int[] form;
        int lastBeat=-1;
        ActiveAwaken(SolMagicNet.RaceEvolveFxPayload msg){
            entityId=msg.entityId();spec=null;powerId=null;seed=msg.seed();isSelf=msg.isSelf();
            motion=new SpellMotion.Action(msg.race(),msg.tier());
            form=new int[]{msg.race(),msg.tier()};
            border=isSelf?new CineBorder(seed,motion):null;
        }
        boolean playedHeart = false, playedPull = false, playedBurst = false, playedSlam = false;
        Vec3 lastPos = Vec3.ZERO;

        ActiveAwaken(SolMagicNet.AwakenFxPayload msg) {
            this.entityId = msg.entityId();
            this.powerId = msg.powerId();
            this.spec = SolMagicRegistry.power(msg.powerId());
            this.seed = msg.seed();
            this.isSelf = msg.isSelf();
            form=null;
            motion=new SpellMotion.Action(spec,0,CineTimeline.POWER.length(),CineTimeline.POWER.peak());
            border=isSelf?new CineBorder(seed,motion):null;
        }
    }

    private static final List<ActiveAwaken> ACTIVE = new ArrayList<>();

    public static int[] form(int id){
        if(!ACTIVE.isEmpty())for(var a:ACTIVE)if(a.entityId==id&&a.form!=null&&!a.motion.interrupted)return a.form;
        return null;
    }
    private static void begin(ActiveAwaken a){
        ACTIVE.removeIf(old->old.entityId==a.entityId);
        ACTIVE.add(a);
        SpellMotion.beginFilm(a.entityId,a.motion,a.isSelf);
    }
    static void evolve(SolMagicNet.RaceEvolveFxPayload msg){
        var mc=Minecraft.getInstance();
        if(mc.level==null||mc.player==null||!CineTimeline.valid(msg.race(),msg.tier())||
           msg.isSelf()!=(msg.entityId()==mc.player.getId()))return;
        if(msg.isSelf()&&!msg.preview()){
            if(mc.screen instanceof sol.Panel)mc.setScreen(null);
            mc.gui.clear();
        }
        begin(new ActiveAwaken(msg));
    }
    public static void start(SolMagicNet.AwakenFxPayload msg) {
        if(SolMagicRegistry.power(msg.powerId())==null) return;
        begin(new ActiveAwaken(msg));
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null && mc.player != null && msg.isSelf()) {
            mc.level.playLocalSound(mc.player.getX(), mc.player.getY(), mc.player.getZ(),
                SoundEvents.AMBIENT_UNDERWATER_ENTER, SoundSource.PLAYERS, 0.45f, 0.55f, false);
        }
    }

    public static void reset() { for(var a:ACTIVE)SpellMotion.endPreview(a.entityId); ACTIVE.clear(); }

    public static void clientTick() {
        if (ACTIVE.isEmpty()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) { ACTIVE.clear(); return; }
        Iterator<ActiveAwaken> it = ACTIVE.iterator();
        while (it.hasNext()) {
            ActiveAwaken a = it.next();
            int age=a.motion.age;
            if(SpellMotion.awakening(a.entityId)!=a.motion||age>=a.motion.length){
                if(SpellMotion.awakening(a.entityId)==a.motion)SpellMotion.endPreview(a.entityId);
                it.remove();continue;
            }
            Entity ent = mc.level.getEntity(a.entityId);
            if(ent==null||!ent.isAlive())continue;
            if(a.form!=null){
                if(a.lastBeat!=age)RaceEvolveClientFx.sound(ent,a.motion,age);
                a.lastBeat=age;continue;
            }
            a.lastPos=ent.position();
            double x = a.lastPos.x, y = a.lastPos.y, z = a.lastPos.z;
            if (a.isSelf && !a.playedHeart && age >= 4) {
                a.playedHeart = true;
                mc.level.playLocalSound(x, y, z, SoundEvents.WARDEN_HEARTBEAT, SoundSource.PLAYERS, 0.92f, 0.72f, false);
            }
            if (!a.playedPull && age >= a.motion.peak && "sol_trong_luc".equals(a.powerId)) {
                a.playedPull = true;
                mc.level.playLocalSound(x, y, z, SoundEvents.BEACON_AMBIENT, SoundSource.PLAYERS, 0.45f, 0.48f, false);
            }
            if (!a.playedBurst && age >= a.motion.peak) {
                a.playedBurst = true;
                MagicAudio.play(a.powerId,a.spec.skills().size(),x,y,z);
                playBurstSound(mc, a, x, y, z);
            }
            if (!a.playedSlam && age >= a.motion.peak+1 && "sol_trong_luc".equals(a.powerId)) {
                a.playedSlam = true;
                mc.level.playLocalSound(x, y, z, SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 0.72f, 0.48f, false);
                mc.level.playLocalSound(x, y, z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 0.48f, 0.42f, false);
            }

        }
    }

    private static void playBurstSound(Minecraft mc, ActiveAwaken a, double x, double y, double z) {
        if (mc.level == null) return;
        switch (a.powerId) {
            case "sol_cat_khong_gian" -> {
                mc.level.playLocalSound(x, y, z, SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.0f, 1.85f, false);
                mc.level.playLocalSound(x, y, z, SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 0.35f, 1.65f, false);
                mc.level.playLocalSound(x, y, z, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.45f, 1.75f, false);
            }
            case "sol_trong_luc" -> {}
            case "sol_hoa" -> {
                mc.level.playLocalSound(x, y, z, SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 0.9f, 0.75f, false);
                mc.level.playLocalSound(x, y, z, SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 0.85f, 0.85f, false);
            }
            case "sol_loi" -> {
                mc.level.playLocalSound(x, y, z, SoundEvents.TRIDENT_THUNDER.value(), SoundSource.PLAYERS, 0.85f, 1.35f, false);
                mc.level.playLocalSound(x, y, z, SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.PLAYERS, 0.35f, 1.45f, false);
            }
            case "sol_thuy" -> {
                mc.level.playLocalSound(x, y, z, SoundEvents.PLAYER_SPLASH_HIGH_SPEED, SoundSource.PLAYERS, 0.95f, 1.0f, false);
            }
            case "sol_bong_toi" -> {
                mc.level.playLocalSound(x, y, z, SoundEvents.WITHER_AMBIENT, SoundSource.PLAYERS, 0.45f, 0.65f, false);
                mc.level.playLocalSound(x, y, z, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.65f, 0.6f, false);
            }
            case "sol_anh_sang" -> {
                mc.level.playLocalSound(x, y, z, SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.7f, 1.35f, false);
                mc.level.playLocalSound(x, y, z, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.8f, 1.25f, false);
            }
            case "sol_bang" -> {
                mc.level.playLocalSound(x, y, z, SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 0.85f, 1.4f, false);
            }
            case "sol_gio" -> {
                mc.level.playLocalSound(x, y, z, SoundEvents.ENDER_DRAGON_FLAP, SoundSource.PLAYERS, 0.85f, 1.45f, false);
            }
            case "sol_moc" -> {
                mc.level.playLocalSound(x, y, z, SoundEvents.GRASS_BREAK, SoundSource.PLAYERS, 0.95f, 0.7f, false);
            }
            case "sol_thach" -> {
                mc.level.playLocalSound(x, y, z, SoundEvents.STONE_BREAK, SoundSource.PLAYERS, 1.0f, 0.55f, false);
                mc.level.playLocalSound(x, y, z, SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 0.45f, 0.65f, false);
            }
            default -> {
                SoundEvent ev = SoundEvents.AMETHYST_BLOCK_CHIME;
                mc.level.playLocalSound(x, y, z, ev, SoundSource.PLAYERS, 0.8f, 0.95f, false);
            }
        }
    }

    public static void renderWorld(PoseStack ps,Vec3 cam,float pt){
        if(ACTIVE.isEmpty())return;
        var mc=Minecraft.getInstance();
        if(mc.level==null||mc.player==null)return;
        var buf=SolBlockModel.spellBuffers();
        ps.pushPose();
        ps.translate(-cam.x,-cam.y,-cam.z);
        for(var a:ACTIVE){
            var e=mc.level.getEntity(a.entityId);
            if(e==null||!e.isAlive()||e.isInvisibleTo(mc.player))continue;
            float time=a.motion.age+pt;
            if(a.form!=null){
                RaceEvolveClientFx.draw(new MagicScene(ps,buf,MagicScene.unit((a.motion.length-time)/16),time,a.motion.length),e,a.motion,pt);
            }else{
                float t=CineTimeline.modelTime(time);
                AwakenFilm.draw(new MagicScene(ps,buf,MagicScene.unit((76-t)/15),t,76),e,a.spec.slug(),pt);
            }
        }
        ps.popPose();
        buf.endBatch();
    }
    static void renderBorder(GuiGraphics g,float pt){
        if(ACTIVE.isEmpty())return;
        for(var a:ACTIVE)if(a.isSelf&&!a.motion.interrupted)a.border.draw(g,a.motion.age+pt);
    }
    public static void renderHud(GuiGraphics g, float partialTick) {
        if (ACTIVE.isEmpty()) return;
        Minecraft mc = Minecraft.getInstance();
        if(!AwakenFilm.playing())return;
        int w = g.guiWidth(), h = g.guiHeight();
        for (ActiveAwaken a : ACTIVE) {
            if (!a.isSelf) continue;
            float t=a.motion.age+partialTick;
            if(a.form!=null){
                RaceEvolveClientFx.title(g,a.motion,t);
                continue;
            }
            float alpha=a.motion.film.title(t);
            if(alpha>0){
                int ab = Math.clamp((int) (alpha * 255f), 8, 255);
                String name = (a.spec != null) ? a.spec.name() : a.powerId;
                int theme = (a.spec != null) ? a.spec.themeColor() : 0xFFD47B;
                int cy=AwakenFilm.detached()?h-36:h-69, cx=w/2;
                String sub = (a.spec.title() != null && !a.spec.title().isEmpty())
                    ? "« " + a.spec.title() + " »  ·  " + a.spec.passive().name()
                    : "Nội tại  ·  " + a.spec.passive().name();
                int half=Math.min(w/2-8,Math.max(94,Math.max(mc.font.width("Thức tỉnh  ·  "+name),mc.font.width(sub))/2+24));
                int reveal=(int)(half*(1-Math.pow(1-alpha,3)));
                if (alpha <= 0.38f || reveal < 4) continue;
                g.fillGradient(cx-reveal,cy-14,cx+reveal,cy+15,(int)(alpha*221)<<24|0x0b0916,(int)(alpha*183)<<24|0x181222);
                int rim=(ab<<24)|(theme&0xffffff);
                g.fill(cx-reveal,cy-15,cx+reveal,cy-14,rim);
                g.fill(cx-reveal,cy+15,cx+reveal,cy+16,rim);
                {
                    SolSkillWheel.disc(g,cx,cy-20,13,rim);
                    SolSkillWheel.disc(g,cx,cy-20,12,0xff151020);
                    g.blit(SolSkillWheel.sigil(a.spec),cx-8,cy-28,0f,0f,16,16,16,16);
                    String title="Thức tỉnh  ·  "+name;
                    float k=SolMagicClient.reducedFlash?0:Math.max(0,1-(t-a.motion.film.titleIn()-2)/14f);
                    int width=mc.font.width(title);
                    int x=cx-width/2;
                    for(int j=0;j<title.length();j++){
                        String ch=title.substring(j,j+1);
                        int dx=0,dy=0,ink=0xffe3ae;
                        double f=j/(double)title.length();
                        switch(a.spec.slug()){
                            case "hoa" -> {dy=(int)(k*7*Math.sin(j+t));if(k>f)ink=0xff6b2d;}
                            case "loi" -> {dx=(int)(k*3*Math.cos(j*t));dy=(int)(k*3*Math.sin(j*t));}
                            case "thuy","gio" -> dy=(int)(5*k*Math.sin(f*10+t*.6));
                            case "moc","thach","bang" -> dy=(int)(k*(j%2==0?6:-6));
                            case "cat_khong_gian" -> dy=(int)((f<.5?-6:6)*k);
                            case "trong_luc","dich_chuyen" -> dx=(int)((f-.5)*54*k);
                            case "khe_gio" -> {if(f>1-k)ink=0xa48249;}
                            case "to_tuyen" -> {if(k>f)g.fill(x,cy-11,x+1,cy+10,rim);}
                            case "phan_than" -> {if(k>.1)g.drawString(mc.font,ch,x+(int)(k*12),cy-5,0x777cbaff,false);}
                            case "fenrir","nemea","roc" -> dy=(int)(k*6*Math.cos(j*.82));
                            case "ho_linh","anh_sang","bong_toi" -> {if(k>.35)ink=(theme&0xffffff)|0x727272;}
                        }
                        g.drawString(mc.font,ch,x+dx,cy-5,(ab<<24)|ink,true);
                        x+=mc.font.width(ch);
                    }
                    g.drawCenteredString(mc.font,sub,cx,cy+5,(ab<<24)|0xe7e1f7);
                }
            }
        }
    }

}
