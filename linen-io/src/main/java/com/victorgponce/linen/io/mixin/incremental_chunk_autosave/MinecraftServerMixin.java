package com.victorgponce.linen.io.mixin.incremental_chunk_autosave;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.victorgponce.linen.io.ChunkAutosave;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// Paper patch 1030 Incremental chunk and player saving in MinecraftServer
@Mixin(MinecraftServer.class)
abstract class MinecraftServerMixin {

    @WrapOperation(method = "saveEverything", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/MinecraftServer;saveAllChunks(ZZZ)Z"))
    private boolean linen$deferChunksOnAutosave(MinecraftServer server, boolean suppressLogs, boolean flush, boolean forced, Operation<Boolean> original, @Local(argsOnly = true, ordinal = 2) boolean force) {
        ChunkAutosave.setDeferred(!force);
        try {
            return original.call(server, suppressLogs, flush, forced);
        } finally {
            ChunkAutosave.setDeferred(false);
        }
    }
}
