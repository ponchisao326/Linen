package com.victorgponce.linen.spawning.mixin.async_mob_spawning;

import com.victorgponce.linen.spawning.SpawnStateSnapshots;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.BooleanSupplier;

// Pufferfish patch Optimize mob spawning
@Mixin(ServerLevel.class)
abstract class ServerLevelMixin {

    @Inject(method = "tick", at = @At("TAIL"))
    private void linen$snapshotSpawnState(BooleanSupplier hasTimeLeft, CallbackInfo ci) {
        ServerLevel level = (ServerLevel) (Object) this;
        if (!level.isDebug() && level.tickRateManager().runsNormally()) {
            ((SpawnStateSnapshots) level.getChunkSource()).linen$snapshotSpawnState();
        }
    }
}
