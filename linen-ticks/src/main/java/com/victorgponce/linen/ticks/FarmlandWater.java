package com.victorgponce.linen.ticks;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;

// Paper patch 0608 Optimise BlockSoil nearby water lookup
public final class FarmlandWater {

    private static final int HORIZONTAL_REACH = 4;

    private FarmlandWater() {
    }

    public static boolean isNearWater(Level level, BlockPos pos) {
        return scan(pos.getX(), pos.getY(), pos.getZ(), level::getChunk, FarmlandWater::isWater);
    }

    static <C> boolean scan(int centerX, int centerY, int centerZ, ChunkLookup<C> chunks, WaterProbe<C> probe) {
        C chunk = null;
        int chunkX = Integer.MIN_VALUE;
        int chunkZ = Integer.MIN_VALUE;
        for (int x = centerX - HORIZONTAL_REACH; x <= centerX + HORIZONTAL_REACH; x++) {
            for (int z = centerZ - HORIZONTAL_REACH; z <= centerZ + HORIZONTAL_REACH; z++) {
                if (x >> 4 != chunkX || z >> 4 != chunkZ) {
                    chunkX = x >> 4;
                    chunkZ = z >> 4;
                    chunk = chunks.chunkAt(chunkX, chunkZ);
                }
                if (probe.isWater(chunk, x, centerY, z) || probe.isWater(chunk, x, centerY + 1, z)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean isWater(LevelChunk chunk, int x, int y, int z) {
        return chunk.getFluidState(x, y, z).is(FluidTags.WATER);
    }

    @FunctionalInterface
    interface ChunkLookup<C> {
        C chunkAt(int chunkX, int chunkZ);
    }

    @FunctionalInterface
    interface WaterProbe<C> {
        boolean isWater(C chunk, int x, int y, int z);
    }
}
