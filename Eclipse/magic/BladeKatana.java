package sol.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import yesman.epicfight.api.utils.math.MathUtils;
import yesman.epicfight.api.utils.math.OpenMatrix4f;
import yesman.epicfight.client.renderer.patched.item.RenderKatana;
import yesman.epicfight.registry.entries.EpicFightSkillDataKeys;
import yesman.epicfight.skill.SkillSlots;
import yesman.epicfight.world.capabilities.entitypatch.LivingEntityPatch;
import yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch;
import yesman.epicfight.world.capabilities.item.WeaponCapability;

/** Use Epic Fight's actual hand joints and Battojutsu sheath state. */
@Pseudo
@Mixin(value=RenderKatana.class,remap=false)
abstract class BladeKatana {
    @Inject(method="renderItemInHand",at=@At("HEAD"),cancellable=true,require=0)
    private void sol$katana(ItemStack stack, LivingEntityPatch<?> patch, InteractionHand hand,
            OpenMatrix4f[] poses, MultiBufferSource buf, PoseStack ps, int light, float partial, CallbackInfo ci) {
        String pBlade=sol.SolItems.planetaryKatanaSlug(stack);
        boolean planetary=pBlade!=null;
        if(!planetary&&!sol.SolItems.kiemHonKatana(stack))return;
        String blade,saya;
        if(planetary){
            blade=pBlade;
            saya="saya_"+pBlade.substring("katana_".length());
        }else{
            int tier=sol.SolItems.kiemHonTier(stack);
            blade="kiem_hon_katana_c"+tier;
            saya="kiem_hon_saya_c"+tier;
        }
        if(sol.magic.SolBlockModel.get(blade)==null||sol.magic.SolBlockModel.get(saya)==null)return;
        var renderer=(RenderKatana)(Object)this;
        var capability=patch.getHoldingItemCapability(hand);
        boolean showSaya=capability instanceof WeaponCapability weapon
            &&weapon.getCurrentSet(patch)!=null&&weapon.getCurrentSet(patch).shouldRenderSheath().test(patch);
        boolean sheathed=false;
        if(patch instanceof PlayerPatch<?> player){
            var passive=player.getSkill(SkillSlots.WEAPON_PASSIVE);
            if(passive!=null) sheathed=passive.getDataManager().getDataValueOptional(EpicFightSkillDataKeys.SHEATH).orElse(false);
        }
        // Only the native state decides which geometry is visible. Never draw a
        // separate blade near the sheath in the sheathed stance.
        float scale=1.15f;
        boolean left=hand==InteractionHand.OFF_HAND;
        float sign=left?-1f:1f;
        showSaya |= sheathed;
        if(!sheathed){
            ps.pushPose();
            MathUtils.mulStack(ps,renderer.getCorrectionMatrix(patch,hand,poses));
            // Actual native uchigatana grip after its item-space transform.
            // Undo the Tool joint correction, then centre the wrapped grip in the palm.
            ps.translate(0,planetary?-.13:-.213,planetary?0:.098);
            ps.mulPose(Axis.YP.rotationDegrees(-90*sign));
            ps.mulPose(Axis.ZP.rotationDegrees(10*sign));
            // Align the curved blade's cutting edge with the native katana edge.
            ps.mulPose(Axis.YP.rotationDegrees(180));
            if(planetary)ps.translate(0,.125f*scale,0);
            if(!left)sol.magic.BladeTrace.sample(patch.getOriginal(),ps,buf,blade,scale);
            sol.magic.SolBlockModel.render(blade,ps,buf,scale,0,0,0,1,light,false);
            ps.popPose();
        }
        if(showSaya){
            InteractionHand off=hand==InteractionHand.MAIN_HAND?InteractionHand.OFF_HAND:InteractionHand.MAIN_HAND;
            ps.pushPose();
            MathUtils.mulStack(ps,renderer.getCorrectionMatrix(patch,off,poses));
            // Native sheath mouth, with tip going down towards the hip.
            ps.translate(-.0014*sign,.0586,.07465);
            ps.mulPose(Axis.XP.rotationDegrees(71.91f));
            ps.mulPose(Axis.YP.rotationDegrees(87.25f*sign));
            ps.mulPose(Axis.ZP.rotationDegrees(124.59f*sign));
            if(planetary)ps.translate(0,-.069f*scale,0);
            if(planetary)sol.magic.BladeTrace.mouth(patch.getOriginal(),ps);
            sol.magic.SolBlockModel.render(saya,ps,buf,scale,0,0,0,1,light,false);
            if(sheathed){
                // Same pose and scale, guard flush against mouth. Draw only the
                // original grip/guard faces; nothing can protrude from the saya.
                if(planetary){
                    sol.magic.SolBlockModel.renderKatanaHilt(blade,ps,buf,scale,light,.072f);
                }else{
                    ps.translate(0,-.1975f*scale,0);
                    sol.magic.SolBlockModel.renderKatanaHilt(blade,ps,buf,scale,light,.201f);
                }
            }
            ps.popPose();
        }
        ci.cancel();
    }
}

