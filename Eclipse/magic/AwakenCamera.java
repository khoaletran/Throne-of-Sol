package sol.mixin;

import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
abstract class AwakenCamera {
    @Shadow protected abstract void setPosition(double x,double y,double z);
    @Shadow protected abstract void setRotation(float yaw,float pitch);
    @Shadow private boolean detached;
    @Inject(method="setup",at=@At("TAIL"))
    private void solFrame(BlockGetter level,Entity actor,boolean third,boolean reverse,float pt,CallbackInfo ci){
        var v=sol.magic.AwakenFilm.view(actor,pt,(Camera)(Object)this);
        if(v==null)return;
        detached=true;
        setPosition(v.pos().x,v.pos().y,v.pos().z);
        setRotation(v.yaw(),v.pitch());
    }
}
