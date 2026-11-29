package com.victorgponce.linen.io.mixin.incremental_chunk_autosave;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.victorgponce.linen.io.ChunkAutosave;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// Paper patch 1030 Incremental chunk and player saving in ServerLevel
@Mixin(ServerLevel.class)
abstract class ServerLevelMixin {

    @WrapOperation(method = "save(Lnet/minecraft/util/ProgressListener;ZZ)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerChunkCache;save(Z)V"))
    private void linen$leaveChunksToMoonrise(ServerChunkCache chunks, boolean flush, Operation<Void> original) {
        if (!ChunkAutosave.deferred()) {
            original.call(chunks, flush);
        }
    }
}
