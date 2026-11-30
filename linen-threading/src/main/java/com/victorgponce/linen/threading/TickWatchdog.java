package com.victorgponce.linen.threading;

import java.util.OptionalLong;
import java.util.function.LongSupplier;

// Folia patch 0019 Add watchdog thread and Paper patch 0226 Add Early Warning Feature to WatchDog
public final class TickWatchdog {

    private static final long STOPPED = Long.MIN_VALUE;

    private final LongSupplier nanoClock;
    private volatile long lastTickEnd = STOPPED;
    private long warnedSince = STOPPED;
    private long lastWarning;

    public TickWatchdog(LongSupplier nanoClock) {
        this.nanoClock = nanoClock;
    }

    public void tickFinished() {
        this.lastTickEnd = this.nanoClock.getAsLong();
    }

    public void stop() {
        this.lastTickEnd = STOPPED;
    }

    public OptionalLong poll(long delayNanos, long everyNanos) {
        long since = this.lastTickEnd;
        if (since == STOPPED) {
            return OptionalLong.empty();
        }
        long now = this.nanoClock.getAsLong();
        long stalled = now - since;
        if (stalled < delayNanos) {
            return OptionalLong.empty();
        }
        if (since != this.warnedSince) {
            this.warnedSince = since;
            this.lastWarning = now;
            return OptionalLong.of(stalled);
        }
        if (now - this.lastWarning >= everyNanos) {
            this.lastWarning = now;
            return OptionalLong.of(stalled);
        }
        return OptionalLong.empty();
    }
}
