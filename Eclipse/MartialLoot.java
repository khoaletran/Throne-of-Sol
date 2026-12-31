package sol;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.loot.LootModifier;
import net.neoforged.neoforge.registries.*;

@EventBusSubscriber(modid="solrpg",bus=EventBusSubscriber.Bus.MOD)
public final class MartialLoot extends LootModifier {
    static final MapCodec<MartialLoot> CODEC=RecordCodecBuilder.mapCodec(i->codecStart(i).apply(i,MartialLoot::new));
    MartialLoot(LootItemCondition[] c){super(c);}
    public MapCodec<MartialLoot> codec(){return CODEC;}
    @SubscribeEvent static void register(RegisterEvent e){
        e.register(NeoForgeRegistries.GLOBAL_LOOT_MODIFIER_SERIALIZERS.key(),ResourceLocation.fromNamespaceAndPath("solrpg","martial"),()->CODEC);
    }
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> items,LootContext ctx){
        items.removeIf(Martial::book);
        return items;
    }
}
