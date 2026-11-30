package com.victorgponce.linen.threading;

import java.util.concurrent.TimeUnit;

// Folia patch 0003 Threaded Regions TickData and TickTime
public final class TickHistory {

    public static final long FIRST_TICK_INTERVAL = TimeUnit.MILLISECONDS.toNanos(50L);

    private final long[] starts;
    private final long[] ends;
    private final long[] intervals;
    private final long[] cpuTimes;
    private int next;
    private int size;
    private long lastStart;
    private boolean started;

    public TickHistory(int capacity) {
        if (capacity < 1) {
            throw new IllegalArgumentException("capacity must be positive");
        }
        this.starts = new long[capacity];
        this.ends = new long[capacity];
        this.intervals = new long[capacity];
        this.cpuTimes = new long[capacity];
    }

    public synchronized void record(long start, long end, long cpuTime) {
        long interval = this.started ? start - this.lastStart : Math.max(FIRST_TICK_INTERVAL, end - start);
        this.starts[this.next] = start;
        this.ends[this.next] = end;
        this.intervals[this.next] = interval;
        this.cpuTimes[this.next] = cpuTime;
        this.next = (this.next + 1) % this.starts.length;
        this.size = Math.min(this.size + 1, this.starts.length);
        this.lastStart = start;
        this.started = true;
    }

    public synchronized TickSamples snapshot() {
        int oldest = (this.next - this.size + this.starts.length) % this.starts.length;
        return new TickSamples(chronological(this.starts, oldest), chronological(this.ends, oldest), chronological(this.intervals, oldest), chronological(this.cpuTimes, oldest));
    }

    private long[] chronological(long[] ring, int oldest) {
        long[] ordered = new long[this.size];
        int firstPart = Math.min(this.size, ring.length - oldest);
        System.arraycopy(ring, oldest, ordered, 0, firstPart);
        System.arraycopy(ring, 0, ordered, firstPart, this.size - firstPart);
        return ordered;
    }
}
