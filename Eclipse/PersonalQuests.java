package sol.mixin;

import java.util.*;
import dev.ftb.mods.ftbquests.quest.*;
import dev.ftb.mods.ftbteams.api.*;
import dev.ftb.mods.ftbteams.api.event.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(value=BaseQuestFile.class,remap=false)
abstract class PersonalQuests {
    @Inject(method="getTeamData",at=@At("HEAD"),cancellable=true)
    private void personal(Player p,CallbackInfoReturnable<Optional<TeamData>> result){
        if(p!=null)result.setReturnValue(Optional.of(((BaseQuestFile)(Object)this).getOrCreateTeamData(p.getUUID())));
    }
    @Inject(method="getOrCreateTeamData(Lnet/minecraft/world/entity/Entity;)Ldev/ftb/mods/ftbquests/quest/TeamData;",at=@At("HEAD"),cancellable=true)
    private void personalEntity(Entity e,CallbackInfoReturnable<TeamData> result){
        if(e instanceof Player p)result.setReturnValue(((BaseQuestFile)(Object)this).getOrCreateTeamData(p.getUUID()));
    }
}

@Mixin(value=ServerQuestFile.class,remap=false)
abstract class PersonalLogin {
    @Redirect(method="playerLoggedIn",at=@At(value="INVOKE",target="Ldev/ftb/mods/ftbquests/quest/ServerQuestFile;getOrCreateTeamData(Ldev/ftb/mods/ftbteams/api/Team;)Ldev/ftb/mods/ftbquests/quest/TeamData;"))
    private TeamData ownLogin(ServerQuestFile file,Team party,PlayerLoggedInAfterTeamEvent event){
        var own=file.getOrCreateTeamData(event.getPlayer().getUUID());
        var old=file.getNullableTeamData(party.getId());
        if(old!=null && old!=own){
            // FTB filters historical claims by the receiving UUID. Never copy shared progress.
            own.mergeClaimedRewards(old);
            own.markDirty();
        }
        return own;
    }
    @Inject(method="playerChangedTeam",at=@At("HEAD"),cancellable=true)
    private void keepPersonal(PlayerChangedTeamEvent event,CallbackInfo ci){ci.cancel();}
    @Inject(method="isPlayerOnTeam",at=@At("HEAD"),cancellable=true)
    private void owner(Player player,TeamData data,CallbackInfoReturnable<Boolean> ci){
        ci.setReturnValue(player.getUUID().equals(data.getTeamId()));
    }
}

@Mixin(value=TeamData.class,remap=false)
abstract class PersonalMembers {
    @Inject(method="getOnlineMembers",at=@At("HEAD"),cancellable=true)
    private void members(CallbackInfoReturnable<Collection<ServerPlayer>> ci){
        var server=net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer();
        if(server==null)return;
        var owner=server.getPlayerList().getPlayer(((TeamData)(Object)this).getTeamId());
        ci.setReturnValue(owner==null?List.of():List.of(owner));
    }
}

@Mixin(targets="dev.ftb.mods.ftbquests.util.FTBQuestsInventoryListener",remap=false)
abstract class PersonalInventory {
    @Redirect(method="detect",at=@At(value="INVOKE",target="Ldev/ftb/mods/ftbteams/api/TeamManager;getTeamForPlayer(Lnet/minecraft/server/level/ServerPlayer;)Ljava/util/Optional;"))
    private static Optional<Team> personalInventory(TeamManager manager,ServerPlayer p){
        return manager.getPlayerTeamForPlayerID(p.getUUID());
    }
}
