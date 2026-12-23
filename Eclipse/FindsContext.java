package sol.mixin;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.LootContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
@Mixin(LootContext.class)
public interface FindsContext extends sol.Finds.Context {
    @Invoker(value="getQueriedLootTableId",remap=false)
    ResourceLocation sol$lootId();
}
