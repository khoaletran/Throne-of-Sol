package sol;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.neoforged.fml.ModList;
import yesman.epicfight.api.event.EpicFightEventHooks;
import yesman.epicfight.registry.entries.EpicFightAttributes;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;
import yesman.epicfight.world.capabilities.entitypatch.LivingEntityPatch;
import yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch;

/**
 * Optional server/common bridge to Epic Fight.
 * Client-only hooks live in EpicFightClientCompat.
 * NEVER load this class unless ModList.get().isLoaded("epicfight").
 */
final class EpicFightCompat {
    static boolean isEpicFightMode(ServerPlayer p) {
        if (!ModList.get().isLoaded("epicfight")) return true;
        var patch = EpicFightCapabilities.getEntityPatch(p, PlayerPatch.class);
        return patch != null && patch.isEpicFightMode();
    }

    static void installServer() {
        EpicFightEventHooks.Entity.APPLY_STUN.registerEvent(ev -> {
            if (ev.getEntityPatch().getOriginal() instanceof ServerPlayer p && sol.magic.BeastPowersServer.isTransformed(p, "sol_nemea"))
                ev.setStunTime(0);
        });
        EpicFightEventHooks.Entity.ON_DODGE.registerEvent(ev -> {
            reward(ev.getEntityPatch(), false);
            if (ev.getEntityPatch().getOriginal() instanceof ServerPlayer p && Sol.ready(p)) {
                int r = Sol.score(p, "race").get();
                if (r == 2 && Math.clamp(Sol.score(p, Sol.keys[Sol.lineageIdx(r)]).get(), 1, 3) == 3) {
                    int lastCd = Sol.t3Cd.getOrDefault(p.getUUID(), -9999);
                    if (p.tickCount - lastCd >= 300) {
                        Sol.t3Cd.put(p.getUUID(), p.tickCount);
                        Sol.t3BuffUntil.put(p.getUUID(), p.tickCount + 100);
                        p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 80, 1));
                        p.displayClientMessage(Component.literal("§b✦ Thuận Phong kích hoạt!"), true);
                    }
                }
            }
        });
        EpicFightEventHooks.Entity.TAKE_DAMAGE_INCOME.registerContextAwareEvent((ev, c) -> {
            if (ev.isParried()) {
                reward(ev.getEntityPatch(), true);
                if (ev.getEntityPatch().getOriginal() instanceof ServerPlayer p && Sol.ready(p)) {
                    int r = Sol.score(p, "race").get();
                    if (r == 3 && Math.clamp(Sol.score(p, Sol.keys[Sol.lineageIdx(r)]).get(), 1, 3) == 3) {
                        int lastCd = Sol.t3Cd.getOrDefault(p.getUUID(), -9999);
                        if (p.tickCount - lastCd >= 240) {
                            Sol.t3Cd.put(p.getUUID(), p.tickCount);
                            Sol.t3BuffUntil.put(p.getUUID(), p.tickCount + 100);
                            p.heal(2.0f);
                            p.displayClientMessage(Component.literal("§e✦ Bền Bỉ Phường Đúc kích hoạt!"), true);
                        }
                    }
                }
            }
        }, -1);
    }

    static void reward(LivingEntityPatch<?> patch, boolean parry) {
        if (!(patch.getOriginal() instanceof ServerPlayer p) || !Sol.ready(p)) return;
        Sol.score(p, "combat").set(32);
        var cd = Sol.score(p, parry ? "rewardcd" : "dodgecd");
        if (cd.get() > 0) return;
        int n = Sol.score(p, parry ? "mend" : "breath").get(), mode = Sol.score(p, parry ? "swift" : "heart").get();
        if (n == 0 || mode == 0) return;
        String title;
        if (parry && mode == 1) { p.heal(n * .6f); title = "Hồi Mạch"; }
        else if (parry) { Sol.score(p, "counter").set(20); title = "Phản Kích • 5s"; }
        else if (mode == 1 && patch instanceof PlayerPatch<?> pp) {
            pp.setStamina(Math.min(pp.getMaxStamina(), pp.getStamina() + n));
            title = "Điều Tức";
        } else {
            Sol.cmd(p, "effect give @s speed " + (1 + n) + " 0 true");
            title = "Lướt Gió";
        }
        cd.set(12);
        p.displayClientMessage(Component.literal(title), true);
    }

    static void applyStaminaAttributes(ServerPlayer p, int endu) {
        var stamina = EpicFightAttributes.MAX_STAMINA;
        var regen = EpicFightAttributes.STAMINA_REGEN;
        Sol.mod(p, stamina, 25 - stamina.value().getDefaultValue() + endu);
        Sol.mod(p, regen, regen.value().getDefaultValue() * (.15 + .02 * endu));
    }

    static void playCastAnimation(ServerPlayer p, String powerId, String slug, String castMode) {
        try {
            if ("TOGGLE".equals(castMode) || "CHANNEL".equals(castMode) || "DRAG".equals(castMode)) return;
            var patch = EpicFightCapabilities.getEntityPatch(p, PlayerPatch.class);
            if (patch == null || !patch.isEpicFightMode()) return;
            if ("sol_kiem_linh".equals(powerId)) {
                boolean great = SolItems.kiemHonGreat(p.getMainHandItem());
                var anim = slug.equals("buoc_theo_luoi")
                    ? (great ? switch (sol.magic.V3BodyNuclearSwordServer.comboBeat(p)) {
                        case 1 -> yesman.epicfight.gameasset.Animations.GREATSWORD_DASH;
                        case 2 -> yesman.epicfight.gameasset.Animations.GREATSWORD_AUTO1;
                        default -> yesman.epicfight.gameasset.Animations.GREATSWORD_AUTO2;
                    } : yesman.epicfight.gameasset.Animations.UCHIGATANA_DASH)
                    : slug.equals("kiem_do") ? (great ? yesman.epicfight.gameasset.Animations.GREATSWORD_AUTO2 : yesman.epicfight.gameasset.Animations.UCHIGATANA_SHEATHING_AUTO) : null;
                if (anim != null) patch.playAnimationSynchronized(anim, .08f);
                return;
            }
            var anim = switch (slug) {
                case "phi_kiem", "buoc_theo_luoi", "kiem_do", "tram_truc_tam", "kiem_tran",
                     "phan_tuyen", "luoi_ran", "luoi_gio", "xuyen_quang", "xe_moi", "vuot_nang" ->
                    yesman.epicfight.gameasset.Animations.BIPED_MOB_TACHI;
                case "hoa_quyen", "thach_quyen", "ap_dao", "vo_suon", "cu_dam_dia_chan", "doi_chan" ->
                    yesman.epicfight.gameasset.Animations.FIST_AUTO1;
                case "hoa_dan", "hoa_cau", "dien_cham", "manh_suong", "dan_hach", "xa_to",
                     "tia_som", "dau_gio", "ap_trong", "hat_gai" ->
                    yesman.epicfight.gameasset.Animations.BIPED_MOB_THROW;
                default -> null;
            };
            if (anim != null) patch.playAnimationSynchronized(anim, 0.08f);
        } catch (Throwable ignored) {}
    }

    static float[] playerStamina(Player p) {
        var patch = EpicFightCapabilities.getEntityPatch(p, PlayerPatch.class);
        if (patch == null) return new float[]{0f, 0f};
        return new float[]{patch.getStamina(), patch.getMaxStamina()};
    }
}
