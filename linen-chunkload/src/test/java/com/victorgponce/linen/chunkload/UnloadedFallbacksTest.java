package com.victorgponce.linen.chunkload;

import com.mojang.datafixers.util.Pair;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UnloadedFallbacksTest {

    @BeforeAll
    static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test
    void anAbsentBlockReadsAsAirSoDelayedDiggingStops() {
        assertTrue(UnloadedFallbacks.absentBlock().isAir());
    }

    @Test
    void anAbsentBlockNeverPairsWithAChestHalfOrMatchesAGoalTarget() {
        BlockState absent = UnloadedFallbacks.absentBlock();

        for (Block block : List.of(Blocks.CHEST, Blocks.TRAPPED_CHEST, Blocks.TURTLE_EGG)) {
            assertFalse(absent.is(block), block::toString);
        }
    }

    @Test
    void anAbsentNeighbourAddsNoSourceToANewLiquid() {
        FluidState fluid = UnloadedFallbacks.absentBlock().getFluidState();

        assertTrue(fluid.isEmpty());
        assertFalse(Fluids.WATER.isSame(fluid.getType()));
        assertFalse(Fluids.LAVA.isSame(fluid.getType()));
    }

    @Test
    void theFluidCacheEntryForAnUnloadedNeighbourHoldsNoFluid() {
        Pair<BlockState, FluidState> entry = UnloadedFallbacks.unloadedNeighbourCacheEntry();

        assertSame(UnloadedFallbacks.unloadedNeighbour(), entry.getFirst());
        assertTrue(entry.getSecond().isEmpty());
        assertFalse(entry.getSecond().isSource());
        assertSame(Fluids.EMPTY, UnloadedFallbacks.absentFluid().getType());
    }
}
