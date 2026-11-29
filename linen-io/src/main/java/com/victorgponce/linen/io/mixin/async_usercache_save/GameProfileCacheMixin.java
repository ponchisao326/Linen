package com.victorgponce.linen.io.mixin.async_usercache_save;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.victorgponce.linen.io.UserCacheSaves;
import net.minecraft.server.players.GameProfileCache;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// Paper patch 0097 Async GameProfileCache saving in GameProfileCache
@Mixin(GameProfileCache.class)
abstract class GameProfileCacheMixin {

    @WrapOperation(method = {"add", "get(Ljava/lang/String;)Ljava/util/Optional;"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/server/players/GameProfileCache;save()V"))
    private void linen$saveInBackground(GameProfileCache cache, Operation<Void> original) {
        UserCacheSaves.request(() -> original.call(cache));
    }
}
