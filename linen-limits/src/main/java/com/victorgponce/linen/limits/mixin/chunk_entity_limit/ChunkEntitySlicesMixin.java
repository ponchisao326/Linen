package com.victorgponce.linen.limits.mixin.chunk_entity_limit;

import com.victorgponce.linen.limits.ChunkEntityLimits;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.List;

// Paper patch 1000 Entity load save limit per chunk in ChunkEntitySlices
@Pseudo
@Mixin(targets = "ca.spottedleaf.moonrise.patches.chunk_system.level.entity.ChunkEntitySlices", remap = false)
abstract class ChunkEntitySlicesMixin {

    @ModifyVariable(method = "saveEntityChunk0", at = @At("HEAD"), argsOnly = true)
    private static List<Entity> linen$limitSavedEntities(List<Entity> entities) {
        return ChunkEntityLimits.limitSaved(entities);
    }
}
