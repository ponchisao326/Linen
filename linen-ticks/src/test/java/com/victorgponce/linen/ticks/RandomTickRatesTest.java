package com.victorgponce.linen.ticks;

import net.minecraft.core.BlockPos;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RandomTickRatesTest {

    private static final List<BlockPos> POSITIONS = List.of(new BlockPos(0, 64, 0), new BlockPos(-30000000, -64, 29999999), new BlockPos(17, 319, -4), new BlockPos(-1, 0, -1));

    @Test
    void neverSkipsAtTheVanillaRate() {
        for (BlockPos pos : POSITIONS) {
            for (int tick = -50; tick < 50; tick++) {
                assertFalse(RandomTickRates.skips(1, tick, pos.hashCode()));
            }
        }
        assertFalse(RandomTickRates.skipsFarmland(0, 7, 11));
        assertFalse(RandomTickRates.skipsFarmland(7, 7, 11));
        assertFalse(RandomTickRates.skipsGrassSpread(7, 11));
    }

    @Test
    void alwaysSkipsWhenTheRateIsBelowOne() {
        for (int tick = 0; tick < 100; tick++) {
            assertTrue(RandomTickRates.skips(0, tick, 3));
            assertTrue(RandomTickRates.skips(-1, tick, 3));
        }
    }

    @Test
    void letsExactlyOneTickInEveryWindowThroughIncludingNegativeHashes() {
        for (BlockPos pos : POSITIONS) {
            for (int rate = 2; rate <= 9; rate++) {
                for (int start = -40; start < 40; start++) {
                    int passed = 0;
                    for (int tick = start; tick < start + rate; tick++) {
                        if (!RandomTickRates.skips(rate, tick, pos.hashCode())) {
                            passed++;
                            assertEquals(0, (tick + pos.hashCode()) % rate);
                        }
                    }
                    assertEquals(1, passed, "rate " + rate + " at " + pos + " from " + start);
                }
            }
        }
    }

    @Test
    void keepsPaperIntegerOverflowArithmetic() {
        int hash = Integer.MAX_VALUE;
        int tick = 3;
        assertEquals((tick + hash) % 4 != 0, RandomTickRates.skips(4, tick, hash));
    }

    @Test
    void usesTheWetRateOnlyForMoistFarmland() {
        assertEquals(3, RandomTickRates.rateForMoisture(1, 3, 5));
        assertEquals(3, RandomTickRates.rateForMoisture(7, 3, 5));
        assertEquals(5, RandomTickRates.rateForMoisture(0, 3, 5));
    }
}
