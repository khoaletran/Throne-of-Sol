package sol.magic;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

public final class SolMagicClient {
    public static boolean reducedFlash = false;
    private static KeyMapping castKey;
    public static String powerName(SolMagicRegistry.PowerSpec p) {
        return sol.SolText.tr("solrpg.power." + p.id() + ".name", p.name());
    }
    public static String powerTitle(SolMagicRegistry.PowerSpec p) {
        return p.title() == null || p.title().isEmpty() ? "" : sol.SolText.tr("solrpg.power." + p.id() + ".title", p.title());
    }
    public static String passiveName(SolMagicRegistry.PowerSpec p) {
        return sol.SolText.tr("solrpg.passive." + p.id() + ".name", p.passive().name());
    }
    public static String passiveDesc(SolMagicRegistry.PowerSpec p) {
        return sol.SolText.tr("solrpg.passive." + p.id() + ".desc", p.passive().description());
    }
    public static SolMagicRegistry.SkillSpec display(SolMagicRegistry.PowerSpec power,int slot){
        SolMagicRegistry.SkillSpec s;
        if(power.id().equals("sol_kiem_linh")){
            boolean great=(SolMagicClientState.icons&SkillIcons.GREAT)!=0;
            s=SolMagicRegistry.swordVariant(power.skills().get(slot),great);
            if(slot>=1&&slot<=3)return s;
        }else{
            boolean giant=power.id().equals("sol_cu_the")&&(SolMagicClientState.icons&16)!=0;
            s=SolMagicRegistry.variant(power.skills().get(slot),giant);
            if(giant&&slot>=1&&slot<=3)return s;
        }
        String name=sol.SolText.tr("solrpg.skill."+s.id()+".name",s.name());
        String desc=sol.SolText.tr("solrpg.skill."+s.id()+".desc",s.mechanics());
        String rng=sol.SolText.tr("solrpg.skill."+s.id()+".range",s.impactRange());
        return new SolMagicRegistry.SkillSpec(s.id(),s.slug(),s.slot(),name,s.unlockLevel(),rng,s.visualRange(),desc,desc,
            s.manaCost(),s.cooldownTicks(),s.status(),s.texturePrimary(),s.textureSecondary(),s.textureExtras(),
            s.icon(),s.castMode(),s.baseDamage(),s.chargeTicks());
    }

    public static void install(IEventBus modBus) {
        BossRenderer.install();
        SpellMotion.install();
        SolVfxEngine.install();
        CompanionRenderer.register(modBus);
        NeoForge.EVENT_BUS.addListener(BeastModel::render);
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.EntityJoinLevelEvent e)->MicroPixelFx.transition(e.getEntity(),true));
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent e)->MicroPixelFx.transition(e.getEntity(),false));
        modBus.addListener((RegisterKeyMappingsEvent e) -> {
            castKey = new KeyMapping("key.solrpg.cast", GLFW.GLFW_KEY_C, "key.categories.solrpg");
            e.register(castKey);
            SolSkillWheel.registerKey(e);
        });
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post ev) -> {
            Minecraft mc = Minecraft.getInstance();
            SpellMotion.tick(mc);
            BeastModel.tick(mc);
            if (mc.player == null) {
                ChargeFx.reset();
                CutSpaceRenderer.reset();
                SolMagicClientState.reset();
                NaturalPowersRenderer.reset();
                GravityRenderer.reset();
                AwakenClientFx.reset();
                FateRerollClientFx.reset();
                V3PowersRenderer.reset();
                SolVfxEngine.reset();
                BeastModel.reset();
                SolSkillWheel.reset();
                sol.EclipseHud.reset();
                return;
            }
            if(!mc.isPaused())SolSkillWheel.clientTick();
            ChargeFx.input(mc,castKey);
            if(mc.isPaused())return;
            SolMagicClientState.clientTick();
            CutSpaceRenderer.clientTick();
            GravityRenderer.clientTick();
            NaturalPowersRenderer.clientTick();
            AwakenClientFx.clientTick();
            FateRerollClientFx.clientTick();
            V3PowersRenderer.clientTick();
            SolVfxEngine.clientTick();
        });
        NeoForge.EVENT_BUS.addListener((RenderLevelStageEvent ev) -> {
            if (ev.getStage() == (SolBlockModel.shaders()?RenderLevelStageEvent.Stage.AFTER_ENTITIES:RenderLevelStageEvent.Stage.AFTER_PARTICLES)) {
                float pt = ev.getPartialTick().getGameTimeDeltaPartialTick(false);
                if(SolBlockModel.shadowPass())return;
                MicroPixelFx.frame();
                SkillLayers.beginFrame();
                SolLayers.render(ev.getPoseStack(),ev.getCamera().getPosition(),pt);
                ChargeFx.render(ev.getPoseStack(),ev.getCamera().getPosition(),pt);
                BossRenderer.render(ev.getPoseStack(),ev.getCamera().getPosition(),pt);
                SpellMotion.render(ev.getPoseStack(),ev.getCamera().getPosition(),pt);
                CutSpaceRenderer.render(ev.getPoseStack(), ev.getCamera().getPosition(), pt);
                GravityRenderer.render(ev.getPoseStack(), ev.getCamera().getPosition(), pt);
                NaturalPowersRenderer.render(ev.getPoseStack(), ev.getCamera().getPosition(), pt);
                AwakenClientFx.renderWorld(ev.getPoseStack(), ev.getCamera().getPosition(), pt);
                FateRerollClientFx.renderWorld(ev.getPoseStack(), ev.getCamera().getPosition(), pt);
                V3PowersRenderer.render(ev.getPoseStack(), ev.getCamera().getPosition(), pt);
                SolVfxEngine.render(ev.getPoseStack(), ev.getCamera().getPosition(), pt);
            }
        });
        // Draw the world tint before all GUI layers, including third-party overlays.
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.client.event.RenderGuiEvent.Pre ev) -> {
            var g=ev.getGuiGraphics();
            float pt=ev.getPartialTick().getGameTimeDeltaPartialTick(false);
            CutSpaceRenderer.tint(g,pt);
            g.pose().pushPose();
            g.pose().translate(0,0,-150);
            SpellMotion.screen(g,pt);
            g.pose().popPose();
            g.flush();
        });
        NeoForge.EVENT_BUS.addListener((RenderGuiLayerEvent.Post ev) -> {
            if (ev.getName().equals(VanillaGuiLayers.HOTBAR)) {
                float pt = ev.getPartialTick().getGameTimeDeltaPartialTick(false);
                ChargeFx.hud(ev.getGuiGraphics());
                AwakenClientFx.renderHud(ev.getGuiGraphics(), pt);
                FateRerollClientFx.renderHud(ev.getGuiGraphics(), pt);
                V3PowersRenderer.renderHud(ev.getGuiGraphics(), pt);
            }
        });
    }

    public static void onCutVfx(SolMagicNet.CutVfxPayload msg) {
        CutSpaceRenderer.addCast(msg);
    }

    public static void onCutHitFx(SolMagicNet.CutHitFxPayload msg) {
        CutSpaceRenderer.spawnHitParticles(msg);
    }

    public static void onCutStop(SolMagicNet.CutStopPayload msg) {
        CutSpaceRenderer.stopCast(msg.castId());
    }
}
