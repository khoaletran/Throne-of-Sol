package sol.magic;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
public final class SolSpiritEntity extends SolCloneEntity {
    int clipStart;
    @Override public void handleEntityEvent(byte id){
        if(id==88)clipStart=tickCount;
        else super.handleEntityEvent(id);
    }
    @Override public void onSyncedDataUpdated(net.minecraft.network.syncher.EntityDataAccessor<?> key){
        super.onSyncedDataUpdated(key);if(key==FORM)clipStart=tickCount;
    }
    public SolSpiritEntity(EntityType<? extends SolSpiritEntity> type,Level level){
        super(type,level);setNoGravity(true);noPhysics=true;mode=Mode.SPIRIT;
    }
    @Override public boolean causeFallDamage(float distance,float multiplier,net.minecraft.world.damagesource.DamageSource source){return false;}
}
