package com.victorgponce.linen.chunkload.mixin.maps_no_load;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.victorgponce.linen.chunkload.ChunkLoadHelper;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// Paper patch 0362 Maps shouldn't load chunks in MapItem
@Mixin(MapItem.class)
abstract class MapItemMixin {

    @WrapOperation(method = "update", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;getChunk(II)Lnet/minecraft/world/level/chunk/LevelChunk;"))
    private LevelChunk linen$loadedChunkOnly(Level level, int chunkX, int chunkZ, Operation<LevelChunk> original) {
        return ChunkLoadHelper.getChunkIfLoaded(level, chunkX, chunkZ);
    }

    @WrapOperation(method = "update", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/chunk/LevelChunk;isEmpty()Z"))
    private boolean linen$skipUnloadedColumn(LevelChunk chunk, Operation<Boolean> original) {
        return chunk == null || original.call(chunk);
    }
}
