package sol.mixin;

import org.slf4j.Logger;
import com.mojang.logging.LogUtils;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import yesman.epicfight.api.animation.types.AttackAnimation;
import yesman.epicfight.world.capabilities.entitypatch.LivingEntityPatch;
import yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch;
import java.lang.reflect.Method;

@Pseudo
@Mixin(value=AttackAnimation.class,remap=false)
abstract class ArmorySwing {
    @Unique private static final Logger sol$log=LogUtils.getLogger();
    @Unique private static Method sol$onSwing;
    @Unique private static Method sol$isSuppressed;
    @Unique private static boolean sol$unavailable;

    // Epic Fight starts a real attack phase here; it doesn't call LivingEntity.swing.
    // Only the held weapon's own normal combo list, not SOL spell animations, is forwarded.
    @Inject(method="getSwingSound",at=@At("HEAD"),require=0)
    private void sol$originalSwing(LivingEntityPatch<?> patch,AttackAnimation.Phase phase,CallbackInfoReturnable<SoundEvent> ci){
        if(sol$unavailable||!(patch instanceof PlayerPatch<?> playerPatch)||
           !(patch.getOriginal() instanceof ServerPlayer player)||!playerPatch.isEpicFightMode())return;
        InteractionHand hand=phase.effectiveHand(patch);
        ItemStack stack=player.getItemInHand(hand);
        if(stack.isEmpty()||!BuiltInRegistries.ITEM.getKey(stack.getItem()).getNamespace().equals("simplyswords"))return;
        var capability=patch.getHoldingItemCapability(InteractionHand.MAIN_HAND);
        if(capability==null)return;
        var normalAttacks=capability.getAutoAttackMotion(playerPatch);
        if(normalAttacks==null||!normalAttacks.contains(((AttackAnimation)(Object)this).getAccessor()))return;
        if(!ModList.get().isLoaded("simplyswords"))return;
        try {
            if(sol$onSwing==null){
                sol$onSwing=Class.forName("net.sweenus.simplyswords.api.SimplySwordsAPI")
                    .getMethod("onWeaponSwing",ItemStack.class,ServerLevel.class,LivingEntity.class,InteractionHand.class);
                sol$isSuppressed=Class.forName("net.sweenus.simplyswords.world.RunicSlashManager")
                    .getMethod("isSuppressed");
            }
            if(!Boolean.TRUE.equals(sol$isSuppressed.invoke(null)))
                sol$onSwing.invoke(null,stack,player.serverLevel(),player,hand);
        }catch(ReflectiveOperationException|LinkageError ex){
            sol$unavailable=true;
            sol$log.warn("SOL Simply Swords original swing compatibility unavailable",ex);
        }
    }
}
