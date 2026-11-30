package com.victorgponce.linen.io.mixin.usercache_size;

import com.victorgponce.linen.io.IoFeatures;
import net.minecraft.server.players.GameProfileCache;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

// Spigot patch 0047 Configurable UserCache cap in GameProfileCache
@Mixin(GameProfileCache.class)
abstract class GameProfileCacheMixin {

    @ModifyArg(method = "save", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/players/GameProfileCache;getTopMRUProfiles(I)Ljava/util/stream/Stream;"))
    private int linen$configuredCap(int vanillaCap) {
        return IoFeatures.USERCACHE_ENTRIES.get();
    }
}
