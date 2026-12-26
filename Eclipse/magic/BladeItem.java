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
        boolean saya=sol.SolItems.kiemHonSaya(stack),great=sol.SolItems.kiemHonGreat(stack);
        if(!saya&&!sol.SolItems.kiemHonBlade(stack))return;
        int tier=sol.SolItems.kiemHonTier(stack);
        String id="kiem_hon_"+(saya?"saya":great?"greatsword":"katana")+"_c"+tier;
        var mesh=sol.magic.SolBlockModel.get(id);
        if(mesh==null)return;
        boolean icon=context==ItemDisplayContext.GUI||context==ItemDisplayContext.FIXED||context==ItemDisplayContext.GROUND;
        if(great&&!icon){
            var tag=stack.get(net.minecraft.core.component.DataComponents.CUSTOM_DATA);
            if(tag!=null&&tag.copyTag().getBoolean("sol_ride")){ci.cancel();return;}
        }
        ps.pushPose();
        float scale;
        if(icon){
            // Mesh origin is at the grip (or saya mouth), never the texture centre.
            scale=(context==ItemDisplayContext.GROUND?.70f:1.06f)/Math.max(.1f,mesh.height);
            ps.mulPose(Axis.ZP.rotationDegrees(-43f));
            ps.translate(0,-(mesh.minY+mesh.height*.5f)*scale,0);
        }else if(saya&&!context.firstPerson()){
            // Epic Fight's sheath is rendered in the corrected offhand/chest space.
            // Standard sheath upper cap (mouth) = centre of the native gold collar.
            // Its lower end extends down the hip, opposite to the held blade.
            ps.translate(left?.0014:-.0014,.0586,.07465);
            ps.mulPose(Axis.XP.rotationDegrees(71.91f));
            ps.mulPose(Axis.YP.rotationDegrees(left?-87.25f:87.25f));
            ps.mulPose(Axis.ZP.rotationDegrees(left?145.41f:124.59f));
            scale=1.15f;
        }else if(context.firstPerson()){
            // Apply an explicit grip anchor in ItemRenderer's incoming hand space.
            // Model blade axis +Y replaces the native diagonal sprite axis.
            ps.translate(left?-.07:.07,-.25,-.23);
            ps.mulPose(Axis.YP.rotationDegrees(left?90f:-90f));
            ps.mulPose(Axis.ZP.rotationDegrees(left?20f:-20f));
            if(!great&&!saya)ps.mulPose(Axis.YP.rotationDegrees(180f));
            scale=.90f;
        }else{
            // Vanilla and Epic Fight both use THIRD_PERSON_* here; use their
            // native item-space grip anchor instead of centering the custom mesh.
            ps.translate(0,-.18,.08);
            ps.mulPose(Axis.YP.rotationDegrees(left?90f:-90f));
            ps.mulPose(Axis.ZP.rotationDegrees(left?-10f:10f));
            if(!great&&!saya)ps.mulPose(Axis.YP.rotationDegrees(180f));
            scale=1.15f;
        }
        sol.magic.SolBlockModel.render(id,ps,buf,scale,0f,0f,0f,1.0f,light,false);
        ps.popPose();ci.cancel();
    }
}
