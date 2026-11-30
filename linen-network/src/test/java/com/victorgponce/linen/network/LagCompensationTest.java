package com.victorgponce.linen.network;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LagCompensationTest {

    private static final long MILLI = 1_000_000L;
    private static final long TICK = 50 * MILLI;
    private static final int FOOD_TICKS = 32;

    @Test
    void addsOnlyTheTicksMissedBetweenTwoGameModeTicks() {
        assertEquals(0, LagCompensation.missedGameTicks(LagCompensation.NOT_SEEN, 500));
        assertEquals(0, LagCompensation.missedGameTicks(500, 500));
        assertEquals(0, LagCompensation.missedGameTicks(500, 501));
        assertEquals(2, LagCompensation.missedGameTicks(500, 503));
    }

    @Test
    void breakingTimeFollowsTheClockAcrossLag() {
        int gameTicks = 0;
        long lastSeen = LagCompensation.NOT_SEEN;
        long[] clock = {10, 11, 12, 16, 17, 25};
        for (long lagTick : clock) {
            gameTicks += LagCompensation.missedGameTicks(lastSeen, lagTick) + 1;
            lastSeen = lagTick;
        }

        assertEquals(1 + (25 - 10), gameTicks);
    }

    @Test
    void finishesFoodOnlyAfterItsRealDurationPlusOneTick() {
        long start = -7 * TICK;

        assertEquals(20, LagCompensation.remainingUseTicks(20, start, FOOD_TICKS, start + (1 + FOOD_TICKS) * TICK, TICK));
        assertEquals(1, LagCompensation.remainingUseTicks(20, start, FOOD_TICKS, start + (1 + FOOD_TICKS) * TICK + 1, TICK));
        assertEquals(20, LagCompensation.remainingUseTicks(20, start, LagCompensation.NOT_TIMED, start + 1000 * TICK, TICK));
    }

    @Test
    void followsTheConfiguredTickRate() {
        long slowTick = 2 * TICK;

        assertEquals(5, LagCompensation.remainingUseTicks(5, 0, FOOD_TICKS, (1 + FOOD_TICKS) * TICK + 1, slowTick));
        assertEquals(1, LagCompensation.remainingUseTicks(5, 0, FOOD_TICKS, (1 + FOOD_TICKS) * slowTick + 1, slowTick));
    }
}
