package com.victorgponce.linen.ticks.mixin.random_tick_rates;

import com.victorgponce.linen.ticks.RandomTickRates;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.GrassBlock;
import net.minecraft.world.level.block.SpreadingSnowyDirtBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Paper patch 0084 Configurable random tick rates for blocks in SpreadingSnowyDirtBlock
@Mixin(SpreadingSnowyDirtBlock.class)
abstract class SpreadingSnowyDirtBlockMixin {

    @Inject(method = "randomTick", at = @At("HEAD"), cancellable = true)
    private void linen$skipGrassByRate(BlockState state, ServerLevel level, BlockPos pos, RandomSource random, CallbackInfo ci) {
        if ((Object) this instanceof GrassBlock && RandomTickRates.skipsGrassSpread(level.getServer().getTickCount(), pos.hashCode())) {
            ci.cancel();
        }
    }
}
