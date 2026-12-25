package sol.mixin;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(targets="com.awakenedmod.awakened.content.sun.Solar",remap=false)
abstract class SolarLink {
    // The original exposure method still applies the Personal Sun floor.
    @Inject(method={"realAmbient","openSunlight"},at=@At("HEAD"),cancellable=true,require=0)
    private static void sol$light(ServerPlayer p,CallbackInfoReturnable<Float> result){
        float f=sol.Climate.sunlight(p.level(),p.blockPosition().above());
        if(f>=0)result.setReturnValue(f);
    }
}
