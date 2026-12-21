package sol.mixin;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.*;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(ItemStack.class)
abstract class Gear {
    @Unique private int sol$hits;

    // Scope dual-use items to the actual hit. Mining and chained Timber breaks never enter here.
    @Redirect(method="hurtEnemy",at=@At(value="INVOKE",target="Lnet/minecraft/world/item/Item;hurtEnemy(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/LivingEntity;)Z"))
    private boolean sol$hit(Item item,ItemStack stack,LivingEntity victim,LivingEntity wielder){
        sol$hits++;
        try{return item.hurtEnemy(stack,victim,wielder);}finally{sol$hits--;}
    }
    @Redirect(method="postHurtEnemy",at=@At(value="INVOKE",target="Lnet/minecraft/world/item/Item;postHurtEnemy(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/LivingEntity;)V"))
    private void sol$after(Item item,ItemStack stack,LivingEntity victim,LivingEntity wielder){
        sol$hits++;
        try{item.postHurtEnemy(stack,victim,wielder);}finally{sol$hits--;}
    }
    @Inject(method="hurtAndBreak(ILnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/LivingEntity;Ljava/util/function/Consumer;)V",at=@At("HEAD"),cancellable=true)
    private void sol$wear(int amount,ServerLevel level,LivingEntity user,java.util.function.Consumer<Item> onBreak,CallbackInfo ci){
        if(amount<=0)return;
        var s=(ItemStack)(Object)this;
        var item=s.getItem();
        if(item instanceof PickaxeItem||item instanceof HoeItem||item instanceof ShovelItem||item instanceof ShearsItem
             ||s.is(ItemTags.PICKAXES)||s.is(ItemTags.HOES)||s.is(ItemTags.SHOVELS))return;
        if(item instanceof AxeItem||s.is(ItemTags.AXES)||((net.neoforged.neoforge.common.extensions.IItemStackExtension)(Object)s).canPerformAction(ItemAbilities.AXE_DIG)){
            if(sol$hits>0)ci.cancel();
            return;
        }
        if(item instanceof DiggerItem||item instanceof FishingRodItem||item instanceof ElytraItem||item instanceof FlintAndSteelItem)return;
        if(item instanceof SwordItem||item instanceof ArmorItem||item instanceof ShieldItem||item instanceof ProjectileWeaponItem
            ||item instanceof TridentItem||item instanceof MaceItem||s.is(ItemTags.SWORDS)||s.is(ItemTags.ARMOR_ENCHANTABLE)
            ||s.is(Tags.Items.ARMORS)||s.is(Tags.Items.MELEE_WEAPON_TOOLS)||s.is(Tags.Items.RANGED_WEAPON_TOOLS)
            ||((net.neoforged.neoforge.common.extensions.IItemStackExtension)(Object)s).canPerformAction(ItemAbilities.SHIELD_BLOCK)||((net.neoforged.neoforge.common.extensions.IItemStackExtension)(Object)s).canPerformAction(ItemAbilities.SWORD_SWEEP)
            ||s.is(ItemTags.WEAPON_ENCHANTABLE)||s.is(ItemTags.BOW_ENCHANTABLE)||s.is(ItemTags.CROSSBOW_ENCHANTABLE)
            ||sol$hits>0&&s.getUseAnimation()==UseAnim.SPEAR)ci.cancel();
    }
}

@Pseudo
@Mixin(targets="io.github.profetgit.veinminer.server.Groups",remap=false)
abstract class OreGroups {
    @Inject(method="of",at=@At("RETURN"),cancellable=true)
    private static void sol$ore(Block block,CallbackInfoReturnable<String> result){
        if(block==null||result.getReturnValue()!=null)return;
        var id=BuiltInRegistries.BLOCK.getKey(block);
        if(id.getNamespace().equals("minecraft"))return;
        String path=id.getPath();
        if(path.endsWith("_ore")||path.startsWith("ore_")||path.startsWith("ores/")
            ||block.defaultBlockState().is(Tags.Blocks.ORES))result.setReturnValue(id.toString());
    }
}
