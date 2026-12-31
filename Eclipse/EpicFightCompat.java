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

    private record DodgePayment(int tick,float cost){}
    private static final java.util.Map<ServerPlayer,DodgePayment> payments=new java.util.WeakHashMap<>();
    private static final java.util.Map<ServerPlayer,Integer> committed=new java.util.WeakHashMap<>();
    private static final java.util.Map<ServerPlayer,Integer> guardConsumeTick=new java.util.WeakHashMap<>();
    static void clearState(){
        payments.clear();
        committed.clear();
        guardConsumeTick.clear();
    }
    static void installServer() {
        EpicFightEventHooks.Player.CAST_SKILL.registerContextAwareEvent((ev,ctx)->{
            var patch=ev.getPlayerPatch();
            if(!(patch.getOriginal() instanceof ServerPlayer p)||!ev.isExecutable()||
               p.tickCount-SoulFight.engaged.getOrDefault(p,-100)>1||p.isCreative())return;
            var container=ev.getSkillContainer();
            var slot=container.getSlot();
            boolean swing=slot==yesman.epicfight.skill.SkillSlots.COMBO_ATTACKS;
            if(!swing&&slot!=yesman.epicfight.skill.SkillSlots.DODGE)return;
            if(p.tickCount<committed.getOrDefault(p,0)){ev.setSkillExecutable(false);return;}
            if(!swing)return;
            int lock=switch(Armory116.kind(p,"")){
                case HEAVY -> 6;
                case LONG,SPEAR -> 5;
                case LIGHT,FIST -> 2;
                default -> 4;
            };
            if(container.getSkill().getResourceType()!=yesman.epicfight.skill.Skill.Resource.STAMINA){
                float cost=.5f+lock*.5f;
                if(patch.getStamina()<cost){ev.setSkillExecutable(false);return;}
                patch.setStamina(patch.getStamina()-cost);
                patch.setStaminaRegenAwaitTicks(Math.max(12,patch.getStaminaRegenAwaitTicks()));
            }
            committed.put(p,p.tickCount+lock);
        },-100);
        EpicFightEventHooks.Player.CONSUME_SKILL.registerContextAwareEvent((ev,ctx)->{
            if(ev.getResourceType()==yesman.epicfight.skill.Skill.Resource.STAMINA&&
               ev.getEntityPatch().getOriginal() instanceof ServerPlayer p){
                if(ev.getSkill() instanceof yesman.epicfight.skill.dodge.DodgeSkill){
                    payments.put(p,new DodgePayment(p.tickCount,Math.max(0,ev.getAmount())));
                }else if(ev.getSkill() instanceof yesman.epicfight.skill.guard.GuardSkill){
                    guardConsumeTick.put(p,p.tickCount);
                    float mul=sol.magic.SupernaturalPowersServer.spiritGuardStaminaMul(p);
                    if(mul<1.0f)ev.setAmount(ev.getAmount()*mul);
                }
            }
        },-100);
        EpicFightEventHooks.Entity.APPLY_STUN.registerEvent(ev -> {
            if (ev.getEntityPatch().getOriginal() instanceof ServerPlayer p && sol.magic.BeastPowersServer.isTransformed(p, "sol_nemea"))
                ev.setStunTime(0);
        });
        EpicFightEventHooks.Entity.ON_DODGE.registerEvent(ev -> {
            reward(ev.getEntityPatch(), false);
            if (ev.getEntityPatch().getOriginal() instanceof ServerPlayer p) {
                BossGear.onDodge(p);
                var paid=payments.get(p);
                boolean precise=paid!=null&&p.tickCount-paid.tick()>=0&&p.tickCount-paid.tick()<3;
                if(SoulFight.defense(p,ev.getDamageSource().getEntity(),true,precise)&&precise){
                    payments.remove(p);
                    var patch=EpicFightCapabilities.getEntityPatch(p,PlayerPatch.class);
                    if(patch!=null)patch.setStamina(Math.min(patch.getMaxStamina(),patch.getStamina()+.2f*paid.cost()));
                }
                if (Sol.ready(p)) {
                    int r = Sol.score(p, "race").get();
                    if (r == 2 && Math.clamp(Sol.score(p, Sol.keys[Sol.lineageIdx(r)]).get(), 1, 3) == 3) {
                        int lastCd = Sol.t3Cd.getOrDefault(p.getUUID(), -9999);
                        if (p.tickCount - lastCd >= 300) {
                            Sol.t3Cd.put(p.getUUID(), p.tickCount);
                            Sol.t3BuffUntil.put(p.getUUID(), p.tickCount + 100);
                            p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 80, 1));
                            p.displayClientMessage(Component.translatable("solrpg.chat.proc.tailwind"), true);
                        }
                    }
                }
            }
        });
        EpicFightEventHooks.Entity.TAKE_DAMAGE_INCOME.registerContextAwareEvent((ev, c) -> {
            if (ev.getEntityPatch().getOriginal() instanceof ServerPlayer defender) {
                var attacker = ev.getDamageSource().getEntity();
                boolean isBoss = attacker instanceof net.minecraft.world.entity.Mob mob && BossCombat.custom(mob);
                if (ev.isParried()) {
                    SoulFight.defenseResult(defender, attacker, false, true);
                    sol.magic.SolMagicNet.emitGuardFx(defender, attacker, GuardFxRules.PARRY, isBoss);
                } else if (ev.getResult() == yesman.epicfight.api.utils.AttackResult.ResultType.BLOCKED) {
                    int defRes = SoulFight.defenseResult(defender, attacker, false, false);
                    boolean stamZero = ev.getEntityPatch() instanceof PlayerPatch<?> pp && pp.getStamina() <= 0.05f;
                    byte fxKind = (defRes == SoulFight.DEF_BREAK || stamZero) ? GuardFxRules.BREAK : GuardFxRules.BLOCK;
                    sol.magic.SolMagicNet.emitGuardFx(defender, attacker, fxKind, isBoss);
                } else {
                    Integer gt = guardConsumeTick.remove(defender);
                    if (gt != null && gt == defender.tickCount
                            && ev.getEntityPatch() instanceof PlayerPatch<?> pp && pp.getStamina() <= 0.05f
                            && !ev.getDamageSource().is(net.minecraft.tags.DamageTypeTags.BYPASSES_SHIELD)) {
                        sol.magic.SolMagicNet.emitGuardFx(defender, attacker, GuardFxRules.BREAK, isBoss);
                    }
                }
            }
            if (ev.isParried()) {
                reward(ev.getEntityPatch(), true);
                if (ev.getEntityPatch().getOriginal() instanceof ServerPlayer p) {
                    BossGear.onParry(p);
                    if (Sol.ready(p)) {
                        int r = Sol.score(p, "race").get();
                        if (r == 3 && Math.clamp(Sol.score(p, Sol.keys[Sol.lineageIdx(r)]).get(), 1, 3) == 3) {
                            int lastCd = Sol.t3Cd.getOrDefault(p.getUUID(), -9999);
                            if (p.tickCount - lastCd >= 240) {
                                Sol.t3Cd.put(p.getUUID(), p.tickCount);
                                Sol.t3BuffUntil.put(p.getUUID(), p.tickCount + 100);
                                p.heal(2.0f);
                                p.displayClientMessage(Component.translatable("solrpg.chat.proc.foundry"), true);
                            }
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
        if (parry) {
            sol.magic.SupernaturalPowersServer.triggerSpiritParryCounter(p);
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

    static void playWeaponAnimation(ServerPlayer p, String key) {
        try {
            var patch = EpicFightCapabilities.getEntityPatch(p, PlayerPatch.class);
            if (patch == null || !patch.isEpicFightMode()) return;
            yesman.epicfight.api.animation.AnimationManager.AnimationAccessor<? extends yesman.epicfight.api.animation.types.StaticAnimation> anim = switch (key) {
                case "relic_lmb" -> yesman.epicfight.gameasset.Animations.BIPED_MOB_THROW;
                case "relic_rmb", "guardian_venom_bell" -> yesman.epicfight.gameasset.Animations.EVOKER_CAST_SPELL;
                case "katana_venus" -> yesman.epicfight.gameasset.Animations.UCHIGATANA_AUTO2;
                case "katana_mars" -> yesman.epicfight.gameasset.Animations.UCHIGATANA_AIR_SLASH;
                case "katana_jupiter" -> yesman.epicfight.gameasset.Animations.BATTOJUTSU;
                case "katana_saturn" -> yesman.epicfight.gameasset.Animations.SWEEPING_EDGE;
                case "katana_uranus" -> yesman.epicfight.gameasset.Animations.UCHIGATANA_SHEATHING_DASH;
                case "katana_neptune" -> yesman.epicfight.gameasset.Animations.STEEL_WHIRLWIND;
                case "katana_earth" -> yesman.epicfight.gameasset.Animations.UCHIGATANA_AUTO3;
                case "mercurios_disc" -> yesman.epicfight.gameasset.Animations.BIPED_JAVELIN_THROW;
                case "ares_warbanner_spear" -> yesman.epicfight.gameasset.Animations.SPEAR_TWOHAND_AIR_SLASH;
                case "kronar_chrono_scythe" -> yesman.epicfight.gameasset.Animations.GREATSWORD_AUTO1;
                case "nereion_abyss_trident" -> yesman.epicfight.gameasset.Animations.SPEAR_DASH;
                case "sol_eclipse_blade" -> yesman.epicfight.gameasset.Animations.METEOR_SLAM;
                case "guardian_key_mace" -> yesman.epicfight.gameasset.Animations.AXE_AUTO1;
                case "guardian_storm_hammer" -> yesman.epicfight.gameasset.Animations.GREATSWORD_AIR_SLASH;
                case "guardian_tide_shield" -> yesman.epicfight.gameasset.Animations.BIPED_HIT_SHIELD;
                default -> null;
            };
            if (anim != null) patch.playAnimationSynchronized(anim, key.endsWith("_lmb") ? 0.04f : 0.06f);
        } catch (Throwable ignored) {}
    }

    static float[] playerStamina(Player p) {
        var patch = EpicFightCapabilities.getEntityPatch(p, PlayerPatch.class);
        if (patch == null) return new float[]{0f, 0f};
        return new float[]{patch.getStamina(), patch.getMaxStamina()};
    }

    static float[] drainStamina(ServerPlayer p, float amount, int minAwaitTicks) {
        var patch = EpicFightCapabilities.getEntityPatch(p, PlayerPatch.class);
        if (patch == null) return null;
        float cur = patch.getStamina();
        float max = patch.getMaxStamina();
        if (amount > 0f) {
            cur = Math.max(0f, cur - amount);
            patch.setStamina(cur);
        }
        if (minAwaitTicks > 0) {
            patch.setStaminaRegenAwaitTicks(Math.max(patch.getStaminaRegenAwaitTicks(), minAwaitTicks));
        }
        return new float[]{cur, max};
    }
}
