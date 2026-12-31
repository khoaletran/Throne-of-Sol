package sol;

import java.util.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import static sol.Conquest.persistent;

/**
 * Synchronizes ONLY puzzle/clue progress between online party teammates who are on
 * the exact same progression stage (td). Never advances td or grants story advancements
 * so new players joining veteran teams keep their own campaign progression.
 */
final class PartyQuestSync {
    private PartyQuestSync() {}

    static boolean samePuzzleStage(int tdA, int tdB) {
        return tdA >= 2 && tdA == tdB;
    }

    static int mergeBitmask(int currentMask, int leaderMask) {
        return currentMask | leaderMask;
    }

    static boolean shouldSyncPair(boolean sameParty, boolean srcReady, boolean dstReady, boolean dstCreativeOrSpec) {
        return sameParty && srcReady && dstReady && !dstCreativeOrSpec;
    }

    private static void syncSameStageGroup(int td, List<ServerPlayer> group) {
        if (group.size() < 2 || td < 2) return;
        int ch = td / 10;
        int rem = td % 10;

        if (rem == 3 && ch >= 0 && ch < 8) {
            // Overworld Guardian shrine puzzle
            int archive = 0;
            int puzzle = 0;
            int mould = 0;
            long circuit = 0;
            boolean cleared = false;
            for (ServerPlayer m : group) {
                var d = persistent(m);
                archive = mergeBitmask(archive, d.getInt("solArchive2_" + ch));
                puzzle = mergeBitmask(puzzle, d.getInt("solPuzzle" + ch));
                if (ch == 0) mould = Math.max(mould, d.getInt("mould"));
                if (ch == 3) circuit = Math.max(circuit, d.getLong("solCircuit"));
                if (m.getTags().contains("sol_clear" + ch)) cleared = true;
            }
            for (ServerPlayer dst : group) {
                if (dst.isCreative() || dst.isSpectator()) continue;
                var d = persistent(dst);
                int ma = mergeBitmask(d.getInt("solArchive2_" + ch), archive);
                if (ma != d.getInt("solArchive2_" + ch)) d.putInt("solArchive2_" + ch, ma);
                int mp = mergeBitmask(d.getInt("solPuzzle" + ch), puzzle);
                if (mp != d.getInt("solPuzzle" + ch)) d.putInt("solPuzzle" + ch, mp);
                if (ch == 0 && mould > d.getInt("mould")) d.putInt("mould", mould);
                if (ch == 3 && circuit > d.getLong("solCircuit")) d.putLong("solCircuit", circuit);
                if (cleared) dst.addTag("sol_clear" + ch);
            }
            return;
        }

        if ((rem == 8 || rem == 9) && ch >= 0 && ch < 8) {
            // Planetary court puzzle & deep shaft
            int arcIdx = ch + 8;
            int archive = 0;
            int vaultProof = 0;
            boolean seal = false;
            for (ServerPlayer m : group) {
                var d = persistent(m);
                archive = mergeBitmask(archive, d.getInt("solArchive2_" + arcIdx));
                vaultProof = Math.max(vaultProof, d.getInt("vaultProof" + ch));
                if (m.getTags().contains("seal" + ch)) seal = true;
            }
            for (ServerPlayer dst : group) {
                if (dst.isCreative() || dst.isSpectator()) continue;
                var d = persistent(dst);
                int ma = mergeBitmask(d.getInt("solArchive2_" + arcIdx), archive);
                if (ma != d.getInt("solArchive2_" + arcIdx)) d.putInt("solArchive2_" + arcIdx, ma);
                if (d.getInt("vaultProof" + ch) < vaultProof) d.putInt("vaultProof" + ch, vaultProof);
                if (seal) dst.addTag("seal" + ch);
            }
            return;
        }

        if (td == 80) {
            // Sun throne echo puzzle
            int archive = 0;
            boolean solar5 = false;
            for (ServerPlayer m : group) {
                var d = persistent(m);
                archive = mergeBitmask(archive, d.getInt("solArchive2_16"));
                if (d.getBoolean("solar5")) solar5 = true;
            }
            for (ServerPlayer dst : group) {
                if (dst.isCreative() || dst.isSpectator()) continue;
                var d = persistent(dst);
                int ma = mergeBitmask(d.getInt("solArchive2_16"), archive);
                if (ma != d.getInt("solArchive2_16")) d.putInt("solArchive2_16", ma);
                if (solar5 && !d.getBoolean("solar5")) d.putBoolean("solar5", true);
            }
        }
    }

    private static void syncGroup(List<ServerPlayer> group) {
        if (group.size() < 2) return;
        MinecraftServer server = group.getFirst().server;
        if (server.getScoreboard().getObjective("td") == null) return;

        Map<Integer, List<ServerPlayer>> byStage = new HashMap<>();
        for (ServerPlayer m : group) {
            int td = Sol.score(m, "td").get();
            if (td < 2) continue;
            byStage.computeIfAbsent(td, k -> new ArrayList<>()).add(m);
        }
        for (var entry : byStage.entrySet()) {
            if (entry.getValue().size() >= 2) {
                syncSameStageGroup(entry.getKey(), entry.getValue());
            }
        }
    }

    static void syncFrom(ServerPlayer source) {
        if (source == null || source.server == null || !Sol.ready(source)) return;
        if (source.server.getScoreboard().getObjective("td") == null) return;
        int srcTd = Sol.score(source, "td").get();
        if (srcTd < 2) return;
        List<ServerPlayer> group = new ArrayList<>();
        group.add(source);
        for (ServerPlayer other : source.server.getPlayerList().getPlayers()) {
            if (other == source) continue;
            boolean same = BossRites.isTeamMate(source, other);
            if (shouldSyncPair(same, true, Sol.ready(other), other.isCreative() || other.isSpectator())
                    && samePuzzleStage(srcTd, Sol.score(other, "td").get())) {
                group.add(other);
            }
        }
        syncSameStageGroup(srcTd, group);
    }

    static void syncServer(MinecraftServer server) {
        if (server == null || server.getScoreboard().getObjective("td") == null) return;
        List<ServerPlayer> players = server.getPlayerList().getPlayers();
        if (players.size() < 2) return;
        Set<UUID> visited = new HashSet<>();
        for (ServerPlayer p : players) {
            if (!Sol.ready(p) || p.isCreative() || p.isSpectator() || !visited.add(p.getUUID())) continue;
            List<ServerPlayer> group = new ArrayList<>();
            group.add(p);
            for (ServerPlayer q : players) {
                if (q == p || visited.contains(q.getUUID())) continue;
                if (shouldSyncPair(BossRites.isTeamMate(p, q), true, Sol.ready(q), q.isCreative() || q.isSpectator())) {
                    visited.add(q.getUUID());
                    group.add(q);
                }
            }
            if (group.size() >= 2) syncGroup(group);
        }
    }

    static void install() {
        NeoForge.EVENT_BUS.addListener((ServerTickEvent.Post ev) -> {
            MinecraftServer s = ev.getServer();
            if (s.getTickCount() % 40 == 0) {
                syncServer(s);
            }
        });
    }
}
