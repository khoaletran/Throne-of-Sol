package sol.mixin;

import java.util.Optional;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CrafterBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import sol.RelicRecipes;

// Both the inventory grid and crafting table recompute their server output here.
@Mixin(CraftingMenu.class)
abstract class RelicCrafting {
    @Redirect(method="slotChangedCraftingGrid",at=@At(value="INVOKE",
        target="Lnet/minecraft/world/inventory/ResultContainer;setRecipeUsed(Lnet/minecraft/world/level/Level;Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/world/item/crafting/RecipeHolder;)Z"))
    private static boolean sol$checkRelic(ResultContainer result,Level level,ServerPlayer player,RecipeHolder<?> recipe){
        return RelicRecipes.allowed(player,recipe.id())&&result.setRecipeUsed(level,player,recipe);
    }
}

@Mixin(CrafterBlock.class)
abstract class RelicAutomation {
    @Inject(method="getPotentialResults",at=@At("RETURN"),cancellable=true)
    private static void sol$requirePlayer(Level level,CraftingInput input,CallbackInfoReturnable<Optional<RecipeHolder<CraftingRecipe>>> ci){
        if(ci.getReturnValue().filter(r->RelicRecipes.managed(r.id())).isPresent())ci.setReturnValue(Optional.empty());
    }
}
