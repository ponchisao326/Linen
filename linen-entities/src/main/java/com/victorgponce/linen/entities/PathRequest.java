package com.victorgponce.linen.entities;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executor;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;

public final class PathRequest<T> {

    public static final long MAX_AGE_TICKS = 1;

    public enum State {
        REQUESTED, QUEUED, RUNNING, CLAIMED, READY, FAILED, SUPERSEDED, APPLIED
    }

    public enum Outcome {
        WORKER, CLAIMED, FAILED, STALE, TIMEOUT, SUPERSEDED
    }

    public record Resolution<T>(T value, Outcome outcome, Throwable failure) {
    }

    private final AtomicReference<State> state = new AtomicReference<>(State.REQUESTED);
    private final CountDownLatch finished = new CountDownLatch(1);
    private final Supplier<T> work;
    private volatile T result;
    private volatile Throwable failure;
    private long queuedTick;
    private boolean abandonedRunning;

    public PathRequest(Supplier<T> work) {
        this.work = work;
    }

    public State state() {
        return this.state.get();
    }

    public boolean submit(long tick, Executor executor) {
        if (!this.state.compareAndSet(State.REQUESTED, State.QUEUED)) {
            return false;
        }
        this.queuedTick = tick;
        try {
            executor.execute(this::runOnWorker);
            return true;
        } catch (RejectedExecutionException rejected) {
            this.state.compareAndSet(State.QUEUED, State.REQUESTED);
            return false;
        }
    }

    public boolean holdsTick(long now) {
        State current = this.state.get();
        return (current == State.QUEUED || current == State.RUNNING) && this.queuedTick == now;
    }

    public void supersede() {
        State previous = this.state.getAndUpdate(current -> current == State.APPLIED || current == State.CLAIMED ? current : State.SUPERSEDED);
        if (previous == State.RUNNING) {
            this.abandonedRunning = true;
        }
        this.result = null;
    }

    public boolean workerReleased() {
        return !this.abandonedRunning || this.finished.getCount() == 0;
    }

    public Resolution<T> resolve(long now, long maxWaitNanos, Supplier<T> fallback) {
        while (true) {
            State current = this.state.get();
            switch (current) {
                case REQUESTED, QUEUED -> {
                    if (this.state.compareAndSet(current, State.CLAIMED)) {
                        return this.computeHere(fallback);
                    }
                }
                case RUNNING -> {
                    if (this.expired(now)) {
                        this.supersede();
                        return new Resolution<>(fallback.get(), Outcome.STALE, null);
                    }
                    if (!this.awaitWorker(maxWaitNanos)) {
                        this.supersede();
                        return new Resolution<>(fallback.get(), Outcome.TIMEOUT, null);
                    }
                }
                case READY -> {
                    if (this.expired(now)) {
                        this.supersede();
                        return new Resolution<>(fallback.get(), Outcome.STALE, null);
                    }
                    T value = this.result;
                    if (this.state.compareAndSet(State.READY, State.APPLIED)) {
                        this.result = null;
                        return new Resolution<>(value, Outcome.WORKER, null);
                    }
                }
                case FAILED -> {
                    return new Resolution<>(fallback.get(), Outcome.FAILED, this.failure);
                }
                case SUPERSEDED -> {
                    return new Resolution<>(fallback.get(), Outcome.SUPERSEDED, null);
                }
                case CLAIMED, APPLIED -> throw new IllegalStateException("path request already resolved");
            }
        }
    }

    private void runOnWorker() {
        if (!this.state.compareAndSet(State.QUEUED, State.RUNNING)) {
            return;
        }
        try {
            T value = this.work.get();
            this.result = value;
            if (!this.state.compareAndSet(State.RUNNING, State.READY)) {
                this.result = null;
            }
        } catch (Throwable thrown) {
            this.failure = thrown;
            this.state.compareAndSet(State.RUNNING, State.FAILED);
        } finally {
            this.finished.countDown();
        }
    }

    private Resolution<T> computeHere(Supplier<T> fallback) {
        try {
            T value = this.work.get();
            this.state.set(State.APPLIED);
            return new Resolution<>(value, Outcome.CLAIMED, null);
        } catch (RuntimeException thrown) {
            this.failure = thrown;
            this.state.set(State.FAILED);
            return new Resolution<>(fallback.get(), Outcome.FAILED, thrown);
        }
    }

    private boolean expired(long now) {
        return now - this.queuedTick > MAX_AGE_TICKS;
    }

    private boolean awaitWorker(long maxWaitNanos) {
        try {
            return this.finished.await(maxWaitNanos, TimeUnit.NANOSECONDS);
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            return false;
        }
    }
}
