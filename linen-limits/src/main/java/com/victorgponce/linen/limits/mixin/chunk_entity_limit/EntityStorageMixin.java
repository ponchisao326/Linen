package com.victorgponce.linen.limits.mixin.chunk_entity_limit;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.victorgponce.linen.limits.ChunkEntityLimits;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.chunk.storage.EntityStorage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.stream.Stream;

// Paper patch 1000 Entity load save limit per chunk in EntityStorage
@Mixin(EntityStorage.class)
abstract class EntityStorageMixin {

    @ModifyExpressionValue(method = "storeEntities", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/entity/ChunkEntities;getEntities()Ljava/util/stream/Stream;"))
    private Stream<Entity> linen$limitSavedEntities(Stream<Entity> entities) {
        return ChunkEntityLimits.limitSaved(entities);
    }
}
