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
        return display(power,slot,Minecraft.getInstance().player);
    }
    public static SolMagicRegistry.SkillSpec display(SolMagicRegistry.PowerSpec power,int slot,net.minecraft.world.entity.Entity caster){
        SolMagicRegistry.SkillSpec s;
        boolean local=caster==null||caster==Minecraft.getInstance().player;
        boolean alt=false;
        if(power.id().equals("sol_kiem_linh")){
            boolean great=local
                ? (SolMagicClientState.icons&SkillIcons.GREAT)!=0
                : (caster instanceof net.minecraft.world.entity.LivingEntity le&&sol.SolItems.kiemHonGreat(le.getMainHandItem()));
            alt=great;
            s=SolMagicRegistry.swordVariant(power.skills().get(slot),great);
        }else{
            boolean giant=power.id().equals("sol_cu_the")&&(local
                ? (SolMagicClientState.icons&16)!=0
                : (caster instanceof net.minecraft.world.entity.LivingEntity le&&le.getScale()>1.5f));
            alt=giant;
            s=SolMagicRegistry.variant(power.skills().get(slot),giant);
        }
        String vKey=SolMagicRegistry.variantKey(power.id(),slot,alt);
        if(vKey!=null){
            String name=sol.SolText.tr("solrpg.skill.variant."+vKey+".name",s.name());
            String desc=sol.SolText.tr("solrpg.skill.variant."+vKey+".desc",s.mechanics());
            return new SolMagicRegistry.SkillSpec(s.id(),s.slug(),s.slot(),name,s.unlockLevel(),s.impactRange(),s.visualRange(),desc,desc,
                s.manaCost(),s.cooldownTicks(),s.status(),s.texturePrimary(),s.textureSecondary(),s.textureExtras(),
                s.icon(),s.castMode(),s.baseDamage(),s.chargeTicks());
        }
        String name=sol.SolText.tr("solrpg.skill."+s.id()+".name",s.name());
        String desc=sol.SolText.tr("solrpg.skill."+s.id()+".desc",s.mechanics());
        String rng=sol.SolText.tr("solrpg.skill."+s.id()+".range",s.impactRange());
        return new SolMagicRegistry.SkillSpec(s.id(),s.slug(),s.slot(),name,s.unlockLevel(),rng,s.visualRange(),desc,desc,
            s.manaCost(),s.cooldownTicks(),s.status(),s.texturePrimary(),s.textureSecondary(),s.textureExtras(),
            s.icon(),s.castMode(),s.baseDamage(),s.chargeTicks());
    }
    private static java.lang.ref.WeakReference<Object> lastLevel=new java.lang.ref.WeakReference<>(null);

    private static boolean masking,priorHide;
    private static void restoreHud(){
        if(masking)Minecraft.getInstance().options.hideGui=priorHide;
        masking=false;
    }
    public static void install(IEventBus modBus) {
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.HIGHEST,
            (net.neoforged.neoforge.client.event.RenderFrameEvent.Pre e)->{
                restoreHud();
                if(!AwakenFilm.playing())return;
                var o=Minecraft.getInstance().options;
                priorHide=o.hideGui;
                masking=true;
                o.hideGui=true;
            });
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.LOWEST,
            (net.neoforged.neoforge.client.event.RenderFrameEvent.Post e)->restoreHud());
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.client.event.RenderNameTagEvent e)->{
            if(AwakenFilm.playing())e.setCanRender(net.neoforged.neoforge.common.util.TriState.FALSE);
        });
        BossRenderer.registerRenderers(modBus);
        BossRenderer.install();
        BossGearClient.install();
        SpellMotion.install();
        sol.MythicPreview.install();
        SolVfxEngine.install();
        CompanionRenderer.register(modBus);
        NeoForge.EVENT_BUS.addListener(BeastModel::render);
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.EntityJoinLevelEvent e)->MicroPixelFx.transition(e.getEntity(),true));
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent e)->MicroPixelFx.transition(e.getEntity(),false));
        modBus.addListener((RegisterKeyMappingsEvent e) -> {
            castKey = new KeyMapping("key.solrpg.cast", GLFW.GLFW_KEY_C, "key.categories.solrpg");
            e.register(castKey);
            SolSkillWheel.registerKey(e);
            BossGearClient.registerKey(e);
        });
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickItem e)->{
            var mc=Minecraft.getInstance();
            if(e.getEntity()==mc.player&&e.getItemStack().is(sol.SolItems.SOL_REWARD_CHEST.get()))
                MythicFilm.pick(e.getHand());
        });
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.client.event.RenderHandEvent e)->{
            if(Minecraft.getInstance().screen instanceof sol.CaseSpinScreen screen&&screen.flying())e.setCanceled(true);
        });
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post ev) -> {
            Minecraft mc = Minecraft.getInstance();
            SpellMotion.tick(mc);
            LowHealthHud.tick(mc);
            BeastModel.tick(mc);
            if (mc.player == null) {
                lastLevel = new java.lang.ref.WeakReference<>(null);
                ChargeFx.reset();
                CutSpaceRenderer.reset();
                SolMagicClientState.reset();
                NaturalPowersRenderer.reset();
                GravityRenderer.reset();
                AwakenClientFx.reset();
                FateRerollClientFx.reset();
                V3PowersRenderer.reset();
                SolVfxEngine.reset();
                BossGearClient.reset();
                GuardFxClient.reset();
                MythicFilm.reset();
                BeastModel.reset();
                SpiritAnimState.reset();
                SolSkillWheel.reset();
                sol.EclipseHud.reset();
                return;
            }
            if (mc.level != lastLevel.get()) {
                lastLevel = new java.lang.ref.WeakReference<>(mc.level);
                ChargeFx.reset();
                CutSpaceRenderer.reset();
                NaturalPowersRenderer.reset();
                GravityRenderer.reset();
                V3PowersRenderer.reset();
                SolVfxEngine.reset();
                GuardFxClient.reset();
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
            GuardFxClient.clientTick();
        });
        NeoForge.EVENT_BUS.addListener((RenderLevelStageEvent ev) -> {
            if (ev.getStage() == (SolBlockModel.shaders()?RenderLevelStageEvent.Stage.AFTER_ENTITIES:RenderLevelStageEvent.Stage.AFTER_PARTICLES)) {
                float pt = ev.getPartialTick().getGameTimeDeltaPartialTick(false);
                if(SolBlockModel.shadowPass())return;
                MicroPixelFx.frame();
                Ultra.begin(ev.getFrustum());
                SolBlockModel.playerPass(()->{
                    if(Boolean.getBoolean("sol.ultra.capture"))UltraCapture.frame(ev.getPoseStack(),ev.getCamera().getPosition());
                    SolLayers.render(ev.getPoseStack(),ev.getCamera().getPosition(),pt);
                    ChargeFx.render(ev.getPoseStack(),ev.getCamera().getPosition(),pt);
                });
                BossRenderer.render(ev.getPoseStack(),ev.getCamera().getPosition(),pt);
                PuzzleVfxRenderer.render(ev.getPoseStack(),ev.getCamera().getPosition(),pt);
                SolBlockModel.playerPass(()->{
                    SpellMotion.render(ev.getPoseStack(),ev.getCamera().getPosition(),pt);
                    CutSpaceRenderer.render(ev.getPoseStack(), ev.getCamera().getPosition(), pt);
                    GravityRenderer.render(ev.getPoseStack(), ev.getCamera().getPosition(), pt);
                    NaturalPowersRenderer.render(ev.getPoseStack(), ev.getCamera().getPosition(), pt);
                    AwakenClientFx.renderWorld(ev.getPoseStack(), ev.getCamera().getPosition(), pt);
                    FateRerollClientFx.renderWorld(ev.getPoseStack(), ev.getCamera().getPosition(), pt);
                    V3PowersRenderer.render(ev.getPoseStack(), ev.getCamera().getPosition(), pt);
                    GuardFxClient.renderWorld(ev.getPoseStack(), ev.getCamera().getPosition(), pt);
                });
                SolVfxEngine.render(ev.getPoseStack(), ev.getCamera().getPosition(), pt);
                BossGearClient.renderWorld(ev.getPoseStack(), ev.getCamera().getPosition(), pt);
                if(Boolean.getBoolean("sol.ultra.capture"))UltraCapture.metrics();
            }
        });
        // Draw the world tint before all GUI layers, including third-party overlays.
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.HIGHEST,(net.neoforged.neoforge.client.event.RenderGuiEvent.Pre ev) -> {
            if (sol.NpcScreen.reading()) { ev.setCanceled(true); return; }
            var g=ev.getGuiGraphics();
            float pt=ev.getPartialTick().getGameTimeDeltaPartialTick(false);
            // Quest toasts, hotbar and waypoints otherwise cross the film title.
            if(AwakenFilm.playing()){
                AwakenClientFx.renderBorder(g,pt);
                AwakenClientFx.renderHud(g,pt);
                g.flush();
                ev.setCanceled(true);
                return;
            }
            if(Minecraft.getInstance().screen instanceof sol.CaseSpinScreen){ev.setCanceled(true);return;}
            LowHealthHud.draw(g,pt);
            CutSpaceRenderer.tint(g,pt);
            g.pose().pushPose();
            g.pose().translate(0,0,-150);
            SpellMotion.screen(g,pt);
            g.pose().popPose();
            g.flush();
        });
        NeoForge.EVENT_BUS.addListener((RenderGuiLayerEvent.Post ev) -> {
            if (sol.NpcScreen.reading()) return;
            if (ev.getName().equals(VanillaGuiLayers.HOTBAR)) {
                float pt = ev.getPartialTick().getGameTimeDeltaPartialTick(false);
                MythicHud.draw(ev.getGuiGraphics(),pt);
                ChargeFx.hud(ev.getGuiGraphics());
                VictoryHud.draw(ev.getGuiGraphics());
                PuzzleVfxRenderer.renderLensOverlay(ev.getGuiGraphics(), pt);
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

    public static void onChargeCancel(SolMagicNet.MagicChargeCancelPayload msg) {
        ChargeFx.stop(msg);
    }

    public static void onGuardFx(SolMagicNet.GuardFxPayload msg) {
        GuardFxClient.accept(msg);
    }
}
