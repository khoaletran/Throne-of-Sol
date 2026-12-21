package sol.magic;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.*;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * SOL Magic V3 prototype server logic for:
 *   04 · Từ Cực (sol_tu_cuc)
 *   05 · Dị Chất (sol_di_chat)
 *   06 · Luật Ấn (sol_luat_an)
 *   07 · Dời Nợ (sol_doi_no)
 * Strictly server-authoritative, zero block breaking, zero boss phase locking.
 */
public final class V3MagnetMatLawDebtServer {
    public static final Set<String> POWER_IDS = Set.of("sol_tu_cuc", "sol_di_chat", "sol_luat_an", "sol_doi_no");

    private static final ResourceLocation MOD_DI_CHAT_SPEED = ResourceLocation.parse("solrpg:di_chat_speed");
    private static final ResourceLocation MOD_DI_CHAT_ARMOR = ResourceLocation.parse("solrpg:di_chat_armor");
    private static final ResourceLocation MOD_DOI_NO_KB = ResourceLocation.parse("solrpg:doi_no_kb");

    private static final float DEBT_CAP = 20.0f;
    private static final int DEBT_INTERVAL = 30;
    private static final int DEBT_FAST_INTERVAL = 15;

    private static int nextCastId = 60000;
    private static final Set<UUID> DEBUG_PLAYERS = new HashSet<>();
    private static final Set<UUID> PAYING_DEBT = new HashSet<>();

    // ─── 04 · Từ Cực state ───
    private static final class Pole {
        Vec3 pos;
        ServerLevel level;
        int polarity; // 0 = A (copper triangle), 1 = B (oxidized square)
        int ttl;
        Pole(Vec3 pos, ServerLevel level, int polarity, int ttl) {
            this.pos = pos; this.level = level; this.polarity = polarity; this.ttl = ttl;
        }
    }
    private static final class MagnetState {
        final Deque<Pole> poles = new ArrayDeque<>();
        boolean nextDiscount = false;
        int ringTicks = 0;
        int ringBlocksLeft = 0;
        int bridgeDelay = 0;
        Vec3 bridgeA = Vec3.ZERO, bridgeB = Vec3.ZERO;
        ServerLevel bridgeLevel = null;
        int tideWaveTicks = 0;
        int tideWaveCount = 0;
        Vec3 tideCenter = Vec3.ZERO;
        Vec3 tideAxis = new Vec3(1, 0, 0);
        ServerLevel tideLevel = null;
    }

    // ─── 05 · Dị Chất state ───
    private static final class MatState {
        String activeCoat = ""; // "", "WOOD", "IRON", "GLASS"
        int coatTicks = 0;
        boolean oneHitShield = false;
        int dualTicks = 0;
        int dualSwapTimer = 0;
        String dualA = "WOOD", dualB = "IRON";
        boolean dualUseB = false;
    }

    // ─── 06 · Luật Ấn state ───
    private enum SealRule { CROSS, ATTACK }
    private static final class SealZone {
        SealRule rule;
        ServerLevel level;
        Vec3 center;
        Vec3 lineDir; // for CROSS 6m segment
        float radius;
        int armTicks;
        int ttl;
        boolean triggeredOnce;
        final Map<UUID, Integer> perTargetIcd = new HashMap<>();
        final Map<UUID, Vec3> lastPos = new HashMap<>();
        SealZone(SealRule rule, ServerLevel level, Vec3 center, Vec3 lineDir, float radius, int armTicks, int ttl) {
            this.rule = rule; this.level = level; this.center = center; this.lineDir = lineDir;
            this.radius = radius; this.armTicks = armTicks; this.ttl = ttl;
        }
    }
    private static final class LawState {
        final List<SealZone> zones = new ArrayList<>();
        boolean arenaActive = false;
        ServerLevel arenaLevel = null;
        Vec3 arenaCenter = Vec3.ZERO;
        int arenaTicks = 0;
        final Map<UUID, Integer> arenaIcd = new HashMap<>();
        final Map<UUID, Vec3> arenaLastPos = new HashMap<>();
    }

    // ─── 07 · Dời Nợ state ───
    private static final class DebtState {
        int stanceTicks = 0;
        int secondWindowTicks = 0; // solo Chia Gánh back-to-back window
        int antiStaggerTicks = 0;
        UUID allyGuardUuid = null;
        int allyGuardTicks = 0;
        int daoHanDelay = 0;
        Vec3 daoHanCenter = Vec3.ZERO;
        ServerLevel daoHanLevel = null;
        int nextTickTimer = 0;
    }

    private static final Map<UUID, MagnetState> MAG = new HashMap<>();
    private static final Map<UUID, MatState> MAT = new HashMap<>();
    private static final Map<UUID, LawState> LAW = new HashMap<>();
    private static final Map<UUID, DebtState> DEBT = new HashMap<>();

    private static MagnetState mag(UUID id) { return MAG.computeIfAbsent(id, k -> new MagnetState()); }
    private static MatState mat(UUID id) { return MAT.computeIfAbsent(id, k -> new MatState()); }
    private static LawState law(UUID id) { return LAW.computeIfAbsent(id, k -> new LawState()); }
    private static DebtState debt(UUID id) { return DEBT.computeIfAbsent(id, k -> new DebtState()); }

    public static void setDebugOverlay(ServerPlayer p, boolean on) {
        if (on) DEBUG_PLAYERS.add(p.getUUID());
        else DEBUG_PLAYERS.remove(p.getUUID());
        syncHud(p);
    }

    public static void install() {
        NeoForge.EVENT_BUS.addListener((LivingIncomingDamageEvent ev) -> {
            // 1) Dị Chất coat tradeoffs & 1-hit transmitted coat
            if (ev.getEntity() instanceof ServerPlayer p) {
                MatState ms = MAT.get(p.getUUID());
                if (ms != null && !ms.activeCoat.isEmpty() && ev.getAmount() > 0f) {
                    if (ms.oneHitShield) {
                        ms.oneHitShield = false;
                        ev.setAmount(ev.getAmount() * 0.55f);
                        clearCoat(p, ms);
                        p.level().playSound(null, p.blockPosition(), SoundEvents.SHIELD_BREAK, SoundSource.PLAYERS, 0.7f, 1.2f);
                    } else if ("WOOD".equals(ms.activeCoat) && ev.getSource().is(DamageTypeTags.IS_FIRE)) {
                        ev.setAmount(ev.getAmount() * 1.25f);
                    } else if ("GLASS".equals(ms.activeCoat)) {
                        if (ev.getSource().is(DamageTypeTags.IS_PROJECTILE)) {
                            ev.setAmount(ev.getAmount() * 0.70f);
                        } else if (ev.getSource().getEntity() instanceof LivingEntity && ev.getAmount() >= 6.0f) {
                            ev.setAmount(ev.getAmount() * 1.25f);
                        }
                    }
                }
            }

            // 2) Luật Ấn — trigger ATTACK seal when enemy starts a valid attack inside zone (no cancel)
            Entity attacker = ev.getSource().getEntity();
            if (attacker instanceof LivingEntity le && !(attacker instanceof ServerPlayer)) {
                handleEnemyAttackSeal(le);
            }
        });

        NeoForge.EVENT_BUS.addListener((LivingDamageEvent.Pre ev) -> {
            if (!(ev.getEntity() instanceof ServerPlayer p)) return;
            UUID id = p.getUUID();
            if (PAYING_DEBT.contains(id)) return; // never re-defer internal debt payments
            if (ev.getNewDamage() <= 0.1f) return;

            // Check if ally is covered by another player's co-op Chia Gánh
            for (var entry : DEBT.entrySet()) {
                DebtState ds = entry.getValue();
                if (ds.allyGuardTicks > 0 && id.equals(ds.allyGuardUuid)) {
                    ServerPlayer caster = p.server.getPlayerList().getPlayer(entry.getKey());
                    if (caster != null && caster.isAlive() && caster.distanceToSqr(p) <= 64.0) {
                        float deferred = Math.min(ev.getNewDamage() * 0.40f, Math.max(0f, DEBT_CAP - SolPlayerMagic.getDebtTotal(caster)));
                        if (deferred > 0.05f) {
                            ev.setNewDamage(ev.getNewDamage() - deferred);
                            addDebt(caster, deferred, p.getUUID().toString());
                            ds.allyGuardTicks = 0;
                            ds.allyGuardUuid = null;
                            emitVfx(caster, "sol_doi_no", 3, 1, caster.position().add(0, 1.2, 0), p.position().add(0, 1.2, 0), new Vec3(0, 1, 0), 1.5f, 1.8f, 14, "share");
                        }
                    }
                }
            }

            // Check caster's own Khất Đòn / solo Chia Gánh stance
            DebtState own = DEBT.get(id);
            if (own != null && (own.stanceTicks > 0 || own.secondWindowTicks > 0)) {
                float incoming = ev.getNewDamage();
                float room = Math.max(0f, DEBT_CAP - SolPlayerMagic.getDebtTotal(p));
                float defer = Math.min(incoming * 0.50f, room);
                if (defer > 0.05f) {
                    ev.setNewDamage(incoming - defer);
                    String srcUuid = ev.getSource().getEntity() != null ? ev.getSource().getEntity().getUUID().toString() : "";
                    addDebt(p, defer, srcUuid);
                    if (own.stanceTicks > 0) own.stanceTicks = 0;
                    else own.secondWindowTicks = 0;
                    p.level().playSound(null, p.blockPosition(), SoundEvents.COPPER_HIT, SoundSource.PLAYERS, 0.85f, 0.7f);
                    emitVfx(p, "sol_doi_no", 0, 1, p.position().add(0, 1.0, 0), p.position(), p.getLookAngle(), 1.8f, 2.1f, 20, "debt_add");
                }
            }
        });

        NeoForge.EVENT_BUS.addListener((LivingDamageEvent.Post ev) -> {
            // Dời Nợ — taking real damage interrupts nothing for debt queue; Luật Ấn Bàn Luật checks movement/death
            if (ev.getEntity() instanceof ServerPlayer p) {
                LawState ls = LAW.get(p.getUUID());
                if (ls != null && ls.arenaActive && ev.getNewDamage() >= 8.0f) {
                    ls.arenaActive = false;
                    p.displayClientMessage(Component.literal("§7[Luật Ấn] Mất niệm — Bàn Luật Ba Cửa ngừng hoạt động."), true);
                }
            }
        });
    }

    private static void handleEnemyAttackSeal(LivingEntity attacker) {
        UUID aid = attacker.getUUID();
        Set<UUID> penalizedCasters = new HashSet<>();
        for (var entry : LAW.entrySet()) {
            UUID casterId = entry.getKey();
            LawState ls = entry.getValue();
            boolean hitThisEvent = false;
            for (SealZone z : ls.zones) {
                if (z.rule != SealRule.ATTACK || z.armTicks > 0 || z.level != attacker.level()) continue;
                if (z.perTargetIcd.getOrDefault(aid, 0) > 0) continue;
                if (attacker.position().distanceToSqr(z.center) <= z.radius * z.radius) {
                    ServerPlayer caster = ((ServerLevel) attacker.level()).getServer().getPlayerList().getPlayer(casterId);
                    if (caster != null && !hitThisEvent && !penalizedCasters.contains(casterId)) {
                        hitThisEvent = true;
                        penalizedCasters.add(casterId);
                        z.triggeredOnce = true;
                        z.perTargetIcd.put(aid, 30);
                        attacker.hurt(caster.damageSources().magic(), 5.5f * SolPlayerMagic.abilityPower(caster));
                        emitVfx(caster, "sol_luat_an", 1, 2, z.center, attacker.position().add(0, 1.0, 0), new Vec3(0, 1, 0), z.radius, z.radius, 10, "proc_atk");
                        caster.level().playSound(null, attacker.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.8f, 0.7f);
                    }
                }
            }
            if (!hitThisEvent && ls.arenaActive && ls.arenaLevel == attacker.level()) {
                if (ls.arenaIcd.getOrDefault(aid, 0) <= 0) {
                    Vec3 rel = attacker.position().subtract(ls.arenaCenter);
                    double dist = Math.hypot(rel.x, rel.z);
                    if (dist >= 6.0 && dist <= 18.5 && gateIndex(rel) == 1) { // Gate B = ATTACK
                        ServerPlayer caster = ls.arenaLevel.getServer().getPlayerList().getPlayer(casterId);
                        if (caster != null) {
                            ls.arenaIcd.put(aid, 35);
                            attacker.hurt(caster.damageSources().magic(), 7.0f * SolPlayerMagic.abilityPower(caster));
                            emitVfx(caster, "sol_luat_an", 4, 2, attacker.position(), attacker.position(), new Vec3(0, 1, 0), 3.0f, 3.5f, 12, "gate_b");
                        }
                    }
                }
            }
        }
    }

    // 0 = Gate A (CROSS), 1 = Gate B (ATTACK), 2 = Gate C (ALWAYS SAFE)
    private static int gateIndex(Vec3 rel) {
        double a = Math.atan2(rel.z, rel.x); // -pi .. pi
        if (a < 0) a += Math.PI * 2.0;
        if (a < Math.PI * 2.0 / 3.0) return 0;
        if (a < Math.PI * 4.0 / 3.0) return 1;
        return 2;
    }

    public static boolean hasActiveCast(ServerPlayer p) {
        UUID id = p.getUUID();
        MagnetState ms = MAG.get(id);
        if (ms != null && (ms.ringTicks > 0 || ms.bridgeDelay > 0 || ms.tideWaveTicks > 0)) return true;
        MatState mt = MAT.get(id);
        if (mt != null && (mt.dualTicks > 0)) return true;
        LawState ls = LAW.get(id);
        if (ls != null && (ls.arenaActive || !ls.zones.isEmpty())) return true;
        DebtState ds = DEBT.get(id);
        if (ds != null && (ds.daoHanDelay > 0 || ds.stanceTicks > 0)) return true;
        return false;
    }

    public static void cancelPlayer(ServerPlayer p) {
        UUID id = p.getUUID();
        MagnetState ms = MAG.get(id);
        if (ms != null) {
            ms.poles.clear();
            ms.ringTicks = 0;
            ms.bridgeDelay = 0;
            ms.tideWaveTicks = 0;
        }
        MatState mt = MAT.get(id);
        if (mt != null) {
            clearCoat(p, mt);
            mt.dualTicks = 0;
        }
        LawState ls = LAW.get(id);
        if (ls != null) {
            ls.zones.clear();
            ls.arenaActive = false;
        }
        DebtState ds = DEBT.get(id);
        if (ds != null) {
            ds.stanceTicks = 0;
            ds.secondWindowTicks = 0;
            ds.antiStaggerTicks = 0;
            ds.daoHanDelay = 0;
            ds.allyGuardTicks = 0;
            ds.allyGuardUuid = null;
            AttributeInstance kb = p.getAttribute(Attributes.KNOCKBACK_RESISTANCE);
            if (kb != null) kb.removeModifier(MOD_DOI_NO_KB);
            // NOTE: Persisted debt in SolPlayerMagic is NEVER cleared on cancel/logout/swap!
        }
    }

    public static boolean activate(ServerPlayer p, String powerId, SolMagicRegistry.SkillSpec skill, int slot) {
        return switch (powerId) {
            case "sol_tu_cuc" -> castTuCuc(p, skill, slot);
            case "sol_di_chat" -> castDiChat(p, skill, slot);
            case "sol_luat_an" -> castLuatAn(p, skill, slot);
            case "sol_doi_no" -> castDoiNo(p, skill, slot);
            default -> false;
        };
    }

    // ═══════════════════════════════════════════════════════════════
    //  04 · TỪ CỰC (sol_tu_cuc)
    // ═══════════════════════════════════════════════════════════════
    private static boolean castTuCuc(ServerPlayer p, SolMagicRegistry.SkillSpec skill, int slot) {
        MagnetState ms = mag(p.getUUID());
        float ap = SolPlayerMagic.abilityPower(p)*ChargeSystem.factor();
        return switch (slot) {
            case 0 -> { // Lv0 Kim Châm (3 tight needles + optional temp pole at impact)
                if (SolPlayerMagic.cooldownLeft(p, slot) > 0) { SolPlayerMagic.fail(p, "Chiêu đang hồi."); yield false; }
                float cost = ms.nextDiscount ? skill.manaCost() * 0.85f : skill.manaCost();
                if (!SolPlayerMagic.trySpendMana(p, cost)) yield false;
                ms.nextDiscount = false;
                SolPlayerMagic.startCooldown(p, slot, skill.cooldownTicks());
                Vec3 start = p.getEyePosition().add(0, -0.15, 0);
                Vec3 dir = p.getLookAngle().normalize();
                Vec3 end = raycastStop(p.serverLevel(), p, start, start.add(dir.scale(18.0)));
                damageLine(p.serverLevel(), p, start, end, 0.9, 5.0f * ap, 0.15);
                addPole(ms, p.serverLevel(), end);
                p.level().playSound(null, p.blockPosition(), SoundEvents.CROSSBOW_SHOOT, SoundSource.PLAYERS, 0.8f, 1.55f);
                emitVfx(p, "sol_tu_cuc", 0, 1, start, end, dir, 1.0f, 1.4f, 14, "pole:" + (ms.poles.size() % 2));
                yield true;
            }
            case 1 -> { // Lv6 Đảo Cực (works with 0 poles = short fan; with poles = redirects through pole polarity)
                if (SolPlayerMagic.cooldownLeft(p, slot) > 0) { SolPlayerMagic.fail(p, "Chiêu đang hồi."); yield false; }
                if (!SolPlayerMagic.trySpendMana(p, skill.manaCost())) yield false;
                SolPlayerMagic.startCooldown(p, slot, skill.cooldownTicks());
                Vec3 fwd = new Vec3(p.getLookAngle().x, 0, p.getLookAngle().z);
                if (fwd.lengthSqr() < 1e-4) fwd = new Vec3(0, 0, 1);
                fwd = fwd.normalize();
                if (ms.poles.isEmpty()) {
                    damageFan(p.serverLevel(), p, p.position().add(0, 1, 0), fwd, 5.5, 0.45, 5.5f * ap, 0.4);
                    emitVfx(p, "sol_tu_cuc", 1, 1, p.position().add(0, 1, 0), p.position().add(fwd.scale(5.5)), fwd, 5.5f, 6.0f, 14, "fan");
                } else {
                    for (Pole pole : ms.poles) {
                        if (pole.level == p.serverLevel()) {
                            damageLine(p.serverLevel(), p, p.position().add(0, 1, 0), pole.pos, 1.4, 6.0f * ap, 0.2);
                            emitVfx(p, "sol_tu_cuc", 1, 2, p.position().add(0, 1, 0), pole.pos, fwd, 1.6f, 2.0f, 16, "redirect:" + pole.polarity);
                        }
                    }
                    ms.nextDiscount = true;
                }
                p.level().playSound(null, p.blockPosition(), SoundEvents.ANVIL_PLACE, SoundSource.PLAYERS, 0.7f, 1.35f);
                yield true;
            }
            case 2 -> { // Lv12 Vành Từ (~2s forearm ring blocking up to 3 simple projectiles)
                if (SolPlayerMagic.cooldownLeft(p, slot) > 0) { SolPlayerMagic.fail(p, "Chiêu đang hồi."); yield false; }
                if (!SolPlayerMagic.trySpendMana(p, skill.manaCost())) yield false;
                SolPlayerMagic.startCooldown(p, slot, skill.cooldownTicks());
                ms.ringTicks = 40;
                ms.ringBlocksLeft = 3;
                p.level().playSound(null, p.blockPosition(), SoundEvents.IRON_DOOR_CLOSE, SoundSource.PLAYERS, 0.75f, 1.5f);
                emitVfx(p, "sol_tu_cuc", 2, 0, p.position().add(0, 1.2, 0), p.position(), p.getLookAngle(), 1.5f, 1.8f, 40, "ring:3");
                yield true;
            }
            case 3 -> { // Lv20 Cầu Cực (pole pair along aim axis up to 14m)
                if (SolPlayerMagic.cooldownLeft(p, slot) > 0) { SolPlayerMagic.fail(p, "Chiêu đang hồi."); yield false; }
                if (!SolPlayerMagic.trySpendMana(p, skill.manaCost())) yield false;
                SolPlayerMagic.startCooldown(p, slot, skill.cooldownTicks());
                Vec3 a = p.position().add(p.getLookAngle().scale(2.0));
                Vec3 b = raycastGround(p.serverLevel(), p, 14.0);
                addPole(ms, p.serverLevel(), a);
                addPole(ms, p.serverLevel(), b);
                ms.bridgeA = a; ms.bridgeB = b; ms.bridgeLevel = p.serverLevel(); ms.bridgeDelay = 10; // 0.5s telegraph
                p.level().playSound(null, BlockPos.containing(b), SoundEvents.COPPER_PLACE, SoundSource.PLAYERS, 0.85f, 1.15f);
                emitVfx(p, "sol_tu_cuc", 3, 0, a, b, b.subtract(a).normalize(), 1.5f, 2.0f, 22, "bridge_tele");
                yield true;
            }
            case 4 -> { // Lv29 Thiết Triều (spawns 2 flanking poles, 3 staggered streams with 2–3m dodge gaps)
                if (SolPlayerMagic.cooldownLeft(p, slot) > 0) { SolPlayerMagic.fail(p, "Chiêu đang hồi."); yield false; }
                if (!SolPlayerMagic.trySpendMana(p, skill.manaCost())) yield false;
                SolPlayerMagic.startCooldown(p, slot, skill.cooldownTicks());
                Vec3 center = raycastGround(p.serverLevel(), p, 20.0);
                Vec3 fwd = new Vec3(p.getLookAngle().x, 0, p.getLookAngle().z);
                if (fwd.lengthSqr() < 1e-4) fwd = new Vec3(0, 0, 1);
                fwd = fwd.normalize();
                Vec3 right = new Vec3(-fwd.z, 0, fwd.x);
                addPole(ms, p.serverLevel(), center.add(right.scale(-16.0)));
                addPole(ms, p.serverLevel(), center.add(right.scale(16.0)));
                ms.tideCenter = center;
                ms.tideAxis = right;
                ms.tideLevel = p.serverLevel();
                ms.tideWaveTicks = 12;
                ms.tideWaveCount = 0;
                p.level().playSound(null, BlockPos.containing(center), SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 0.85f, 0.7f);
                emitVfx(p, "sol_tu_cuc", 4, 0, center.add(right.scale(-16)), center.add(right.scale(16)), right, 17.0f, 18.0f, 56, "tide_tele");
                yield true;
            }
            default -> false;
        };
    }

    private static void addPole(MagnetState ms, ServerLevel level, Vec3 pos) {
        int pol = ms.poles.isEmpty() ? 0 : (1 - ms.poles.getLast().polarity);
        while (ms.poles.size() >= 2) ms.poles.removeFirst();
        ms.poles.addLast(new Pole(pos, level, pol, 140));
    }

    // ═══════════════════════════════════════════════════════════════
    //  05 · DỊ CHẤT (sol_di_chat)
    // ═══════════════════════════════════════════════════════════════
    private static boolean castDiChat(ServerPlayer p, SolMagicRegistry.SkillSpec skill, int slot) {
        MatState ms = mat(p.getUUID());
        float ap = SolPlayerMagic.abilityPower(p)*ChargeSystem.factor();
        return switch (slot) {
            case 0 -> { // Lv0 Lấy Mẫu (raycast block 4m, no break, WOOD default)
                if (SolPlayerMagic.cooldownLeft(p, slot) > 0) { SolPlayerMagic.fail(p, "Chiêu đang hồi."); yield false; }
                BlockHitResult hit = p.serverLevel().clip(new ClipContext(p.getEyePosition(), p.getEyePosition().add(p.getLookAngle().scale(4.5)), ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, p));
                String sampled = "WOOD";
                if (hit.getType() == HitResult.Type.BLOCK) {
                    BlockState bs = p.serverLevel().getBlockState(hit.getBlockPos());
                    Block bl = bs.getBlock();
                    if (bl == Blocks.IRON_BLOCK || bl == Blocks.IRON_BARS || bl == Blocks.ANVIL || bl == Blocks.RAW_IRON_BLOCK || bl == Blocks.NETHERITE_BLOCK || bl == Blocks.COPPER_BLOCK) {
                        sampled = "IRON";
                    } else if (bl == Blocks.GLASS || bl == Blocks.TINTED_GLASS || bl == Blocks.ICE || bl == Blocks.PACKED_ICE || bl == Blocks.BLUE_ICE) {
                        sampled = "GLASS";
                    } else if (bs.is(BlockTags.LOGS) || bs.is(BlockTags.PLANKS)) {
                        sampled = "WOOD";
                    }
                }
                if (!SolPlayerMagic.trySpendMana(p, skill.manaCost())) yield false;
                SolPlayerMagic.startCooldown(p, slot, skill.cooldownTicks());
                SolPlayerMagic.setDiChatSample(p, sampled);
                p.displayClientMessage(Component.literal("§a[Dị Chất] Đã lưu mẫu: §f" + matLabel(sampled)), true);
                p.level().playSound(null, p.blockPosition(), SoundEvents.WOOD_HIT, SoundSource.PLAYERS, 0.8f, 1.2f);
                emitVfx(p, "sol_di_chat", 0, 1, p.position().add(0, 1.1, 0), p.position(), p.getLookAngle(), 1.2f, 1.5f, 18, sampled);
                syncHud(p);
                yield true;
            }
            case 1 -> { // Lv7 Tống Vỏ (auto-creates temp WOOD if no coat active)
                if (SolPlayerMagic.cooldownLeft(p, slot) > 0) { SolPlayerMagic.fail(p, "Chiêu đang hồi."); yield false; }
                if (!SolPlayerMagic.trySpendMana(p, skill.manaCost())) yield false;
                SolPlayerMagic.startCooldown(p, slot, skill.cooldownTicks());
                String used = ms.activeCoat.isEmpty() ? "WOOD" : ms.activeCoat;
                clearCoat(p, ms);
                Vec3 fwd = new Vec3(p.getLookAngle().x, 0, p.getLookAngle().z).normalize();
                if ("WOOD".equals(used)) {
                    damageFan(p.serverLevel(), p, p.position().add(0, 1, 0), fwd, 6.0, 0.2, 6.0f * ap, 0.75);
                } else if ("IRON".equals(used)) {
                    damageLine(p.serverLevel(), p, p.position().add(0, 1, 0), p.position().add(0, 1, 0).add(fwd.scale(5.5)), 1.6, 9.5f * ap, 0.55);
                } else {
                    damageFan(p.serverLevel(), p, p.position().add(0, 1, 0), fwd, 8.0, 0.55, 7.5f * ap, 0.25);
                }
                p.level().playSound(null, p.blockPosition(), "GLASS".equals(used) ? SoundEvents.GLASS_BREAK : "IRON".equals(used) ? SoundEvents.ANVIL_PLACE : SoundEvents.WOOD_BREAK, SoundSource.PLAYERS, 0.9f, 1.0f);
                emitVfx(p, "sol_di_chat", 1, 1, p.position().add(0, 1, 0), p.position().add(fwd.scale(6.5)), fwd, 6.5f, 7.0f, 16, used);
                syncHud(p);
                yield true;
            }
            case 2 -> { // Lv13 Đổi Vỏ (equips sampled coat for 10s, atomic single coat)
                if (SolPlayerMagic.cooldownLeft(p, slot) > 0) { SolPlayerMagic.fail(p, "Chiêu đang hồi."); yield false; }
                if (!SolPlayerMagic.trySpendMana(p, skill.manaCost())) yield false;
                SolPlayerMagic.startCooldown(p, slot, skill.cooldownTicks());
                String s = SolPlayerMagic.getDiChatSample(p);
                applyCoat(p, ms, s, 200, false);
                p.displayClientMessage(Component.literal("§e[Dị Chất] Đã mặc vỏ: §f" + matLabel(s)), true);
                p.level().playSound(null, p.blockPosition(), SoundEvents.ARMOR_EQUIP_IRON.value(), SoundSource.PLAYERS, 0.8f, 1.0f);
                emitVfx(p, "sol_di_chat", 2, 1, p.position().add(0, 1, 0), p.position(), p.getLookAngle(), 1.5f, 1.8f, 40, s);
                syncHud(p);
                yield true;
            }
            case 3 -> { // Lv20 Truyền Vỏ (thin 1-hit coat to nearest ally <=8m, or self in solo)
                if (SolPlayerMagic.cooldownLeft(p, slot) > 0) { SolPlayerMagic.fail(p, "Chiêu đang hồi."); yield false; }
                if (!SolPlayerMagic.trySpendMana(p, skill.manaCost())) yield false;
                SolPlayerMagic.startCooldown(p, slot, skill.cooldownTicks());
                ServerPlayer target = p;
                double best = 64.0;
                for (ServerPlayer other : p.serverLevel().players()) {
                    if (other.equals(p) || !other.isAlive()) continue;
                    double d = other.distanceToSqr(p);
                    if (d < best) { best = d; target = other; }
                }
                MatState tms = mat(target.getUUID());
                String s = SolPlayerMagic.getDiChatSample(p);
                applyCoat(target, tms, s, 160, true);
                p.level().playSound(null, target.blockPosition(), SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.PLAYERS, 0.7f, 1.25f);
                emitVfx(p, "sol_di_chat", 3, 1, p.position().add(0, 1.1, 0), target.position().add(0, 1.1, 0), p.getLookAngle(), 1.5f, 1.8f, 18, s);
                syncHud(p);
                yield true;
            }
            case 4 -> { // Lv30 Song Chất (alternates 2 materials over 8s, 0.5s telegraph, R11 shatter on swap)
                if (SolPlayerMagic.cooldownLeft(p, slot) > 0) { SolPlayerMagic.fail(p, "Chiêu đang hồi."); yield false; }
                if (!SolPlayerMagic.trySpendMana(p, skill.manaCost())) yield false;
                SolPlayerMagic.startCooldown(p, slot, skill.cooldownTicks());
                String a = SolPlayerMagic.getDiChatSample(p);
                String b = "WOOD".equals(a) ? "IRON" : "GLASS";
                ms.dualA = a; ms.dualB = b; ms.dualUseB = false;
                ms.dualTicks = 160; // 8s
                ms.dualSwapTimer = 40; // swap every 2s
                applyCoat(p, ms, a, 160, false);
                p.level().playSound(null, p.blockPosition(), SoundEvents.ANVIL_USE, SoundSource.PLAYERS, 0.85f, 1.15f);
                emitVfx(p, "sol_di_chat", 4, 0, p.position().add(0, 1, 0), p.position(), p.getLookAngle(), 11.0f, 11.5f, 30, a + "/" + b);
                syncHud(p);
                yield true;
            }
            default -> false;
        };
    }

    private static String matLabel(String s) {
        return switch (s) {
            case "IRON" -> "Sắt";
            case "GLASS" -> "Kính";
            default -> "Gỗ";
        };
    }

    private static void applyCoat(ServerPlayer p, MatState ms, String kind, int ticks, boolean oneHit) {
        clearCoat(p, ms);
        ms.activeCoat = kind;
        ms.coatTicks = ticks;
        ms.oneHitShield = oneHit;
        AttributeInstance spd = p.getAttribute(Attributes.MOVEMENT_SPEED);
        AttributeInstance arm = p.getAttribute(Attributes.ARMOR);
        if ("WOOD".equals(kind) && spd != null) {
            spd.addTransientModifier(new AttributeModifier(MOD_DI_CHAT_SPEED, 0.08, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        } else if ("IRON".equals(kind)) {
            if (spd != null) spd.addTransientModifier(new AttributeModifier(MOD_DI_CHAT_SPEED, -0.15, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            if (arm != null) arm.addTransientModifier(new AttributeModifier(MOD_DI_CHAT_ARMOR, 6.0, AttributeModifier.Operation.ADD_VALUE));
        }
    }

    private static void clearCoat(ServerPlayer p, MatState ms) {
        ms.activeCoat = "";
        ms.coatTicks = 0;
        ms.oneHitShield = false;
        AttributeInstance spd = p.getAttribute(Attributes.MOVEMENT_SPEED);
        if (spd != null) spd.removeModifier(MOD_DI_CHAT_SPEED);
        AttributeInstance arm = p.getAttribute(Attributes.ARMOR);
        if (arm != null) arm.removeModifier(MOD_DI_CHAT_ARMOR);
    }

    // ═══════════════════════════════════════════════════════════════
    //  06 · LUẬT ẤN (sol_luat_an)
    // ═══════════════════════════════════════════════════════════════
    private static boolean castLuatAn(ServerPlayer p, SolMagicRegistry.SkillSpec skill, int slot) {
        LawState ls = law(p.getUUID());
        return switch (slot) {
            case 0 -> { // Lv0 Ấn Qua Ranh (6m ground line, 0.5s arming)
                if (SolPlayerMagic.cooldownLeft(p, slot) > 0) { SolPlayerMagic.fail(p, "Chiêu đang hồi."); yield false; }
                if (!SolPlayerMagic.trySpendMana(p, skill.manaCost())) yield false;
                SolPlayerMagic.startCooldown(p, slot, skill.cooldownTicks());
                Vec3 center = raycastGround(p.serverLevel(), p, 14.0);
                Vec3 fwd = new Vec3(p.getLookAngle().x, 0, p.getLookAngle().z).normalize();
                Vec3 lineDir = new Vec3(-fwd.z, 0, fwd.x);
                ls.zones.add(new SealZone(SealRule.CROSS, p.serverLevel(), center, lineDir, 3.0f, 10, 160));
                p.level().playSound(null, BlockPos.containing(center), SoundEvents.AMETHYST_BLOCK_PLACE, SoundSource.PLAYERS, 0.85f, 1.2f);
                emitVfx(p, "sol_luat_an", 0, 0, center, center, lineDir, 3.0f, 3.2f, 160, "CROSS");
                syncHud(p);
                yield true;
            }
            case 1 -> { // Lv6 Ấn Ra Đòn (R4 zone, 0.5s arming)
                if (SolPlayerMagic.cooldownLeft(p, slot) > 0) { SolPlayerMagic.fail(p, "Chiêu đang hồi."); yield false; }
                if (!SolPlayerMagic.trySpendMana(p, skill.manaCost())) yield false;
                SolPlayerMagic.startCooldown(p, slot, skill.cooldownTicks());
                Vec3 center = raycastGround(p.serverLevel(), p, 14.0);
                ls.zones.add(new SealZone(SealRule.ATTACK, p.serverLevel(), center, new Vec3(1, 0, 0), 4.0f, 10, 160));
                p.level().playSound(null, BlockPos.containing(center), SoundEvents.AMETHYST_BLOCK_PLACE, SoundSource.PLAYERS, 0.85f, 0.9f);
                emitVfx(p, "sol_luat_an", 1, 0, center, center, new Vec3(0, 1, 0), 4.0f, 4.2f, 160, "ATTACK");
                syncHud(p);
                yield true;
            }
            case 2 -> { // Lv12 Ấn Đổi Nấc (switch rule without resetting per-target ICDs)
                if (SolPlayerMagic.cooldownLeft(p, slot) > 0) { SolPlayerMagic.fail(p, "Chiêu đang hồi."); yield false; }
                if (!SolPlayerMagic.trySpendMana(p, skill.manaCost())) yield false;
                SolPlayerMagic.startCooldown(p, slot, skill.cooldownTicks());
                if (ls.zones.isEmpty()) {
                    Vec3 center = raycastGround(p.serverLevel(), p, 14.0);
                    Vec3 lineDir = new Vec3(-p.getLookAngle().z, 0, p.getLookAngle().x).normalize();
                    ls.zones.add(new SealZone(SealRule.CROSS, p.serverLevel(), center, lineDir, 3.0f, 8, 160));
                    emitVfx(p, "sol_luat_an", 2, 0, center, center, lineDir, 3.0f, 3.2f, 160, "CROSS");
                } else {
                    SealZone z = ls.zones.get(ls.zones.size() - 1);
                    z.rule = (z.rule == SealRule.CROSS) ? SealRule.ATTACK : SealRule.CROSS;
                    z.armTicks = 8; // brief 0.4s telegraph, ICD map preserved!
                    emitVfx(p, "sol_luat_an", 2, 1, z.center, z.center, z.lineDir, z.radius, z.radius + 0.2f, 60, z.rule.name());
                }
                p.level().playSound(null, p.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.85f, 1.4f);
                syncHud(p);
                yield true;
            }
            case 3 -> { // Lv20 Giao Luật (2 independent zones; overlap dedups)
                if (SolPlayerMagic.cooldownLeft(p, slot) > 0) { SolPlayerMagic.fail(p, "Chiêu đang hồi."); yield false; }
                if (!SolPlayerMagic.trySpendMana(p, skill.manaCost())) yield false;
                SolPlayerMagic.startCooldown(p, slot, skill.cooldownTicks());
                Vec3 c = raycastGround(p.serverLevel(), p, 14.0);
                Vec3 right = new Vec3(-p.getLookAngle().z, 0, p.getLookAngle().x).normalize();
                ls.zones.add(new SealZone(SealRule.CROSS, p.serverLevel(), c.add(right.scale(-2.2)), right, 3.0f, 10, 180));
                ls.zones.add(new SealZone(SealRule.ATTACK, p.serverLevel(), c.add(right.scale(2.2)), right, 4.0f, 10, 180));
                p.level().playSound(null, BlockPos.containing(c), SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.PLAYERS, 0.85f, 1.0f);
                emitVfx(p, "sol_luat_an", 3, 0, c.add(right.scale(-2.2)), c.add(right.scale(2.2)), right, 4.0f, 4.5f, 180, "DUAL");
                syncHud(p);
                yield true;
            }
            case 4 -> { // Lv29 Bàn Luật Ba Cửa (R18 arena, 3 gates: Cross, Attack, Always Safe)
                if (SolPlayerMagic.cooldownLeft(p, slot) > 0) { SolPlayerMagic.fail(p, "Chiêu đang hồi."); yield false; }
                if (!SolPlayerMagic.trySpendMana(p, skill.manaCost())) yield false;
                SolPlayerMagic.startCooldown(p, slot, skill.cooldownTicks());
                ls.arenaActive = true;
                ls.arenaCenter = p.position();
                ls.arenaLevel = p.serverLevel();
                ls.arenaTicks = 180; // 9s
                ls.arenaIcd.clear();
                ls.arenaLastPos.clear();
                p.level().playSound(null, p.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.9f, 0.9f);
                emitVfx(p, "sol_luat_an", 4, 0, ls.arenaCenter, ls.arenaCenter, new Vec3(0, 1, 0), 18.0f, 18.5f, 180, "ARENA");
                syncHud(p);
                yield true;
            }
            default -> false;
        };
    }

    // ═══════════════════════════════════════════════════════════════
    //  07 · DỜI NỢ (sol_doi_no)
    // ═══════════════════════════════════════════════════════════════
    private static boolean castDoiNo(ServerPlayer p, SolMagicRegistry.SkillSpec skill, int slot) {
        DebtState ds = debt(p.getUUID());
        float ap = SolPlayerMagic.abilityPower(p)*ChargeSystem.factor();
        return switch (slot) {
            case 0 -> { // Lv0 Khất Đòn (~1s stance deferring 50% of hit, capped)
                if (SolPlayerMagic.cooldownLeft(p, slot) > 0) { SolPlayerMagic.fail(p, "Chiêu đang hồi."); yield false; }
                if (!SolPlayerMagic.trySpendMana(p, skill.manaCost())) yield false;
                SolPlayerMagic.startCooldown(p, slot, skill.cooldownTicks());
                ds.stanceTicks = 20;
                p.level().playSound(null, p.blockPosition(), SoundEvents.COPPER_PLACE, SoundSource.PLAYERS, 0.85f, 0.9f);
                emitVfx(p, "sol_doi_no", 0, 0, p.position().add(0, 1.0, 0), p.position(), p.getLookAngle(), 1.5f, 1.8f, 20, "stance");
                yield true;
            }
            case 1 -> { // Lv7 Trả Dần (splits debt into 6 shorter ticks; at debt=0 grants anti-stagger stance, no fake debt)
                if (SolPlayerMagic.cooldownLeft(p, slot) > 0) { SolPlayerMagic.fail(p, "Chiêu đang hồi."); yield false; }
                if (!SolPlayerMagic.trySpendMana(p, skill.manaCost())) yield false;
                SolPlayerMagic.startCooldown(p, slot, skill.cooldownTicks());
                float total = SolPlayerMagic.getDebtTotal(p);
                if (total > 0.01f) {
                    SolPlayerMagic.setDebt(p, total, 6 * DEBT_FAST_INTERVAL, 6, SolPlayerMagic.getDebtSourceUuid(p));
                    ds.nextTickTimer = DEBT_FAST_INTERVAL;
                    p.displayClientMessage(Component.literal("§e[Dời Nợ] Đã chia thành 6 nhịp trả nhỏ."), true);
                } else {
                    ds.antiStaggerTicks = 30;
                    AttributeInstance kb = p.getAttribute(Attributes.KNOCKBACK_RESISTANCE);
                    if (kb != null) {
                        kb.removeModifier(MOD_DOI_NO_KB);
                        kb.addTransientModifier(new AttributeModifier(MOD_DOI_NO_KB, 0.5, AttributeModifier.Operation.ADD_VALUE));
                    }
                    p.displayClientMessage(Component.literal("§7[Dời Nợ] Thế trụ kháng đẩy lùi (không tạo nợ ảo)."), true);
                }
                p.level().playSound(null, p.blockPosition(), SoundEvents.COPPER_STEP, SoundSource.PLAYERS, 0.85f, 1.1f);
                emitVfx(p, "sol_doi_no", 1, 1, p.position().add(0, 1.0, 0), p.position(), p.getLookAngle(), 1.8f, 2.0f, 18, "split");
                syncHud(p);
                yield true;
            }
            case 2 -> { // Lv13 Bù Nợ (4m close counter; hitting actual debt source refunds small capped portion, never heals HP)
                if (SolPlayerMagic.cooldownLeft(p, slot) > 0) { SolPlayerMagic.fail(p, "Chiêu đang hồi."); yield false; }
                if (!SolPlayerMagic.trySpendMana(p, skill.manaCost())) yield false;
                SolPlayerMagic.startCooldown(p, slot, skill.cooldownTicks());
                Vec3 fwd = new Vec3(p.getLookAngle().x, 0, p.getLookAngle().z).normalize();
                String debtSrc = SolPlayerMagic.getDebtSourceUuid(p);
                float total = SolPlayerMagic.getDebtTotal(p);
                boolean refunded = false;
                for (LivingEntity e : p.serverLevel().getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(4.0))) {
                    if (e.equals(p) || !e.isAlive()) continue;
                    e.hurt(p.damageSources().playerAttack(p), 7.5f * ap);
                    SolMagicNet.hit(p, e);
                    if (!refunded && total > 0.01f && !debtSrc.isEmpty() && debtSrc.equals(e.getUUID().toString())) {
                        float refund = Math.min(total * 0.25f, 6.0f);
                        SolPlayerMagic.setDebt(p, total - refund, SolPlayerMagic.getDebtTicksLeft(p), SolPlayerMagic.getDebtInstallments(p), debtSrc);
                        refunded = true;
                        p.displayClientMessage(Component.literal(String.format("§a[Bù Nợ] Đã giảm %.1f nợ từ đúng nguồn gây nợ.", refund)), true);
                    }
                }
                p.level().playSound(null, p.blockPosition(), SoundEvents.PLAYER_ATTACK_STRONG, SoundSource.PLAYERS, 0.9f, 0.9f);
                emitVfx(p, "sol_doi_no", 2, 1, p.position().add(0, 1.0, 0), p.position().add(fwd.scale(4.0)), fwd, 4.0f, 4.2f, 14, refunded ? "refund" : "hit");
                syncHud(p);
                yield true;
            }
            case 3 -> { // Lv21 Chia Gánh (co-op defers 40% ally hit <=8m; solo = 2 back-to-back windows)
                if (SolPlayerMagic.cooldownLeft(p, slot) > 0) { SolPlayerMagic.fail(p, "Chiêu đang hồi."); yield false; }
                if (!SolPlayerMagic.trySpendMana(p, skill.manaCost())) yield false;
                SolPlayerMagic.startCooldown(p, slot, skill.cooldownTicks());
                ServerPlayer ally = null;
                double best = 64.0;
                for (ServerPlayer other : p.serverLevel().players()) {
                    if (other.equals(p) || !other.isAlive()) continue;
                    double d = other.distanceToSqr(p);
                    if (d < best) { best = d; ally = other; }
                }
                if (ally != null) {
                    ds.allyGuardUuid = ally.getUUID();
                    ds.allyGuardTicks = 100;
                    p.displayClientMessage(Component.literal("§e[Chia Gánh] Sẵn sàng hoãn nợ hộ " + ally.getScoreboardName()), true);
                    emitVfx(p, "sol_doi_no", 3, 0, p.position().add(0, 1, 0), ally.position().add(0, 1, 0), p.getLookAngle(), 2.0f, 2.2f, 30, "coop");
                } else {
                    ds.stanceTicks = 24;
                    ds.secondWindowTicks = 48;
                    p.displayClientMessage(Component.literal("§e[Chia Gánh] Mở 2 nhịp hoãn đòn nối tiếp."), true);
                    emitVfx(p, "sol_doi_no", 3, 0, p.position().add(0, 1, 0), p.position(), p.getLookAngle(), 2.0f, 2.2f, 40, "solo");
                }
                p.level().playSound(null, p.blockPosition(), SoundEvents.COPPER_PLACE, SoundSource.PLAYERS, 0.85f, 0.75f);
                yield true;
            }
            case 4 -> { // Lv30 Đáo Hạn (R17 pulse after 0.75s telegraph, usable even at debt=0!)
                if (SolPlayerMagic.cooldownLeft(p, slot) > 0) { SolPlayerMagic.fail(p, "Chiêu đang hồi."); yield false; }
                if (!SolPlayerMagic.trySpendMana(p, skill.manaCost())) yield false;
                SolPlayerMagic.startCooldown(p, slot, skill.cooldownTicks());
                ds.daoHanCenter = p.position();
                ds.daoHanLevel = p.serverLevel();
                ds.daoHanDelay = 15; // 0.75s telegraph
                p.level().playSound(null, p.blockPosition(), SoundEvents.BELL_BLOCK, SoundSource.PLAYERS, 0.9f, 0.65f);
                emitVfx(p, "sol_doi_no", 4, 0, ds.daoHanCenter, ds.daoHanCenter, new Vec3(0, 1, 0), 17.0f, 18.0f, 36, "due_tele");
                yield true;
            }
            default -> false;
        };
    }

    private static void addDebt(ServerPlayer p, float amount, String sourceUuid) {
        float prev = SolPlayerMagic.getDebtTotal(p);
        float next = Math.min(DEBT_CAP, prev + amount);
        int inst = Math.max(3, SolPlayerMagic.getDebtInstallments(p));
        SolPlayerMagic.setDebt(p, next, inst * DEBT_INTERVAL, inst, sourceUuid);
        DebtState ds = debt(p.getUUID());
        if (ds.nextTickTimer <= 0) ds.nextTickTimer = DEBT_INTERVAL;
        syncHud(p);
    }

    // ═══════════════════════════════════════════════════════════════
    //  TICK LOOP
    // ═══════════════════════════════════════════════════════════════
    public static void serverTick(MinecraftServer server) {
        long gt = server.overworld().getGameTime();
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            UUID id = p.getUUID();
            tickMagnet(p, MAG.get(id));
            tickMat(p, MAT.get(id));
            tickLaw(p, LAW.get(id));
            tickDebt(p, DEBT.get(id));
            if (gt % 10 == 0 && (POWER_IDS.contains(SolPlayerMagic.getPowerId(p)) || SolPlayerMagic.getDebtTotal(p) > 0f || DEBUG_PLAYERS.contains(id))) {
                syncHud(p);
            }
        }
    }

    private static void tickMagnet(ServerPlayer p, MagnetState ms) {
        if (ms == null) return;
        float ap = SolPlayerMagic.abilityPower(p)*ChargeSystem.factor();
        ms.poles.removeIf(pl -> --pl.ttl <= 0);
        if (ms.ringTicks > 0) {
            ms.ringTicks--;
            Vec3 fwd = p.getLookAngle().normalize();
            for (Projectile proj : p.serverLevel().getEntitiesOfClass(Projectile.class, p.getBoundingBox().inflate(2.5))) {
                if (ms.ringBlocksLeft <= 0) break;
                if (p.equals(proj.getOwner())) continue;
                if (!(proj instanceof AbstractArrow || proj instanceof Snowball || proj instanceof SmallFireball || proj instanceof ThrownEgg)) continue;
                Vec3 to = proj.position().subtract(p.position());
                if (to.normalize().dot(fwd) > 0.2) {
                    proj.discard();
                    ms.ringBlocksLeft--;
                    p.level().playSound(null, p.blockPosition(), SoundEvents.ANVIL_PLACE, SoundSource.PLAYERS, 0.7f, 1.8f);
                    emitVfx(p, "sol_tu_cuc", 2, 2, p.position().add(0, 1.2, 0), proj.position(), fwd, 1.5f, 1.6f, 8, "ring:" + ms.ringBlocksLeft);
                }
            }
        }
        if (ms.bridgeDelay > 0 && --ms.bridgeDelay == 0 && ms.bridgeLevel != null) {
            damageLine(ms.bridgeLevel, p, ms.bridgeA, ms.bridgeB, 1.5, 9.0f * ap, 0.35);
            ms.bridgeLevel.playSound(null, BlockPos.containing(ms.bridgeB), SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 0.8f, 1.25f);
            emitVfx(p, "sol_tu_cuc", 3, 1, ms.bridgeA, ms.bridgeB, ms.bridgeB.subtract(ms.bridgeA).normalize(), 1.5f, 2.0f, 14, "bridge_fire");
        }
        if (ms.tideWaveTicks > 0 && --ms.tideWaveTicks == 0 && ms.tideLevel != null) {
            ms.tideWaveCount++;
            double laneOff = (ms.tideWaveCount - 2) * 5.0; // staggered with 2–3m dodge gaps
            Vec3 perp = new Vec3(-ms.tideAxis.z, 0, ms.tideAxis.x);
            Vec3 a = ms.tideCenter.add(ms.tideAxis.scale(-17.0)).add(perp.scale(laneOff)).add(0, 1.0, 0);
            Vec3 b = ms.tideCenter.add(ms.tideAxis.scale(17.0)).add(perp.scale(laneOff)).add(0, 1.0, 0);
            damageLine(ms.tideLevel, p, a, b, 1.4, 8.5f * ap, 0.25);
            ms.tideLevel.playSound(null, BlockPos.containing(ms.tideCenter), SoundEvents.IRON_GOLEM_HURT, SoundSource.PLAYERS, 0.85f, 0.9f);
            emitVfx(p, "sol_tu_cuc", 4, 1, a, b, ms.tideAxis, 1.6f, 2.0f, 16, "stream:" + ms.tideWaveCount);
            if (ms.tideWaveCount < 3) ms.tideWaveTicks = 14;
        }
    }

    private static void tickMat(ServerPlayer p, MatState ms) {
        if (ms == null) return;
        if (ms.dualTicks > 0) {
            ms.dualTicks--;
            ms.dualSwapTimer--;
            if (ms.dualSwapTimer == 10) {
                emitVfx(p, "sol_di_chat", 4, 0, p.position().add(0, 1, 0), p.position(), p.getLookAngle(), 11.0f, 11.5f, 10, "swap_tele");
            }
            if (ms.dualSwapTimer <= 0) {
                ms.dualSwapTimer = 40;
                ms.dualUseB = !ms.dualUseB;
                String next = ms.dualUseB ? ms.dualB : ms.dualA;
                applyCoat(p, ms, next, Math.max(40, ms.dualTicks), false);
                damageRadius(p.serverLevel(), p, p.position(), 11.0, 5.5f * SolPlayerMagic.abilityPower(p), 0.35);
                p.level().playSound(null, p.blockPosition(), SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 0.8f, 1.1f);
                emitVfx(p, "sol_di_chat", 4, 1, p.position().add(0, 1, 0), p.position(), p.getLookAngle(), 11.0f, 11.5f, 14, next);
            }
            if (ms.dualTicks == 0) clearCoat(p, ms);
        } else if (ms.coatTicks > 0 && --ms.coatTicks == 0) {
            clearCoat(p, ms);
        }
    }

    private static void tickLaw(ServerPlayer p, LawState ls) {
        if (ls == null) return;
        float ap = SolPlayerMagic.abilityPower(p)*ChargeSystem.factor();
        Iterator<SealZone> it = ls.zones.iterator();
        while (it.hasNext()) {
            SealZone z = it.next();
            if (--z.ttl <= 0) { it.remove(); continue; }
            if (z.armTicks > 0) { z.armTicks--; continue; }
            z.perTargetIcd.replaceAll((k, v) -> Math.max(0, v - 1));
            if (z.rule == SealRule.CROSS && z.level != null) {
                for (LivingEntity e : z.level.getEntitiesOfClass(LivingEntity.class, new AABB(z.center, z.center).inflate(z.radius + 1.5, 2.5, z.radius + 1.5))) {
                    if (e.equals(p) || !e.isAlive()) continue;
                    UUID eid = e.getUUID();
                    Vec3 prev = z.lastPos.put(eid, e.position());
                    if (prev == null || z.perTargetIcd.getOrDefault(eid, 0) > 0) continue;
                    Vec3 norm = new Vec3(-z.lineDir.z, 0, z.lineDir.x);
                    double s0 = prev.subtract(z.center).dot(norm);
                    double s1 = e.position().subtract(z.center).dot(norm);
                    double along = Math.abs(e.position().subtract(z.center).dot(z.lineDir));
                    if (s0 * s1 < 0 && along <= z.radius) {
                        z.triggeredOnce = true;
                        z.perTargetIcd.put(eid, 30);
                        e.hurt(p.damageSources().magic(), 5.0f * ap);
                        emitVfx(p, "sol_luat_an", 0, 2, e.position(), e.position(), z.lineDir, 1.4f, 1.8f, 10, "proc_cross");
                    }
                }
            }
        }
        if (ls.arenaActive && ls.arenaLevel != null) {
            if (--ls.arenaTicks <= 0 || p.position().distanceToSqr(ls.arenaCenter) > 19.0 * 19.0 || p.serverLevel() != ls.arenaLevel) {
                ls.arenaActive = false;
                return;
            }
            ls.arenaIcd.replaceAll((k, v) -> Math.max(0, v - 1));
            for (LivingEntity e : ls.arenaLevel.getEntitiesOfClass(LivingEntity.class, new AABB(ls.arenaCenter, ls.arenaCenter).inflate(19.0, 3.0, 19.0))) {
                if (e.equals(p) || !e.isAlive()) continue;
                UUID eid = e.getUUID();
                Vec3 prev = ls.arenaLastPos.put(eid, e.position());
                if (prev == null || ls.arenaIcd.getOrDefault(eid, 0) > 0) continue;
                double d0 = Math.hypot(prev.x - ls.arenaCenter.x, prev.z - ls.arenaCenter.z);
                double d1 = Math.hypot(e.getX() - ls.arenaCenter.x, e.getZ() - ls.arenaCenter.z);
                if (d0 < 17.5 && d1 >= 17.5) {
                    int gate = gateIndex(e.position().subtract(ls.arenaCenter));
                    if (gate == 0) { // Gate A = CROSS penalty (Gate C = 2 is ALWAYS SAFE!)
                        ls.arenaIcd.put(eid, 35);
                        e.hurt(p.damageSources().magic(), 6.5f * ap);
                        emitVfx(p, "sol_luat_an", 4, 2, e.position(), e.position(), new Vec3(0, 1, 0), 2.5f, 3.0f, 12, "gate_a");
                    }
                }
            }
        }
    }

    private static void tickDebt(ServerPlayer p, DebtState ds) {
        if (ds == null) return;
        if (ds.stanceTicks > 0) ds.stanceTicks--;
        if (ds.secondWindowTicks > 0) ds.secondWindowTicks--;
        if (ds.allyGuardTicks > 0 && --ds.allyGuardTicks == 0) ds.allyGuardUuid = null;
        if (ds.antiStaggerTicks > 0 && --ds.antiStaggerTicks == 0) {
            AttributeInstance kb = p.getAttribute(Attributes.KNOCKBACK_RESISTANCE);
            if (kb != null) kb.removeModifier(MOD_DOI_NO_KB);
        }
        // Debt repayment tick — ALWAYS runs even if player swapped powers or logged out/in
        float total = SolPlayerMagic.getDebtTotal(p);
        if (total > 0.001f) {
            if (ds.nextTickTimer <= 0) ds.nextTickTimer = DEBT_INTERVAL;
            ds.nextTickTimer--;
            if (ds.nextTickTimer <= 0) {
                int inst = Math.max(1, SolPlayerMagic.getDebtInstallments(p));
                float pay = (inst <= 1) ? total : Math.min(total, total / inst);
                SolPlayerMagic.setDebt(p, total - pay, Math.max(0, SolPlayerMagic.getDebtTicksLeft(p) - DEBT_INTERVAL), inst - 1, SolPlayerMagic.getDebtSourceUuid(p));
                ds.nextTickTimer = DEBT_INTERVAL;
                PAYING_DEBT.add(p.getUUID());
                try {
                    p.hurt(p.damageSources().magic(), pay);
                } finally {
                    PAYING_DEBT.remove(p.getUUID());
                }
                p.level().playSound(null, p.blockPosition(), SoundEvents.COPPER_HIT, SoundSource.PLAYERS, 0.7f, 0.85f);
                syncHud(p);
            }
        }
        // Đáo Hạn pulse — usable even at debt=0; existing debt adds small capped bonus without clearing debt!
        if (ds.daoHanDelay > 0 && --ds.daoHanDelay == 0 && ds.daoHanLevel != null) {
            float bonus = Math.min(SolPlayerMagic.getDebtTotal(p) * 0.35f, 8.0f);
            float dmg = 14.0f * SolPlayerMagic.abilityPower(p) + bonus;
            damageRadius(ds.daoHanLevel, p, ds.daoHanCenter, 17.0, dmg, 0.85);
            ds.daoHanLevel.playSound(null, BlockPos.containing(ds.daoHanCenter), SoundEvents.BELL_RESONATE, SoundSource.PLAYERS, 1.1f, 0.6f);
            emitVfx(p, "sol_doi_no", 4, 1, ds.daoHanCenter, ds.daoHanCenter, new Vec3(0, 1, 0), 17.0f, 18.0f, 28, bonus > 0.1f ? "due_bonus" : "due_zero");
        }
    }

    private static void syncHud(ServerPlayer p) {
        UUID id = p.getUUID();
        MatState ms = MAT.get(id);
        LawState ls = LAW.get(id);
        int ready = 0, trig = 0;
        if (ls != null) {
            for (SealZone z : ls.zones) {
                if (z.triggeredOnce) trig++; else ready++;
            }
            if (ls.arenaActive) ready += 2;
        }
        float total = SolPlayerMagic.getDebtTotal(p);
        int inst = Math.max(1, SolPlayerMagic.getDebtInstallments(p));
        float nextPay = total > 0.001f ? total / inst : 0f;
        PacketDistributor.sendToPlayer(p, new SolMagicNet.V3HudStatePayload(
            SolPlayerMagic.getDiChatSample(p),
            ms == null ? "" : ms.activeCoat,
            ready, trig, total, nextPay, DEBUG_PLAYERS.contains(id)
        ));
    }

    // ─── Helpers ───
    private static void damageRadius(ServerLevel level, ServerPlayer caster, Vec3 center, double radius, float dmg, double knock) {
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(center, center).inflate(radius))) {
            if (e.equals(caster) || !e.isAlive() || e.position().distanceToSqr(center) > radius * radius) continue;
            e.hurt(caster.damageSources().magic(), dmg);
            if (knock > 0.01) {
                Vec3 d = e.position().subtract(center);
                Vec3 n = d.lengthSqr() > 1e-4 ? new Vec3(d.x, 0, d.z).normalize() : new Vec3(0, 0, 1);
                e.push(n.x * knock, 0.2, n.z * knock);
                e.hurtMarked = true;
            }
            SolMagicNet.hit(caster, e);
        }
    }

    private static void damageFan(ServerLevel level, ServerPlayer caster, Vec3 origin, Vec3 fwd, double range, double minDot, float dmg, double knock) {
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(origin, origin).inflate(range))) {
            if (e.equals(caster) || !e.isAlive() || e.position().distanceToSqr(origin) > range * range) continue;
            Vec3 d = e.position().subtract(caster.position());
            if (new Vec3(d.x, 0, d.z).normalize().dot(fwd) >= minDot) {
                e.hurt(caster.damageSources().magic(), dmg);
                e.push(fwd.x * knock, 0.2, fwd.z * knock);
                e.hurtMarked = true;
                SolMagicNet.hit(caster, e);
            }
        }
    }

    private static void damageLine(ServerLevel level, ServerPlayer caster, Vec3 from, Vec3 to, double width, float dmg, double knock) {
        Vec3 dir = to.subtract(from);
        double len = dir.length();
        if (len < 0.01) return;
        dir = dir.normalize();
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(from, to).inflate(width))) {
            if (e.equals(caster) || !e.isAlive()) continue;
            Vec3 rel = e.position().add(0, e.getBbHeight() * 0.5, 0).subtract(from);
            double proj = rel.dot(dir);
            if (proj < 0 || proj > len) continue;
            if (rel.subtract(dir.scale(proj)).length() <= width) {
                e.hurt(caster.damageSources().magic(), dmg);
                e.push(dir.x * knock, 0.15, dir.z * knock);
                e.hurtMarked = true;
                SolMagicNet.hit(caster, e);
            }
        }
    }

    private static Vec3 raycastStop(ServerLevel level, Entity shooter, Vec3 from, Vec3 to) {
        BlockHitResult hit = level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, shooter));
        return hit.getType() != HitResult.Type.MISS ? hit.getLocation() : to;
    }

    private static Vec3 raycastGround(ServerLevel level, ServerPlayer p, double maxDist) {
        Vec3 start = p.getEyePosition();
        Vec3 end = start.add(p.getLookAngle().scale(maxDist));
        BlockHitResult hit = level.clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
        if (hit.getType() != HitResult.Type.MISS) return hit.getLocation();
        Vec3 fb = start.add(p.getLookAngle().scale(Math.min(10.0, maxDist)));
        BlockHitResult down = level.clip(new ClipContext(fb, fb.add(0, -16, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
        return down.getType() != HitResult.Type.MISS ? down.getLocation() : p.position();
    }

    private static void emitVfx(ServerPlayer p, String powerId, int slot, int phase, Vec3 o, Vec3 t, Vec3 f, float rHit, float rVis, int dur, String extra) {
        PacketDistributor.sendToPlayersNear(p.serverLevel(), null, o.x, o.y, o.z, 96.0,
            new SolMagicNet.V3VfxPayload(p.getId(), ++nextCastId, powerId, (byte) slot, (byte) phase,
                o.x, o.y, o.z, t.x, t.y, t.z, (float) f.x, (float) f.y, (float) f.z, rHit, rVis, dur, p.getRandom().nextLong(), extra));
    }
}
