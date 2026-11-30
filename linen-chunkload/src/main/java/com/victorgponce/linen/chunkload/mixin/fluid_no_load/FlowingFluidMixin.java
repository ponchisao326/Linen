package com.victorgponce.linen.chunkload.mixin.fluid_no_load;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import com.mojang.datafixers.util.Pair;
import com.victorgponce.linen.chunkload.ChunkLoadHelper;
import it.unimi.dsi.fastutil.shorts.Short2ObjectFunction;
import it.unimi.dsi.fastutil.shorts.Short2ObjectMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

// Paper patch 0250 Prevent chunk loading from Fluid Flowing in FlowingFluid
@Mixin(FlowingFluid.class)
abstract class FlowingFluidMixin {

    @WrapOperation(method = "spreadToSides", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;getBlockState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;"))
    private BlockState linen$sideStateIfLoaded(Level level, BlockPos side, Operation<BlockState> original, @Share("unloaded") LocalBooleanRef unloaded) {
        boolean readable = ChunkLoadHelper.canReadWithoutLoading(level, side);
        unloaded.set(!readable);
        return readable ? original.call(level, side) : Blocks.VOID_AIR.defaultBlockState();
    }

    @WrapOperation(method = "spreadToSides", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;getFluidState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/material/FluidState;"))
    private FluidState linen$sideFluidIfLoaded(Level level, BlockPos side, Operation<FluidState> original, @Share("unloaded") LocalBooleanRef unloaded) {
        return unloaded.get() ? Fluids.EMPTY.defaultFluidState() : original.call(level, side);
    }

    @WrapOperation(method = "spreadToSides", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/material/FlowingFluid;canSpreadTo(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/Direction;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/material/FluidState;Lnet/minecraft/world/level/material/Fluid;)Z"))
    private boolean linen$neverSpreadIntoUnloaded(FlowingFluid fluid, BlockGetter level, BlockPos pos, BlockState state, Direction direction, BlockPos side, BlockState sideState, FluidState sideFluid, Fluid spreading, Operation<Boolean> original, @Share("unloaded") LocalBooleanRef unloaded) {
        return !unloaded.get() && original.call(fluid, level, pos, state, direction, side, sideState, sideFluid, spreading);
    }

    @WrapOperation(method = "getNewLiquid", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;getBlockState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;", ordinal = 0))
    private BlockState linen$horizontalSourceIfLoaded(Level level, BlockPos side, Operation<BlockState> original) {
        return ChunkLoadHelper.canReadWithoutLoading(level, side) ? original.call(level, side) : Blocks.AIR.defaultBlockState();
    }

    @WrapOperation(method = "getSpread", at = @At(value = "INVOKE", target = "Lit/unimi/dsi/fastutil/shorts/Short2ObjectMap;computeIfAbsent(SLit/unimi/dsi/fastutil/shorts/Short2ObjectFunction;)Ljava/lang/Object;"))
    private Object linen$cacheLoadedSideOnly(Short2ObjectMap<?> cache, short key, Short2ObjectFunction<?> compute, Operation<Object> original, @Local(argsOnly = true) Level level, @Local(ordinal = 1) BlockPos side, @Share("unloaded") LocalBooleanRef unloaded) {
        return linen$sideIfLoaded(cache, key, compute, original, level, side, unloaded);
    }

    @WrapOperation(method = "getSpread", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/material/FlowingFluid;getNewLiquid(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Lnet/minecraft/world/level/material/FluidState;"))
    private FluidState linen$noNewLiquidInUnloaded(FlowingFluid fluid, Level level, BlockPos side, BlockState sideState, Operation<FluidState> original, @Share("unloaded") LocalBooleanRef unloaded) {
        return unloaded.get() ? Fluids.EMPTY.defaultFluidState() : original.call(fluid, level, side, sideState);
    }

    @WrapOperation(method = "getSpread", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/material/FlowingFluid;canPassThrough(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/world/level/material/Fluid;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/Direction;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/material/FluidState;)Z"))
    private boolean linen$neverSpreadThroughUnloaded(FlowingFluid fluid, BlockGetter level, Fluid spreading, BlockPos pos, BlockState state, Direction direction, BlockPos side, BlockState sideState, FluidState sideFluid, Operation<Boolean> original, @Share("unloaded") LocalBooleanRef unloaded) {
        return !unloaded.get() && original.call(fluid, level, spreading, pos, state, direction, side, sideState, sideFluid);
    }

    @WrapOperation(method = "getSlopeDistance", at = @At(value = "INVOKE", target = "Lit/unimi/dsi/fastutil/shorts/Short2ObjectMap;computeIfAbsent(SLit/unimi/dsi/fastutil/shorts/Short2ObjectFunction;)Ljava/lang/Object;"))
    private Object linen$cacheLoadedSlopeOnly(Short2ObjectMap<?> cache, short key, Short2ObjectFunction<?> compute, Operation<Object> original, @Local(argsOnly = true) LevelReader level, @Local(ordinal = 2) BlockPos side, @Share("unloaded") LocalBooleanRef unloaded) {
        return linen$sideIfLoaded(cache, key, compute, original, level, side, unloaded);
    }

    @WrapOperation(method = "getSlopeDistance", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/material/FlowingFluid;canPassThrough(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/world/level/material/Fluid;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/Direction;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/material/FluidState;)Z"))
    private boolean linen$neverSlopeThroughUnloaded(FlowingFluid fluid, BlockGetter level, Fluid spreading, BlockPos pos, BlockState state, Direction direction, BlockPos side, BlockState sideState, FluidState sideFluid, Operation<Boolean> original, @Share("unloaded") LocalBooleanRef unloaded) {
        return !unloaded.get() && original.call(fluid, level, spreading, pos, state, direction, side, sideState, sideFluid);
    }

    @Unique
    private static Object linen$sideIfLoaded(Short2ObjectMap<?> cache, short key, Short2ObjectFunction<?> compute, Operation<Object> original, BlockGetter level, BlockPos side, LocalBooleanRef unloaded) {
        if (ChunkLoadHelper.canReadWithoutLoading(level, side)) {
            unloaded.set(false);
            return original.call(cache, key, compute);
        }
        unloaded.set(true);
        return Pair.of(Blocks.VOID_AIR.defaultBlockState(), Fluids.EMPTY.defaultFluidState());
    }
}
