package sol;

import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;

/** One ledger per dimension. Entries grant all players permission, never ownership. */
final class Builds extends SavedData {
    private final Map<Long,String> placed=new HashMap<>();
    static Builds get(ServerLevel l){
        return l.getDataStorage().computeIfAbsent(new Factory<>(Builds::new,Builds::load,null),"sol_player_blocks");
    }
    static Builds load(CompoundTag tag,HolderLookup.Provider provider){
        Builds b=new Builds();
        for(String id:tag.getAllKeys())for(long key:tag.getLongArray(id))b.placed.put(key,id);
        return b;
    }
    @Override public CompoundTag save(CompoundTag tag,HolderLookup.Provider provider){
        Map<String,List<Long>> groups=new HashMap<>();
        placed.forEach((k,v)->groups.computeIfAbsent(v,x->new ArrayList<>()).add(k));
        groups.forEach((id,list)->tag.putLongArray(id,list.stream().mapToLong(Long::longValue).toArray()));
        return tag;
    }
    static String id(BlockState s){return BuiltInRegistries.BLOCK.getKey(s.getBlock()).toString();}
    static boolean canBreak(ServerLevel l,BlockPos pos,BlockState s){
        return id(s).equals(get(l).placed.get(pos.asLong()));
    }
    private static boolean installed;
    static void install(){
        if(installed)return;
        installed=true;
        var bus=NeoForge.EVENT_BUS;
        bus.addListener(EventPriority.LOWEST,(BlockEvent.BreakEvent e)->{
            if(e.isCanceled()||!(e.getLevel() instanceof ServerLevel l)||!Sol.protectedAt(l,e.getPos()))return;
            Builds b=get(l);
            if(!e.getPlayer().isCreative()&&!canBreak(l,e.getPos(),e.getState())){e.setCanceled(true);return;}
            if(b.placed.remove(e.getPos().asLong())!=null)b.setDirty();
        });
        bus.addListener(EventPriority.LOWEST,(BlockEvent.EntityPlaceEvent e)->{
            if(e.isCanceled()||!(e.getLevel() instanceof ServerLevel l))return;
            var snapshots=e instanceof BlockEvent.EntityMultiPlaceEvent multi?multi.getReplacedBlockSnapshots():List.of(e.getBlockSnapshot());
            Builds b=null;
            for(var snap:snapshots){
                var q=snap.getPos();
                if(!Sol.protectedAt(l,q))continue;
                if(!(e.getEntity() instanceof Player p)){e.setCanceled(true);return;}
                var old=snap.getState();
                if(!p.isCreative()&&(Courts.reserved(l,q)||!old.isAir()&&!canBreak(l,q,old)&&
                    (!old.canBeReplaced()||old.hasBlockEntity()||!old.getFluidState().isEmpty()))){
                    e.setCanceled(true);return;
                }
                b=get(l);
            }
            if(b!=null){
                for(var snap:snapshots)if(Sol.protectedAt(l,snap.getPos()))
                    b.placed.put(snap.getPos().asLong(),id(snap.getCurrentState()));
                b.setDirty();
            }
        });
    }
}
