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
    public static SolMagicRegistry.SkillSpec display(SolMagicRegistry.PowerSpec power,int slot){
        var p=Minecraft.getInstance().player;
        if(power.id().equals("sol_kiem_linh")){
            boolean great=p!=null&&sol.SolItems.kiemHonGreat(p.getMainHandItem());
            if(p!=null&&!sol.SolItems.kiemHonBlade(p.getMainHandItem())){
                for(int i=0;i<p.getInventory().getContainerSize();i++)if(sol.SolItems.kiemHonGreat(p.getInventory().getItem(i))){great=true;break;}
            }
            return SolMagicRegistry.swordVariant(power.skills().get(slot),great);
        }
        return SolMagicRegistry.variant(power.skills().get(slot),power.id().equals("sol_cu_the")&&p!=null&&
            p.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ENTITY_INTERACTION_RANGE).getModifier(V3BodyNuclearSwordServer.GIANT_REACH)!=null);
    }

    public static void install(IEventBus modBus) {
        SpellMotion.install();
        SolVfxEngine.install();
        CompanionRenderer.register(modBus);
        NeoForge.EVENT_BUS.addListener(BeastModel::render);
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.EntityJoinLevelEvent e)->MicroPixelFx.transition(e.getEntity(),true));
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent e)->MicroPixelFx.transition(e.getEntity(),false));
        modBus.addListener((RegisterKeyMappingsEvent e) -> {
            castKey = new KeyMapping("Thi triển kỹ năng", GLFW.GLFW_KEY_C, "Thái Dương");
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
