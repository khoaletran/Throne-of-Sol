package sol;

import java.util.*;
import net.blay09.mods.waystones.api.*;
import net.minecraft.core.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.fml.ModList;

/**
 * Optional bridge to Waystones.
 * NEVER import WaystonesAPI outside this class so standalone boots without Waystones.
 */
final class WaystonesCompat {
    static boolean loaded() {
        return ModList.get().isLoaded("waystones");
    }

    static BlockPos nearest(MinecraftServer server, ServerLevel level, BlockPos origin, double maxDist) {
        if (!loaded()) return origin;
        return Inner.nearest(server, level, origin, maxDist);
    }

    static boolean stone(ServerLevel level, BlockPos b, String name) {
        if (!loaded()) return false;
        return Inner.stone(level, b, name);
    }

    static boolean hasAt(ServerLevel level, BlockPos b) {
        if (!loaded()) return false;
        return Inner.hasAt(level, b);
    }

    private static final class Inner {
        static BlockPos nearest(MinecraftServer server, ServerLevel level, BlockPos origin, double maxDist) {
            return WaystonesAPI.getAllWaystones(server)
                .filter(w -> w.getDimension().equals(level.dimension()) && w.getPos().closerThan(origin, maxDist))
                .map(w -> w.getPos())
                .min(Comparator.comparingDouble(q -> q.distSqr(origin)))
                .orElse(origin);
        }

        static boolean hasAt(ServerLevel level, BlockPos b) {
            return WaystonesAPI.getWaystoneAt(level, b).isPresent();
        }

        static boolean stone(ServerLevel l, BlockPos b, String name) {
            if (WaystonesAPI.getWaystoneAt(l, b).isPresent()) return true;
            if (!l.getBlockState(b).canBeReplaced() || !l.getBlockState(b.above()).canBeReplaced()) return false;
            if (!l.getBlockState(b).isAir()) l.setBlockAndUpdate(b, Blocks.AIR.defaultBlockState());
            if (!l.getBlockState(b.above()).isAir()) l.setBlockAndUpdate(b.above(), Blocks.AIR.defaultBlockState());
            if (!l.getBlockState(b.below()).isFaceSturdy(l, b.below(), Direction.UP)) {
                l.setBlockAndUpdate(b.below(), Blocks.CHISELED_STONE_BRICKS.defaultBlockState());
            }
            var placed = WaystonesAPI.placeWaystone(l, b, new WaystoneStyle(ResourceLocation.parse("waystones:waystone")));
            placed.ifPresent(s -> {
                if (s instanceof MutableWaystone m) {
                    m.setName(Component.literal(name));
                    m.setVisibility(WaystoneVisibility.ACTIVATION);
                }
            });
            return placed.isPresent();
        }
    }
}
