package sol.mixin;
import net.minecraft.world.entity.Entity;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sol.BossReviveHud;

@Mixin(Entity.class)
abstract class BossReviveMouse {
    @Inject(method="turn",at=@At("HEAD"),cancellable=true)
    private void solTurn(double dx,double dy,CallbackInfo ci){
        if(BossReviveHud.watching()&&(Object)this==Minecraft.getInstance().player){
            BossReviveHud.orbit(dx,dy);ci.cancel();
        }
    }
}
