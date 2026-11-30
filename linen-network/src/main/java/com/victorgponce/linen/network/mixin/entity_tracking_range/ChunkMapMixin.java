package com.victorgponce.linen.network.mixin.entity_tracking_range;

import com.llamalad7.mixinextras.sugar.Local;
import com.victorgponce.linen.network.EntityTrackingRanges;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

// Spigot patch 0013 Entity Tracking Ranges in ChunkMap
@Mixin(ChunkMap.class)
abstract class ChunkMapMixin {

    @ModifyVariable(method = "addEntity", at = @At(value = "STORE", ordinal = 0), ordinal = 0)
    private int linen$categoryTrackingRange(int vanillaRange, @Local(argsOnly = true) Entity entity) {
        return EntityTrackingRanges.rangeFor(entity, vanillaRange);
    }
}
