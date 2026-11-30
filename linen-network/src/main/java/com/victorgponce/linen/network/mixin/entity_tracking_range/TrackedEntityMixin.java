package com.victorgponce.linen.network.mixin.entity_tracking_range;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.victorgponce.linen.network.EntityTrackingRanges;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

// Paper patch 0309 Tracking Range Improvements in ChunkMap TrackedEntity
@Mixin(targets = "net.minecraft.server.level.ChunkMap$TrackedEntity")
abstract class TrackedEntityMixin {

    @Shadow
    @Final
    Entity entity;

    @Shadow
    @Final
    private int range;

    @Shadow
    protected abstract int scaledRange(int range);

    @WrapMethod(method = "getEffectiveRange")
    private int linen$categoryRangeOfPassengers(Operation<Integer> original) {
        if (this.entity.getPassengers().isEmpty()) {
            return original.call();
        }
        return this.scaledRange(EntityTrackingRanges.withPassengers(this.range, this.entity.getIndirectPassengers(), EntityTrackingRanges::passengerRange));
    }
}
