package com.victorgponce.linen.entities;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.BlockCollisions;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SweptBlocksTest {

    private static final double HALF_WIDTH = 0.49;
    private static final double HEIGHT = 0.7;
    private static final Vec3 RESTING_MOVE = new Vec3(0.0, -0.02, 0.0);
    private static final List<Vec3> CART_FEET = List.of(
            new Vec3(10.5, 64.0, 10.5),
            new Vec3(11.0, 64.0, 11.0),
            new Vec3(10.5, 64.5, 10.5),
            new Vec3(-3.5, 64.0, -0.2),
            new Vec3(16.0, 64.0, 5.5));

    @BeforeAll
    static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test
    void readsEveryCellVanillaReadsForTheMoveAndTheSupportSearch() {
        for (Vec3 feet : CART_FEET) {
            AABB box = cartBox(feet);
            FakeCollisionLevel level = floorOfHoppers(feet);
            Set<BlockPos> vanilla = vanillaReads(level, box);

            new SweptBlocks().capture(level, box, box.expandTowards(RESTING_MOVE));

            assertTrue(level.reads().containsAll(vanilla), feet::toString);
        }
    }

    @Test
    void noticesAChangeInAnyCellVanillaReads() {
        for (Vec3 feet : CART_FEET) {
            AABB box = cartBox(feet);
            FakeCollisionLevel level = floorOfHoppers(feet);
            Set<BlockPos> vanilla = vanillaReads(level, box);
            SweptBlocks blocks = new SweptBlocks();
            assertTrue(blocks.capture(level, box, box.expandTowards(RESTING_MOVE)), feet::toString);

            for (BlockPos pos : vanilla) {
                BlockState original = level.getBlockState(pos);
                level.set(pos, original.is(Blocks.STONE) ? Blocks.ANDESITE.defaultBlockState() : Blocks.STONE.defaultBlockState());
                assertFalse(blocks.isUnchanged(level), pos::toString);
                level.set(pos, original);
                assertTrue(blocks.isUnchanged(level), pos::toString);
            }
        }
    }

    @Test
    void ignoresChangesOutsideTheCellsTheMoveCanTouch() {
        Vec3 feet = CART_FEET.getFirst();
        AABB box = cartBox(feet);
        FakeCollisionLevel level = floorOfHoppers(feet);
        SweptBlocks blocks = new SweptBlocks();
        blocks.capture(level, box, box.expandTowards(RESTING_MOVE));

        level.set(BlockPos.containing(feet).above(3), Blocks.STONE.defaultBlockState());
        level.set(BlockPos.containing(feet).below(3), Blocks.AIR.defaultBlockState());
        level.set(BlockPos.containing(feet).east(3), Blocks.STONE.defaultBlockState());

        assertTrue(blocks.isUnchanged(level));
    }

    @Test
    void noticesAChunkThatUnloadsOrLoadsUnderTheCart() {
        Vec3 feet = new Vec3(16.0, 64.0, 5.5);
        AABB box = cartBox(feet);
        FakeCollisionLevel level = floorOfHoppers(feet);
        SweptBlocks blocks = new SweptBlocks();
        blocks.capture(level, box, box.expandTowards(RESTING_MOVE));

        level.unload(1, 0);
        assertFalse(blocks.isUnchanged(level));
        level.load(1, 0);
        assertTrue(blocks.isUnchanged(level));

        level.unload(0, 0);
        blocks.capture(level, box, box.expandTowards(RESTING_MOVE));
        level.load(0, 0);
        assertFalse(blocks.isUnchanged(level));
    }

    @Test
    void refusesBlocksWhoseCollisionShapeDependsOnMoreThanTheirState() {
        Vec3 feet = CART_FEET.getFirst();
        AABB box = cartBox(feet);
        BlockPos below = BlockPos.containing(feet).below();

        for (Block block : List.of(Blocks.MOVING_PISTON, Blocks.SHULKER_BOX, Blocks.SCAFFOLDING, Blocks.POWDER_SNOW)) {
            FakeCollisionLevel level = floorOfHoppers(feet).set(below, block.defaultBlockState());
            assertFalse(new SweptBlocks().capture(level, box, box.expandTowards(RESTING_MOVE)), block::toString);
        }
        for (Block block : List.of(Blocks.HOPPER, Blocks.CHEST, Blocks.STONE_SLAB, Blocks.WATER, Blocks.RAIL)) {
            FakeCollisionLevel level = floorOfHoppers(feet).set(below, block.defaultBlockState());
            assertTrue(new SweptBlocks().capture(level, box, box.expandTowards(RESTING_MOVE)), block::toString);
        }
    }

    @Test
    void remembersTheCellThatRefusedTheCaptureUntilItChanges() {
        Vec3 feet = CART_FEET.getFirst();
        AABB box = cartBox(feet);
        BlockPos below = BlockPos.containing(feet).below();
        FakeCollisionLevel level = floorOfHoppers(feet).set(below, Blocks.SHULKER_BOX.defaultBlockState());
        SweptBlocks blocks = new SweptBlocks();

        assertFalse(blocks.capture(level, box, box.expandTowards(RESTING_MOVE)));
        assertTrue(blocks.isStillBlocked(level));

        level.set(below, Blocks.RED_SHULKER_BOX.defaultBlockState());
        assertFalse(blocks.isStillBlocked(level));
        assertFalse(blocks.capture(level, box, box.expandTowards(RESTING_MOVE)));
        level.unload(0, 0);
        assertFalse(blocks.isStillBlocked(level));
        level.load(0, 0);

        level.set(below, Blocks.HOPPER.defaultBlockState());
        assertTrue(blocks.capture(level, box, box.expandTowards(RESTING_MOVE)));
        assertFalse(blocks.isStillBlocked(level));
    }

    private static AABB cartBox(Vec3 feet) {
        return new AABB(feet.x - HALF_WIDTH, feet.y, feet.z - HALF_WIDTH, feet.x + HALF_WIDTH, feet.y + HEIGHT, feet.z + HALF_WIDTH);
    }

    private static FakeCollisionLevel floorOfHoppers(Vec3 feet) {
        FakeCollisionLevel level = new FakeCollisionLevel();
        BlockPos center = BlockPos.containing(feet);
        for (int x = -3; x <= 3; x++) {
            for (int z = -3; z <= 3; z++) {
                level.set(center.offset(x, -1, z), Blocks.HOPPER.defaultBlockState());
                level.set(center.offset(x, -2, z), Blocks.CHEST.defaultBlockState());
            }
        }
        level.forgetReads();
        return level;
    }

    private static Set<BlockPos> vanillaReads(FakeCollisionLevel level, AABB box) {
        level.forgetReads();
        BlockCollisions<BlockPos> sweep = new BlockCollisions<>(level, null, box.expandTowards(RESTING_MOVE), false, (pos, shape) -> pos);
        sweep.forEachRemaining(pos -> {
        });
        AABB support = new AABB(box.minX, box.minY - 1.0E-6, box.minZ, box.maxX, box.minY, box.maxZ);
        BlockCollisions<BlockPos> supportSearch = new BlockCollisions<>(level, null, support, false, (pos, shape) -> pos);
        supportSearch.forEachRemaining(pos -> {
        });
        Set<BlockPos> reads = new HashSet<>(level.reads());
        level.forgetReads();
        return reads;
    }
}
