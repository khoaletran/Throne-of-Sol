package sol.mixin;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.common.NeoForgeMod;

// Earth's scripted arena is dry. Only the water check inside hurt changes for keeper7.
@Pseudo
@Mixin(targets="com.github.L_Ender.cataclysm.entity.AnimationMonster.BossMonsters.The_Leviathan.The_Leviathan_Entity",remap=false)
abstract class KeeperSea {
    @Redirect(method="hurt",at=@At(value="INVOKE",target="Lcom/github/L_Ender/cataclysm/entity/AnimationMonster/BossMonsters/The_Leviathan/The_Leviathan_Entity;getEyeInFluidType()Lnet/neoforged/neoforge/fluids/FluidType;"),require=0)
    private FluidType sol$arenaWater(@Coerce Entity boss){
        return boss.getTags().contains("keeper7")?NeoForgeMod.WATER_TYPE.value():((net.neoforged.neoforge.common.extensions.IEntityExtension)(Object)boss).getEyeInFluidType();
    }
}
