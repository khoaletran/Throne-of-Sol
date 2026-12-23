package sol.magic;

import java.util.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import sol.SolItems;

/**
 * Server-authoritative Ấn Chuyển Mệnh (Seal of Shifting Fate) reroll transaction.
 * - Requires full current power unlocked (5/5 or 4/4 for Beast powers), NOT Lv30 / 92 skills.
 * - Requires 10s continuous out-of-combat, no active cast/domain, alive, not spectator.
 * - Two-step confirm: right-click opens confirmation modal with pool & odds (no consumption, no RNG).
 * - Atomic confirm: re-validates everything, locks reroll, picks non-current power, switches power
 *   preserving level/XP/points/mana/cooldowns, persists NBT immediately, shrinks seal by 1.
 */
public final class FateSealServer {
    public static boolean qaExpandPool = false;

    public static void install() {
        NeoForge.EVENT_BUS.addListener((LivingDamageEvent.Post ev) -> {
            if (ev.getEntity() instanceof ServerPlayer victim) {
                SolPlayerMagic.markCombat(victim);
            }
            if (ev.getSource().getEntity() instanceof ServerPlayer attacker) {
                SolPlayerMagic.markCombat(attacker);
            }
        });
    }

    public static List<SolMagicRegistry.PowerSpec> eligiblePool(ServerPlayer p) {
        String current = SolPlayerMagic.getPowerId(p);
        List<SolMagicRegistry.PowerSpec> source;
        if (qaExpandPool) {
            source = new ArrayList<>();
            for (String id : List.of("sol_cat_khong_gian", "sol_trong_luc", "sol_fenrir")) {
                SolMagicRegistry.PowerSpec ps = SolMagicRegistry.power(id);
                if (ps != null) source.add(ps);
            }
        } else {
            source = SolMagicRegistry.readyPowers();
        }
        List<SolMagicRegistry.PowerSpec> out = new ArrayList<>();
        for (SolMagicRegistry.PowerSpec ps : source) {
            if (!ps.id().equals(current)) out.add(ps);
        }
        return out;
    }

    private static String validate(ServerPlayer p, boolean checkItem, InteractionHand hand) {
        if (!p.isAlive() || p.isSpectator()) return "Không thể dùng lúc này.";
        if (!NearDeathAwakening.allowsAwakening(p, false)) return "Hãy hoàn thành huấn luyện với Kael trước khi dùng Ấn.";
        if (SolPlayerMagic.hasPower(p) && !SolPlayerMagic.isCurrentPowerComplete(p)) {
            SolMagicRegistry.PowerSpec cur = SolMagicRegistry.power(SolPlayerMagic.getPowerId(p));
            String pname = cur != null ? cur.name() : SolPlayerMagic.getPowerId(p);
            return "Cần mở hết chiêu của bộ " + pname + " trước khi dùng Ấn.";
        }
        long cdLeft = SolPlayerMagic.combatCooldownTicksLeft(p);
        if (cdLeft > 0) {
            return "Đang trong giao tranh — chờ " + ((cdLeft + 19) / 20) + "s.";
        }
        if (CutSpaceServer.hasActiveCast(p) || GravityServer.hasActiveCast(p)
            || NaturalPowersServer.hasActiveCast(p) || SupernaturalPowersServer.hasActiveCast(p)
            || BeastPowersServer.hasActiveForm(p)
            || V3BodyNuclearSwordServer.hasActiveCast(p) || V3MagnetMatLawDebtServer.hasActiveCast(p)) {
            return "Hãy thu hồi kỹ năng/vùng đang hoạt động trước khi đổi bộ.";
        }
        if (SolPlayerMagic.isRerollLocked(p)) {
            return "Đang xử lý chuyển mệnh, vui lòng chờ.";
        }
        if (checkItem) {
            ItemStack st = p.getItemInHand(hand);
            if (!st.is(SolItems.AN_CHUYEN_MENH.get())) {
                return "Cần cầm Ấn Chuyển Mệnh trên tay.";
            }
        }
        return null;
    }

    public static void requestOpen(ServerPlayer p, InteractionHand hand) {
        String err = validate(p, true, hand);
        if (err != null) {
            p.displayClientMessage(Component.literal("§c[Ấn Chuyển Mệnh] " + err), true);
            System.out.printf("[SOL FateSeal] OPEN_REJECTED player=%s reason=%s%n", p.getScoreboardName(), err);
            return;
        }
        boolean hasCur = SolPlayerMagic.hasPower(p);
        SolMagicRegistry.PowerSpec cur = hasCur ? SolMagicRegistry.power(SolPlayerMagic.getPowerId(p)) : null;
        List<SolMagicRegistry.PowerSpec> pool = eligiblePool(p);
        StringBuilder csv = new StringBuilder();
        for (int i = 0; i < pool.size(); i++) {
            if (i > 0) csv.append('|');
            csv.append(pool.get(i).name());
        }
        String curName = hasCur ? (cur != null ? cur.name() : SolPlayerMagic.getPowerId(p)) : "";
        PacketDistributor.sendToPlayer(p, new SolMagicNet.FateConfirmPayload(
            curName,
            csv.toString(),
            hand == InteractionHand.MAIN_HAND
        ));
        System.out.printf("[SOL FateSeal] OPEN_CONFIRM player=%s current=%s poolCount=%d%n",
            p.getScoreboardName(), SolPlayerMagic.getPowerId(p), pool.size());
    }

    public static void confirmReroll(ServerPlayer p, boolean mainHand) {
        InteractionHand hand = mainHand ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
        String err = validate(p, true, hand);
        if (err != null) {
            p.displayClientMessage(Component.literal("§c[Ấn Chuyển Mệnh] " + err), true);
            System.out.printf("[SOL FateSeal] CONFIRM_REJECTED player=%s reason=%s%n", p.getScoreboardName(), err);
            return;
        }
        List<SolMagicRegistry.PowerSpec> pool = eligiblePool(p);
        if (pool.isEmpty()) {
            p.displayClientMessage(Component.literal("§c[Ấn Chuyển Mệnh] Chưa có bộ hợp lệ khác để đổi — không trừ ấn."), true);
            System.out.printf("[SOL FateSeal] CONFIRM_REJECTED player=%s reason=empty_pool%n", p.getScoreboardName());
            return;
        }

        // Atomic lock + pick + clear old casts + persist new power + consume 1 seal
        SolPlayerMagic.lockReroll(p, 40);
        String oldId = SolPlayerMagic.getPowerId(p);
        SolMagicRegistry.PowerSpec oldSpec = SolMagicRegistry.power(oldId);
        int oldColor = oldSpec != null ? oldSpec.themeColor() : 0xA855F7;

        SolMagicRegistry.PowerSpec chosen = pool.get(p.serverLevel().getRandom().nextInt(pool.size()));
        CutSpaceServer.cancelPlayer(p);
        GravityServer.cancelPlayer(p);
        NaturalPowersServer.cancelPlayer(p);
        SupernaturalPowersServer.cancelPlayer(p);
        BeastPowersServer.revert(p);
        SolPlayerMagic.switchPowerKeepProgress(p, chosen.id());

        ItemStack stack = p.getItemInHand(hand);
        stack.shrink(1);

        long seed = p.serverLevel().getRandom().nextLong();
        PacketDistributor.sendToPlayer(p, new SolMagicNet.FateRerollFxPayload(p.getId(), oldColor, chosen.id(), seed, true, String.join(",", pool.stream().map(SolMagicRegistry.PowerSpec::id).toList())));
        PacketDistributor.sendToPlayersNear(
            p.serverLevel(), p, p.getX(), p.getY(), p.getZ(), 48.0,
            new SolMagicNet.FateRerollFxPayload(p.getId(), oldColor, chosen.id(), seed, false, "")
        );
        System.out.printf("[SOL FateSeal] COMMITTED player=%s old=%s new=%s level=%d sealConsumed=1%n",
            p.getScoreboardName(), oldId, chosen.id(), SolPlayerMagic.getLevel(p));
    }
}
