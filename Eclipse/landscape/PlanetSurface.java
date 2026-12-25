package sol.mixin;

import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(NoiseBasedChunkGenerator.class)
abstract class PlanetSurface {
    @Inject(method="buildSurface(Lnet/minecraft/server/level/WorldGenRegion;Lnet/minecraft/world/level/StructureManager;Lnet/minecraft/world/level/levelgen/RandomState;Lnet/minecraft/world/level/chunk/ChunkAccess;)V",at=@At("TAIL"))
    private void sol$landscape(WorldGenRegion region,StructureManager structures,RandomState random,ChunkAccess chunk,CallbackInfo ci){
        sol.Scenery.generate(region,chunk);
    }
}

// Thin only previously valid candidates. Structure locators use this same predicate.
@Mixin(net.minecraft.world.level.levelgen.structure.placement.StructurePlacement.class)
abstract class DistrictDensity {
    @Inject(method="isStructureChunk",at=@At("RETURN"),cancellable=true)
    private void sol$spacing(net.minecraft.world.level.chunk.ChunkGeneratorStructureState state,int x,int z,
            org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<Boolean> callback){
        if(!callback.getReturnValueZ() || !sol.Sites.densityEnabled())return;
        for(var set:state.possibleStructureSets()){
            if(set.value().placement()!=(Object)this)continue;
            var key=set.unwrapKey();
            if(key.isPresent()){
                String id=key.get().location().toString();
                if(!sol.Conquest.keep(id,state.getLevelSeed(),x,z)||!sol.Conquest.separated(state,(net.minecraft.world.level.levelgen.structure.placement.StructurePlacement)(Object)this,id,x,z))
                    callback.setReturnValue(false);
            }
            return;
        }
    }
}
