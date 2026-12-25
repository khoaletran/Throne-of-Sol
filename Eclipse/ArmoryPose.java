package sol.mixin;
import java.util.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraft.world.InteractionHand;
import yesman.epicfight.api.animation.*;
import yesman.epicfight.api.animation.AnimationManager.AnimationAccessor;
import yesman.epicfight.api.animation.types.StaticAnimation;
import yesman.epicfight.gameasset.Animations;
import yesman.epicfight.world.capabilities.entitypatch.LivingEntityPatch;
import yesman.epicfight.world.capabilities.item.CapabilityItem;
import sol.Armory116;
@Pseudo
@Mixin(value={CapabilityItem.class,yesman.epicfight.world.capabilities.item.WeaponCapability.class},remap=false)
abstract class ArmoryPose {
    @Inject(method="getLivingMotionModifier",at=@At("RETURN"),cancellable=true)
    private void sol$pose(LivingEntityPatch<?> p,InteractionHand hand,
            CallbackInfoReturnable<Map<LivingMotion,AnimationAccessor<? extends StaticAnimation>>> result){
        if(p==null||hand!=InteractionHand.MAIN_HAND||!(p.getOriginal() instanceof net.minecraft.world.entity.player.Player player))return;
        var current=result.getReturnValue();
        if(current!=null && current.containsKey(LivingMotions.BLOCK))return;
        var kind=Armory116.kind(player,String.valueOf(((CapabilityItem)(Object)this).getWeaponCategory()));
        if(kind==Armory116.Kind.NONE)return;
        Map<LivingMotion,AnimationAccessor<? extends StaticAnimation>> map=new HashMap<>();
        if(current!=null)map.putAll(current);
        map.put(LivingMotions.BLOCK,switch(kind){
            case FIST -> Animations.SWORD_DUAL_GUARD;
            case SPEAR -> Animations.SPEAR_GUARD;
            case LONG -> Animations.LONGSWORD_GUARD;
            case KATANA -> Animations.UCHIGATANA_GUARD;
            case HEAVY -> Animations.GREATSWORD_GUARD;
            default -> player.getOffhandItem().getItem() instanceof net.minecraft.world.item.SwordItem?Animations.SWORD_DUAL_GUARD:Animations.SWORD_GUARD;
        });
        result.setReturnValue(map);
    }
}
