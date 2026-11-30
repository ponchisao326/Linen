package com.victorgponce.linen.network;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LagTickClockTest {

    private static final long MILLI = 1_000_000L;
    private static final long TICK = 50 * MILLI;

    @Test
    void advancesOneTickPerTickWithoutLag() {
        LagTickClock clock = new LagTickClock();
        long start = clock.advance(0, TICK, true);
        for (int i = 1; i <= 100; i++) {
            assertEquals(start + i, clock.advance(i * TICK, TICK, true));
        }
    }

    @Test
    void catchesUpWithElapsedTimeWithoutLosingRemainders() {
        LagTickClock clock = new LagTickClock();
        long start = clock.advance(0, TICK, true);

        assertEquals(start + 3, clock.advance(150 * MILLI, TICK, true));

        long cadenceStart = clock.advance(200 * MILLI, TICK, true);
        long now = 200 * MILLI;
        for (int i = 0; i < 4; i++) {
            now += 75 * MILLI;
            clock.advance(now, TICK, true);
        }

        assertEquals(cadenceStart + 6, clock.tick());
    }

    @Test
    void neverRunsSlowerThanTheServerTicks() {
        LagTickClock clock = new LagTickClock();
        long start = clock.advance(0, TICK, true);
        for (int i = 1; i <= 10; i++) {
            assertEquals(start + i, clock.advance(i * MILLI, TICK, true));
        }
    }

    @Test
    void countsSprintAndFrozenTicksOneByOneAndRebasesAfterwards() {
        LagTickClock clock = new LagTickClock();
        long start = clock.advance(0, TICK, true);

        assertEquals(start + 1, clock.advance(10 * TICK, TICK, false));
        assertEquals(start + 2, clock.advance(20 * TICK, TICK, false));
        assertEquals(start + 3, clock.advance(30 * TICK, TICK, true));
        assertEquals(start + 4, clock.advance(31 * TICK, TICK, true));
        assertEquals(start + 7, clock.advance(34 * TICK, TICK, true));
    }

    @Test
    void rebasesWhenTheTickRateChanges() {
        LagTickClock clock = new LagTickClock();
        long start = clock.advance(0, TICK, true);
        long slowTick = 4 * TICK;

        assertEquals(start + 1, clock.advance(TICK, slowTick, true));
        assertEquals(start + 2, clock.advance(TICK + slowTick, slowTick, true));
        assertEquals(start + 4, clock.advance(TICK + 3 * slowTick, slowTick, true));
    }
}
