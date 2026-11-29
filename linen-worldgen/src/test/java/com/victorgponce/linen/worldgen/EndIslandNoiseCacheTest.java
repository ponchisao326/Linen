package com.victorgponce.linen.worldgen;

import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EndIslandNoiseCacheTest {

    @Test
    void returnsTheStoredSampleForTheSameNoiseAndCell() {
        SimplexNoise noise = new SimplexNoise(RandomSource.create(1L));
        double value = noise.getValue(120, -64);

        assertTrue(Double.isNaN(EndIslandNoiseCache.lookup(noise, 120, -64)));
        EndIslandNoiseCache.store(noise, 120, -64, value);

        assertEquals(value, EndIslandNoiseCache.lookup(noise, 120, -64));
        assertTrue(Double.isNaN(EndIslandNoiseCache.lookup(noise, 121, -64)));
    }

    @Test
    void keepsSeparateTablesPerNoise() {
        SimplexNoise first = new SimplexNoise(RandomSource.create(2L));
        SimplexNoise second = new SimplexNoise(RandomSource.create(3L));

        EndIslandNoiseCache.store(first, 10, 10, 0.5);

        assertTrue(Double.isNaN(EndIslandNoiseCache.lookup(second, 10, 10)));
    }
}
