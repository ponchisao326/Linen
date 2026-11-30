package com.victorgponce.linen.chunkload.mixin.dynamic_listener_no_sync_load;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.victorgponce.linen.chunkload.ChunkLoadHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.gameevent.DynamicGameEventListener;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// Paper patch 0717 Do not sync load chunk for dynamic game event listener registration in DynamicGameEventListener
@Mixin(DynamicGameEventListener.class)
abstract class DynamicGameEventListenerMixin {

    @WrapOperation(method = "ifChunkExists", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/LevelReader;getChunk(IILnet/minecraft/world/level/chunk/status/ChunkStatus;Z)Lnet/minecraft/world/level/chunk/ChunkAccess;"))
    private static ChunkAccess linen$loadedChunkOnly(LevelReader reader, int chunkX, int chunkZ, ChunkStatus status, boolean load, Operation<ChunkAccess> original) {
        return reader instanceof Level level ? ChunkLoadHelper.getChunkIfLoaded(level, chunkX, chunkZ) : original.call(reader, chunkX, chunkZ, status, load);
    }
}
