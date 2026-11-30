package com.victorgponce.linen.threading;

import java.lang.management.ManagementFactory;
import java.lang.management.ThreadMXBean;

// Folia patch 0003 Threaded Regions TickRegionScheduler tick time measurement
public final class TickStatistics {

    private static final int CAPACITY = 1 << 15;
    private static final long NO_CPU_TIME = -1L;
    private static final ThreadMXBean THREADS = ManagementFactory.getThreadMXBean();
    private static final boolean MEASURE_CPU_TIME = THREADS.isCurrentThreadCpuTimeSupported() && THREADS.isThreadCpuTimeEnabled();
    private static final TickHistory HISTORY = new TickHistory(CAPACITY);

    private static long tickStart;
    private static long tickStartCpu = NO_CPU_TIME;

    private TickStatistics() {
    }

    public static void tickStarted() {
        tickStart = System.nanoTime();
        tickStartCpu = currentCpuTime();
    }

    public static void tickFinished() {
        long tickEnd = System.nanoTime();
        long tickEndCpu = currentCpuTime();
        long cpuTime = tickStartCpu < 0L || tickEndCpu < 0L ? NO_CPU_TIME : tickEndCpu - tickStartCpu;
        HISTORY.record(tickStart, tickEnd, cpuTime);
    }

    public static TickSamples snapshot() {
        return HISTORY.snapshot();
    }

    private static long currentCpuTime() {
        return MEASURE_CPU_TIME ? THREADS.getCurrentThreadCpuTime() : NO_CPU_TIME;
    }
}
