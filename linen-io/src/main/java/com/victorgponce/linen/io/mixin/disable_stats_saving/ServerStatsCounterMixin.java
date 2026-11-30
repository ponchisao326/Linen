package com.victorgponce.linen.io.mixin.disable_stats_saving;

import net.minecraft.stats.ServerStatsCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Spigot patch 0029 Allow statistics to be disabled or forced in ServerStatsCounter
@Mixin(ServerStatsCounter.class)
abstract class ServerStatsCounterMixin {

    @Inject(method = "save", at = @At("HEAD"), cancellable = true)
    private void linen$skipStatsFile(CallbackInfo ci) {
        ci.cancel();
    }
}
