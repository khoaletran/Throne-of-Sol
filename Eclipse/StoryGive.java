package sol.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;

@Mixin(net.minecraft.server.commands.GiveCommand.class)
abstract class StoryGive {
    // Successful /give normally spawns a fake pickup. Suppress it for Sol awards only.
    @Redirect(method="giveItem",at=@At(value="INVOKE",target="Lnet/minecraft/server/level/ServerPlayer;drop(Lnet/minecraft/world/item/ItemStack;Z)Lnet/minecraft/world/entity/item/ItemEntity;",ordinal=1))
    private static ItemEntity noFake(ServerPlayer p,ItemStack stack,boolean random){
        return sol.StoryMail.story(stack)?null:p.drop(stack,random);
    }
    @Redirect(method="giveItem",at=@At(value="INVOKE",target="Lnet/minecraft/server/level/ServerPlayer;drop(Lnet/minecraft/world/item/ItemStack;Z)Lnet/minecraft/world/entity/item/ItemEntity;",ordinal=0))
    private static ItemEntity hold(ServerPlayer p,ItemStack stack,boolean random){
        if(!sol.StoryMail.story(stack))return p.drop(stack,random);
        sol.StoryMail.hold(p,stack);
        return null;
    }
}
