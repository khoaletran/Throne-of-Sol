package sol.mixin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
@Mixin(targets="com.awakenedmod.awakened.core.stamina.StaminaSystem",remap=false)
abstract class HubMana {
    @Inject(method="max",at=@At("RETURN"),cancellable=true)
    private static void maxMana(Player p,CallbackInfoReturnable<Float> result){
        if(p instanceof ServerPlayer sp) result.setReturnValue(result.getReturnValue()+com.awakenedmod.awakened.core.stamina.StaminaSystem.baseMax()*sol.Sol.manaRate(sp));
    }
    @Inject(method="regenPerSecond",at=@At("RETURN"),cancellable=true)
    private static void regen(Player p,CallbackInfoReturnable<Float> result){
        if(p instanceof ServerPlayer sp && sol.Sol.race(sp)==1)result.setReturnValue(result.getReturnValue()*.95f);
    }
}
@Mixin(targets="com.awakenedmod.awakened.core.skill.SkillSystem",remap=false)
abstract class HubSkills {
    // Bound the already multiplied gain before Awakened runs its level-up loop.
    @Redirect(method="award",at=@At(value="INVOKE",target="Lcom/awakenedmod/awakened/core/skill/SkillSystem;earned(D)D"))
    private static double limitGain(double raw,ServerPlayer player,double original){
        double gain=com.awakenedmod.awakened.core.skill.SkillSystem.earned(raw);
        var data=com.awakenedmod.awakened.core.skill.SkillSystem.data(player);
        if(data.level()>=60)return 0;
        double remaining=-data.xp();
        for(int i=data.level();i<60;i++)
            remaining+=com.awakenedmod.awakened.core.skill.SkillFormula.xpForNext(i);
        return Math.max(0,Math.min(gain,remaining));
    }

    // Only change the notification. The actual three-point budget belongs to Sol.
    @Redirect(method="onLevelUp",at=@At(value="INVOKE",target="Lcom/awakenedmod/awakened/core/skill/SkillFormula;pointsForLevel(I)I"))
    private static int displayedPoints(int level){
        return 3*Math.max(level-1,0);
    }

    @Inject(method="handleAllocate",at=@At("HEAD"),cancellable=true)
    private static void redirect(ServerPlayer p,int stat,int count,CallbackInfo ci){
        if(p.getScoreboard().getObjective("hubVersion")!=null){
            p.displayClientMessage(net.minecraft.network.chat.Component.literal("Mở K để phân bổ điểm chung."),true);
            ci.cancel();
        }
    }
}

// Scale both ends of the same formula so fractional purchases work immediately.
@Mixin(targets="com.awakenedmod.awakened.core.skill.Stat",remap=false)
abstract class HubStat {
    @Inject(method="cap",at=@At("RETURN"),cancellable=true)
    private void cap(int prestige,CallbackInfoReturnable<Integer> result){
        result.setReturnValue(result.getReturnValue()*sol.Sol.SUBDIVISIONS);
    }
    @Inject(method="perPoint",at=@At("RETURN"),cancellable=true)
    private void amount(CallbackInfoReturnable<Float> result){
        var stat=(com.awakenedmod.awakened.core.skill.Stat)(Object)this;
        result.setReturnValue(switch(stat){
            case MAX_STAMINA -> 1.25f;
            case STAMINA_REGEN -> .05f;
            case ABILITY_POWER -> .0025f;
            default -> result.getReturnValue()/sol.Sol.SUBDIVISIONS;
        });
    }
}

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
