package com.victorgponce.linen.scheduler;

import com.victorgponce.linen.api.scheduler.AsyncScheduler;
import com.victorgponce.linen.api.scheduler.ScheduledTask;
import com.victorgponce.linen.api.scheduler.TaskState;

import java.time.Duration;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Future;
import java.util.concurrent.RejectedExecutionException;
import java.util.function.Consumer;
import java.util.function.LongSupplier;

// Paper patch 0843 Folia scheduler and owned region API
final class AsyncTaskScheduler implements AsyncScheduler {

    private final AsyncTimer timer;
    private final LongSupplier clock;
    private final Set<AsyncTask> live = ConcurrentHashMap.newKeySet();
    private volatile boolean closed;

    AsyncTaskScheduler(AsyncTimer timer, LongSupplier clock) {
        this.timer = timer;
        this.clock = clock;
    }

    @Override
    public ScheduledTask runNow(Consumer<ScheduledTask> task) {
        return this.start(task, 0L, 0L);
    }

    @Override
    public ScheduledTask runDelayed(Consumer<ScheduledTask> task, Duration delay) {
        return this.start(task, nonNegativeNanos(delay, "Delay"), 0L);
    }

    @Override
    public ScheduledTask runAtFixedRate(Consumer<ScheduledTask> task, Duration initialDelay, Duration period) {
        long periodNanos = nonNegativeNanos(period, "Period");
        if (periodNanos == 0L) {
            throw new IllegalArgumentException("Period must be positive");
        }
        return this.start(task, nonNegativeNanos(initialDelay, "Initial delay"), periodNanos);
    }

    void close() {
        this.closed = true;
        this.live.forEach(SchedulerTask::cancel);
    }

    int liveTasks() {
        return this.live.size();
    }

    private ScheduledTask start(Consumer<ScheduledTask> body, long delayNanos, long periodNanos) {
        Objects.requireNonNull(body, "task");
        AsyncTask task = new AsyncTask(body, periodNanos, this.clock.getAsLong() + delayNanos);
        this.live.add(task);
        if (this.closed) {
            task.cancel();
            return task;
        }
        this.submit(task, delayNanos);
        return task;
    }

    private void submit(AsyncTask task, long delayNanos) {
        try {
            task.track(this.timer.schedule(() -> this.fire(task), delayNanos));
        } catch (RejectedExecutionException rejected) {
            task.cancel();
        }
    }

    private void fire(AsyncTask task) {
        if (!task.execute(null)) {
            this.live.remove(task);
            return;
        }
        long now = this.clock.getAsLong();
        task.target = Math.max(now, task.target + task.period());
        this.submit(task, task.target - now);
    }

    private static long nonNegativeNanos(Duration duration, String name) {
        Objects.requireNonNull(duration, name);
        if (duration.isNegative()) {
            throw new IllegalArgumentException(name + " may not be negative");
        }
        return duration.toNanos();
    }

    private final class AsyncTask extends SchedulerTask<Void> {

        private volatile Future<?> pending;
        private long target;

        private AsyncTask(Consumer<ScheduledTask> body, long period, long target) {
            super("async", period, (unused, task) -> body.accept(task), null);
            this.target = target;
        }

        private void track(Future<?> next) {
            this.pending = next;
            if (this.state() == TaskState.CANCELLED) {
                next.cancel(false);
            }
        }

        @Override
        protected void cancelled() {
            AsyncTaskScheduler.this.live.remove(this);
            Future<?> current = this.pending;
            if (current != null) {
                current.cancel(true);
            }
        }
    }
}
