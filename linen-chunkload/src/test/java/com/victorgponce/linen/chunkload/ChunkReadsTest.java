package com.victorgponce.linen.chunkload;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.phys.AABB;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ChunkReadsTest {

    private static final double BORDER_SIZE = 64.0;

    @Test
    void readsOnlyBlocksWhoseChunkIsLoaded() {
        FakeLevel level = new FakeLevel().load(0, 0);

        assertTrue(ChunkReads.readableWithoutLoading(level, FakeLevel.PROBE, new BlockPos(15, 64, 15)));
        assertFalse(ChunkReads.readableWithoutLoading(level, FakeLevel.PROBE, new BlockPos(16, 64, 0)));
        assertFalse(ChunkReads.readableWithoutLoading(level, FakeLevel.PROBE, new BlockPos(-1, 64, 0)));
        assertEquals(List.of(new ChunkPos(0, 0), new ChunkPos(1, 0), new ChunkPos(-1, 0)), level.probed());
    }

    @Test
    void readsBlocksOutsideTheBuildHeightWithoutLookingUpTheChunk() {
        FakeLevel level = new FakeLevel();

        assertTrue(ChunkReads.readableWithoutLoading(level, FakeLevel.PROBE, new BlockPos(40, 320, 40)));
        assertTrue(ChunkReads.readableWithoutLoading(level, FakeLevel.PROBE, new BlockPos(40, -65, 40)));
        assertFalse(ChunkReads.readableWithoutLoading(level, FakeLevel.PROBE, new BlockPos(40, 319, 40)));
        assertEquals(List.of(new ChunkPos(2, 2)), level.probed());
    }

    @Test
    void requiresTheWorldBorderBeforeLookingUpTheChunk() {
        FakeLevel level = new FakeLevel().load(0, 0).load(4, 0).load(-1, 0);
        WorldBorder border = border();

        assertTrue(ChunkReads.loadedAndInBounds(level, FakeLevel.PROBE, border, new BlockPos(5, 64, 5)));
        assertFalse(ChunkReads.loadedAndInBounds(level, FakeLevel.PROBE, border, new BlockPos(20, 64, 5)));
        assertFalse(ChunkReads.loadedAndInBounds(level, FakeLevel.PROBE, border, new BlockPos(70, 64, 5)));
        assertFalse(ChunkReads.loadedAndInBounds(level, FakeLevel.PROBE, border, new BlockPos(-5, 64, 5)));
        assertEquals(List.of(new ChunkPos(0, 0), new ChunkPos(1, 0)), level.probed());
    }

    @Test
    void readableInBoundsKeepsTheOutOfHeightShortcutInsideTheBorder() {
        FakeLevel level = new FakeLevel();
        WorldBorder border = border();

        ChunkPos elsewhere = new ChunkPos(9, 9);

        assertTrue(ChunkReads.readableInBounds(level, FakeLevel.PROBE, border, new BlockPos(5, 400, 5), elsewhere));
        assertFalse(ChunkReads.readableInBounds(level, FakeLevel.PROBE, border, new BlockPos(70, 400, 5), elsewhere));
        assertFalse(ChunkReads.readableInBounds(level, FakeLevel.PROBE, border, new BlockPos(5, 64, 5), elsewhere));
    }

    @Test
    void spawnReadsInsideTheHeldChunkNeverLookUpAChunk() {
        FakeLevel level = new FakeLevel();
        WorldBorder border = border();
        ChunkPos held = new ChunkPos(0, 0);

        assertTrue(ChunkReads.readableInBounds(level, FakeLevel.PROBE, border, new BlockPos(5, 64, 5), held));
        assertTrue(ChunkReads.loadedAndInBounds(level, FakeLevel.PROBE, border, new BlockPos(15, 64, 15), held));
        assertEquals(List.of(), level.probed());
    }

    @Test
    void spawnReadsOutsideTheHeldChunkStillLookUpTheirChunk() {
        FakeLevel level = new FakeLevel().load(1, 0);
        WorldBorder border = border();
        ChunkPos held = new ChunkPos(0, 0);

        assertTrue(ChunkReads.loadedAndInBounds(level, FakeLevel.PROBE, border, new BlockPos(20, 64, 5), held));
        assertFalse(ChunkReads.readableInBounds(level, FakeLevel.PROBE, border, new BlockPos(5, 64, 20), held));
        assertEquals(List.of(new ChunkPos(1, 0), new ChunkPos(0, 1)), level.probed());
    }

    @Test
    void spawnReadsInsideTheHeldChunkStillRespectTheBorder() {
        FakeLevel level = new FakeLevel();
        WorldBorder border = border();
        ChunkPos held = new ChunkPos(4, 0);

        assertFalse(ChunkReads.readableInBounds(level, FakeLevel.PROBE, border, new BlockPos(70, 64, 5), held));
        assertFalse(ChunkReads.loadedAndInBounds(level, FakeLevel.PROBE, border, new BlockPos(70, 64, 5), held));
        assertEquals(List.of(), level.probed());
    }

    @Test
    void movesCheckEveryChunkWithinThreeBlocksOfTheBox() {
        FakeLevel level = new FakeLevel().load(0, -1).load(0, 0).load(1, -1).load(1, 0);
        AABB box = new AABB(14.2, 64.0, 1.0, 14.8, 65.8, 1.6);

        assertTrue(ChunkReads.loadedForMove(level, FakeLevel.PROBE, box));
        assertEquals(Set.of(new ChunkPos(0, -1), new ChunkPos(0, 0), new ChunkPos(1, -1), new ChunkPos(1, 0)), Set.copyOf(level.probed()));

        level.unload(1, -1);
        assertFalse(ChunkReads.loadedForMove(level, FakeLevel.PROBE, box));
    }

    @Test
    void movesInsideOneChunkOnlyNeedThatChunk() {
        FakeLevel level = new FakeLevel().load(0, 0);

        assertTrue(ChunkReads.loadedForMove(level, FakeLevel.PROBE, new AABB(5.0, 64.0, 5.0, 6.0, 66.0, 6.0)));
        assertEquals(List.of(new ChunkPos(0, 0)), level.probed());
    }

    @Test
    void floorsNegativeCoordinatesIntoTheirChunk() {
        FakeLevel level = new FakeLevel().load(-1, 0);

        assertTrue(ChunkReads.loadedAt(level, FakeLevel.PROBE, -0.5, 15.99));
        assertFalse(ChunkReads.loadedAt(level, FakeLevel.PROBE, 0.0, 15.99));
        assertFalse(ChunkReads.loadedAt(level, FakeLevel.PROBE, -0.5, 16.0));
    }

    private static WorldBorder border() {
        WorldBorder border = new WorldBorder();
        border.setCenter(BORDER_SIZE / 2.0, BORDER_SIZE / 2.0);
        border.setSize(BORDER_SIZE);
        return border;
    }
}
