package com.victorgponce.linen.chunkload.mixin.enderman_no_load;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Cancellable;
import com.victorgponce.linen.chunkload.ChunkLoadHelper;
import com.victorgponce.linen.chunkload.UnloadedFallbacks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Paper patch 0245 Prevent various interactions from causing chunk loads in EnderMan EndermanLeaveBlockGoal
@Mixin(targets = "net.minecraft.world.entity.monster.EnderMan$EndermanLeaveBlockGoal")
abstract class EnderManEndermanLeaveBlockGoalMixin {

    @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;getBlockState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;", ordinal = 0))
    private BlockState linen$skipUnloadedPlacement(Level level, BlockPos pos, Operation<BlockState> original, @Cancellable CallbackInfo ci) {
        if (ChunkLoadHelper.canReadWithoutLoading(level, pos)) {
            return original.call(level, pos);
        }
        ci.cancel();
        return UnloadedFallbacks.absentBlock();
    }
}
