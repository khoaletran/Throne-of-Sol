package sol;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.authlib.GameProfile;
import java.util.*;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Native standalone party/team system for Throne of Sol (solrpg).
 * Stored in overworld SavedData ("sol_party") — zero external mod dependencies.
 */
public final class SolParty extends SavedData {
    private static final String DATA_NAME = "sol_party";
    private static final int MAX_MEMBERS = 8;
    private static final long INVITE_TTL_TICKS = 1200L; // 60 seconds

    public static final class Party {
        public final UUID id;
        public String name;
        public UUID leader;
        public final LinkedHashSet<UUID> members = new LinkedHashSet<>();
        public boolean friendlyFire = false;

        Party(UUID id, String name, UUID leader, boolean friendlyFire) {
            this.id = id;
            this.name = clean(name);
            this.leader = leader;
            this.friendlyFire = friendlyFire;
        }
    }

    private final Map<UUID, Party> parties = new LinkedHashMap<>();
    private final Map<UUID, UUID> byPlayer = new HashMap<>();

    // Transient invites: inviteeUUID -> (partyId -> expireGameTime)
    private static final Map<UUID, Map<UUID, Invite>> INVITES = new HashMap<>();
    private record Invite(UUID partyId, String partyName, String inviterName, long expiresAt) {}

    private static boolean installed = false;

    public SolParty() {}

    public static void install() {
        if (installed) return;
        installed = true;
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.server.ServerStoppedEvent ev) -> INVITES.clear());
        NeoForge.EVENT_BUS.addListener((LivingIncomingDamageEvent ev) -> {
            if (!(ev.getEntity() instanceof ServerPlayer target)) return;
            Entity src = ev.getSource().getEntity();
            ServerPlayer attacker = resolvePlayer(src);
            if (attacker == null) attacker = resolvePlayer(ev.getSource().getDirectEntity());
            if (attacker != null && blocksFriendlyFire(attacker, target)) {
                ev.setCanceled(true);
            }
        });
    }

    private static ServerPlayer resolvePlayer(Entity e) {
        if (e instanceof ServerPlayer sp) return sp;
        if (e instanceof OwnableEntity own && own.getOwner() instanceof ServerPlayer sp) return sp;
        if (e instanceof Projectile proj && proj.getOwner() instanceof ServerPlayer sp) return sp;
        return null;
    }

    private static String clean(String s) {
        if (s == null) return "Tổ Đội";
        String out = s.replace("|", " ").replace(",", " ").trim();
        if (out.isEmpty()) return "Tổ Đội";
        return out.length() > 28 ? out.substring(0, 28) : out;
    }

    public static SolParty get(MinecraftServer server) {
        var storage = server.overworld().getDataStorage();
        return storage.computeIfAbsent(
            new SavedData.Factory<>(SolParty::new, SolParty::load, null),
            DATA_NAME
        );
    }

    private static SolParty load(CompoundTag root, HolderLookup.Provider registries) {
        SolParty data = new SolParty();
        ListTag list = root.getList("parties", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag pt = list.getCompound(i);
            try {
                UUID id = UUID.fromString(pt.getString("id"));
                UUID leader = UUID.fromString(pt.getString("leader"));
                String name = pt.getString("name");
                boolean ff = pt.getBoolean("ff");
                Party party = new Party(id, name, leader, ff);
                ListTag mems = pt.getList("members", Tag.TAG_STRING);
                for (int j = 0; j < mems.size(); j++) {
                    UUID mid = UUID.fromString(mems.getString(j));
                    party.members.add(mid);
                }
                party.members.add(leader);
                if (!party.members.isEmpty()) {
                    data.parties.put(id, party);
                    for (UUID mid : party.members) {
                        data.byPlayer.put(mid, id);
                    }
                }
            } catch (IllegalArgumentException ignored) {}
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag root, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        for (Party party : parties.values()) {
            CompoundTag pt = new CompoundTag();
            pt.putString("id", party.id.toString());
            pt.putString("name", party.name);
            pt.putString("leader", party.leader.toString());
            pt.putBoolean("ff", party.friendlyFire);
            ListTag mems = new ListTag();
            for (UUID mid : party.members) {
                mems.add(StringTag.valueOf(mid.toString()));
            }
            pt.put("members", mems);
            list.add(pt);
        }
        root.put("parties", list);
        return root;
    }

    public static Party partyOf(MinecraftServer server, UUID playerId) {
        if (server == null || playerId == null) return null;
        SolParty data = get(server);
        UUID pid = data.byPlayer.get(playerId);
        return pid == null ? null : data.parties.get(pid);
    }

    public static boolean sameParty(ServerPlayer a, ServerPlayer b) {
        if (a == null || b == null || a == b || a.getUUID().equals(b.getUUID())) return false;
        Party pa = partyOf(a.server, a.getUUID());
        return pa != null && pa.members.contains(b.getUUID());
    }

    public static boolean blocksFriendlyFire(ServerPlayer attacker, ServerPlayer target) {
        if (attacker == null || target == null || attacker == target || attacker.getUUID().equals(target.getUUID())) {
            return false;
        }
        Party pa = partyOf(attacker.server, attacker.getUUID());
        return pa != null && pa.members.contains(target.getUUID()) && !pa.friendlyFire;
    }

    public static Set<UUID> membersOf(ServerPlayer p) {
        if (p == null) return Set.of();
        Party pa = partyOf(p.server, p.getUUID());
        return pa == null ? Set.of() : Collections.unmodifiableSet(pa.members);
    }

    private static void pruneInvites(MinecraftServer server, UUID targetId) {
        Map<UUID, Invite> map = INVITES.get(targetId);
        if (map == null) return;
        long now = server.overworld().getGameTime();
        SolParty data = get(server);
        map.entrySet().removeIf(e -> e.getValue().expiresAt <= now || !data.parties.containsKey(e.getKey()));
        if (map.isEmpty()) INVITES.remove(targetId);
    }

    private static String playerName(MinecraftServer server, UUID id) {
        ServerPlayer online = server.getPlayerList().getPlayer(id);
        if (online != null) return online.getGameProfile().getName();
        return server.getProfileCache().get(id).map(GameProfile::getName).orElse(id.toString().substring(0, 8));
    }

    private static void msg(ServerPlayer p, String text) {
        p.displayClientMessage(Component.literal(text), false);
    }

    private static void broadcast(MinecraftServer server, Party party, String text) {
        Component c = Component.literal(text);
        for (UUID mid : party.members) {
            ServerPlayer m = server.getPlayerList().getPlayer(mid);
            if (m != null) m.displayClientMessage(c, false);
        }
    }

    private static void syncParty(MinecraftServer server, Party party) {
        if (party == null) return;
        for (UUID mid : party.members) {
            ServerPlayer m = server.getPlayerList().getPlayer(mid);
            if (m != null) sendState(m);
        }
    }

    public static boolean create(ServerPlayer leader, String customName) {
        SolParty data = get(leader.server);
        if (data.byPlayer.containsKey(leader.getUUID())) {
            msg(leader, "§e[Tổ Đội] Bạn đã ở trong một tổ đội.");
            return false;
        }
        String name = (customName == null || customName.isBlank())
            ? "Tổ Đội " + leader.getGameProfile().getName()
            : customName;
        Party party = new Party(UUID.randomUUID(), name, leader.getUUID(), false);
        party.members.add(leader.getUUID());
        data.parties.put(party.id, party);
        data.byPlayer.put(leader.getUUID(), party.id);
        INVITES.remove(leader.getUUID());
        data.setDirty();
        msg(leader, "§a[Tổ Đội] Đã tạo tổ đội: §e" + party.name);
        sendState(leader);
        return true;
    }

    public static boolean invite(ServerPlayer inviter, ServerPlayer target) {
        if (inviter == target || inviter.getUUID().equals(target.getUUID())) {
            msg(inviter, "§e[Tổ Đội] Không thể tự mời chính mình.");
            return false;
        }
        SolParty data = get(inviter.server);
        if (data.byPlayer.containsKey(target.getUUID())) {
            msg(inviter, "§e[Tổ Đội] " + target.getGameProfile().getName() + " đã ở trong tổ đội khác.");
            return false;
        }
        Party party = partyOf(inviter.server, inviter.getUUID());
        if (party == null) {
            if (!create(inviter, null)) return false;
            party = partyOf(inviter.server, inviter.getUUID());
        }
        if (party.members.size() >= MAX_MEMBERS) {
            msg(inviter, "§e[Tổ Đội] Tổ đội đã đủ " + MAX_MEMBERS + " thành viên.");
            return false;
        }
        long exp = inviter.server.overworld().getGameTime() + INVITE_TTL_TICKS;
        INVITES.computeIfAbsent(target.getUUID(), k -> new LinkedHashMap<>())
            .put(party.id, new Invite(party.id, party.name, inviter.getGameProfile().getName(), exp));

        msg(inviter, "§a[Tổ Đội] Đã gửi lời mời tới §e" + target.getGameProfile().getName());
        final UUID partyId = party.id;
        MutableComponent accept = Component.literal("[Chấp nhận]")
            .withStyle(s -> s.withColor(ChatFormatting.GREEN).withBold(true)
                .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/solparty accept " + partyId)));
        MutableComponent decline = Component.literal("[Từ chối]")
            .withStyle(s -> s.withColor(ChatFormatting.RED).withBold(true)
                .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/solparty decline " + partyId)));
        target.displayClientMessage(
            Component.literal("§e[Tổ Đội] §f" + inviter.getGameProfile().getName() + " mời bạn vào §e" + party.name + " §f")
                .append(accept).append(" ").append(decline),
            false
        );
        sendState(target);
        sendState(inviter);
        return true;
    }

    public static boolean accept(ServerPlayer target, UUID partyIdOrNull) {
        MinecraftServer server = target.server;
        SolParty data = get(server);
        if (data.byPlayer.containsKey(target.getUUID())) {
            target.sendSystemMessage(Component.translatable("solrpg.party.already_in"));
            return false;
        }
        pruneInvites(server, target.getUUID());
        Map<UUID, Invite> map = INVITES.get(target.getUUID());
        if (map == null || map.isEmpty()) {
            target.sendSystemMessage(Component.translatable("solrpg.party.no_invite"));
            return false;
        }
        if (partyIdOrNull != null && !map.containsKey(partyIdOrNull)) {
            target.sendSystemMessage(Component.translatable("solrpg.party.invite_expired"));
            sendState(target);
            return false;
        }
        UUID chosen = partyIdOrNull != null
            ? partyIdOrNull
            : map.keySet().iterator().next();
        Party party = data.parties.get(chosen);
        if (party == null) {
            map.remove(chosen);
            target.sendSystemMessage(Component.translatable("solrpg.party.disbanded"));
            sendState(target);
            return false;
        }
        if (party.members.size() >= MAX_MEMBERS) {
            map.remove(chosen);
            target.sendSystemMessage(Component.translatable("solrpg.party.full"));
            sendState(target);
            return false;
        }
        party.members.add(target.getUUID());
        data.byPlayer.put(target.getUUID(), party.id);
        INVITES.remove(target.getUUID());
        data.setDirty();
        for (UUID mid : party.members) {
            ServerPlayer m = server.getPlayerList().getPlayer(mid);
            if (m != null) m.sendSystemMessage(Component.translatable("solrpg.party.joined", target.getGameProfile().getName()));
        }
        syncParty(server, party);
        return true;
    }

    public static boolean decline(ServerPlayer target, UUID partyIdOrNull) {
        MinecraftServer server = target.server;
        pruneInvites(server, target.getUUID());
        Map<UUID, Invite> map = INVITES.get(target.getUUID());
        if (map == null || map.isEmpty()) {
            target.sendSystemMessage(Component.translatable("solrpg.party.no_invite"));
            return false;
        }
        UUID chosen = partyIdOrNull != null ? partyIdOrNull : map.keySet().iterator().next();
        if (map.remove(chosen) == null) {
            target.sendSystemMessage(Component.translatable("solrpg.party.invite_expired"));
            sendState(target);
            return false;
        }
        if (map.isEmpty()) INVITES.remove(target.getUUID());
        target.sendSystemMessage(Component.translatable("solrpg.party.declined"));
        sendState(target);
        return true;
    }

    public static boolean leave(ServerPlayer p) {
        MinecraftServer server = p.server;
        SolParty data = get(server);
        Party party = partyOf(server, p.getUUID());
        if (party == null) {
            p.sendSystemMessage(Component.translatable("solrpg.party.no_party"));
            return false;
        }
        party.members.remove(p.getUUID());
        data.byPlayer.remove(p.getUUID());
        p.sendSystemMessage(Component.translatable("solrpg.party.left", party.name));
        if (party.members.isEmpty()) {
            data.parties.remove(party.id);
        } else {
            if (party.leader.equals(p.getUUID())) {
                party.leader = party.members.stream()
                    .filter(id -> server.getPlayerList().getPlayer(id) != null)
                    .findFirst()
                    .orElse(party.members.iterator().next());
                for (UUID mid : party.members) {
                    ServerPlayer m = server.getPlayerList().getPlayer(mid);
                    if (m != null) m.sendSystemMessage(Component.translatable("solrpg.party.leader_left", p.getGameProfile().getName(), playerName(server, party.leader)));
                }
            } else {
                for (UUID mid : party.members) {
                    ServerPlayer m = server.getPlayerList().getPlayer(mid);
                    if (m != null) m.sendSystemMessage(Component.translatable("solrpg.party.member_left", p.getGameProfile().getName()));
                }
            }
            syncParty(server, party);
        }
        data.setDirty();
        sendState(p);
        return true;
    }

    public static boolean kick(ServerPlayer leader, UUID targetId) {
        MinecraftServer server = leader.server;
        SolParty data = get(server);
        Party party = partyOf(server, leader.getUUID());
        if (party == null || !party.leader.equals(leader.getUUID())) {
            msg(leader, "§c[Tổ Đội] Chỉ đội trưởng mới được mời thành viên ra.");
            return false;
        }
        if (leader.getUUID().equals(targetId) || !party.members.remove(targetId)) {
            return false;
        }
        data.byPlayer.remove(targetId);
        data.setDirty();
        String name = playerName(server, targetId);
        ServerPlayer target = server.getPlayerList().getPlayer(targetId);
        if (target != null) {
            msg(target, "§c[Tổ Đội] Bạn đã bị mời ra khỏi §e" + party.name);
            sendState(target);
        }
        broadcast(server, party, "§e[Tổ Đội] §f" + name + " đã bị mời ra khỏi tổ đội.");
        syncParty(server, party);
        return true;
    }

    public static boolean transfer(ServerPlayer leader, UUID targetId) {
        MinecraftServer server = leader.server;
        SolParty data = get(server);
        Party party = partyOf(server, leader.getUUID());
        if (party == null || !party.leader.equals(leader.getUUID())) {
            msg(leader, "§c[Tổ Đội] Chỉ đội trưởng mới được chuyển quyền.");
            return false;
        }
        if (leader.getUUID().equals(targetId) || !party.members.contains(targetId)) {
            return false;
        }
        party.leader = targetId;
        data.setDirty();
        broadcast(server, party, "§6[Tổ Đội] §e" + playerName(server, targetId) + "§6 trở thành đội trưởng mới!");
        syncParty(server, party);
        return true;
    }

    public static boolean disband(ServerPlayer leader) {
        MinecraftServer server = leader.server;
        SolParty data = get(server);
        Party party = partyOf(server, leader.getUUID());
        if (party == null || !party.leader.equals(leader.getUUID())) {
            msg(leader, "§c[Tổ Đội] Chỉ đội trưởng mới được giải tán tổ đội.");
            return false;
        }
        List<UUID> oldMembers = new ArrayList<>(party.members);
        for (UUID mid : oldMembers) data.byPlayer.remove(mid);
        data.parties.remove(party.id);
        data.setDirty();
        for (UUID mid : oldMembers) {
            ServerPlayer m = server.getPlayerList().getPlayer(mid);
            if (m != null) {
                msg(m, "§c[Tổ Đội] Tổ đội §e" + party.name + "§c đã giải tán.");
                sendState(m);
            }
        }
        return true;
    }

    public static boolean setFriendlyFire(ServerPlayer leader, boolean ff) {
        MinecraftServer server = leader.server;
        SolParty data = get(server);
        Party party = partyOf(server, leader.getUUID());
        if (party == null || !party.leader.equals(leader.getUUID())) {
            msg(leader, "§c[Tổ Đội] Chỉ đội trưởng mới được đổi PvP nội bộ.");
            return false;
        }
        party.friendlyFire = ff;
        data.setDirty();
        broadcast(server, party, "§e[Tổ Đội] Sát thương đồng đội: " + (ff ? "§cBẬT" : "§aTẮT"));
        syncParty(server, party);
        return true;
    }

    public static void sendState(ServerPlayer p) {
        if (p == null || p.server == null) return;
        MinecraftServer server = p.server;
        pruneInvites(server, p.getUUID());
        SolParty data = get(server);
        Party party = partyOf(server, p.getUUID());
        StringBuilder out = new StringBuilder("@team|");
        if (party == null) {
            out.append("solo||").append(p.getUUID()).append("|0");
            Map<UUID, Invite> map = INVITES.get(p.getUUID());
            if (map != null) {
                for (Invite inv : map.values()) {
                    out.append("|I,").append(inv.partyId)
                       .append(",").append(clean(inv.partyName))
                       .append(",").append(clean(inv.inviterName));
                }
            }
        } else {
            out.append("party|").append(clean(party.name))
               .append("|").append(party.leader)
               .append("|").append(party.friendlyFire ? "1" : "0");
            for (UUID mid : party.members) {
                ServerPlayer m = server.getPlayerList().getPlayer(mid);
                String name = m != null ? m.getGameProfile().getName() : playerName(server, mid);
                out.append("|M,").append(mid).append(",").append(clean(name));
                if (m != null) {
                    out.append(",1,").append(Sol.score(m, "rank").get())
                       .append(",").append(Sol.score(m, "race").get())
                       .append(",").append((int) m.getHealth())
                       .append(",").append((int) m.getMaxHealth());
                } else {
                    out.append(",0,0,0,0,0");
                }
            }
            for (ServerPlayer other : server.getPlayerList().getPlayers()) {
                if (!data.byPlayer.containsKey(other.getUUID())) {
                    out.append("|O,").append(other.getUUID())
                       .append(",").append(clean(other.getGameProfile().getName()));
                }
            }
        }
        PacketDistributor.sendToPlayer(p, new Sol.Sync(out.toString()));
    }

    public static void handleUiAction(ServerPlayer p, String raw) {
        if (raw == null) return;
        try {
            if (raw.equals("party:create")) {
                create(p, null);
            } else if (raw.equals("party:leave")) {
                leave(p);
            } else if (raw.equals("party:disband")) {
                disband(p);
            } else if (raw.equals("party:ff")) {
                Party party = partyOf(p.server, p.getUUID());
                if (party != null) setFriendlyFire(p, !party.friendlyFire);
            } else if (raw.startsWith("party:invite:")) {
                UUID tid = UUID.fromString(raw.substring("party:invite:".length()));
                ServerPlayer target = p.server.getPlayerList().getPlayer(tid);
                if (target != null) invite(p, target);
                else msg(p, "§e[Tổ Đội] Người chơi đã ngoại tuyến.");
            } else if (raw.startsWith("party:accept:")) {
                accept(p, UUID.fromString(raw.substring("party:accept:".length())));
            } else if (raw.startsWith("party:decline:")) {
                decline(p, UUID.fromString(raw.substring("party:decline:".length())));
            } else if (raw.startsWith("party:kick:")) {
                kick(p, UUID.fromString(raw.substring("party:kick:".length())));
            } else if (raw.startsWith("party:transfer:")) {
                transfer(p, UUID.fromString(raw.substring("party:transfer:".length())));
            }
        } catch (IllegalArgumentException ignored) {}
    }

    public static void registerCommands(CommandDispatcher<CommandSourceStack> d) {
        d.register(
            Commands.literal("solparty")
                .requires(s -> true)
                .then(Commands.literal("create")
                    .executes(ctx -> create(ctx.getSource().getPlayerOrException(), null) ? 1 : 0)
                    .then(Commands.argument("name", StringArgumentType.greedyString())
                        .executes(ctx -> create(ctx.getSource().getPlayerOrException(), StringArgumentType.getString(ctx, "name")) ? 1 : 0)))
                .then(Commands.literal("invite")
                    .then(Commands.argument("player", EntityArgument.player())
                        .executes(ctx -> invite(ctx.getSource().getPlayerOrException(), EntityArgument.getPlayer(ctx, "player")) ? 1 : 0)))
                .then(Commands.literal("accept")
                    .executes(ctx -> accept(ctx.getSource().getPlayerOrException(), null) ? 1 : 0)
                    .then(Commands.argument("id", StringArgumentType.word())
                        .executes(ctx -> {
                            try { return accept(ctx.getSource().getPlayerOrException(), UUID.fromString(StringArgumentType.getString(ctx, "id"))) ? 1 : 0; }
                            catch (IllegalArgumentException e) { return 0; }
                        })))
                .then(Commands.literal("decline")
                    .executes(ctx -> decline(ctx.getSource().getPlayerOrException(), null) ? 1 : 0)
                    .then(Commands.argument("id", StringArgumentType.word())
                        .executes(ctx -> {
                            try { return decline(ctx.getSource().getPlayerOrException(), UUID.fromString(StringArgumentType.getString(ctx, "id"))) ? 1 : 0; }
                            catch (IllegalArgumentException e) { return 0; }
                        })))
                .then(Commands.literal("leave")
                    .executes(ctx -> leave(ctx.getSource().getPlayerOrException()) ? 1 : 0))
                .then(Commands.literal("kick")
                    .then(Commands.argument("player", EntityArgument.player())
                        .executes(ctx -> kick(ctx.getSource().getPlayerOrException(), EntityArgument.getPlayer(ctx, "player").getUUID()) ? 1 : 0)))
                .then(Commands.literal("transfer")
                    .then(Commands.argument("player", EntityArgument.player())
                        .executes(ctx -> transfer(ctx.getSource().getPlayerOrException(), EntityArgument.getPlayer(ctx, "player").getUUID()) ? 1 : 0)))
                .then(Commands.literal("disband")
                    .executes(ctx -> disband(ctx.getSource().getPlayerOrException()) ? 1 : 0))
                .then(Commands.literal("ff")
                    .then(Commands.literal("on").executes(ctx -> setFriendlyFire(ctx.getSource().getPlayerOrException(), true) ? 1 : 0))
                    .then(Commands.literal("off").executes(ctx -> setFriendlyFire(ctx.getSource().getPlayerOrException(), false) ? 1 : 0)))
                .then(Commands.literal("info")
                    .executes(ctx -> {
                        ServerPlayer p = ctx.getSource().getPlayerOrException();
                        Party party = partyOf(p.server, p.getUUID());
                        if (party == null) {
                            msg(p, "§7[Tổ Đội] Bạn chưa ở trong tổ đội nào.");
                        } else {
                            msg(p, "§6[Tổ Đội] §e" + party.name + " §7(" + party.members.size() + "/" + MAX_MEMBERS + ", PvP: " + (party.friendlyFire ? "BẬT" : "TẮT") + ")");
                            for (UUID mid : party.members) {
                                String star = mid.equals(party.leader) ? "§6★ " : "§7• ";
                                msg(p, star + "§f" + playerName(p.server, mid));
                            }
                        }
                        return 1;
                    }))
        );
    }
}
