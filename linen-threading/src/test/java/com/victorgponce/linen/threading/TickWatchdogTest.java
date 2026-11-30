package com.victorgponce.linen.threading;

import org.junit.jupiter.api.Test;

import java.util.OptionalLong;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TickWatchdogTest {

    private static final long SECOND = TimeUnit.SECONDS.toNanos(1L);
    private static final long TICK = TimeUnit.MILLISECONDS.toNanos(50L);
    private static final long DELAY = 10L * SECOND;
    private static final long EVERY = 5L * SECOND;

    private final AtomicLong clock = new AtomicLong(-42L * SECOND);
    private final TickWatchdog watchdog = new TickWatchdog(this.clock::get);

    @Test
    void neverWarnsBeforeTheServerStartsOrAfterItStops() {
        assertTrue(this.watchdog.poll(DELAY, EVERY).isEmpty());
        this.clock.addAndGet(3600L * SECOND);
        assertTrue(this.watchdog.poll(DELAY, EVERY).isEmpty());
        this.watchdog.tickFinished();
        this.watchdog.stop();
        this.clock.addAndGet(3600L * SECOND);
        assertTrue(this.watchdog.poll(DELAY, EVERY).isEmpty());
    }

    @Test
    void neverWarnsWhileTicksKeepFinishing() {
        this.watchdog.tickFinished();
        for (int tick = 0; tick < 20 * 3600; tick++) {
            this.clock.addAndGet(TICK);
            this.watchdog.tickFinished();
            assertTrue(this.watchdog.poll(DELAY, EVERY).isEmpty());
        }
    }

    @Test
    void warnsOnceTheDelayPassesAndRepeatsEveryInterval() {
        this.watchdog.tickFinished();
        this.clock.addAndGet(DELAY - 1L);
        assertTrue(this.watchdog.poll(DELAY, EVERY).isEmpty());
        this.clock.addAndGet(1L);
        assertEquals(OptionalLong.of(DELAY), this.watchdog.poll(DELAY, EVERY));
        assertTrue(this.watchdog.poll(DELAY, EVERY).isEmpty());
        this.clock.addAndGet(EVERY - 1L);
        assertTrue(this.watchdog.poll(DELAY, EVERY).isEmpty());
        this.clock.addAndGet(1L);
        assertEquals(OptionalLong.of(DELAY + EVERY), this.watchdog.poll(DELAY, EVERY));
        this.clock.addAndGet(EVERY + SECOND / 2L);
        assertEquals(OptionalLong.of(DELAY + 2L * EVERY + SECOND / 2L), this.watchdog.poll(DELAY, EVERY));
        this.clock.addAndGet(EVERY - SECOND / 4L);
        assertTrue(this.watchdog.poll(DELAY, EVERY).isEmpty());
    }

    @Test
    void startsOverAfterTheStalledTickFinishes() {
        this.watchdog.tickFinished();
        this.clock.addAndGet(DELAY);
        assertTrue(this.watchdog.poll(DELAY, EVERY).isPresent());
        this.watchdog.tickFinished();
        this.clock.addAndGet(EVERY);
        assertTrue(this.watchdog.poll(DELAY, EVERY).isEmpty());
        this.clock.addAndGet(DELAY - EVERY - 1L);
        assertTrue(this.watchdog.poll(DELAY, EVERY).isEmpty());
        this.clock.addAndGet(1L);
        assertEquals(OptionalLong.of(DELAY), this.watchdog.poll(DELAY, EVERY));
    }

    @Test
    void warnsAtTheDelayOfTheNextStallEvenRightAfterTheLastWarning() {
        this.watchdog.tickFinished();
        this.clock.addAndGet(DELAY);
        assertTrue(this.watchdog.poll(DELAY, EVERY).isPresent());
        this.clock.addAndGet(1L);
        this.watchdog.tickFinished();
        this.clock.addAndGet(DELAY);
        assertEquals(OptionalLong.of(DELAY), this.watchdog.poll(DELAY, EVERY));
    }

    @Test
    void appliesChangedThresholdsOnTheNextPoll() {
        this.watchdog.tickFinished();
        this.clock.addAndGet(DELAY);
        assertTrue(this.watchdog.poll(2L * DELAY, EVERY).isEmpty());
        assertTrue(this.watchdog.poll(DELAY, EVERY).isPresent());
        this.clock.addAndGet(SECOND);
        assertTrue(this.watchdog.poll(DELAY, EVERY).isEmpty());
        assertEquals(OptionalLong.of(DELAY + SECOND), this.watchdog.poll(DELAY, SECOND));
    }
}
