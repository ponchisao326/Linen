package com.victorgponce.linen.network.mixin.lag_compensation;

import com.victorgponce.linen.network.LagCompensation;
import com.victorgponce.linen.network.LagCompensationTicks;
import com.victorgponce.linen.network.NetworkFeatures;
import net.minecraft.server.level.ServerPlayerGameMode;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Paper patch 1026 Lag compensation ticks in ServerPlayerGameMode
@Mixin(ServerPlayerGameMode.class)
abstract class ServerPlayerGameModeMixin {

    @Shadow
    private int gameTicks;

    @Unique
    private long linen$lastLagTick = LagCompensation.NOT_SEEN;

    @Inject(method = "tick", at = @At("HEAD"))
    private void linen$catchUpMissedTicks(CallbackInfo callback) {
        if (!NetworkFeatures.LAG_COMPENSATE_BLOCK_BREAKING.get()) {
            this.linen$lastLagTick = LagCompensation.NOT_SEEN;
            return;
        }
        long lagTick = LagCompensationTicks.current();
        this.gameTicks += LagCompensation.missedGameTicks(this.linen$lastLagTick, lagTick);
        this.linen$lastLagTick = lagTick;
    }
}
