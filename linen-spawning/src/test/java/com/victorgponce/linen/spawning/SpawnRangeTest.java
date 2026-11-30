package com.victorgponce.linen.spawning;

import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SpawnRangeTest {

    @Test
    void effectiveRangeIsBoundedByViewDistanceAndTheVanillaRange() {
        assertEquals(6, SpawnRange.effectiveRange(6, 10));
        assertEquals(4, SpawnRange.effectiveRange(6, 4));
        assertEquals(8, SpawnRange.effectiveRange(8, 32));
        assertEquals(2, SpawnRange.effectiveRange(8, 2));
    }

    @Test
    void onlyARangeBelowEightChunksReducesSpawning() {
        assertFalse(SpawnRange.reduces(8));
        assertTrue(SpawnRange.reduces(7));
        assertEquals(16384.0, SpawnRange.rangeSquared(8));
        assertEquals(96.0 * 96.0, SpawnRange.rangeSquared(6));
    }

    @Test
    void distanceIsMeasuredFromTheChunkCenter() {
        assertEquals(0.0, SpawnRange.distanceSquared(0, 0, 8.0, 8.0));
        assertEquals(64.0 + 64.0, SpawnRange.distanceSquared(-1, -1, 0.0, 0.0));
        assertEquals(100.0, SpawnRange.distanceSquared(2, 0, 30.0, 8.0));
    }

    @Test
    void theRangeBoundaryIsExclusiveLikeSpigot() {
        SpawnRange atEdge = range(new double[] {8.0 + 96.0}, new double[] {8.0}, 6);
        SpawnRange inside = range(new double[] {8.0 + 95.99}, new double[] {8.0}, 6);

        assertFalse(atEdge.anyPlayerWithin(0, 0));
        assertTrue(inside.anyPlayerWithin(0, 0));
    }

    @Test
    void matchesAScanOfEveryPlayer() {
        Random random = new Random(7);
        for (int rangeChunks = 1; rangeChunks < SpawnRange.VANILLA_RANGE_CHUNKS; rangeChunks++) {
            for (int round = 0; round < 40; round++) {
                int count = random.nextInt(12);
                double[] x = new double[count];
                double[] z = new double[count];
                for (int i = 0; i < count; i++) {
                    x[i] = random.nextDouble() * 800.0 - 400.0;
                    z[i] = random.nextDouble() * 800.0 - 400.0;
                }
                SpawnRange range = range(x, z, rangeChunks);
                double limit = SpawnRange.rangeSquared(rangeChunks);
                for (int query = 0; query < 80; query++) {
                    int chunkX = random.nextInt(60) - 30;
                    int chunkZ = random.nextInt(60) - 30;
                    boolean expected = false;
                    for (int i = 0; i < count; i++) {
                        expected |= SpawnRange.distanceSquared(chunkX, chunkZ, x[i], z[i]) < limit;
                    }
                    assertEquals(expected, range.anyPlayerWithin(chunkX, chunkZ));
                }
            }
        }
    }

    @Test
    void noPlayersMeansNoSpawning() {
        assertFalse(range(new double[0], new double[0], 6).anyPlayerWithin(0, 0));
    }

    private static SpawnRange range(double[] x, double[] z, int rangeChunks) {
        int[] chunkX = new int[x.length];
        int[] chunkZ = new int[z.length];
        for (int i = 0; i < x.length; i++) {
            chunkX[i] = Math.floorDiv((int) Math.floor(x[i]), 16);
            chunkZ[i] = Math.floorDiv((int) Math.floor(z[i]), 16);
        }
        return new SpawnRange(chunkX, chunkZ, x, z, x.length, rangeChunks);
    }
}
