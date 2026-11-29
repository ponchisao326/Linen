package com.victorgponce.linen.entities;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

// Paper patch 1003 Remove streams from hot code
public final class WantedItems {

    private static final double HORIZONTAL_RANGE = 32.0;
    private static final double VERTICAL_RANGE = 16.0;
    private static final double MAX_DISTANCE = 32.0;

    private WantedItems() {
    }

    public static Optional<ItemEntity> nearestVisible(ServerLevel level, Mob mob) {
        List<ItemEntity> candidates = level.getEntitiesOfClass(ItemEntity.class, mob.getBoundingBox().inflate(HORIZONTAL_RANGE, VERTICAL_RANGE, HORIZONTAL_RANGE), item -> item.closerThan(mob, MAX_DISTANCE) && mob.wantsToPickUp(item.getItem()));
        candidates.sort(Comparator.comparingDouble(mob::distanceToSqr));
        for (ItemEntity item : candidates) {
            if (mob.hasLineOfSight(item)) {
                return Optional.of(item);
            }
        }
        return Optional.empty();
    }
}
