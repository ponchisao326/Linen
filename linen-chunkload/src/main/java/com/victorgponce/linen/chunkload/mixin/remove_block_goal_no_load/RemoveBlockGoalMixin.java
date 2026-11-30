package com.victorgponce.linen.chunkload.mixin.remove_block_goal_no_load;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Cancellable;
import com.victorgponce.linen.chunkload.ChunkLoadHelper;
import com.victorgponce.linen.chunkload.UnloadedFallbacks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.goal.RemoveBlockGoal;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Paper patch 0245 Prevent various interactions from causing chunk loads in RemoveBlockGoal
@Mixin(RemoveBlockGoal.class)
abstract class RemoveBlockGoalMixin {

    @WrapOperation(method = "getPosWithBlock", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/BlockGetter;getBlockState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;", ordinal = 0))
    private BlockState linen$noTargetInUnloadedChunk(BlockGetter level, BlockPos pos, Operation<BlockState> original, @Cancellable CallbackInfoReturnable<BlockPos> cir) {
        if (ChunkLoadHelper.canReadWithoutLoading(level, pos)) {
            return original.call(level, pos);
        }
        cir.setReturnValue(null);
        return UnloadedFallbacks.absentBlock();
    }

    @WrapOperation(method = "getPosWithBlock", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/BlockGetter;getBlockState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;", ordinal = 1))
    private BlockState linen$skipUnloadedNeighbour(BlockGetter level, BlockPos pos, Operation<BlockState> original) {
        return ChunkLoadHelper.canReadWithoutLoading(level, pos) ? original.call(level, pos) : UnloadedFallbacks.absentBlock();
    }

    @WrapOperation(method = "isValidTarget", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/LevelReader;getChunk(IILnet/minecraft/world/level/chunk/status/ChunkStatus;Z)Lnet/minecraft/world/level/chunk/ChunkAccess;"))
    private ChunkAccess linen$loadedChunkOnly(LevelReader reader, int chunkX, int chunkZ, ChunkStatus status, boolean load, Operation<ChunkAccess> original) {
        return reader instanceof Level level ? ChunkLoadHelper.getChunkIfLoaded(level, chunkX, chunkZ) : original.call(reader, chunkX, chunkZ, status, load);
    }
}
