package sol.mixin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import net.minecraft.server.level.ServerPlayer;

@Mixin(net.minecraft.server.players.PlayerList.class)
abstract class AbbeyLogin {
    @Inject(method="load",at=@At("RETURN"),cancellable=true)
    private void firstLogin(ServerPlayer p,CallbackInfoReturnable<java.util.Optional<net.minecraft.nbt.CompoundTag>> cb){
        if(cb.getReturnValue().isPresent())return;
        var abbey=p.server.getLevel(net.minecraft.resources.ResourceKey.create(
            net.minecraft.core.registries.Registries.DIMENSION,net.minecraft.resources.ResourceLocation.parse("sol:tuvien")));
        if(abbey==null)return;
        var pos=new net.minecraft.core.BlockPos(0,121,7);
        if(abbey.getBlockState(pos.below()).isAir()){
            for(int x=-4;x<=3;x++)for(int z=-5;z<=3;z++)abbey.getChunk(x,z);
            p.server.getFunctions().get(net.minecraft.resources.ResourceLocation.parse("sol:build/hub")).ifPresent(fn->
                p.server.getFunctions().execute(fn,p.server.createCommandSourceStack().withLevel(abbey)
                .withPosition(new net.minecraft.world.phys.Vec3(0,120,0)).withSuppressedOutput()));
        }
        if(abbey.getBlockState(pos.below()).isAir())return;
        p.moveTo(.5,121,7.5,180,0);
        p.setRespawnPosition(abbey.dimension(),pos,180,true,false);
        p.addTag("abbey_born");
        var data=new net.minecraft.nbt.CompoundTag();
        data.putString("Dimension","sol:tuvien");
        cb.setReturnValue(java.util.Optional.of(data));
    }
}

@Mixin(Player.class)
abstract class DragonHunger {
    @ModifyVariable(method="causeFoodExhaustion",at=@At("HEAD"),argsOnly=true)
    private float dragonCost(float cost){
        return (Object)this instanceof ServerPlayer p&&cost>0&&sol.Sol.race(p)==9?cost*1.2f:cost;
    }
}

// FTB's legacy SNBT migration drops inline titles for command rewards.
@Mixin(targets="dev.ftb.mods.ftbquests.quest.reward.CommandReward",remap=false)
abstract class SolRewardTitle {
    @org.spongepowered.asm.mixin.Shadow private String command;

    @Inject(method="getAltTitle()Lnet/minecraft/network/chat/MutableComponent;",at=@At("HEAD"),cancellable=true)
    private void solRewardName(CallbackInfoReturnable<net.minecraft.network.chat.MutableComponent> result){
        String title=sol.RewardTitle.label(command);
        if(title!=null)result.setReturnValue(net.minecraft.network.chat.Component.literal(title));
    }
}
