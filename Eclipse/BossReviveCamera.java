package sol.mixin;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;
import sol.BossReviveHud;

@Mixin(Camera.class)
abstract class BossReviveCamera {
    @ModifyArgs(method="setup",at=@At(value="INVOKE",target="Lnet/minecraft/client/Camera;setRotation(FF)V",ordinal=0),require=0)
    private void solOrbit(Args args){
        if(!BossReviveHud.watching())return;
        args.set(0,(float)args.get(0)+BossReviveHud.yaw());
        args.set(1,Math.clamp((float)args.get(1)+BossReviveHud.pitch(),-89f,89f));
    }
}
