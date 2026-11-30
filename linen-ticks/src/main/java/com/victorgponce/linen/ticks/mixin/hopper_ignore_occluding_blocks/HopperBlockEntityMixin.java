package com.victorgponce.linen.ticks.mixin.hopper_ignore_occluding_blocks;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.victorgponce.linen.ticks.HopperOcclusion;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Container;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// Paper patch 0999 Optimize Hoppers in HopperBlockEntity
@Mixin(HopperBlockEntity.class)
abstract class HopperBlockEntityMixin {

    @WrapOperation(method = "getContainerAt(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/Container;", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/entity/HopperBlockEntity;getContainerAt(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;DDD)Lnet/minecraft/world/Container;"))
    private static Container linen$skipEntitiesInOccludingBlocks(Level level, BlockPos pos, BlockState state, double x, double y, double z, Operation<Container> original) {
        if (HopperOcclusion.hidesEntities(state)) {
            return HopperBlockEntityAccessor.linen$blockContainerAt(level, pos, state);
        }
        return original.call(level, pos, state, x, y, z);
    }
}
