package com.victorgponce.linen.scheduler;

import com.victorgponce.linen.api.scheduler.ScheduledTask;
import com.victorgponce.linen.api.scheduler.TaskState;
import com.victorgponce.linen.common.concurrent.LinenExecutors;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Future;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AsyncTaskSchedulerTest {

    private final ManualTimer timer = new ManualTimer();
    private final AsyncTaskScheduler scheduler = new AsyncTaskScheduler(this.timer, this.timer::now);
    private final List<Long> ranAtMillis = new ArrayList<>();

    @Test
    void runNowRunsAsSoonAsTheTimerFires() {
        ScheduledTask task = this.scheduler.runNow(handle -> this.record());

        this.timer.advance(Duration.ZERO);

        assertEquals(List.of(0L), this.ranAtMillis);
        assertEquals(TaskState.FINISHED, task.state());
        assertEquals(0, this.scheduler.liveTasks());
    }

    @Test
    void runDelayedWaitsForItsDelay() {
        ScheduledTask task = this.scheduler.runDelayed(handle -> this.record(), Duration.ofMillis(50));

        this.timer.advance(Duration.ofMillis(49));
        assertEquals(List.of(), this.ranAtMillis);
        assertEquals(TaskState.SCHEDULED, task.state());

        this.timer.advance(Duration.ofMillis(1));
        assertEquals(List.of(50L), this.ranAtMillis);
        assertEquals(TaskState.FINISHED, task.state());
    }

    @Test
    void fixedRateKeepsItsSchedule() {
        this.scheduler.runAtFixedRate(handle -> this.record(), Duration.ofMillis(10), Duration.ofMillis(20));

        this.timer.advance(Duration.ofMillis(55));

        assertEquals(List.of(10L, 30L, 50L), this.ranAtMillis);
    }

    @Test
    void aSlowRunIsFollowedByOneImmediateRunThenTheScheduleRealigns() {
        this.scheduler.runAtFixedRate(handle -> {
            this.record();
            if (this.ranAtMillis.size() == 2) {
                this.timer.elapse(Duration.ofMillis(70));
            }
        }, Duration.ofMillis(10), Duration.ofMillis(20));

        this.timer.advance(Duration.ofMillis(30));
        assertEquals(List.of(10L, 30L), this.ranAtMillis);
        assertEquals(100L, TimeUnit.NANOSECONDS.toMillis(this.timer.now()));

        this.timer.advance(Duration.ofMillis(30));
        assertEquals(List.of(10L, 30L, 100L, 120L), this.ranAtMillis);
    }

    @Test
    void cancellingWhileWaitingCancelsTheTimer() {
        ScheduledTask task = this.scheduler.runDelayed(handle -> this.record(), Duration.ofMillis(50));

        assertTrue(task.cancel());
        this.timer.advance(Duration.ofMillis(100));

        assertEquals(List.of(), this.ranAtMillis);
        assertEquals(TaskState.CANCELLED, task.state());
        assertTrue(this.timer.issued().get(0).isCancelled());
        assertEquals(0, this.scheduler.liveTasks());
    }

    @Test
    void aRepeatingTaskCanCancelItselfFromInside() {
        ScheduledTask task = this.scheduler.runAtFixedRate(handle -> {
            this.record();
            if (this.ranAtMillis.size() == 2) {
                handle.cancel();
            }
        }, Duration.ZERO, Duration.ofMillis(10));

        this.timer.advance(Duration.ofMillis(100));

        assertEquals(List.of(0L, 10L), this.ranAtMillis);
        assertEquals(TaskState.CANCELLED, task.state());
        assertEquals(0, this.scheduler.liveTasks());
    }

    @Test
    void aFailingRepeatingTaskKeepsRunning() {
        this.scheduler.runAtFixedRate(handle -> {
            this.record();
            throw new IllegalStateException("broken task");
        }, Duration.ZERO, Duration.ofMillis(10));

        this.timer.advance(Duration.ofMillis(20));

        assertEquals(List.of(0L, 10L, 20L), this.ranAtMillis);
    }

    @Test
    void closingCancelsPendingTasksAndRefusesNewOnes() {
        ScheduledTask delayed = this.scheduler.runDelayed(handle -> this.record(), Duration.ofMillis(10));
        ScheduledTask repeating = this.scheduler.runAtFixedRate(handle -> this.record(), Duration.ofMillis(10), Duration.ofMillis(10));

        this.scheduler.close();
        ScheduledTask late = this.scheduler.runNow(handle -> this.record());
        this.timer.advance(Duration.ofMillis(50));

        assertEquals(List.of(), this.ranAtMillis);
        assertEquals(TaskState.CANCELLED, delayed.state());
        assertEquals(TaskState.CANCELLED, repeating.state());
        assertEquals(TaskState.CANCELLED, late.state());
        assertEquals(2, this.timer.issued().size());
        assertEquals(0, this.scheduler.liveTasks());
    }

    @Test
    void aRejectedTimerCancelsTheTask() {
        AsyncTaskScheduler rejecting = new AsyncTaskScheduler((action, delayNanos) -> {
            throw new RejectedExecutionException("shut down");
        }, () -> 0L);

        ScheduledTask task = rejecting.runNow(handle -> this.record());

        assertEquals(TaskState.CANCELLED, task.state());
        assertEquals(0, rejecting.liveTasks());
    }

    @Test
    void invalidDurationsAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> this.scheduler.runDelayed(handle -> this.record(), Duration.ofMillis(-1)));
        assertThrows(IllegalArgumentException.class, () -> this.scheduler.runAtFixedRate(handle -> this.record(), Duration.ZERO, Duration.ZERO));
        assertThrows(IllegalArgumentException.class, () -> this.scheduler.runAtFixedRate(handle -> this.record(), Duration.ofMillis(-1), Duration.ofMillis(1)));
        assertEquals(0, this.scheduler.liveTasks());
    }

    @Test
    void theProductionTimerRunsTasksOnVirtualThreadsAndInterruptsCancelledSleeps() throws Exception {
        List<Future<?>> futures = new ArrayList<>();
        VirtualThreadTimer virtualTimer = new VirtualThreadTimer(LinenExecutors.virtual("scheduler-test"));
        AsyncTaskScheduler real = new AsyncTaskScheduler((action, delayNanos) -> {
            Future<?> future = virtualTimer.schedule(action, delayNanos);
            futures.add(future);
            return future;
        }, System::nanoTime);
        CompletableFuture<Boolean> onVirtualThread = new CompletableFuture<>();
        CompletableFuture<Long> delayedBy = new CompletableFuture<>();
        long start = System.nanoTime();

        real.runNow(handle -> onVirtualThread.complete(Thread.currentThread().isVirtual()));
        real.runDelayed(handle -> delayedBy.complete(System.nanoTime() - start), Duration.ofMillis(20));
        ScheduledTask sleeping = real.runDelayed(handle -> onVirtualThread.complete(false), Duration.ofHours(1));

        assertTrue(onVirtualThread.get(10, TimeUnit.SECONDS));
        assertTrue(delayedBy.get(10, TimeUnit.SECONDS) >= Duration.ofMillis(20).toNanos());
        assertTrue(sleeping.cancel());
        assertEquals(TaskState.CANCELLED, sleeping.state());
        assertTrue(futures.get(2).isCancelled());
        real.close();
        assertFalse(real.runNow(handle -> onVirtualThread.complete(false)).cancel());
    }

    private void record() {
        this.ranAtMillis.add(TimeUnit.NANOSECONDS.toMillis(this.timer.now()));
    }
}
