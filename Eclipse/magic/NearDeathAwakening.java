package sol.magic;

import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * SOL · Thức Tỉnh Cận Tử (Near-Death Awakening).
 * Server-authoritative trigger: player with no power, hit by a hostile mob
 * (vanilla Zombie/Skeleton included), dropping from ABOVE threshold to ALIVE
 * at or below min(3 hearts = 6.0 HP, 30% max HP).
 * Rejects self-damage, fall/void/fire/drowning, PvP/teammates, and tamed pets.
 * Lethal blows are NEVER converted into death-saves.
 * Persists immediately before sending FX so death/logout cannot reroll.
 */
public final class NearDeathAwakening {
    private static final Map<UUID, Float> PRE_HP = new HashMap<>();

    public static void install() {
        NeoForge.EVENT_BUS.addListener(NearDeathAwakening::onDamagePre);
        NeoForge.EVENT_BUS.addListener(NearDeathAwakening::onDamagePost);
    }

    static void clear(UUID id) { PRE_HP.remove(id); }
    static void reset() { PRE_HP.clear(); }

    // Supplied by the campaign datapack, absent from the standalone mod.
    private static final net.minecraft.resources.ResourceLocation KAEL_LESSON =
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("sol", "function/learn.mcfunction");

    static boolean allowsAwakening(ServerPlayer p, boolean trainerHit) {
        if (p.server.getResourceManager().getResource(KAEL_LESSON).isEmpty()) return true;
        if (trainerHit) return false;
        var board = p.getScoreboard();
        var objective = board.getObjective("td");
        if (objective == null) return false;
        var score = board.getPlayerScoreInfo(p, objective);
        return score != null && score.value() >= 2;
    }

    private static void onDamagePre(LivingDamageEvent.Pre ev) {
        if (ev.getEntity() instanceof ServerPlayer p && !SolPlayerMagic.hasPower(p)) {
            PRE_HP.put(p.getUUID(), p.getHealth());
        }
    }

    private static void onDamagePost(LivingDamageEvent.Post ev) {
        if (!(ev.getEntity() instanceof ServerPlayer p)) return;
        Float savedBefore = PRE_HP.remove(p.getUUID());
        if (SolPlayerMagic.hasPower(p)) return;
        if (p.isCreative() || p.isSpectator()) return;

        float hpAfter = p.getHealth();
        if (!p.isAlive() || hpAfter <= 0.0f) {
            System.out.printf("[SOL Awaken] REJECTED lethal hit player=%s hpAfter=%.2f%n", p.getScoreboardName(), hpAfter);
            return;
        }

        float hpBefore = (savedBefore != null) ? savedBefore : (hpAfter + ev.getNewDamage());
        float threshold = Math.min(6.0f, p.getMaxHealth() * 0.30f);

        if (!(hpBefore > threshold && hpAfter <= threshold)) return;

        Entity attacker = ev.getSource().getEntity();
        if (!(attacker instanceof LivingEntity le)) {
            System.out.printf("[SOL Awaken] REJECTED non-mob source player=%s src=%s hpBefore=%.2f hpAfter=%.2f%n",
                p.getScoreboardName(), ev.getSource().getMsgId(), hpBefore, hpAfter);
            return;
        }
        if (!allowsAwakening(p, attacker.getTags().contains("sol_trainer"))) return;
        if (attacker == p || attacker instanceof Player) {
            System.out.printf("[SOL Awaken] REJECTED self/PvP player=%s attacker=%s%n",
                p.getScoreboardName(), attacker.getName().getString());
            return;
        }
        if (attacker instanceof TamableAnimal ta && ta.getOwnerUUID() != null) {
            System.out.printf("[SOL Awaken] REJECTED tamed pet player=%s attacker=%s%n",
                p.getScoreboardName(), attacker.getName().getString());
            return;
        }

        List<SolMagicRegistry.PowerSpec> pool = SolMagicRegistry.readyPowers();
        if (pool.isEmpty()) return;

        SolMagicRegistry.PowerSpec chosen = SolPlayerMagic.pickWeightedPower(p, pool);
        if (chosen == null) return;
        // Save IMMEDIATELY before emitting any FX so death/disconnect cannot reroll
        if (!SolPlayerMagic.setPower(p, chosen.id())) return;
        // Only the successful nonlethal transition grants health. Preview and reroll bypass this path.
        if (p.isAlive()) p.setHealth(p.getMaxHealth());
        long seed = p.serverLevel().getRandom().nextLong();

        broadcastFx(p, chosen.id(), seed);
        System.out.printf("[SOL Awaken] TRIGGERED player=%s attacker=%s hpBefore=%.2f hpAfter=%.2f threshold=%.2f power=%s%n",
            p.getScoreboardName(), le.getName().getString(), hpBefore, hpAfter, threshold, chosen.id());
    }

    public static boolean triggerPreview(ServerPlayer p, String rawPower) {
        String id = rawPower.startsWith("sol_") ? rawPower : "sol_" + rawPower;
        SolMagicRegistry.PowerSpec spec = SolMagicRegistry.power(id);
        if (spec == null) return false;
        long seed = p.serverLevel().getRandom().nextLong();
        broadcastFx(p, spec.id(), seed);
        System.out.printf("[SOL Awaken] PREVIEW player=%s power=%s%n", p.getScoreboardName(), spec.id());
        return true;
    }

    private static void broadcastFx(ServerPlayer p, String powerId, long seed) {
        PacketDistributor.sendToPlayer(p, new SolMagicNet.AwakenFxPayload(p.getId(), powerId, seed, true));
        PacketDistributor.sendToPlayersNear(
            p.serverLevel(), p, p.getX(), p.getY(), p.getZ(), 48.0,
            new SolMagicNet.AwakenFxPayload(p.getId(), powerId, seed, false)
        );
    }
}
