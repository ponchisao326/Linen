package com.victorgponce.linen.chunkload.mixin.lodestone_assume_loaded;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.victorgponce.linen.chunkload.ChunkLoadHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.item.component.LodestoneTracker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// Paper patch 0245 Prevent various interactions from causing chunk loads in LodestoneTracker
@Mixin(LodestoneTracker.class)
abstract class LodestoneTrackerMixin {

    @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/ai/village/poi/PoiManager;existsAtPosition(Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/core/BlockPos;)Z"))
    private boolean linen$keepTargetInUnloadedChunk(PoiManager poi, ResourceKey<PoiType> type, BlockPos pos, Operation<Boolean> original, @Local(argsOnly = true) ServerLevel level) {
        return !ChunkLoadHelper.isChunkLoaded(level, pos) || original.call(poi, type, pos);
    }
}
