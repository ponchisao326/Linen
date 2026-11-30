package com.victorgponce.linen.worldgen.mixin.swamp_hut_cat_deadlock;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.victorgponce.linen.worldgen.CatStructureLookup;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// Paper patch 0675 Fix swamp hut cat generation deadlock in StructureManager
@Mixin(StructureManager.class)
abstract class StructureManagerMixin {

    @WrapOperation(method = "startsForStructure(Lnet/minecraft/world/level/ChunkPos;Ljava/util/function/Predicate;)Ljava/util/List;", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/LevelAccessor;getChunk(IILnet/minecraft/world/level/chunk/status/ChunkStatus;)Lnet/minecraft/world/level/chunk/ChunkAccess;"))
    private ChunkAccess linen$readReferencesFromRegion(LevelAccessor level, int chunkX, int chunkZ, ChunkStatus status, Operation<ChunkAccess> original) {
        ChunkAccess chunk = CatStructureLookup.referencesChunk((StructureManager) (Object) this, chunkX, chunkZ, status);
        return chunk != null ? chunk : original.call(level, chunkX, chunkZ, status);
    }
}
