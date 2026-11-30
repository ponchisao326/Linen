package com.victorgponce.linen.scheduler;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.Future;
import java.util.concurrent.FutureTask;

final class ManualTimer implements AsyncTimer {

    private final List<Entry> entries = new ArrayList<>();
    private final List<Future<?>> issued = new ArrayList<>();
    private long now;
    private long sequence;

    long now() {
        return this.now;
    }

    List<Future<?>> issued() {
        return this.issued;
    }

    @Override
    public Future<?> schedule(Runnable action, long delayNanos) {
        FutureTask<Void> future = new FutureTask<>(action, null);
        this.entries.add(new Entry(this.now + delayNanos, this.sequence++, future));
        this.issued.add(future);
        return future;
    }

    void advance(Duration duration) {
        long target = this.now + duration.toNanos();
        Entry next = this.nextDue(target);
        while (next != null) {
            this.entries.remove(next);
            this.now = Math.max(this.now, next.deadline());
            next.future().run();
            next = this.nextDue(target);
        }
        this.now = Math.max(this.now, target);
    }

    void elapse(Duration duration) {
        this.now += duration.toNanos();
    }

    private Entry nextDue(long target) {
        return this.entries.stream()
                .filter(entry -> entry.deadline() <= target)
                .min(Comparator.comparingLong(Entry::deadline).thenComparingLong(Entry::sequence))
                .orElse(null);
    }

    private record Entry(long deadline, long sequence, FutureTask<Void> future) {
    }
}
