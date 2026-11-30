package com.victorgponce.linen.network;

// Paper patch 1026 Lag compensation ticks in ServerLevel
public final class LagTickClock {

    private static final long NO_BASE = 0L;

    private long tick;
    private long baseTick;
    private long baseNanos;
    private long baseNanosPerTick = NO_BASE;

    public long tick() {
        return this.tick;
    }

    public long advance(long nowNanos, long nanosPerTick, boolean normalRate) {
        if (!normalRate) {
            this.baseNanosPerTick = NO_BASE;
            return ++this.tick;
        }
        if (this.baseNanosPerTick != nanosPerTick) {
            this.baseTick = ++this.tick;
            this.baseNanos = nowNanos;
            this.baseNanosPerTick = nanosPerTick;
            return this.tick;
        }
        this.tick = Math.max(this.tick + 1, this.baseTick + (nowNanos - this.baseNanos) / nanosPerTick);
        return this.tick;
    }
}
