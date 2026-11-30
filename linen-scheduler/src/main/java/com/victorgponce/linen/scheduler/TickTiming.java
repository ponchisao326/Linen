package com.victorgponce.linen.scheduler;

record TickTiming(long delay, long period) {

    TickTiming {
        if (delay < 1) {
            throw new IllegalArgumentException("Delay must be at least one tick");
        }
        if (period < 0) {
            throw new IllegalArgumentException("Period may not be negative");
        }
    }

    static TickTiming once(long delayTicks) {
        return new TickTiming(delayTicks, 0);
    }

    static TickTiming fixedRate(long initialDelayTicks, long periodTicks) {
        if (periodTicks < 1) {
            throw new IllegalArgumentException("Period must be at least one tick");
        }
        return new TickTiming(initialDelayTicks, periodTicks);
    }
}
