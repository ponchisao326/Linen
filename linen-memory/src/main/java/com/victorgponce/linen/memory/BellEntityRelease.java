package com.victorgponce.linen.memory;

import com.victorgponce.linen.memory.mixin.bell_entity_release.BellBlockEntityAccessor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BellBlockEntity;

// Paper patch 0422 Fix bell block entity memory leak in BellBlockEntity
public final class BellEntityRelease {

    private static final long REFRESH_AFTER_TICKS = 60L;

    private BellEntityRelease() {
    }

    public static void releaseWhenStale(Level level, BellBlockEntity bell) {
        BellBlockEntityAccessor accessor = (BellBlockEntityAccessor) bell;
        boolean idle = !bell.shaking && !accessor.linen$resonating();
        if (idle && level.getGameTime() > accessor.linen$lastRingTimestamp() + REFRESH_AFTER_TICKS) {
            accessor.linen$setNearbyEntities(null);
        }
    }
}
