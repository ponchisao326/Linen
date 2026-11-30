package com.victorgponce.linen.network;

// Paper patch 0612 Add packet limiter config in GlobalConfiguration PacketLimiter
public record PacketLimit(double intervalSeconds, double maxPacketRate, boolean kick) {

    private static final double SECONDS_TO_NANOS = 1.0E9;

    public boolean enabled() {
        return this.intervalSeconds > 0.0 && this.maxPacketRate > 0.0;
    }

    public long intervalNanos() {
        return (long) (this.intervalSeconds * SECONDS_TO_NANOS);
    }
}
