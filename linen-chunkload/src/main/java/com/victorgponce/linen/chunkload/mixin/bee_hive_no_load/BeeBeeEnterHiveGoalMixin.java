package com.victorgponce.linen.chunkload.mixin.bee_hive_no_load;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.victorgponce.linen.chunkload.ChunkLoadHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// Paper patch 0330 Do not allow bees to load chunks for beehives in Bee BeeEnterHiveGoal
@Mixin(targets = "net.minecraft.world.entity.animal.Bee$BeeEnterHiveGoal")
abstract class BeeBeeEnterHiveGoalMixin {

    @WrapOperation(method = {"canBeeUse", "start"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;getBlockEntity(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/entity/BlockEntity;"))
    private BlockEntity linen$noHiveInUnloadedChunk(Level level, BlockPos hive, Operation<BlockEntity> original) {
        return ChunkLoadHelper.isLoadedAndInBounds(level, hive) ? original.call(level, hive) : null;
    }
}
