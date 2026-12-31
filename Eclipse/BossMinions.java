package sol;

import java.util.*;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import static sol.Conquest.persistent;

/**
 * Manages boss minion summoning (5 Planetary Lords + 2 Guardians) with a 25% guardian
 * shield while minions live, plus shared mixed-squad guard waves for shrine, court,
 * and deep-shaft puzzles.
 */
final class BossMinions {
    static final String TAG_MINION = "sol_boss_minion";
    static final String TAG_TRIAL = "sol_trial_guard";
    static final long LORD_RECALL_COOLDOWN = 800L; // 40s
    private static final Set<UUID> ACTIVE_SUMMONERS = Collections.newSetFromMap(new java.util.concurrent.ConcurrentHashMap<>());

    static void reset() {
        ACTIVE_SUMMONERS.clear();
    }

    private BossMinions() {}

    static boolean isGuardSummoner(String bossId) {
        return "mars_war_boar".equals(bossId) || "earth_root_guard".equals(bossId);
    }

    static boolean supportsMinions(String bossId) {
        return switch (bossId) {
            case "vespera", "ares_varkhan", "nereion", "gaia", "sol_aureon",
                 "mars_war_boar", "earth_root_guard" -> true;
            default -> false;
        };
    }

    static boolean triggersAtPhase(String bossId, int phase) {
        return switch (bossId) {
            case "vespera" -> phase == 2;
            case "ares_varkhan", "nereion", "gaia", "sol_aureon" -> phase == 2 || phase == 3;
            default -> false;
        };
    }

    static int waveSize(String bossId, int partyCount) {
        return SoulScale.wave(isGuardSummoner(bossId)?2:3,partyCount);
    }

    static int maxAliveCap(String bossId, int partyCount) {
        return waveSize(bossId, partyCount);
    }

    static float shieldedDamage(float incomingDamage, int aliveMinions) {
        return aliveMinions > 0 ? incomingDamage * 0.75f : incomingDamage;
    }

    static int trialWaveSize(int partySize, int base) {
        return Math.min(7, base + Math.max(0, partySize - 1));
    }

    private static int chapterForBoss(String bossId) {
        return switch (bossId) {
            case "vespera" -> 1;
            case "ares_varkhan", "mars_war_boar" -> 2;
            case "nereion" -> 6;
            case "gaia", "earth_root_guard" -> 7;
            case "sol_aureon" -> 2; // mixed with chapter 7 below
            default -> 0;
        };
    }

    private static BlockPos findSpot(ServerLevel l, BlockPos origin, int index, int total) {
        double angle = (2.0 * Math.PI * index) / Math.max(1, total);
        for (int r : new int[]{4, 5, 6, 7, 3}) {
            int ox = (int) Math.round(Math.cos(angle) * r);
            int oz = (int) Math.round(Math.sin(angle) * r);
            for (int dy : new int[]{0, 1, -1, 2}) {
                BlockPos cand = origin.offset(ox, dy, oz);
                if (!l.getBlockState(cand.below()).getCollisionShape(l, cand.below()).isEmpty()
                        && l.getBlockState(cand).getCollisionShape(l, cand).isEmpty()
                        && l.getBlockState(cand.above()).getCollisionShape(l, cand.above()).isEmpty()) {
                    return cand;
                }
            }
        }
        return origin.offset(2, 0, 2);
    }

    private static List<Mob> aliveMinions(ServerLevel l, Mob boss) {
        AABB box = boss.getBoundingBox().inflate(72);
        UUID owner = boss.getUUID();
        return l.getEntitiesOfClass(Mob.class, box, m ->
            m.isAlive() && m.getTags().contains(TAG_MINION)
                && persistent(m).hasUUID("solBossOwner")
                && persistent(m).getUUID("solBossOwner").equals(owner));
    }

    private static int spawnMinionWave(ServerLevel l, Mob boss, String bossId, int count, ServerPlayer target) {
        if (count <= 0 || target == null) return 0;
        boolean solar = "sol_aureon".equals(bossId);
        int baseCh = chapterForBoss(bossId);
        int spawned = 0;
        for (int k = 0; k < count; k++) {
            int ch = solar ? (k % 2 == 0 ? 2 : 7) : baseCh;
            String mobId;
            int tier;
            if (k == 0) {
                mobId = solar ? Conquest.chiefs[ch] : Conquest.ground[ch];
                tier = solar ? 2 : 1;
            } else if (k == 1) {
                mobId = Conquest.ranged[ch];
                tier = solar ? 2 : 0;
            } else {
                mobId = Conquest.ground[ch];
                tier = solar ? 1 : 0;
            }
            BlockPos spot = findSpot(l, boss.blockPosition(), k, count);
            ServerPlayer assigned=target;
            if("ares_varkhan".equals(bossId)){
                var candidates=l.players().stream().filter(p->SoulFight.member(boss,p)).toList();
                if(!candidates.isEmpty())assigned=candidates.get(k%candidates.size());
            }
            Mob m = Conquest.summon(l, spot, mobId, assigned, tier);
            if (m == null) continue;
            m.addTag(TAG_MINION);
            m.setPersistenceRequired();
            persistent(m).putUUID("solBossOwner", boss.getUUID());
            l.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, m.getX(), m.getY() + 1, m.getZ(), 18, .4, .6, .4, .05);
            spawned++;
        }
        if (spawned > 0) {
            ACTIVE_SUMMONERS.add(boss.getUUID());
            l.playSound(null, boss.blockPosition(), SoundEvents.EVOKER_PREPARE_SUMMON, SoundSource.HOSTILE, 0.9f, 0.95f);
        }
        return spawned;
    }

    static void onPhaseChange(ServerLevel l, Mob boss, String bossId, int phase, List<ServerPlayer> players) {
        if (!triggersAtPhase(bossId, phase) || players.isEmpty()) return;
        var fight=SoulFight.get(boss);
        if("ares_varkhan".equals(bossId)&&fight!=null&&fight.suppressed>l.getGameTime())return;
        var d = persistent(boss);
        int cap = maxAliveCap(bossId, players.size());
        int alive = aliveMinions(l, boss).size();
        int toSpawn = Math.max(0, cap - alive);
        if (toSpawn <= 0) return;
        int added = spawnMinionWave(l, boss, bossId, toSpawn, players.getFirst());
        if (added > 0) {
            d.putInt("minionAlive", alive + added);
            d.putLong("minionNextCd", l.getGameTime() + LORD_RECALL_COOLDOWN);
            Component msg = Component.translatable("solrpg.boss.minion_summon", added).withStyle(ChatFormatting.GOLD);
            for (ServerPlayer q : players) q.displayClientMessage(msg, true);
        }
    }

    static void onTick(ServerLevel l, Mob boss, String bossId, int phase, float hpRatio, List<ServerPlayer> players) {
        if (!supportsMinions(bossId)) return;
        var fight=SoulFight.get(boss);
        if ("ares_varkhan".equals(bossId)&&fight!=null&&fight.suppressed>l.getGameTime()){
            for(var soldier:aliveMinions(l,boss))soldier.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.WEAKNESS,15,1));
            return;
        }
        var d = persistent(boss);
        long now = l.getGameTime();
        List<Mob> minions = aliveMinions(l, boss);
        for (Mob m : minions) {
            if (m.distanceToSqr(boss) > 28 * 28) {
                BlockPos near = findSpot(l, boss.blockPosition(), 0, 1);
                m.teleportTo(near.getX() + 0.5, near.getY(), near.getZ() + 0.5);
            }
        }
        int alive = minions.size();
        if (alive > 0) ACTIVE_SUMMONERS.add(boss.getUUID());
        int prevAlive = d.getInt("minionAlive");

        if (isGuardSummoner(bossId)) {
            if (hpRatio <= 0.5f && !d.getBoolean("minionHalfDone") && !players.isEmpty()) {
                d.putBoolean("minionHalfDone", true);
                int toSpawn = Math.max(0, maxAliveCap(bossId, players.size()) - alive);
                int added = spawnMinionWave(l, boss, bossId, toSpawn, players.getFirst());
                if (added > 0) {
                    alive += added;
                    Component msg = Component.translatable("solrpg.boss.minion_summon", added).withStyle(ChatFormatting.GOLD);
                    for (ServerPlayer q : players) q.displayClientMessage(msg, true);
                }
            }
        } else if (phase >= 2 && !players.isEmpty()) {
            long cd = d.getLong("minionNextCd");
            if (cd > 0 && now >= cd && alive < 2) {
                int toSpawn = Math.max(0, maxAliveCap(bossId, players.size()) - alive);
                int added = spawnMinionWave(l, boss, bossId, toSpawn, players.getFirst());
                if (added > 0) {
                    alive += added;
                    d.putLong("minionNextCd", now + LORD_RECALL_COOLDOWN);
                    Component msg = Component.translatable("solrpg.boss.minion_summon", added).withStyle(ChatFormatting.GOLD);
                    for (ServerPlayer q : players) q.displayClientMessage(msg, true);
                }
            }
        }

        d.putInt("minionAlive", alive);

        if (alive > 0 && now % 20 == 0) {
            l.sendParticles(ParticleTypes.ENCHANT, boss.getX(), boss.getY() + boss.getBbHeight() * 0.5, boss.getZ(), 10, 0.9, 0.7, 0.9, 0.05);
            if ("gaia".equals(bossId)) {
                boss.heal(boss.getMaxHealth() * 0.005f);
            }
            Component shield = Component.translatable("solrpg.boss.minion_shield", alive).withStyle(ChatFormatting.YELLOW);
            for (ServerPlayer q : players) q.displayClientMessage(shield, true);
        } else if (prevAlive > 0 && alive == 0) {
            l.playSound(null, boss.blockPosition(), SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 0.95f, 1.05f);
            Component broken = Component.translatable("solrpg.boss.minion_broken").withStyle(ChatFormatting.GREEN);
            for (ServerPlayer q : players) q.displayClientMessage(broken, true);
        }
    }

    static void cleanup(ServerLevel l, UUID bossUuid) {
        if (!ACTIVE_SUMMONERS.remove(bossUuid)) return;
        List<Mob> toRemove = new ArrayList<>();
        for (var e : l.getAllEntities()) {
            if (e instanceof Mob m && m.getTags().contains(TAG_MINION)
                    && persistent(m).hasUUID("solBossOwner")
                    && persistent(m).getUUID("solBossOwner").equals(bossUuid)) {
                toRemove.add(m);
            }
        }
        for (Mob m : toRemove) {
            l.sendParticles(ParticleTypes.POOF, m.getX(), m.getY() + 0.8, m.getZ(), 10, 0.3, 0.4, 0.3, 0.04);
            m.discard();
        }
    }

    // ---- Shared Trial Guard Wave Helpers (ShrineTrials & BossRites) ----

    static int spawnTrialWave(ServerPlayer p, List<ServerPlayer> party, int chapter, String waveKey, int baseCount, BlockPos center) {
        ServerLevel l = p.serverLevel();
        int count = trialWaveSize(Math.max(1, party.size()), baseCount);
        int ch = Math.clamp(chapter, 0, 7);
        var pData = persistent(p);
        pData.putInt(waveKey + "_n", count);
        int spawned = 0;
        for (int k = 0; k < count; k++) {
            String id = (k == 1) ? Conquest.ranged[ch] : Conquest.ground[ch];
            int tier = (k == 0) ? 1 : 0;
            BlockPos spot = findSpot(l, center, k, count);
            Mob mob = Conquest.summon(l, spot, id, p, tier);
            if (mob == null) continue;
            mob.addTag(TAG_TRIAL);
            mob.setPersistenceRequired();
            var md = persistent(mob);
            md.putUUID("solTrialOwner", p.getUUID());
            md.putString("solTrialKey", waveKey);
            md.putInt("solTrialSlot", k);
            String slotKey = waveKey + "_" + k;
            for (ServerPlayer q : party) {
                var qd = persistent(q);
                qd.putInt(waveKey + "_n", count);
                qd.putUUID(slotKey, mob.getUUID());
            }
            l.sendParticles(ParticleTypes.FLAME, mob.getX(), mob.getY() + 1, mob.getZ(), 12, 0.3, 0.5, 0.3, 0.04);
            spawned++;
        }
        if (spawned > 0) {
            l.playSound(null, center, SoundEvents.EVOKER_PREPARE_SUMMON, SoundSource.HOSTILE, 0.9f, 1.0f);
            Component msg = Component.translatable("solrpg.trial.guards_spawn", spawned).withStyle(ChatFormatting.GOLD);
            for (ServerPlayer q : party) q.displayClientMessage(msg, true);
        }
        return spawned;
    }

    /** Returns living count, 0 when all defeated, or -1 if a tracked mob despawned (caller should allow retry). */
    static int remainingTrial(ServerPlayer p, String waveKey) {
        ServerLevel l = p.serverLevel();
        var d = persistent(p);
        int maxSlots = d.getInt(waveKey + "_n");
        if (maxSlots <= 0) return 0;
        int alive = 0;
        for (int k = 0; k < maxSlots; k++) {
            String slotKey = waveKey + "_" + k;
            if (!d.hasUUID(slotKey)) continue;
            var e = l.getEntity(d.getUUID(slotKey));
            if (e instanceof Mob m && m.isAlive()) {
                alive++;
                if (m.distanceToSqr(p) > 28 * 28) {
                    m.teleportTo(p.getX() + 1.5, p.getY(), p.getZ());
                }
            } else if (e == null) {
                return -1;
            } else {
                d.remove(slotKey);
            }
        }
        return alive;
    }

    static void clearTrialWave(List<ServerPlayer> party, String waveKey) {
        for (ServerPlayer q : party) {
            var d = persistent(q);
            int maxSlots = d.getInt(waveKey + "_n");
            for (int k = 0; k < Math.max(8, maxSlots); k++) {
                d.remove(waveKey + "_" + k);
            }
            d.remove(waveKey + "_n");
        }
    }

    static void fallenTrial(LivingEntity mob, ServerLevel level) {
        if (!mob.getTags().contains(TAG_TRIAL)) return;
        var md = persistent(mob);
        if (!md.hasUUID("solTrialOwner")) return;
        String waveKey = md.getString("solTrialKey");
        int slot = md.getInt("solTrialSlot");
        if (waveKey.isEmpty()) return;
        String slotKey = waveKey + "_" + slot;
        UUID mobId = mob.getUUID();
        for (ServerPlayer q : level.players()) {
            var qd = persistent(q);
            if (qd.hasUUID(slotKey) && qd.getUUID(slotKey).equals(mobId)) {
                qd.remove(slotKey);
            }
        }
    }

    static void spawnAmbush(ServerPlayer p, int chapter, int count) {
        ServerLevel l = p.serverLevel();
        int ch = Math.clamp(chapter, 0, 7);
        for (int k = 0; k < count; k++) {
            String id = (k == 1) ? Conquest.ranged[ch] : Conquest.ground[ch];
            BlockPos spot = findSpot(l, p.blockPosition(), k, count);
            Mob mob = Conquest.summon(l, spot, id, p, 0);
            if (mob != null) mob.addTag(TAG_TRIAL);
        }
        l.playSound(null, p.blockPosition(), SoundEvents.RAVAGER_ROAR, SoundSource.HOSTILE, 0.7f, 1.25f);
        p.displayClientMessage(Component.translatable("solrpg.trial.ambush").withStyle(ChatFormatting.RED), true);
    }

    static void install() {
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGH, (LivingDamageEvent.Pre ev) -> {
            if (ev.getNewDamage() <= 0f) return;
            if (!(ev.getEntity() instanceof SolBossEntity boss)) return;
            int alive = persistent(boss).getInt("minionAlive");
            if (alive > 0) {
                ev.setNewDamage(shieldedDamage(ev.getNewDamage(), alive));
            }
        });
        NeoForge.EVENT_BUS.addListener((LivingDeathEvent ev) -> {
            if (ev.isCanceled() || !(ev.getEntity().level() instanceof ServerLevel sl)) return;
            if (ev.getEntity() instanceof SolBossEntity boss) {
                cleanup(sl, boss.getUUID());
            } else if (ev.getEntity().getTags().contains(TAG_TRIAL)) {
                fallenTrial(ev.getEntity(), sl);
            }
        });
    }
}
