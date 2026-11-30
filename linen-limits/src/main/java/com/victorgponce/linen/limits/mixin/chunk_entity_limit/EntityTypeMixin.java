package com.victorgponce.linen.limits.mixin.chunk_entity_limit;

import com.victorgponce.linen.limits.ChunkEntityLimits;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.EntityType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.List;

// Paper patch 1000 Entity load save limit per chunk in EntityType
@Mixin(EntityType.class)
abstract class EntityTypeMixin {

    @ModifyVariable(method = "loadEntitiesRecursive", at = @At("HEAD"), argsOnly = true)
    private static List<? extends Tag> linen$limitLoadedEntities(List<? extends Tag> tags) {
        return ChunkEntityLimits.limitLoaded(tags);
    }
}
