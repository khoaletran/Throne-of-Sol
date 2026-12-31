package sol;

import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import static sol.Conquest.persistent;

/**
 * Signature status & stack effects for all 20 campaign bosses (8 Guardians,
 * 3 Seal Keepers, 9 Planetary Kings), plus a 4-second hard-CC immunity cooldown,
 * Wound healing reduction, Sunder armor break, and flat boss armor-pierce floor.
 */
final class BossSpecialEffects {
    private static final long CC_IMMUNITY_TICKS = 80L; // 4 seconds
    private static final long STACK_DECAY_TICKS = 160L; // 8 seconds

    private BossSpecialEffects() {}

    static int nextStack(int prevStacks, long lastStackTick, long now, long decayTicks, int threshold) {
        int base = (now - lastStackTick > decayTicks) ? 0 : prevStacks;
        return Math.min(threshold, base + 1);
    }

    static boolean canApplyHardCc(long now, long immuneUntil) {
        return now >= immuneUntil;
    }

    static float woundHealAmount(float amount, long now, long woundUntil, float woundPenalty) {
        if (now < woundUntil && amount > 0f) {
            return amount * Math.max(0f, 1.0f - woundPenalty);
        }
        return amount;
    }

    static float nextWoundPenalty(float prevPenalty, long prevUntil, long now, float newPenalty) {
        return now >= prevUntil ? newPenalty : Math.max(prevPenalty, newPenalty);
    }

    private static void applyWound(ServerPlayer p, long now, int durationTicks, float penalty) {
        var d = persistent(p);
        long prevUntil = d.getLong("solBossWoundUntil");
        float prevPct = d.getFloat("solBossWoundPct");
        d.putFloat("solBossWoundPct", nextWoundPenalty(prevPct, prevUntil, now, penalty));
        long until = now + durationTicks;
        if (until > prevUntil) {
            d.putLong("solBossWoundUntil", until);
        }
    }

    private static void applySunder(ServerPlayer p, long now, int durationTicks) {
        var d = persistent(p);
        long until = now + durationTicks;
        if (until > d.getLong("solBossSunderUntil")) {
            d.putLong("solBossSunderUntil", until);
        }
    }

    private static int addStack(ServerPlayer p, String key, long now, int threshold) {
        var d = persistent(p);
        int prev = d.getInt("solBossStk_" + key);
        long last = d.getLong("solBossStkAt_" + key);
        int cur = nextStack(prev, last, now, STACK_DECAY_TICKS, threshold);
        d.putLong("solBossStkAt_" + key, now);
        if (cur >= threshold) {
            d.putInt("solBossStk_" + key, 0);
        } else {
            d.putInt("solBossStk_" + key, cur);
        }
        return cur;
    }

    private static boolean applyHardCc(ServerPlayer p, ServerLevel l, String tagKey, int durationTicks, long now, String label) {
        var d = persistent(p);
        if (!canApplyHardCc(now, d.getLong("solBossCcImmUntil"))) return false;
        d.putLong(tagKey, now + durationTicks);
        d.putLong("solBossCcImmUntil", now + durationTicks + CC_IMMUNITY_TICKS);
        p.displayClientMessage(Component.literal(label), true);
        return true;
    }

    private static void pullToward(ServerPlayer p, Mob m, double strength) {
        var v = m.position().subtract(p.position()).multiply(1, 0, 1);
        if (v.lengthSqr() > 0.01) {
            v = v.normalize().scale(strength);
            p.push(v.x, 0.10, v.z);
            p.hurtMarked = true;
        }
    }

    static void applyOnHit(ServerLevel l, Mob m, String bossId, BossArt.Move move, int phase, ServerPlayer p) {
        long now = l.getGameTime();
        int hit = move.hit();
        switch (bossId) {
            // 1. Sao Thủy
            case "mercury_door_keeper" -> {
                p.igniteForSeconds(3);
                if (hit >= 30) p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 0));
            }
            case "mercurios" -> {
                p.igniteForSeconds(4);
                applySunder(p, now, 80);
                if (addStack(p, "bell", now, 2) >= 2) {
                    p.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 30, 0));
                    var away = p.position().subtract(m.position()).multiply(1, 0, 1).normalize().scale(0.85);
                    p.push(away.x, 0.25, away.z);
                    p.hurtMarked = true;
                    l.playSound(null, p.blockPosition(), SoundEvents.BELL_BLOCK, SoundSource.HOSTILE, 0.9f, 0.85f);
                }
            }
            // 2. Sao Kim
            case "venus_breath_counter" -> {
                p.addEffect(new MobEffectInstance(MobEffects.POISON, 80, 1));
                applyWound(p, now, 60, 0.50f);
            }
            case "vespera" -> {
                p.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 1));
                applyWound(p, now, 100, 0.50f);
                if (addStack(p, "amber", now, 3) >= 3) {
                    if (applyHardCc(p, l, "solBossRootUntil", 30, now, "§6✦ Hóa Cứng Hổ Phách!")) {
                        applySunder(p, now, 60);
                        l.sendParticles(ParticleTypes.WAX_ON, p.getX(), p.getY() + 1, p.getZ(), 18, 0.4, 0.6, 0.4, 0.04);
                    }
                }
            }
            // 3. Sao Hỏa
            case "mars_war_boar" -> {
                p.addEffect(new MobEffectInstance(MobEffects.WITHER, 80, 0));
                if (move.rush()) {
                    var away = p.position().subtract(m.position()).multiply(1, 0, 1).normalize().scale(0.95);
                    p.push(away.x, 0.28, away.z);
                    p.hurtMarked = true;
                }
            }
            case "ares_varkhan" -> {
                p.addEffect(new MobEffectInstance(MobEffects.WITHER, 80, 0));
                applyWound(p, now, 120, 0.60f);
                if (addStack(p, "ares_break", now, 2) >= 2) {
                    applySunder(p, now, 80);
                    p.displayClientMessage(Component.literal("§c✦ Phá Giáp! (-25% Phòng Thủ)"), true);
                }
            }
            // 4. Sao Mộc
            case "jupiter_cyclops" -> {
                p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1));
                for (ServerPlayer ally : List.copyOf(l.players())) {
                    if (ally != p && ally.isAlive() && !ally.isCreative() && !ally.isSpectator() && ally.distanceToSqr(p) <= 16.0) {
                        ally.hurt(m.damageSources().magic(), 3.0f);
                        l.sendParticles(ParticleTypes.ELECTRIC_SPARK, ally.getX(), ally.getY() + 1, ally.getZ(), 8, 0.3, 0.4, 0.3, 0.05);
                    }
                }
            }
            case "jovian" -> {
                sol.magic.SolPlayerMagic.addMana(p, -6f);
                if (addStack(p, "shock", now, 3) >= 3) {
                    if (applyHardCc(p, l, "solBossStunUntil", 30, now, "§b⚡ Choáng Sấm Sét!")) {
                        p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 4));
                        p.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 40, 1));
                        p.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 40, 2));
                        if (p.isAlive()) {
                            p.invulnerableTime = 0;
                            p.hurt(m.damageSources().lightningBolt(), 4.0f);
                        }
                        l.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.getX(), p.getY() + 1, p.getZ(), 24, 0.4, 0.8, 0.4, 0.12);
                    }
                }
            }
            // 5. Sao Thổ
            case "saturn_ember_guard" -> {
                p.addEffect(new MobEffectInstance(MobEffects.WITHER, 80, 0));
                if (hit >= 30) pullToward(p, m, 0.55);
            }
            case "anulus" -> {
                p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 1));
                p.setDeltaMovement(p.getDeltaMovement().x, Math.min(-0.45, p.getDeltaMovement().y), p.getDeltaMovement().z);
                p.hurtMarked = true;
                pullToward(p, m, 0.45);
            }
            case "kronar" -> {
                p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 2));
                p.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 80, 1));
                if (addStack(p, "chrono", now, 3) >= 3) {
                    if (applyHardCc(p, l, "solBossStunUntil", 36, now, "§e⏳ Ngưng Đọng Thời Gian!")) {
                        l.sendParticles(ParticleTypes.END_ROD, p.getX(), p.getY() + 1, p.getZ(), 22, 0.4, 0.7, 0.4, 0.04);
                    }
                }
            }
            // 6. Thiên Vương
            case "uranus_dawnless_stag" -> {
                p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 1));
                p.setTicksFrozen(Math.max(p.getTicksFrozen(), 140));
                if (p.distanceToSqr(m) > 64.0) {
                    p.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 60, 0));
                }
            }
            case "ourion" -> {
                int stk = addStack(p, "frost", now, 3);
                p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, Math.min(2, stk - 1)));
                p.setTicksFrozen(Math.max(p.getTicksFrozen(), 120 + stk * 30));
                if (stk >= 3) {
                    if (applyHardCc(p, l, "solBossFreezeUntil", 40, now, "§b❄ Đóng Băng!")) {
                        p.setTicksFrozen(220);
                        l.sendParticles(ParticleTypes.SNOWFLAKE, p.getX(), p.getY() + 1, p.getZ(), 28, 0.4, 0.8, 0.4, 0.05);
                        l.playSound(null, p.blockPosition(), SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 0.8f, 1.3f);
                    }
                }
            }
            // 7. Hải Vương
            case "neptune_black_tide_guard" -> {
                p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 1));
                pullToward(p, m, 0.55);
            }
            case "nereion" -> {
                p.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 100, 0));
                applyWound(p, now, 100, 0.50f);
                if (addStack(p, "tide", now, 3) >= 3) {
                    pullToward(p, m, 0.85);
                    if (applyHardCc(p, l, "solBossStunUntil", 30, now, "§9◎ Xoáy Áp Suất!")) {
                        l.sendParticles(ParticleTypes.SPLASH, p.getX(), p.getY() + 1, p.getZ(), 26, 0.5, 0.6, 0.5, 0.12);
                    }
                }
            }
            // 8. Trái Đất
            case "earth_root_guard" -> {
                p.addEffect(new MobEffectInstance(MobEffects.POISON, 80, 1));
                if (hit >= 30 && applyHardCc(p, l, "solBossRootUntil", 40, now, "§2❀ Rễ Quấn!")) {
                    l.sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR, p.getX(), p.getY() + 0.5, p.getZ(), 16, 0.4, 0.4, 0.4, 0.04);
                }
            }
            case "typhon" -> {
                var soul=SoulFight.get(m);
                if(soul!=null&&soul.suppressed>l.getGameTime())return;
                p.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 1));
                p.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 0));
                if (hit >= 30 || move.rush()) {
                    p.push(0.0, 0.55, 0.0);
                    p.hurtMarked = true;
                }
            }
            case "gaia" -> {
                if (now < persistent(p).getLong("solBossRootUntil")) {
                    m.heal(m.getMaxHealth() * 0.015f);
                    l.sendParticles(ParticleTypes.HAPPY_VILLAGER, m.getX(), m.getY() + 2, m.getZ(), 8, 0.6, 0.6, 0.6, 0.04);
                }
                if (applyHardCc(p, l, "solBossRootUntil", 44, now, "§2❀ Trói Chân Rễ Cổ Thụ!")) {
                    l.sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR, p.getX(), p.getY() + 0.4, p.getZ(), 22, 0.4, 0.5, 0.4, 0.05);
                }
            }
            // 9. Mặt Trời
            case "aethon" -> {
                p.igniteForSeconds(5);
                applyWound(p, now, 100, 0.50f);
            }
            case "sol_aureon" -> {
                if (phase >= 3 && hit >= 45) {
                    applySunder(p, now, 80);
                    p.igniteForSeconds(5);
                    var away = p.position().subtract(m.position()).multiply(1, 0, 1).normalize().scale(0.9);
                    p.push(away.x, 0.28, away.z);
                    p.hurtMarked = true;
                }
                if (addStack(p, "eclipse", now, 3) >= 3) {
                    if (p.isAlive()) {
                        p.invulnerableTime = 0;
                        p.hurt(m.damageSources().magic(), 6.0f);
                    }
                    p.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 30, 0));
                    applyWound(p, now, 120, 0.60f);
                    l.sendParticles(ParticleTypes.FLAME, p.getX(), p.getY() + 1, p.getZ(), 28, 0.5, 0.7, 0.5, 0.08);
                    p.displayClientMessage(Component.literal("§6☀ Nổ Ấn Nhật Thực!"), true);
                }
            }
            default -> {}
        }
        if (hit >= 30) {
            applyWound(p, now, 100, 0.50f);
        }
    }

    static void install() {
        var bus = NeoForge.EVENT_BUS;
        bus.addListener(EventPriority.LOWEST, (LivingDamageEvent.Pre ev) -> SoulFight.attack(ev));
        SoulTargets.install();
        bus.addListener(EventPriority.LOWEST, (net.neoforged.neoforge.event.entity.living.LivingShieldBlockEvent ev)->{
            if(!ev.getBlocked()||ev.getBlockedDamage()<=0||!(ev.getEntity() instanceof ServerPlayer p))return;
            net.minecraft.world.entity.Entity attacker = ev.getDamageSource().getEntity();
            boolean precise = p.isUsingItem() && p.getTicksUsingItem() <= 8;
            int res = SoulFight.defenseResult(p, attacker, false, precise);
            boolean isBoss = attacker instanceof Mob mob && BossCombat.custom(mob);
            boolean shieldDisabled = !precise && p.isUsingItem() && p.getCooldowns().isOnCooldown(p.getUseItem().getItem());
            byte kind = (res == SoulFight.DEF_BREAK || shieldDisabled) ? GuardFxRules.BREAK : (precise ? GuardFxRules.PARRY : GuardFxRules.BLOCK);
            sol.magic.SolMagicNet.emitGuardFx(p, attacker, kind, isBoss);
        });
        bus.addListener(EventPriority.HIGHEST, (LivingDamageEvent.Pre ev) -> {
            if (!(ev.getEntity() instanceof ServerPlayer p)) return;
            float eldenDmg = BossCombat.activeBossEldenDamage();
            if (eldenDmg <= 0f || ev.getNewDamage() <= 0f || p.isBlocking()) return;
            ev.setNewDamage(eldenDmg);
        });
        bus.addListener((LivingHealEvent ev) -> {
            if (!(ev.getEntity() instanceof ServerPlayer p) || ev.getAmount() <= 0f) return;
            var d = persistent(p);
            long now = p.serverLevel().getGameTime();
            float pct = d.getFloat("solBossWoundPct");
            if (pct <= 0f) pct = 0.50f;
            ev.setAmount(woundHealAmount(ev.getAmount(), now, d.getLong("solBossWoundUntil"), pct));
        });
        bus.addListener((PlayerTickEvent.Post ev) -> {
            if (!(ev.getEntity() instanceof ServerPlayer p) || !p.isAlive()) return;
            long now = p.serverLevel().getGameTime();
            var d = persistent(p);
            boolean rooted = now < d.getLong("solBossRootUntil");
            boolean frozen = now < d.getLong("solBossFreezeUntil");
            boolean stunned = now < d.getLong("solBossStunUntil");
            if (rooted || frozen || stunned) {
                Vec3 vel = p.getDeltaMovement();
                p.setDeltaMovement(0.0, Math.min(0.0, vel.y), 0.0);
                p.hurtMarked = true;
                if (frozen) p.setTicksFrozen(Math.max(p.getTicksFrozen(), 160));
            }
        });
    }
}
