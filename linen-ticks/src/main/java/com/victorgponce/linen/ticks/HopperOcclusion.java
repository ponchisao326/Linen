package com.victorgponce.linen.ticks;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.state.BlockState;

// Paper patch 0999 Optimize Hoppers
public final class HopperOcclusion {

    private HopperOcclusion() {
    }

    public static boolean hidesEntities(BlockState state) {
        return state.getBlock().defaultBlockState().isRedstoneConductor(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
    }
}
