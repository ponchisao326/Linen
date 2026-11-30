package com.victorgponce.linen.chunkload;

import com.mojang.datafixers.util.Pair;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;

public final class UnloadedFallbacks {

    private UnloadedFallbacks() {
    }

    public static BlockState absentBlock() {
        return Blocks.AIR.defaultBlockState();
    }

    public static FluidState absentFluid() {
        return Fluids.EMPTY.defaultFluidState();
    }

    public static BlockState unloadedNeighbour() {
        return Blocks.VOID_AIR.defaultBlockState();
    }

    public static Pair<BlockState, FluidState> unloadedNeighbourCacheEntry() {
        return Pair.of(unloadedNeighbour(), absentFluid());
    }
}
