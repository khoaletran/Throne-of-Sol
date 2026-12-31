package sol.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sol.BossRevive;

@Mixin(ServerGamePacketListenerImpl.class)
abstract class BossReviveGuard {
    @Shadow public ServerPlayer player;
    // Only the server's selected party member may move the spectator camera.
    @Inject(method={"handleTeleportToEntityPacket","handleContainerClick","handlePlayerAction"},at=@At("HEAD"),cancellable=true)
    private void solBlockWhileDown(CallbackInfo ci){
        if(player.server.isSameThread()&&BossRevive.busy(player))ci.cancel();
    }
}
