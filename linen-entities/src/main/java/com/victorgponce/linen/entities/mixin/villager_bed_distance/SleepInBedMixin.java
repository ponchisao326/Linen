package com.victorgponce.linen.entities.mixin.villager_bed_distance;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.victorgponce.linen.entities.BedReach;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.SleepInBed;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// Paper patch 0298 Prevent sync chunk loads when villagers try to find beds in SleepInBed
@Mixin(SleepInBed.class)
abstract class SleepInBedMixin {

    @WrapOperation(method = "checkExtraStartConditions", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;getBlockState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;"))
    private BlockState linen$readBedOnlyWhenReachable(ServerLevel level, BlockPos bed, Operation<BlockState> original, @Local(argsOnly = true) LivingEntity sleeper) {
        return BedReach.canReach(bed, sleeper) ? original.call(level, bed) : Blocks.AIR.defaultBlockState();
    }
}
