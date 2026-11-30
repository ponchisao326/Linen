package com.victorgponce.linen.chunkload.mixin.double_chest_no_load;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.victorgponce.linen.chunkload.ChunkLoadHelper;
import com.victorgponce.linen.chunkload.UnloadedFallbacks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.DoubleBlockCombiner;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// Paper patch 0303 Don't load Chunks from Hoppers and other things in DoubleBlockCombiner
@Mixin(DoubleBlockCombiner.class)
abstract class DoubleBlockCombinerMixin {

    @WrapOperation(method = "combineWithNeigbour", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/LevelAccessor;getBlockState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;"))
    private static BlockState linen$singleWhenNeighbourUnloaded(LevelAccessor level, BlockPos neighbour, Operation<BlockState> original) {
        return ChunkLoadHelper.canReadWithoutLoading(level, neighbour) ? original.call(level, neighbour) : UnloadedFallbacks.absentBlock();
    }
}
