package com.victorgponce.linen.chunkload;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

// Paper patch 0245 Prevent various interactions from causing chunk loads
public final class RaycastMiss {

    private RaycastMiss() {
    }

    public static BlockHitResult of(ClipContext context) {
        Vec3 towardsStart = context.getFrom().subtract(context.getTo());
        return BlockHitResult.miss(context.getTo(), Direction.getNearest(towardsStart.x, towardsStart.y, towardsStart.z), BlockPos.containing(context.getTo()));
    }
}
