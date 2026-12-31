package sol.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import sol.BeastRideRules;
import sol.magic.BeastPowersServer;

@Mixin(Entity.class)
abstract class BeastRideSeat {
    @Inject(method = "getPassengerAttachmentPoint", at = @At("HEAD"), cancellable = true)
    private void solBeastSeat(Entity passenger, EntityDimensions dimensions, float scale, CallbackInfoReturnable<Vec3> cir) {
        if (!((Object) this instanceof Player p)) return;
        var attr = p.getAttribute(Attributes.SCALE);
        if (attr == null) return;
        String beastPower = null;
        for (String power : BeastPowersServer.POWER_IDS) {
            if (attr.getModifier(BeastPowersServer.formId(power)) != null) {
                beastPower = power;
                break;
            }
        }
        if (beastPower == null) return;
        double y = BeastRideRules.seatHeight(beastPower, scale);
        double back = BeastRideRules.seatBackOffset(beastPower, scale);
        float yawRad = p.yBodyRot * ((float) Math.PI / 180.0F);
        cir.setReturnValue(new Vec3(0.0, y, back).yRot(-yawRad));
    }
}
