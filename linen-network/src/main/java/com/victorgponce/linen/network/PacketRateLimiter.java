package com.victorgponce.linen.network;

import java.util.HashMap;
import java.util.Map;

// Paper patch 0612 Add packet limiter config in Connection
public final class PacketRateLimiter {

    private final Map<Object, IntervalledCounter> perType = new HashMap<>();
    private IntervalledCounter all;
    private boolean stopped;

    public synchronized Verdict accept(PacketLimit allLimit, Object type, PacketLimit typeLimit, long now) {
        if (this.stopped) {
            return Verdict.DROP;
        }
        if (allLimit.enabled()) {
            this.all = counterFor(this.all, allLimit);
            this.all.updateAndAdd(1, now);
            if (this.all.rate() >= allLimit.maxPacketRate()) {
                this.stopped = true;
                return Verdict.KICK;
            }
        }
        if (typeLimit == null || !typeLimit.enabled()) {
            return Verdict.PASS;
        }
        IntervalledCounter current = this.perType.get(type);
        IntervalledCounter counter = counterFor(current, typeLimit);
        if (counter != current) {
            this.perType.put(type, counter);
        }
        counter.updateAndAdd(1, now);
        if (counter.rate() < typeLimit.maxPacketRate()) {
            return Verdict.PASS;
        }
        if (typeLimit.kick()) {
            this.stopped = true;
            return Verdict.KICK;
        }
        return Verdict.DROP;
    }

    private static IntervalledCounter counterFor(IntervalledCounter current, PacketLimit limit) {
        long interval = limit.intervalNanos();
        return current != null && current.interval() == interval ? current : new IntervalledCounter(interval);
    }

    public enum Verdict {
        PASS,
        DROP,
        KICK
    }
}
