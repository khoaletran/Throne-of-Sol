package sol;

import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Optional bridge to FTB Teams & FTB Quests.
 * NEVER load this class unless ModList.get().isLoaded("ftbteams"/"ftbquests").
 */
final class FtbCompat {
    static void sendTeam(ServerPlayer p) {
        var api = dev.ftb.mods.ftbteams.api.FTBTeamsAPI.api();
        if (!api.isManagerLoaded()) return;
        api.getManager().getTeamForPlayer(p).ifPresent(team -> {
            StringBuilder out = new StringBuilder("@team|").append(team.getShortName().replace("|", " "));
            for (UUID id : team.getMembers()) {
                var member = p.server.getPlayerList().getPlayer(id);
                String name = member == null
                    ? p.server.getProfileCache().get(id).map(com.mojang.authlib.GameProfile::getName).orElse(id.toString().substring(0, 8))
                    : member.getGameProfile().getName();
                out.append("|").append(id).append(",").append(name);
                if (member != null) {
                    out.append(",").append(Sol.score(member, "rank").get())
                       .append(",").append(Sol.score(member, "race").get())
                       .append(",").append((int) member.getHealth())
                       .append(",").append((int) member.getMaxHealth());
                }
            }
            PacketDistributor.sendToPlayer(p, new Sol.Sync(out.toString()));
        });
    }

    static void openTeamsGui() {
        dev.ftb.mods.ftbteams.net.OpenGUIMessage.sendToServer();
    }

    static void openQuestsGui() {
        dev.ftb.mods.ftbquests.client.ClientQuestFile.openGui();
    }
}
