package com.victorgponce.linen.entities.mixin.async_pathfinding;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.victorgponce.linen.entities.AsyncPathfinding;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Map;

// Petal patch Async Pathfinding in LevelChunk
@Mixin(LevelChunk.class)
abstract class LevelChunkMixin {

    @WrapOperation(method = "getBlockEntity(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/chunk/LevelChunk$EntityCreationType;)Lnet/minecraft/world/level/block/entity/BlockEntity;", at = @At(value = "INVOKE", target = "Ljava/util/Map;remove(Ljava/lang/Object;)Ljava/lang/Object;"), require = 2)
    private Object linen$keepBlockEntityMapsOffWorkers(Map<?, ?> map, Object key, Operation<Object> original) {
        return AsyncPathfinding.onWorker() ? null : original.call(map, key);
    }
}
