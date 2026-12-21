package sol.mixin;

import net.minecraft.client.*;
import net.minecraft.client.renderer.*;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(value=LevelRenderer.class,priority=1550)
abstract class Firmament {
    @Inject(method="renderSky",at=@At("HEAD"),cancellable=true)
    private void sol$sky(Matrix4f view,Matrix4f proj,float partial,Camera camera,boolean foggy,Runnable fog,CallbackInfo ci){
        int i=sol.Climate.world(Minecraft.getInstance().level);
        if(i<0||i==7)return;
        ci.cancel();
        fog.run();
        if(!foggy&&camera.getFluidInCamera()==net.minecraft.world.level.material.FogType.NONE)
            sol.PlanetSky.draw(view,partial,camera,i);
    }
    @Inject(method="renderSky",at=@At("TAIL"))
    private void sol$forest(Matrix4f view,Matrix4f proj,float partial,Camera camera,boolean foggy,Runnable fog,CallbackInfo ci){
        var l=Minecraft.getInstance().level;
        if(l!=null&&l.dimension()==net.minecraft.world.level.Level.OVERWORLD&&!foggy&&camera.getFluidInCamera()==net.minecraft.world.level.material.FogType.NONE
                &&sol.Climate.forest(camera.getBlockPosition()))sol.PlanetSky.forest(view,partial);
    }
    @Inject(method="renderClouds",at=@At("HEAD"),cancellable=true)
    private void sol$cloud(CallbackInfo ci){
        int i=sol.Climate.world(Minecraft.getInstance().level);
        if(i>=0&&i!=7)ci.cancel();
    }
}

@Mixin(DimensionSpecialEffects.class)
abstract class PlanetClouds {
    @Inject(method="getCloudHeight",at=@At("HEAD"),cancellable=true)
    private void sol$hide(CallbackInfoReturnable<Float> result){
        var m=Minecraft.getInstance();
        if(m==null||m.level==null)return;
        int i=sol.Climate.world(m.level);
        if(i>=0&&(i!=7||m.player!=null&&sol.Climate.forest(m.player.blockPosition())))result.setReturnValue(Float.NaN);
    }
}
