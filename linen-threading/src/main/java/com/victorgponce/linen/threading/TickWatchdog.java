package com.victorgponce.linen.threading;

import java.util.OptionalLong;
import java.util.function.LongSupplier;

// Folia patch 0019 Add watchdog thread and Paper patch 0226 Add Early Warning Feature to WatchDog
public final class TickWatchdog {

    private static final long NOT_TICKING = Long.MIN_VALUE;

    private final LongSupplier nanoClock;
    private volatile long tickStart = NOT_TICKING;
    private long warnedTickStart = NOT_TICKING;
    private long lastWarning;

    public TickWatchdog(LongSupplier nanoClock) {
        this.nanoClock = nanoClock;
    }

    public void tickStarted() {
        this.tickStart = this.nanoClock.getAsLong();
    }

    public void tickFinished() {
        this.tickStart = NOT_TICKING;
    }

    public OptionalLong poll(long delayNanos, long everyNanos) {
        long start = this.tickStart;
        if (start == NOT_TICKING) {
            return OptionalLong.empty();
        }
        long now = this.nanoClock.getAsLong();
        long running = now - start;
        if (running < delayNanos) {
            return OptionalLong.empty();
        }
        if (start != this.warnedTickStart) {
            this.warnedTickStart = start;
            this.lastWarning = now;
            return OptionalLong.of(running);
        }
        if (now - this.lastWarning >= everyNanos) {
            this.lastWarning = now;
            return OptionalLong.of(running);
        }
        return OptionalLong.empty();
    }
}
