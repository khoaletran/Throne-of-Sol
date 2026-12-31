package sol.mixin;

import dev.ftb.mods.ftbquests.client.ClientQuestFile;
import dev.ftb.mods.ftbquests.quest.TeamData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(value=ClientQuestFile.class,remap=false)
abstract class PersonalClient {
    @Inject(method="getOrCreateTeamData(Lnet/minecraft/world/entity/Entity;)Ldev/ftb/mods/ftbquests/quest/TeamData;",at=@At("HEAD"),cancellable=true)
    private void own(Entity entity,CallbackInfoReturnable<TeamData> ci){
        if(entity instanceof Player p)ci.setReturnValue(((ClientQuestFile)(Object)this).getOrCreateTeamData(p.getUUID()));
    }
    @Inject(method="isPlayerOnTeam",at=@At("HEAD"),cancellable=true)
    private void owner(Player p,TeamData data,CallbackInfoReturnable<Boolean> ci){
        ci.setReturnValue(p.getUUID().equals(data.getTeamId()));
    }
}

@Mixin(value=yesman.epicfight.client.events.engine.RenderEngine.class,remap=false)
abstract class BowHands {
    // Let vanilla handle both hands during bow use, preserving the active stack and pull predicates.
    @Inject(method="epicfight$renderHand",at=@At("HEAD"),cancellable=true,require=0)
    private void bow(net.neoforged.neoforge.client.event.RenderHandEvent event,CallbackInfo ci){
        var p=net.minecraft.client.Minecraft.getInstance().player;
        if(p!=null&&p.isUsingItem()&&p.getUseItem().getItem() instanceof net.minecraft.world.item.BowItem)ci.cancel();
        // Route only this main hand through BladeItem. Epic Fight still owns pose and combat.
        if(p!=null&&event.getHand()==net.minecraft.world.InteractionHand.MAIN_HAND
            &&sol.SolItems.isPlanetaryKatana(event.getItemStack()))ci.cancel();
    }
}
