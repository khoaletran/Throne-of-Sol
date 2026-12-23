package sol.mixin;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.*;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LootTable.class)
abstract class ChestRoll {
    // Run once after NeoForge modifiers, independent of content mod load order.
    @Inject(method="getRandomItems(Lnet/minecraft/world/level/storage/loot/LootContext;)Lit/unimi/dsi/fastutil/objects/ObjectArrayList;",at=@At("RETURN"))
    private void sol$finish(LootContext ctx,CallbackInfoReturnable<ObjectArrayList<ItemStack>> result){
        sol.Finds.finish(result.getReturnValue(),ctx,((LootTable)(Object)this).getParamSet()==LootContextParamSets.CHEST);
    }
}
