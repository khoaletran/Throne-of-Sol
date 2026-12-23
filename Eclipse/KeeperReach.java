package sol.mixin;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Mob.class)
abstract class KeeperReach {
    @Inject(method="getAttackBoundingBox",at=@At("RETURN"),cancellable=true)
    private void sol$reach(CallbackInfoReturnable<AABB> out){
        var m=(Mob)(Object)this;
        int scale=sol.Campaign116.size(m);
        if(scale>1)out.setReturnValue(out.getReturnValue().inflate(.8*(scale-1),.35*(scale-1),.8*(scale-1)));
    }
}
