package com.victorgponce.linen.threading;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TickSamplesTest {

    private static final long MILLI = TimeUnit.MILLISECONDS.toNanos(1L);
    private static final long SECOND = TimeUnit.SECONDS.toNanos(1L);
    private static final long[] WINDOWS = {5L * SECOND, 15L * SECOND, 60L * SECOND, 300L * SECOND, 900L * SECOND};
    private static final double TOLERANCE = 1.0E-9;

    @Test
    void matchesBruteForceOverRandomTimelines() {
        Random random = new Random(1234L);
        for (int timeline = 0; timeline < 300; timeline++) {
            int capacity = 1 + random.nextInt(400);
            boolean cpuSupported = random.nextBoolean();
            List<Tick> ticks = randomTimeline(random, random.nextInt(1500), cpuSupported);
            TickHistory history = new TickHistory(capacity);
            ticks.forEach(tick -> history.record(tick.start(), tick.end(), tick.cpu()));
            TickSamples samples = history.snapshot();
            List<Tick> retained = ticks.subList(Math.max(0, ticks.size() - capacity), ticks.size());
            assertEquals(retained.size(), samples.size());
            long lastEnd = ticks.isEmpty() ? 0L : ticks.getLast().end();
            for (long window : WINDOWS) {
                long now = lastEnd + (long) (random.nextDouble() * window * 1.2);
                assertMatches(bruteForce(retained, now, window), samples.report(now, window));
            }
        }
    }

    @Test
    void reportsNothingWhenTheWindowHoldsNoTick() {
        TickHistory history = new TickHistory(16);
        assertTrue(history.snapshot().report(SECOND, 5L * SECOND).isEmpty());
        history.record(0L, 10L * MILLI, 5L * MILLI);
        assertTrue(history.snapshot().report(6L * SECOND, 5L * SECOND).isEmpty());
        assertFalse(history.snapshot().report(5L * SECOND, 5L * SECOND).isEmpty());
        assertTrue(history.snapshot().report(5L * SECOND + 10L * MILLI, 5L * SECOND).isEmpty());
        assertEquals(1, history.snapshot().report(5L * SECOND + 10L * MILLI - 1L, 5L * SECOND).orElseThrow().ticks());
    }

    @Test
    void reportsASingleTickWithTheFirstTickInterval() {
        TickHistory history = new TickHistory(16);
        history.record(SECOND, SECOND + 20L * MILLI, 15L * MILLI);
        TickWindowReport report = history.snapshot().report(2L * SECOND, 5L * SECOND).orElseThrow();
        assertEquals(1, report.ticks());
        assertEquals(20.0, report.tps(), TOLERANCE);
        assertEquals(20L * MILLI, report.medianNanos());
        assertEquals(20L * MILLI, report.percentile99Nanos());
        assertEquals(15L * MILLI, report.averageCpuNanos(), TOLERANCE);
        assertEquals(0.004, report.utilisation(), TOLERANCE);
    }

    @Test
    void countsOnlyThePartOfALongStallInsideTheWindow() {
        TickHistory history = new TickHistory(16);
        history.record(0L, 50L * MILLI, -1L);
        history.record(50L * MILLI, 20L * SECOND, -1L);
        TickWindowReport report = history.snapshot().report(20L * SECOND, 5L * SECOND).orElseThrow();
        assertEquals(1, report.ticks());
        assertEquals(1.0, report.utilisation(), TOLERANCE);
        assertFalse(report.cpuMeasured());
        assertEquals(20L * SECOND - 50L * MILLI, report.maxNanos());
        assertEquals(SECOND / (double) (50L * MILLI), report.tps(), TOLERANCE);
    }

    @Test
    void keepsTheNewestTicksWhenTheRingWrapsAround() {
        TickHistory history = new TickHistory(3);
        for (int tick = 0; tick < 10; tick++) {
            history.record(tick * 50L * MILLI, tick * 50L * MILLI + (tick + 1) * MILLI, 0L);
        }
        TickWindowReport report = history.snapshot().report(500L * MILLI, 900L * SECOND).orElseThrow();
        assertEquals(3, report.ticks());
        assertEquals(10L * MILLI, report.maxNanos());
        assertEquals(9.0 * MILLI, report.averageNanos(), TOLERANCE);
        assertEquals(20.0, report.tps(), TOLERANCE);
    }

    private static List<Tick> randomTimeline(Random random, int count, boolean cpuSupported) {
        List<Tick> ticks = new ArrayList<>();
        long cursor = random.nextLong(-SECOND * 1000L, SECOND * 1000L);
        for (int index = 0; index < count; index++) {
            long duration = random.nextInt(100) == 0 ? random.nextLong(SECOND, 20L * SECOND) : random.nextLong(1L, 80L * MILLI);
            long gap = random.nextInt(50) == 0 ? random.nextLong(0L, 30L * SECOND) : random.nextLong(0L, 50L * MILLI);
            long cpu = cpuSupported ? random.nextLong(0L, duration + 1L) : -1L;
            long interval = ticks.isEmpty() ? Math.max(50L * MILLI, duration) : cursor - ticks.getLast().start();
            ticks.add(new Tick(cursor, cursor + duration, cpu, interval));
            cursor += duration + gap;
        }
        return ticks;
    }

    private static Optional<TickWindowReport> bruteForce(List<Tick> retained, long now, long window) {
        List<Integer> included = new ArrayList<>();
        for (int index = 0; index < retained.size(); index++) {
            if (retained.get(index).end() > now - window) {
                included.add(index);
            }
        }
        if (included.isEmpty()) {
            return Optional.empty();
        }
        int count = included.size();
        long[] durations = new long[count];
        long durationSum = 0L;
        long intervalSum = 0L;
        long cpuSum = 0L;
        long busy = 0L;
        boolean cpuMeasured = true;
        for (int position = 0; position < count; position++) {
            Tick tick = retained.get(included.get(position));
            durations[position] = tick.end() - tick.start();
            durationSum += durations[position];
            intervalSum += tick.interval();
            busy += tick.end() - Math.max(tick.start(), now - window);
            cpuMeasured &= tick.cpu() >= 0L;
            cpuSum += Math.max(0L, tick.cpu());
        }
        Arrays.sort(durations);
        double tps = count * 1.0E9 / intervalSum;
        return Optional.of(new TickWindowReport(count, tps, (double) durationSum / count, nearestRank(durations, 50), nearestRank(durations, 95), nearestRank(durations, 99),
                durations[count - 1], cpuMeasured, cpuMeasured ? (double) cpuSum / count : 0.0, (double) busy / window));
    }

    private static long nearestRank(long[] sorted, int percent) {
        int rank = 1;
        while (rank * 100L < (long) percent * sorted.length) {
            rank++;
        }
        return sorted[rank - 1];
    }

    private static void assertMatches(Optional<TickWindowReport> expected, Optional<TickWindowReport> actual) {
        assertEquals(expected.isPresent(), actual.isPresent());
        if (expected.isEmpty()) {
            return;
        }
        TickWindowReport want = expected.get();
        TickWindowReport got = actual.get();
        assertEquals(want.ticks(), got.ticks());
        assertEquals(want.tps(), got.tps(), Math.abs(want.tps()) * TOLERANCE);
        assertEquals(want.averageNanos(), got.averageNanos(), Math.abs(want.averageNanos()) * TOLERANCE);
        assertEquals(want.medianNanos(), got.medianNanos());
        assertEquals(want.percentile95Nanos(), got.percentile95Nanos());
        assertEquals(want.percentile99Nanos(), got.percentile99Nanos());
        assertEquals(want.maxNanos(), got.maxNanos());
        assertEquals(want.cpuMeasured(), got.cpuMeasured());
        assertEquals(want.averageCpuNanos(), got.averageCpuNanos(), Math.abs(want.averageCpuNanos()) * TOLERANCE);
        assertEquals(want.utilisation(), got.utilisation(), TOLERANCE);
    }

    private record Tick(long start, long end, long cpu, long interval) {
    }
}
