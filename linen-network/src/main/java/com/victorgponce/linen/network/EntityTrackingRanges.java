package com.victorgponce.linen.network;

import net.minecraft.world.entity.Entity;

import java.util.function.ToIntFunction;

// Paper patch 0309 Tracking Range Improvements in ChunkMap
public final class EntityTrackingRanges {

    private static final int BLOCKS_PER_CHUNK = 16;

    private EntityTrackingRanges() {
    }

    public static int rangeFor(Entity entity, int vanillaRange) {
        return EntityTrackingCategory.of(entity.getClass()).range(vanillaRange);
    }

    public static int passengerRange(Entity passenger) {
        return rangeFor(passenger, passenger.getType().clientTrackingRange() * BLOCKS_PER_CHUNK);
    }

    public static <T> int withPassengers(int ownRange, Iterable<T> passengers, ToIntFunction<T> passengerRange) {
        int range = ownRange;
        for (T passenger : passengers) {
            range = Math.max(range, passengerRange.applyAsInt(passenger));
        }
        return range;
    }
}
