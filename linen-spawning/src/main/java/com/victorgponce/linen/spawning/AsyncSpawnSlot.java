package com.victorgponce.linen.spawning;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.RejectedExecutionException;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

// Pufferfish patch Optimize mob spawning in ServerChunkCache
public final class AsyncSpawnSlot<R> {

    private final Executor executor;
    private final Consumer<Throwable> failureReport;
    private Job<R> job;
    private R claimed;
    private boolean unsupported;
    private boolean failureReported;

    public AsyncSpawnSlot(Executor executor, Consumer<Throwable> failureReport) {
        this.executor = executor;
        this.failureReport = failureReport;
    }

    public static boolean isFresh(long stamp, long now) {
        return stamp == now - 1;
    }

    public boolean canSubmit() {
        return !this.unsupported && (this.job == null || this.job.result.isDone());
    }

    public boolean submit(long stamp, Function<BooleanSupplier, R> work) {
        if (!this.canSubmit()) {
            return false;
        }
        Job<R> next = new Job<>(stamp);
        try {
            this.executor.execute(() -> next.run(work));
        } catch (RejectedExecutionException exception) {
            this.job = null;
            this.reportFailure(exception);
            return false;
        }
        this.job = next;
        return true;
    }

    public <E> Iterable<E> entities(long now, Supplier<Iterable<E>> live) {
        this.claimed = this.take(now);
        return this.claimed != null ? List.of() : live.get();
    }

    public <E> R state(Iterable<E> passed, Supplier<Iterable<E>> live, Function<Iterable<E>, R> sync, UnaryOperator<R> adopt) {
        R computed = this.claimed;
        this.claimed = null;
        if (computed == null) {
            return sync.apply(passed);
        }
        if (this.unsupported) {
            return sync.apply(live.get());
        }
        return adopt.apply(computed);
    }

    public boolean latchUnsupported() {
        if (this.unsupported) {
            return false;
        }
        this.unsupported = true;
        if (this.job != null) {
            this.job.superseded = true;
            this.job = null;
        }
        return true;
    }

    private R take(long now) {
        Job<R> current = this.job;
        if (current == null) {
            return null;
        }
        if (!current.result.isDone()) {
            current.superseded = true;
            return null;
        }
        this.job = null;
        if (current.result.isCompletedExceptionally()) {
            this.reportFailure(current.result.exceptionNow());
            return null;
        }
        return isFresh(current.stamp, now) && !current.superseded ? current.result.resultNow() : null;
    }

    private void reportFailure(Throwable failure) {
        if (!this.failureReported) {
            this.failureReported = true;
            this.failureReport.accept(failure);
        }
    }

    private static final class Job<R> {

        private final long stamp;
        private final CompletableFuture<R> result = new CompletableFuture<>();
        private volatile boolean superseded;

        private Job(long stamp) {
            this.stamp = stamp;
        }

        private void run(Function<BooleanSupplier, R> work) {
            try {
                this.result.complete(work.apply(() -> this.superseded));
            } catch (Throwable failure) {
                this.result.completeExceptionally(failure);
            }
        }
    }
}
