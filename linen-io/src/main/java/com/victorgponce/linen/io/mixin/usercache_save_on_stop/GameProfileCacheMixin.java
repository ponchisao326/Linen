package com.victorgponce.linen.io.mixin.usercache_save_on_stop;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.victorgponce.linen.io.UserCacheSaves;
import net.minecraft.server.players.GameProfileCache;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// Spigot patch 0049 Configurable save on stop only for UserCache in GameProfileCache
@Mixin(GameProfileCache.class)
abstract class GameProfileCacheMixin {

    @WrapOperation(method = {"add", "get(Ljava/lang/String;)Ljava/util/Optional;"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/server/players/GameProfileCache;save()V"))
    private void linen$saveOnStopOnly(GameProfileCache cache, Operation<Void> original) {
        UserCacheSaves.defer();
    }
}
