package sol.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.storage.loot.functions.ExplorationMapFunction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ExplorationMapFunction.class)
abstract class SafeExplorerMap {
    @Redirect(
        method = "run(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/level/storage/loot/LootContext;)Lnet/minecraft/world/item/ItemStack;",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/server/level/ServerLevel;findNearestMapStructure(Lnet/minecraft/tags/TagKey;Lnet/minecraft/core/BlockPos;IZ)Lnet/minecraft/core/BlockPos;"
        )
    )
    private BlockPos sol$safeFindNearest(
        ServerLevel level,
        TagKey<Structure> destination,
        BlockPos origin,
        int searchRadius,
        boolean skipKnownStructures
    ) {
        return sol.ExplorerMapGuard.findNearest(level, destination, origin, searchRadius, skipKnownStructures);
    }
}
