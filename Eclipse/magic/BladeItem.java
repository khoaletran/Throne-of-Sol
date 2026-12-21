package sol.mixin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.client.renderer.*;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.world.item.*;
@Mixin(net.minecraft.client.renderer.entity.ItemRenderer.class)
abstract class BladeItem {
    @Inject(method="render",at=@At("HEAD"),cancellable=true)
    private void blade(ItemStack stack,ItemDisplayContext context,boolean left,PoseStack ps,MultiBufferSource buf,int light,int overlay,net.minecraft.client.resources.model.BakedModel model,CallbackInfo ci){
        if(!stack.is(sol.SolItems.KIEM_LINH_SWORD.get()))return;
        ps.pushPose();
        boolean icon=context==ItemDisplayContext.GUI||context==ItemDisplayContext.FIXED||context==ItemDisplayContext.GROUND;
        float scale;
        if(icon){
            ps.mulPose(Axis.ZP.rotationDegrees(-43f));
            ps.translate(0.0,-0.46,0.0);
            scale=0.48f;
        }else if(context.firstPerson()){
            ps.translate(left?-0.04:0.04,-0.06,0.02);
            ps.mulPose(Axis.YP.rotationDegrees(left?90f:-90f));
            ps.mulPose(Axis.ZP.rotationDegrees(left?20f:-20f));
            ps.translate(0.0,-0.17,0.0);
            scale=0.58f;
        }else{
            ps.mulPose(Axis.XP.rotationDegrees(20f));
            ps.mulPose(Axis.YP.rotationDegrees(left?90f:-90f));
            ps.mulPose(Axis.ZP.rotationDegrees(left?-10f:10f));
            ps.translate(0.0,-0.27,0.0);
            scale=0.92f;
        }
        if(sol.magic.SolBlockModel.get("kiem_linh_cam_tay")!=null){
            sol.magic.SolBlockModel.render("kiem_linh_cam_tay",ps,buf,scale,0f,0f,0f,1.0f,light,false);
        }else{
            sol.magic.Rig.render("blade",ps,buf,"",0,false,icon?.048f:.069f,light);
        }
        ps.popPose();ci.cancel();
    }
}