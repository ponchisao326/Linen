package com.victorgponce.linen.entities;

import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.Queue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executor;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PathRequestTest {

    private static final long TICK = 100;
    private static final long WAIT = TimeUnit.MILLISECONDS.toNanos(20);
    private static final String WORKER_PATH = "worker";
    private static final String SYNC_PATH = "sync";

    private static final class ManualExecutor implements Executor {

        private final Queue<Runnable> tasks = new ArrayDeque<>();

        @Override
        public void execute(Runnable task) {
            this.tasks.add(task);
        }

        void runAll() {
            while (!this.tasks.isEmpty()) {
                this.tasks.poll().run();
            }
        }
    }

    private static final class CountingSupplier implements Supplier<String> {

        private final String value;
        private final AtomicInteger calls = new AtomicInteger();

        CountingSupplier(String value) {
            this.value = value;
        }

        @Override
        public String get() {
            this.calls.incrementAndGet();
            return this.value;
        }

        int calls() {
            return this.calls.get();
        }
    }

    @Test
    void readyResultIsAppliedOnTheNextTick() {
        ManualExecutor executor = new ManualExecutor();
        CountingSupplier work = new CountingSupplier(WORKER_PATH);
        CountingSupplier fallback = new CountingSupplier(SYNC_PATH);
        PathRequest<String> request = new PathRequest<>(work);
        assertEquals(PathRequest.State.REQUESTED, request.state());
        assertTrue(request.submit(TICK, executor));
        assertEquals(PathRequest.State.QUEUED, request.state());
        assertTrue(request.holdsTick(TICK));
        executor.runAll();
        assertEquals(PathRequest.State.READY, request.state());
        assertFalse(request.holdsTick(TICK));
        PathRequest.Resolution<String> resolution = request.resolve(TICK + 1, WAIT, fallback);
        assertSame(WORKER_PATH, resolution.value());
        assertEquals(PathRequest.Outcome.WORKER, resolution.outcome());
        assertEquals(PathRequest.State.APPLIED, request.state());
        assertEquals(0, fallback.calls());
        assertTrue(request.workerReleased());
    }

    @Test
    void appliedRequestCannotBeResolvedTwice() {
        ManualExecutor executor = new ManualExecutor();
        PathRequest<String> request = new PathRequest<>(new CountingSupplier(WORKER_PATH));
        request.submit(TICK, executor);
        executor.runAll();
        request.resolve(TICK, WAIT, new CountingSupplier(SYNC_PATH));
        assertThrows(IllegalStateException.class, () -> request.resolve(TICK, WAIT, new CountingSupplier(SYNC_PATH)));
    }

    @Test
    void supersededRequestIsNeverApplied() {
        ManualExecutor executor = new ManualExecutor();
        CountingSupplier work = new CountingSupplier(WORKER_PATH);
        CountingSupplier fallback = new CountingSupplier(SYNC_PATH);
        PathRequest<String> request = new PathRequest<>(work);
        request.submit(TICK, executor);
        request.supersede();
        executor.runAll();
        assertEquals(0, work.calls());
        assertEquals(PathRequest.State.SUPERSEDED, request.state());
        assertFalse(request.holdsTick(TICK));
        PathRequest.Resolution<String> resolution = request.resolve(TICK + 1, WAIT, fallback);
        assertSame(SYNC_PATH, resolution.value());
        assertEquals(PathRequest.Outcome.SUPERSEDED, resolution.outcome());
        assertEquals(1, fallback.calls());
        assertTrue(request.workerReleased());
    }

    @Test
    void requestSupersededWhileRunningDiscardsTheWorkerResult() {
        ManualExecutor executor = new ManualExecutor();
        CountingSupplier fallback = new CountingSupplier(SYNC_PATH);
        AtomicReference<PathRequest<String>> holder = new AtomicReference<>();
        PathRequest<String> request = new PathRequest<>(() -> {
            holder.get().supersede();
            return WORKER_PATH;
        });
        holder.set(request);
        request.submit(TICK, executor);
        executor.runAll();
        assertEquals(PathRequest.State.SUPERSEDED, request.state());
        assertTrue(request.workerReleased());
        PathRequest.Resolution<String> resolution = request.resolve(TICK + 1, WAIT, fallback);
        assertSame(SYNC_PATH, resolution.value());
        assertEquals(PathRequest.Outcome.SUPERSEDED, resolution.outcome());
    }

    @Test
    void workerFailureFallsBackToSync() {
        ManualExecutor executor = new ManualExecutor();
        IllegalStateException boom = new IllegalStateException("palette index out of bounds");
        CountingSupplier fallback = new CountingSupplier(SYNC_PATH);
        PathRequest<String> request = new PathRequest<>(() -> {
            throw boom;
        });
        request.submit(TICK, executor);
        executor.runAll();
        assertEquals(PathRequest.State.FAILED, request.state());
        assertFalse(request.holdsTick(TICK));
        PathRequest.Resolution<String> resolution = request.resolve(TICK, WAIT, fallback);
        assertSame(SYNC_PATH, resolution.value());
        assertEquals(PathRequest.Outcome.FAILED, resolution.outcome());
        assertSame(boom, resolution.failure());
        assertEquals(1, fallback.calls());
        assertTrue(request.workerReleased());
    }

    @Test
    void failureOnTheMainThreadAlsoFallsBackToSync() {
        CountingSupplier fallback = new CountingSupplier(SYNC_PATH);
        PathRequest<String> request = new PathRequest<>(() -> {
            throw new IllegalStateException("node evaluator broke");
        });
        PathRequest.Resolution<String> resolution = request.resolve(TICK, WAIT, fallback);
        assertSame(SYNC_PATH, resolution.value());
        assertEquals(PathRequest.Outcome.FAILED, resolution.outcome());
    }

    @Test
    void resultOlderThanOneTickIsDropped() {
        ManualExecutor executor = new ManualExecutor();
        CountingSupplier work = new CountingSupplier(WORKER_PATH);
        CountingSupplier fallback = new CountingSupplier(SYNC_PATH);
        PathRequest<String> request = new PathRequest<>(work);
        request.submit(TICK, executor);
        executor.runAll();
        PathRequest.Resolution<String> resolution = request.resolve(TICK + PathRequest.MAX_AGE_TICKS + 1, WAIT, fallback);
        assertSame(SYNC_PATH, resolution.value());
        assertEquals(PathRequest.Outcome.STALE, resolution.outcome());
        assertEquals(PathRequest.State.SUPERSEDED, request.state());
        assertEquals(1, fallback.calls());
    }

    @Test
    void resultExactlyOneTickOldIsStillApplied() {
        ManualExecutor executor = new ManualExecutor();
        PathRequest<String> request = new PathRequest<>(new CountingSupplier(WORKER_PATH));
        request.submit(TICK, executor);
        executor.runAll();
        PathRequest.Resolution<String> resolution = request.resolve(TICK + PathRequest.MAX_AGE_TICKS, WAIT, new CountingSupplier(SYNC_PATH));
        assertSame(WORKER_PATH, resolution.value());
        assertEquals(PathRequest.Outcome.WORKER, resolution.outcome());
    }

    @Test
    void queuedRequestIsClaimedByTheMainThreadAndNeverRunTwice() {
        ManualExecutor executor = new ManualExecutor();
        CountingSupplier work = new CountingSupplier(WORKER_PATH);
        CountingSupplier fallback = new CountingSupplier(SYNC_PATH);
        PathRequest<String> request = new PathRequest<>(work);
        request.submit(TICK, executor);
        PathRequest.Resolution<String> resolution = request.resolve(TICK + 1, WAIT, fallback);
        assertSame(WORKER_PATH, resolution.value());
        assertEquals(PathRequest.Outcome.CLAIMED, resolution.outcome());
        executor.runAll();
        assertEquals(1, work.calls());
        assertEquals(0, fallback.calls());
        assertEquals(PathRequest.State.APPLIED, request.state());
    }

    @Test
    void readBeforeSubmitComputesOnTheMainThread() {
        ManualExecutor executor = new ManualExecutor();
        CountingSupplier work = new CountingSupplier(WORKER_PATH);
        PathRequest<String> request = new PathRequest<>(work);
        PathRequest.Resolution<String> resolution = request.resolve(TICK, WAIT, new CountingSupplier(SYNC_PATH));
        assertEquals(PathRequest.Outcome.CLAIMED, resolution.outcome());
        assertFalse(request.submit(TICK, executor));
        executor.runAll();
        assertEquals(1, work.calls());
    }

    @Test
    void rejectedSubmitLeavesTheRequestComputableOnTheMainThread() {
        CountingSupplier work = new CountingSupplier(WORKER_PATH);
        PathRequest<String> request = new PathRequest<>(work);
        assertFalse(request.submit(TICK, task -> {
            throw new RejectedExecutionException("shut down");
        }));
        assertEquals(PathRequest.State.REQUESTED, request.state());
        assertFalse(request.holdsTick(TICK));
        PathRequest.Resolution<String> resolution = request.resolve(TICK, WAIT, new CountingSupplier(SYNC_PATH));
        assertSame(WORKER_PATH, resolution.value());
        assertEquals(PathRequest.Outcome.CLAIMED, resolution.outcome());
    }

    @Test
    void stuckWorkerTimesOutIntoASyncDuplicate() throws InterruptedException {
        CountDownLatch release = new CountDownLatch(1);
        CountDownLatch started = new CountDownLatch(1);
        CountingSupplier fallback = new CountingSupplier(SYNC_PATH);
        PathRequest<String> request = new PathRequest<>(() -> {
            started.countDown();
            awaitQuietly(release);
            return WORKER_PATH;
        });
        request.submit(TICK, task -> {
            Thread thread = new Thread(task, "linen-pathfinding-test");
            thread.setDaemon(true);
            thread.start();
        });
        assertTrue(started.await(1, TimeUnit.SECONDS));
        assertEquals(PathRequest.State.RUNNING, request.state());
        assertTrue(request.holdsTick(TICK));
        PathRequest.Resolution<String> resolution = request.resolve(TICK + 1, WAIT, fallback);
        assertSame(SYNC_PATH, resolution.value());
        assertEquals(PathRequest.Outcome.TIMEOUT, resolution.outcome());
        assertFalse(request.workerReleased());
        release.countDown();
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(1);
        while (!request.workerReleased() && System.nanoTime() < deadline) {
            Thread.onSpinWait();
        }
        assertTrue(request.workerReleased());
        assertEquals(PathRequest.State.SUPERSEDED, request.state());
    }

    @Test
    void runningWorkerThatFinishesInTimeIsApplied() throws InterruptedException {
        CountDownLatch release = new CountDownLatch(1);
        CountDownLatch started = new CountDownLatch(1);
        PathRequest<String> request = new PathRequest<>(() -> {
            started.countDown();
            awaitQuietly(release);
            return WORKER_PATH;
        });
        request.submit(TICK, task -> {
            Thread thread = new Thread(task, "linen-pathfinding-test");
            thread.setDaemon(true);
            thread.start();
        });
        assertTrue(started.await(1, TimeUnit.SECONDS));
        release.countDown();
        PathRequest.Resolution<String> resolution = request.resolve(TICK + 1, TimeUnit.SECONDS.toNanos(5), new CountingSupplier(SYNC_PATH));
        assertSame(WORKER_PATH, resolution.value());
        assertEquals(PathRequest.Outcome.WORKER, resolution.outcome());
        assertNull(resolution.failure());
    }

    private static void awaitQuietly(CountDownLatch latch) {
        try {
            latch.await(5, TimeUnit.SECONDS);
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        }
    }
}
