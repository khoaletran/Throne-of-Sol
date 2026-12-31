package sol.magic;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.*;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;
import sol.Sol;
import sol.SolItems;

/**
 * Client-side input & 3D prop renderer for the 13 Boss Gear weapons/relics and their 35 equipment props.
 * - 4 Magic Relics: LMB sends gear:lmb, RMB hold sends gear:rmb_start/rmb_release for Vespera/Ourion.
 * - 5 Lord Weapons + 4 Guardian Handhelds + 8 Planetary Katanas: [Z] (key.solrpg.weapon_skill).
 * - Orbiting auras & floating shoulder relics rendered in RenderLevelStageEvent.
 */
public final class BossGearClient {
    record ActiveFx(String model, String clip, Vec3 start, Vec3 end, float yaw, float scale, long born, int duration) {}

    private static final List<ActiveFx> FX = new ArrayList<>();
    private static ResourceKey<Level> lastDim;
    public static KeyMapping weaponSkillKey;
    private static boolean installed;
    private static boolean vDown;
    private static boolean katanaDown;
    private static boolean rmbDown;
    private static boolean lmbDown;
    private static long lastLmbSendTick;

    public static void registerKey(net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent e) {
        weaponSkillKey = new KeyMapping("key.solrpg.weapon_skill", GLFW.GLFW_KEY_Z, "key.categories.solrpg");
        e.register(weaponSkillKey);
    }

    public static void install() {
        if (installed) return;
        installed = true;
        NeoForge.EVENT_BUS.addListener(BossGearClient::onInteraction);
        NeoForge.EVENT_BUS.addListener(BossGearClient::onClientTick);
    }

    public static void accept(String payload) {
        if(payload.startsWith("my6hud|")){MythicHud.receive(payload.substring(7));return;}
        String[] parts = payload.split("\\|");
        if (parts.length < 11) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        try {
            String model = parts[0];
            String clip = parts[1];
            Vec3 start = new Vec3(Double.parseDouble(parts[2]), Double.parseDouble(parts[3]), Double.parseDouble(parts[4]));
            float yaw = Float.parseFloat(parts[5]);
            float scale = Float.parseFloat(parts[6]);
            int ticks = Math.max(1, Integer.parseInt(parts[7]));
            Vec3 end = new Vec3(Double.parseDouble(parts[8]), Double.parseDouble(parts[9]), Double.parseDouble(parts[10]));
            if(model.equals("my6action")){MythicFx.action(clip,start,end,(int)scale);return;}
            if(model.startsWith("k2/")){
                Arsenal.accept(model.substring(3),clip,start,end,ticks,(int)scale,mc.level.getGameTime());
                return;
            }
            if(model.equals("equipment/nereion_break"))
                FX.removeIf(old->old.model().equals("equipment/nereion_surf")&&old.clip().equals(clip));
            // Extend only the client tail. The hit times still belong to the server.
            if(model.equals("equipment/guardian_key_mace_v"))ticks=36;
            else if(model.equals("equipment/guardian_venom_bell_v"))ticks=40;
            else if(model.equals("equipment/guardian_storm_hammer_v"))ticks=38;
            else if(model.equals("equipment/guardian_tide_shield_v"))ticks=34;
            else if(model.equals("equipment/mercurios_disc_v"))ticks=38;
            else if(model.equals("equipment/kronar_chrono_scythe_v"))ticks=44;
            else if(model.equals("equipment/jovian_thunderfall"))ticks=50;
            else if(model.equals("equipment/ourion_ice_meteor"))ticks=44;
            else if(model.equals("equipment/vespera_reflected_beam")
                ||model.equals("equipment/jovian_quick_bolt")
                ||model.equals("equipment/ourion_frost_shard")
                ||model.equals("equipment/gaia_root_lash")
                ||model.equals("equipment/gaia_thorn_seed"))ticks=Math.max(ticks,22);
            boolean minor=model.equals("equipment/gaia_pollen")||model.equals("equipment/jovian_discharge");
            if(minor&&FX.size()>=48)return;
            if (FX.size() >= 64) FX.remove(0);
            FX.add(new ActiveFx(model, clip, start, end, yaw, scale, mc.level.getGameTime(), ticks));
        } catch (Throwable ignored) {}
    }

    public static void reset() {
        MythicHud.reset();
        Arsenal.reset();
        RelicV2.reset();
        FX.clear();
        lastDim = null;
        vDown = false;
        katanaDown = false;
        rmbDown = false;
        lmbDown = false;
        lastLmbSendTick = 0L;
    }

    private static boolean isWeaponSkillKeyDown(long win) {
        if (weaponSkillKey != null) return weaponSkillKey.isDown();
        return GLFW.glfwGetKey(win, GLFW.GLFW_KEY_Z) == GLFW.GLFW_PRESS;
    }

    private static void onInteraction(InputEvent.InteractionKeyMappingTriggered ev) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null) return;
        if (ev.isAttack() && SolItems.isMagicRelic(mc.player.getMainHandItem())) {
            ev.setCanceled(true);
            ev.setSwingHand(false);
        }
    }

    private static void onClientTick(ClientTickEvent.Post ev) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) { reset(); return; }
        if (mc.level.dimension() != lastDim) {
            Arsenal.reset();
            RelicV2.reset();
            FX.clear();
            lastDim = mc.level.dimension();
        }
        Arsenal.tick(mc);
        long now = mc.level.getGameTime();
        FX.removeIf(fx -> now - fx.born() > fx.duration() || now - fx.born() < 0);
        if (mc.screen != null || !mc.isWindowActive() || mc.isPaused()) {
            if (vDown) { PacketDistributor.sendToServer(new Sol.Train("gear:v_release")); vDown = false; }
            katanaDown = false;
            lmbDown = false;
            if (rmbDown) { PacketDistributor.sendToServer(new Sol.Train("gear:rmb_release")); rmbDown = false; }
            RelicV2.reset();
            return;
        }

        if (mc.getWindow() == null) return;
        long win = mc.getWindow().getWindow();
        if (win == 0L) return;
        ItemStack main = mc.player.getMainHandItem();
        ItemStack off = mc.player.getOffhandItem();
        boolean hasBossGear = SolItems.bossGearId(main) != null || SolItems.bossGearId(off) != null;

        // Poll LMB directly so Magic Relics cast properly in both Mining Mode and Epic Fight Battle Mode.
        boolean curLmb = SolItems.isMagicRelic(main) && GLFW.glfwGetMouseButton(win, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        if (curLmb && (!lmbDown || now - lastLmbSendTick >= 6L || now < lastLmbSendTick)) {
            PacketDistributor.sendToServer(new Sol.Train("gear:lmb"));
            lastLmbSendTick = now;
        }
        lmbDown = curLmb;

        boolean curV = hasBossGear && isWeaponSkillKeyDown(win);
        if (curV && !vDown) PacketDistributor.sendToServer(new Sol.Train("gear:v_press"));
        else if (!curV && vDown) PacketDistributor.sendToServer(new Sol.Train("gear:v_release"));
        vDown = curV;

        boolean hasKatana = SolItems.planetaryKatanaSlug(main) != null;
        boolean curK = hasKatana && isWeaponSkillKeyDown(win);
        if (curK && !katanaDown) PacketDistributor.sendToServer(new Sol.Train("katana:skill"));
        katanaDown = curK;

        String mainId = SolItems.bossGearId(main);
        boolean holdRelic = "ourion_star_grimoire".equals(mainId);
        boolean curRmb = holdRelic && GLFW.glfwGetMouseButton(win, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;
        if (curRmb && !rmbDown) PacketDistributor.sendToServer(new Sol.Train("gear:rmb_start"));
        else if (!curRmb && rmbDown) PacketDistributor.sendToServer(new Sol.Train("gear:rmb_release"));
        rmbDown = curRmb;
        RelicV2.charge(curV&&!holdRelic?(mainId!=null?mainId:SolItems.bossGearId(off)):curRmb?mainId:null,now);
    }

    public static void renderWorld(PoseStack ps, Vec3 cam, float pt) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;
        MultiBufferSource.BufferSource buf = mc.renderBuffers().bufferSource();
        long now = mc.level.getGameTime();
        int fullLight = LightTexture.FULL_BRIGHT;

        ps.pushPose();
        ps.translate(-cam.x,-cam.y,-cam.z);
        try {

            SolBlockModel.playerPass(()->{
                // Use the same isolated Iris batch for world effects as the other spell passes.
                var world=SolBlockModel.spellBuffers();
                try{
                    Arsenal.draw(ps,world,now,pt);
                    for(var fx:FX)Arsenal.effect(ps,world,fx,now-fx.born()+pt);
                }finally{
                    if(world!=buf)world.endBatch();
                }
                for(var who:mc.level.players()){
                    if(who.isInvisible()||who.distanceToSqr(cam)>32*32)continue;
                    String item=SolItems.bossGearId(who.getMainHandItem());
                    if(item==null)item=SolItems.bossGearId(who.getOffhandItem());
                    if(item!=null)RelicV2.held(ps,buf,who,item,pt,now);
                }
            });
        }finally{ps.popPose();}

        // 2. Render orbiting auras & floating shoulder relics for players holding Boss Gear
        for (Player p : mc.level.players()) {
            if (p.isInvisible() || p.distanceToSqr(cam) > 48 * 48) continue;
            String id = SolItems.bossGearId(p.getMainHandItem());
            if (id == null) continue;
            boolean isSelfFirst = p == mc.player && mc.options.getCameraType().isFirstPerson();
            double px = p.xo + (p.getX() - p.xo) * pt - cam.x;
            double py = p.yo + (p.getY() - p.yo) * pt - cam.y;
            double pz = p.zo + (p.getZ() - p.zo) * pt - cam.z;
            float age = (p.tickCount + pt);
            float yaw = -net.minecraft.util.Mth.rotLerp(pt,p.yBodyRotO,p.yBodyRot);
            float sign=p.getMainArm()==net.minecraft.world.entity.HumanoidArm.RIGHT?1:-1;
            float crouch=p.isCrouching()?.23f:0;

            if(p.swinging&&p.swingingArm==net.minecraft.world.InteractionHand.MAIN_HAND&&p.distanceToSqr(cam)<24*24){
                String attack=switch(id){
                    case "sol_eclipse_blade" -> "normal_solar_slash";
                    case "ares_warbanner_spear" -> "normal_thrust_sweep";
                    case "mercurios_disc" -> "normal_arc";
                    case "nereion_abyss_trident" -> "normal_tide";
                    case "kronar_chrono_scythe" -> "normal_wide_cut";
                    default -> null;
                };
                if(attack!=null){
                    float swing=p.getAttackAnim(pt);
                    String name="equipment/"+id+"_normal";
                    var mesh=SolBlockModel.get(name);
                    if(mesh!=null&&mesh.clips!=null&&mesh.clips.containsKey(attack)){
                        ps.pushPose();
                        ps.translate(px,py+(isSelfFirst?.8:1.04)-crouch,pz);
                        ps.mulPose(Axis.YP.rotationDegrees(-net.minecraft.util.Mth.rotLerp(pt,p.yHeadRotO,p.yHeadRot)));
                        ps.mulPose(Axis.XP.rotationDegrees(p.getViewXRot(pt)));
                        ps.translate(-.24*sign,0,.53);
                        SolBlockModel.renderClip(name,ps,buf,1.18f,0,0,-17*sign,
                            (float)Math.sin(Math.PI*swing)*(isSelfFirst?.4f:.9f),fullLight,true,attack,swing*mesh.clips.get(attack).ticks);
                        ps.popPose();
                    }
                }
            }

            // Orbiting aura prop
            String auraModel = auraModelFor(id);
            if (id.equals("vespera_mirror_grimoire")) {
                // Vespera: 2 floating mirrors on both shoulders, no handheld model.
                for (int side : new int[]{-1, 1}) {
                    ps.pushPose();
                    if (isSelfFirst) {
                        ps.translate(px, py + 1.15 - crouch, pz);
                        ps.mulPose(Axis.YP.rotationDegrees(-net.minecraft.util.Mth.rotLerp(pt, p.yHeadRotO, p.yHeadRot)));
                        ps.translate(0.88 * side, -0.04 + 0.03 * Math.sin(age * 0.095 + side), 0.35);
                        ps.mulPose(Axis.YP.rotationDegrees(side * 16f));
                        SolBlockModel.renderClip("equipment/vespera_mirror_aura", ps, buf, 0.48f, 0, 0, 0, 0.68f, fullLight, true, "orbit", age);
                    } else {
                        ps.translate(px, py + 1.38 - crouch, pz);
                        ps.mulPose(Axis.YP.rotationDegrees(yaw));
                        ps.translate(0.68 * side, 0.045 * Math.sin(age * 0.095 + side * 1.4), -0.22);
                        ps.mulPose(Axis.YP.rotationDegrees(side * 16f));
                        SolBlockModel.renderClip("equipment/vespera_mirror_aura", ps, buf, 0.86f, 0, 0, 0, 0.90f, fullLight, true, "orbit", age);
                    }
                    ps.popPose();
                }
            } else if (id.equals("ourion_star_grimoire") && !isSelfFirst) {
                // Ourion: floating star orb hovering above the holding hand instead of the shoulder.
                ps.pushPose();
                ps.translate(px, py + 1.08 - crouch, pz);
                ps.mulPose(Axis.YP.rotationDegrees(yaw));
                ps.translate(0.42 * sign, 0.04 * Math.sin(age * 0.11), 0.44);
                SolBlockModel.renderClip("equipment/ourion_ice_star_aura", ps, buf, 0.58f, 0, 0, 0, 0.90f, fullLight, true, "orbit", age);
                ps.popPose();
            } else if (auraModel != null && !isSelfFirst) {
                ps.pushPose();
                boolean solar=id.equals("sol_eclipse_blade");
                boolean tide=id.equals("nereion_abyss_trident");
                ps.translate(px,py+(tide?.17:solar?1.18:1.39)-crouch,pz);
                ps.mulPose(Axis.YP.rotationDegrees(yaw));
                ps.translate(tide?0:(solar?.74:.63)*sign,.037*Math.sin(age*.092),-.36);
                String clip=switch(id){
                    case "vespera_mirror_grimoire","ourion_star_grimoire" -> "orbit";
                    case "gaia_root_grimoire" -> "curl";
                    default -> "orbit_loop";
                };
                SolBlockModel.renderClip(auraModel,ps,buf,solar?.51f:tide?1.46f:.84f,0,0,0,.84f,fullLight,true,clip,age);
                ps.popPose();
            }
        }
    }

    private static String auraModelFor(String id) {
        return switch (id) {
            case "mercurios_disc" -> "equipment/mercurios_disc_aura";
            case "ares_warbanner_spear" -> "equipment/ares_warbanner_spear_aura";
            case "kronar_chrono_scythe" -> "equipment/kronar_chrono_scythe_aura";
            case "nereion_abyss_trident" -> "equipment/nereion_abyss_trident_aura";
            case "sol_eclipse_blade" -> "equipment/sol_eclipse_blade_aura";
            case "vespera_mirror_grimoire" -> "equipment/vespera_mirror_aura";
            case "ourion_star_grimoire" -> "equipment/ourion_ice_star_aura";
            case "gaia_root_grimoire" -> "equipment/gaia_resin_root_aura";
            default -> null;
        };
    }
}
