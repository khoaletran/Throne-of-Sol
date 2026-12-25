package sol.mixin;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import yesman.epicfight.api.animation.AnimationManager.AnimationAccessor;
import yesman.epicfight.api.animation.types.StaticAnimation;
import yesman.epicfight.gameasset.Animations;
import yesman.epicfight.skill.SkillContainer;
import yesman.epicfight.skill.guard.GuardSkill;
import yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch;
import yesman.epicfight.world.capabilities.item.CapabilityItem;
import sol.Armory116;
@Pseudo
@Mixin(value=GuardSkill.class,remap=false)
abstract class ArmoryGuard {
    @Inject(method="isHoldingWeaponAvailable",at=@At("RETURN"),cancellable=true)
    private void sol$guard(PlayerPatch<?> p,CapabilityItem item,GuardSkill.BlockType type,CallbackInfoReturnable<Boolean> result){
        if(!result.getReturnValueZ()&&type==GuardSkill.BlockType.GUARD&&
           Armory116.kind(p.getOriginal(),String.valueOf(item.getWeaponCategory()))!=Armory116.Kind.NONE)result.setReturnValue(true);
    }
    @Inject(method="getGuardMotion",at=@At("RETURN"),cancellable=true)
    private void sol$impact(SkillContainer c,PlayerPatch<?> p,CapabilityItem item,GuardSkill.BlockType type,
            CallbackInfoReturnable<AnimationAccessor<? extends StaticAnimation>> result){
        if(result.getReturnValue()!=null||type!=GuardSkill.BlockType.GUARD)return;
        var kind=Armory116.kind(p.getOriginal(),String.valueOf(item.getWeaponCategory()));
        if(kind!=Armory116.Kind.NONE)result.setReturnValue(switch(kind){
            case FIST -> Animations.SWORD_DUAL_GUARD_HIT;
            case SPEAR -> Animations.SPEAR_GUARD_HIT;
            case LONG -> Animations.LONGSWORD_GUARD_HIT;
            case KATANA -> Animations.UCHIGATANA_GUARD_HIT;
            case HEAVY -> Animations.GREATSWORD_GUARD_HIT;
            default -> Animations.SWORD_GUARD_HIT;
        });
    }
}
