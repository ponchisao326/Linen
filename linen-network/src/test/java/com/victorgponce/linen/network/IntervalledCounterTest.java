package com.victorgponce.linen.network;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class IntervalledCounterTest {

    private static final long SECOND = 1_000_000_000L;
    private static final long MILLI = 1_000_000L;

    @Test
    void reportsEventsPerSecondOverTheInterval() {
        IntervalledCounter counter = new IntervalledCounter(2 * SECOND);
        for (int i = 0; i < 10; i++) {
            counter.updateAndAdd(1, i * MILLI);
        }

        assertEquals(10, counter.sum());
        assertEquals(5.0, counter.rate(), 1.0E-9);
    }

    @Test
    void forgetsEventsOlderThanTheInterval() {
        IntervalledCounter counter = new IntervalledCounter(SECOND);
        counter.updateAndAdd(1, 0);
        counter.updateAndAdd(1, 500 * MILLI);
        counter.updateAndAdd(1, SECOND + 1);

        assertEquals(2, counter.sum());

        counter.updateAndAdd(1, 3 * SECOND);

        assertEquals(1, counter.sum());
    }

    @Test
    void keepsTheSumAcrossGrowthAndWrapAround() {
        IntervalledCounter counter = new IntervalledCounter(100 * MILLI);
        long now = 0;
        for (int i = 0; i < 5; i++) {
            counter.updateAndAdd(1, now);
            now += 10 * MILLI;
        }
        for (int i = 0; i < 1000; i++) {
            counter.updateAndAdd(1, now);
            now += MILLI;
        }

        assertEquals(101, counter.sum());

        now += 50 * MILLI;
        counter.updateAndAdd(1, now);

        assertEquals(51, counter.sum());
    }

    @Test
    void countsSeveralEventsAtOnce() {
        IntervalledCounter counter = new IntervalledCounter(SECOND);
        counter.updateAndAdd(3, 0);
        counter.updateAndAdd(4, 0);

        assertEquals(7, counter.sum());
        assertEquals(7.0, counter.rate(), 1.0E-9);
    }
}
