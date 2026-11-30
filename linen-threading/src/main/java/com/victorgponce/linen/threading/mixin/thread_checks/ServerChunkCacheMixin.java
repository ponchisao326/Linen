package com.victorgponce.linen.threading.mixin.thread_checks;

import com.victorgponce.linen.threading.ThreadCheck;
import com.victorgponce.linen.threading.ThreadChecks;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Folia patch 0003 Threaded Regions TickThread checks in ServerChunkCache
@Mixin(ServerChunkCache.class)
abstract class ServerChunkCacheMixin {

    @Inject(method = "getChunk(IILnet/minecraft/world/level/chunk/status/ChunkStatus;Z)Lnet/minecraft/world/level/chunk/ChunkAccess;", at = @At("HEAD"))
    private void linen$checkChunkLoad(int chunkX, int chunkZ, ChunkStatus status, boolean load, CallbackInfoReturnable<ChunkAccess> cir) {
        if (load) {
            ThreadChecks.check(ThreadCheck.CHUNK_LOAD);
        }
    }
}
