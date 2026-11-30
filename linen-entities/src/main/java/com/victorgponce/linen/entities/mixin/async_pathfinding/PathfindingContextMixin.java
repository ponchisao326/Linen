package com.victorgponce.linen.entities.mixin.async_pathfinding;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.victorgponce.linen.entities.DetachablePathContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.PathTypeCache;
import net.minecraft.world.level.pathfinder.PathfindingContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

// Petal patch Async Pathfinding in PathfindingContext
@Mixin(PathfindingContext.class)
abstract class PathfindingContextMixin implements DetachablePathContext {

    @Unique
    private boolean linen$detached;

    @Override
    public void linen$detach() {
        this.linen$detached = true;
    }

    @WrapOperation(method = "getPathTypeFromState(III)Lnet/minecraft/world/level/pathfinder/PathType;", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/pathfinder/PathTypeCache;getOrCompute(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/pathfinder/PathType;"))
    private PathType linen$skipSharedCacheWhenDetached(PathTypeCache cache, BlockGetter level, BlockPos pos, Operation<PathType> original) {
        return this.linen$detached ? WalkNodeEvaluatorAccessor.linen$pathTypeFromState(level, pos) : original.call(cache, level, pos);
    }
}
