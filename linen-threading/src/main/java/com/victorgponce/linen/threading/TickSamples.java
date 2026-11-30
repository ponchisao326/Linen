package com.victorgponce.linen.threading;

import java.util.Arrays;
import java.util.Optional;

// Folia patch 0003 Threaded Regions TickData and TickTime
public final class TickSamples {

    private static final double NANOS_PER_SECOND = 1.0E9;
    private static final int MEDIAN = 50;
    private static final int PERCENTILE_95 = 95;
    private static final int PERCENTILE_99 = 99;
    private static final int PERCENT = 100;

    private final long[] starts;
    private final long[] ends;
    private final long[] intervals;
    private final long[] cpuTimes;

    TickSamples(long[] starts, long[] ends, long[] intervals, long[] cpuTimes) {
        this.starts = starts;
        this.ends = ends;
        this.intervals = intervals;
        this.cpuTimes = cpuTimes;
    }

    public int size() {
        return this.starts.length;
    }

    public Optional<TickWindowReport> report(long now, long windowNanos) {
        long windowStart = now - windowNanos;
        int first = this.ends.length;
        while (first > 0 && this.ends[first - 1] > windowStart) {
            first--;
        }
        int ticks = this.ends.length - first;
        if (ticks == 0) {
            return Optional.empty();
        }
        long[] durations = new long[ticks];
        long totalDuration = 0L;
        long totalInterval = 0L;
        long totalCpu = 0L;
        long busy = 0L;
        boolean cpuMeasured = true;
        for (int index = first; index < this.ends.length; index++) {
            long duration = this.ends[index] - this.starts[index];
            durations[index - first] = duration;
            totalDuration += duration;
            totalInterval += this.intervals[index];
            busy += this.ends[index] - Math.max(this.starts[index], windowStart);
            if (this.cpuTimes[index] < 0L) {
                cpuMeasured = false;
            } else {
                totalCpu += this.cpuTimes[index];
            }
        }
        Arrays.sort(durations);
        double tps = ticks * NANOS_PER_SECOND / Math.max(1L, totalInterval);
        double averageCpu = cpuMeasured ? (double) totalCpu / ticks : 0.0;
        return Optional.of(new TickWindowReport(ticks, tps, (double) totalDuration / ticks, percentile(durations, MEDIAN), percentile(durations, PERCENTILE_95),
                percentile(durations, PERCENTILE_99), durations[ticks - 1], cpuMeasured, averageCpu, (double) busy / windowNanos));
    }

    static long percentile(long[] sorted, int percent) {
        int rank = (percent * sorted.length + PERCENT - 1) / PERCENT;
        return sorted[Math.max(rank, 1) - 1];
    }
}
