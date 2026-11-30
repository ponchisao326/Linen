package com.victorgponce.linen.ticks.mixin.random_tick_rates;

import com.victorgponce.linen.ticks.RandomTickRates;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Paper patch 0084 Configurable random tick rates for blocks in FarmBlock
@Mixin(FarmBlock.class)
abstract class FarmBlockMixin {

    @Inject(method = "randomTick", at = @At("HEAD"), cancellable = true)
    private void linen$skipByMoistureRate(BlockState state, ServerLevel level, BlockPos pos, RandomSource random, CallbackInfo ci) {
        if (RandomTickRates.skipsFarmland(state.getValue(FarmBlock.MOISTURE), level.getServer().getTickCount(), pos.hashCode())) {
            ci.cancel();
        }
    }
}
