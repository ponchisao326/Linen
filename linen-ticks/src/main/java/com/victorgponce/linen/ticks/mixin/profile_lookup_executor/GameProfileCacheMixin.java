package com.victorgponce.linen.ticks.mixin.profile_lookup_executor;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.victorgponce.linen.ticks.ProfileLookups;
import net.minecraft.server.players.GameProfileCache;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.concurrent.ExecutorService;

// Paper patch 0135 Do not submit profile lookups to worldgen threads in GameProfileCache
@Mixin(GameProfileCache.class)
abstract class GameProfileCacheMixin {

    @WrapOperation(method = "getAsync", at = @At(value = "INVOKE", target = "Lnet/minecraft/Util;backgroundExecutor()Ljava/util/concurrent/ExecutorService;"))
    private ExecutorService linen$useProfileExecutor(Operation<ExecutorService> original) {
        return ProfileLookups.executor();
    }
}
