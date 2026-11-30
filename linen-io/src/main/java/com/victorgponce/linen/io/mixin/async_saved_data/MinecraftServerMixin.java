package com.victorgponce.linen.io.mixin.async_saved_data;

import com.victorgponce.linen.io.AsyncSavedData;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Paper patch 1028 Write SavedData IO async in MinecraftServer
@Mixin(MinecraftServer.class)
abstract class MinecraftServerMixin {

    @Inject(method = "stopServer", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/storage/LevelStorageSource$LevelStorageAccess;close()V"))
    private void linen$drainSavedDataWrites(CallbackInfo ci) {
        AsyncSavedData.drain();
    }
}
