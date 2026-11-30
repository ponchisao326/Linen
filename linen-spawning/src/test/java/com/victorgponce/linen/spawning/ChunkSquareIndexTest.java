package com.victorgponce.linen.spawning;

import it.unimi.dsi.fastutil.ints.IntArrayList;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ChunkSquareIndexTest {

    private static final int[] RADII = {0, 1, 2, 3, 8, 10, 32};

    @Test
    void findsExactlyThePlayersWhoseSquareContainsTheChunk() {
        Random random = new Random(42);
        for (int radius : RADII) {
            for (int round = 0; round < 50; round++) {
                int count = random.nextInt(40);
                int[] chunkX = new int[count + 3];
                int[] chunkZ = new int[count + 3];
                for (int i = 0; i < count; i++) {
                    chunkX[i] = random.nextInt(120) - 60;
                    chunkZ[i] = random.nextInt(120) - 60;
                }
                ChunkSquareIndex index = new ChunkSquareIndex(chunkX, chunkZ, count, radius);
                IntArrayList found = new IntArrayList();
                for (int query = 0; query < 60; query++) {
                    int x = random.nextInt(160) - 80;
                    int z = random.nextInt(160) - 80;
                    index.collect(x, z, found);
                    assertEquals(bruteForce(chunkX, chunkZ, count, radius, x, z), sorted(found));
                }
            }
        }
    }

    @Test
    void includesTheSquareEdgeAndExcludesOneChunkPastIt() {
        int[] chunkX = {-5};
        int[] chunkZ = {7};
        ChunkSquareIndex index = new ChunkSquareIndex(chunkX, chunkZ, 1, 4);
        IntArrayList found = new IntArrayList();

        index.collect(-9, 11, found);
        assertEquals(List.of(0), sorted(found));
        index.collect(-1, 3, found);
        assertEquals(List.of(0), sorted(found));
        index.collect(-10, 7, found);
        assertTrue(found.isEmpty());
        index.collect(-5, 12, found);
        assertTrue(found.isEmpty());
    }

    @Test
    void ignoresSlotsPastTheCountAndClearsTheTarget() {
        int[] chunkX = {0, 0};
        int[] chunkZ = {0, 0};
        ChunkSquareIndex index = new ChunkSquareIndex(chunkX, chunkZ, 1, 2);
        IntArrayList found = new IntArrayList(new int[] {99});

        index.collect(1, 1, found);

        assertEquals(List.of(0), sorted(found));
    }

    private static List<Integer> bruteForce(int[] chunkX, int[] chunkZ, int count, int radius, int x, int z) {
        List<Integer> expected = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            if (Math.abs(chunkX[i] - x) <= radius && Math.abs(chunkZ[i] - z) <= radius) {
                expected.add(i);
            }
        }
        return expected;
    }

    private static List<Integer> sorted(IntArrayList found) {
        List<Integer> values = new ArrayList<>(found);
        values.sort(Integer::compare);
        return values;
    }
}
