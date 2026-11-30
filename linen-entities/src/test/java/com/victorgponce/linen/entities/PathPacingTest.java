package com.victorgponce.linen.entities;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PathPacingTest {

    private static final int MIN_GAP = 3;

    private static int deferredRequests(int interval, int ticks) {
        long previous = PathPacing.NEVER;
        int deferred = 0;
        for (long tick = 0; tick < ticks; tick += interval) {
            if (PathPacing.defers(tick, previous, false, MIN_GAP)) {
                deferred++;
            }
            previous = tick;
        }
        return deferred;
    }

    @Test
    void firstRequestIsDeferred() {
        assertTrue(PathPacing.defers(10, PathPacing.NEVER, false, MIN_GAP));
    }

    @Test
    void requestReplacingAPendingPathRunsOnTheMainThread() {
        assertFalse(PathPacing.defers(10, PathPacing.NEVER, true, MIN_GAP));
    }

    @Test
    void moversThatRequestEveryTickOrEveryOtherTickStayOnTheMainThreadAfterTheFirstRequest() {
        assertEquals(1, deferredRequests(1, 40));
        assertEquals(1, deferredRequests(2, 40));
    }

    @Test
    void spacedOutRequestsAreAllDeferred() {
        assertEquals(10, deferredRequests(MIN_GAP, 30));
        assertEquals(4, deferredRequests(10, 40));
    }

    @Test
    void secondRequestInTheSameTickRunsOnTheMainThread() {
        assertFalse(PathPacing.defers(10, 10, false, MIN_GAP));
    }
}
