package com.victorgponce.linen.chunkload;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RaycastMissTest {

    @BeforeAll
    static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test
    void missesAtTheEndOfTheRayFacingBackToItsStart() {
        Vec3 from = new Vec3(0.5, 70.0, 0.5);
        Vec3 to = new Vec3(40.25, 64.5, -3.75);

        BlockHitResult miss = RaycastMiss.of(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, CollisionContext.empty()));

        assertEquals(HitResult.Type.MISS, miss.getType());
        assertEquals(to, miss.getLocation());
        assertEquals(new BlockPos(40, 64, -4), miss.getBlockPos());
        assertEquals(Direction.WEST, miss.getDirection());
    }

    @Test
    void verticalRaysFaceUpOrDown() {
        Vec3 from = new Vec3(8.0, 100.0, 8.0);
        Vec3 down = new Vec3(8.5, -10.0, 7.5);

        BlockHitResult miss = RaycastMiss.of(new ClipContext(from, down, ClipContext.Block.OUTLINE, ClipContext.Fluid.ANY, CollisionContext.empty()));

        assertEquals(Direction.UP, miss.getDirection());
        assertEquals(new BlockPos(8, -10, 7), miss.getBlockPos());
    }
}
