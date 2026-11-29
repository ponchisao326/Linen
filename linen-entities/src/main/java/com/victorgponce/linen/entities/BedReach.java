package com.victorgponce.linen.entities;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;

// Paper patch 0298 Prevent sync chunk loads when villagers try to find beds in SleepInBed
public final class BedReach {

    private static final double SLEEP_DISTANCE = 2.0;

    private BedReach() {
    }

    public static boolean canReach(BlockPos bed, LivingEntity sleeper) {
        return bed.closerToCenterThan(sleeper.position(), SLEEP_DISTANCE);
    }
}
