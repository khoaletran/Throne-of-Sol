package sol.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.registries.BuiltInRegistries;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import java.util.Map;
import java.util.WeakHashMap;

@Pseudo
@Mixin(targets="net.sweenus.simplyswords.api.SimplySwordsAPI",remap=false)
abstract class ArmorySwingDedup {
    @Unique private static final Map<ServerPlayer,long[]> sol$lastSwings=new WeakHashMap<>();

    // Native LivingEntity.swing and EF's phase callback may coexist in the same server tick.
    // Deduplicate only real Simply Swords stacks, by server player and hand, without changing cooldowns/unlocks.
    @Inject(method="onWeaponSwing",at=@At("HEAD"),cancellable=true,require=0)
    private static void sol$oncePerHandTick(ItemStack stack,ServerLevel level,LivingEntity attacker,
                                           InteractionHand hand,CallbackInfo ci){
        if(!(attacker instanceof ServerPlayer player)||stack==null||stack.isEmpty()||level==null||hand==null||
           !BuiltInRegistries.ITEM.getKey(stack.getItem()).getNamespace().equals("simplyswords"))return;
        long[] ticks=sol$lastSwings.computeIfAbsent(player,p->new long[]{Long.MIN_VALUE,Long.MIN_VALUE});
        int i=hand==InteractionHand.MAIN_HAND?0:1;
        long tick=level.getGameTime();
        if(ticks[i]==tick){ci.cancel();return;}
        ticks[i]=tick;
    }
}
