package sol.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Apply after animation libraries have finished setting up the skeleton.
@Mixin(LivingEntityRenderer.class)
abstract class SpellPose {
    @Inject(method="render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
        at=@At(value="INVOKE",target="Lcom/mojang/blaze3d/vertex/PoseStack;pushPose()V",ordinal=0,shift=At.Shift.AFTER))
    private void solLift(LivingEntity entity,float yaw,float pt,PoseStack ps,MultiBufferSource buf,int light,CallbackInfo ci){
        if(entity instanceof net.minecraft.client.player.AbstractClientPlayer)
            ps.translate(0,sol.magic.AwakenFilm.lift(entity,pt),0);
    }
    @Inject(method="render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
        at=@At(value="INVOKE", target="Lnet/minecraft/client/model/EntityModel;renderToBuffer(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;III)V"))
    private void solPose(LivingEntity entity,float yaw,float pt,PoseStack ps,MultiBufferSource buffers,int light,CallbackInfo ci) {
        if(((LivingEntityRenderer<?,?>)(Object)this).getModel() instanceof PlayerModel<?> model)
            sol.magic.SpellMotion.pose(model,entity,entity.tickCount+pt);
    }
}

@Mixin(net.minecraft.client.renderer.ItemInHandRenderer.class)
abstract class SpellHand {
    @Inject(method="renderArmWithItem", at=@At(value="INVOKE",target="Lcom/mojang/blaze3d/vertex/PoseStack;pushPose()V",ordinal=0,shift=At.Shift.AFTER))
    private void solHand(net.minecraft.client.player.AbstractClientPlayer player,float partial,float pitch,
            net.minecraft.world.InteractionHand hand,float swing,net.minecraft.world.item.ItemStack stack,float equip,
            PoseStack ps,MultiBufferSource buf,int light,CallbackInfo ci){
        sol.magic.SpellMotion.hand(player,hand,ps,partial);
    }
}
