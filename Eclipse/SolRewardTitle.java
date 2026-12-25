package sol.mixin;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(targets = "dev.ftb.mods.ftbquests.quest.reward.CommandReward", remap = false)
abstract class SolRewardTitle {
    @Shadow public String command;
    @Inject(method = "getAltTitle()Lnet/minecraft/network/chat/MutableComponent;", at = @At("HEAD"), cancellable = true)
    private void sol$title(CallbackInfoReturnable<MutableComponent> cir) {
        String label = sol.RewardTitle.label(command);
        if (label != null) cir.setReturnValue(Component.literal(label));
    }
}
