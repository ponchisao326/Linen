package com.victorgponce.linen.chunkload.mixin.strict_has_chunk;

import com.victorgponce.linen.chunkload.ChunkLoadHelper;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Paper patch 0559 Use getChunkIfLoadedImmediately in places in ServerChunkCache
@Mixin(ServerChunkCache.class)
abstract class ServerChunkCacheMixin {

    @Shadow
    @Final
    ServerLevel level;

    @Inject(method = "hasChunk", at = @At("HEAD"), cancellable = true)
    private void linen$hasFullChunk(int chunkX, int chunkZ, CallbackInfoReturnable<Boolean> cir) {
        if (!ChunkLoadHelper.chunkSourceAnswersWithoutLoading()) {
            cir.setReturnValue(ChunkLoadHelper.isChunkLoaded(this.level, chunkX, chunkZ));
        }
    }
}
