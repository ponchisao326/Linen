package com.victorgponce.linen.chunkload.mixin.vex_no_load;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.victorgponce.linen.chunkload.ChunkLoadHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// Paper patch 0330 Do not allow bees to load chunks for beehives in Vex VexRandomMoveGoal
@Mixin(targets = "net.minecraft.world.entity.monster.Vex$VexRandomMoveGoal")
abstract class VexVexRandomMoveGoalMixin {

    @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;isEmptyBlock(Lnet/minecraft/core/BlockPos;)Z"))
    private boolean linen$onlyLoadedAirIsEmpty(Level level, BlockPos pos, Operation<Boolean> original) {
        return ChunkLoadHelper.canReadWithoutLoading(level, pos) && original.call(level, pos);
    }
}
