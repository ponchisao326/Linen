package com.victorgponce.linen.threading;

public record TickWindowReport(int ticks, double tps, double averageNanos, long medianNanos, long percentile95Nanos, long percentile99Nanos, long maxNanos, boolean cpuMeasured, double averageCpuNanos, double utilisation) {
}
