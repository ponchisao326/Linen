package com.victorgponce.linen.scheduler;

import com.victorgponce.linen.api.scheduler.ScheduledTask;
import com.victorgponce.linen.api.scheduler.TaskState;
import com.victorgponce.linen.common.concurrent.LinenExecutors;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TickSchedulingTest {

    private final FakeWorld world = new FakeWorld();
    private final ServerThreadScheduler<String, FakeEntity> scheduler = new ServerThreadScheduler<>(this.world);
    private final FakeEntity zombie = new FakeEntity("zombie", FakeWorld.OVERWORLD);
    private final List<String> ran = new ArrayList<>();
    private final List<Integer> ranAt = new ArrayList<>();
    private int currentTick;

    @Test
    void runWaitsForTheEndOfTheNextTick() {
        ScheduledTask task = this.scheduler.scheduleGlobal(handle -> this.ran.add("global"), TickTiming.once(1));

        assertEquals(TaskState.SCHEDULED, task.state());
        assertEquals(List.of(), this.ran);
        this.tick(1);
        assertEquals(List.of("global"), this.ran);
        assertEquals(TaskState.FINISHED, task.state());
    }

    @Test
    void delayedTasksRunOnTheirTargetTick() {
        this.scheduler.scheduleGlobal(handle -> this.ranAt.add(this.currentTick), TickTiming.once(3));
        this.scheduler.scheduleRegion(FakeWorld.OVERWORLD, handle -> this.ranAt.add(this.currentTick), TickTiming.once(5));

        this.tick(8);

        assertEquals(List.of(3, 5), this.ranAt);
    }

    @Test
    void fixedRateTasksRunEveryPeriod() {
        ScheduledTask task = this.scheduler.scheduleGlobal(handle -> this.ranAt.add(this.currentTick), TickTiming.fixedRate(2, 3));

        this.tick(10);

        assertEquals(List.of(2, 5, 8), this.ranAt);
        assertEquals(TaskState.SCHEDULED, task.state());
    }

    @Test
    void tasksDueTogetherRunGlobalThenRegionThenEntityInSchedulingOrder() {
        this.scheduler.scheduleEntity(this.zombie, (entity, handle) -> this.ran.add("entity"), null, TickTiming.once(1));
        this.scheduler.scheduleRegion(FakeWorld.OVERWORLD, handle -> this.ran.add("overworld"), TickTiming.once(1));
        this.scheduler.scheduleGlobal(handle -> this.ran.add("global first"), TickTiming.once(1));
        this.scheduler.scheduleRegion(FakeWorld.NETHER, handle -> this.ran.add("nether"), TickTiming.once(1));
        this.scheduler.scheduleGlobal(handle -> this.ran.add("global second"), TickTiming.once(1));

        this.tick(1);

        assertEquals(List.of("global first", "global second", "overworld", "nether", "entity"), this.ran);
    }

    @Test
    void tasksScheduledDuringATickRunOnTheNextTick() {
        this.scheduler.scheduleGlobal(handle -> {
            this.ran.add("outer");
            this.scheduler.scheduleGlobal(inner -> this.ran.add("global"), TickTiming.once(1));
            this.scheduler.scheduleRegion(FakeWorld.OVERWORLD, inner -> this.ran.add("region"), TickTiming.once(1));
            this.scheduler.scheduleEntity(this.zombie, (entity, inner) -> this.ran.add("entity"), null, TickTiming.once(1));
        }, TickTiming.once(1));

        this.tick(1);
        assertEquals(List.of("outer"), this.ran);
        this.tick(1);
        assertEquals(List.of("outer", "global", "region", "entity"), this.ran);
    }

    @Test
    void cancellingBeforeTheRunStopsIt() {
        ScheduledTask task = this.scheduler.scheduleGlobal(handle -> this.ran.add("global"), TickTiming.once(2));

        assertTrue(task.cancel());
        assertFalse(task.cancel());
        this.tick(3);

        assertEquals(List.of(), this.ran);
        assertEquals(TaskState.CANCELLED, task.state());
    }

    @Test
    void cancellingAFinishedTaskIsRefused() {
        ScheduledTask task = this.scheduler.scheduleGlobal(handle -> this.ran.add("global"), TickTiming.once(1));
        this.tick(1);

        assertFalse(task.cancel());
        assertEquals(TaskState.FINISHED, task.state());
    }

    @Test
    void aRepeatingTaskCanCancelItselfFromInside() {
        List<Boolean> cancelResults = new ArrayList<>();
        ScheduledTask task = this.scheduler.scheduleRegion(FakeWorld.OVERWORLD, handle -> {
            this.ranAt.add(this.currentTick);
            if (this.ranAt.size() == 3) {
                cancelResults.add(handle.cancel());
            }
        }, TickTiming.fixedRate(1, 1));

        this.tick(10);

        assertEquals(List.of(1, 2, 3), this.ranAt);
        assertEquals(List.of(true), cancelResults);
        assertEquals(TaskState.CANCELLED, task.state());
    }

    @Test
    void aOneShotTaskCannotCancelItselfFromInside() {
        List<Boolean> cancelResults = new ArrayList<>();
        List<TaskState> statesWhileRunning = new ArrayList<>();
        ScheduledTask task = this.scheduler.scheduleGlobal(handle -> {
            statesWhileRunning.add(handle.state());
            cancelResults.add(handle.cancel());
        }, TickTiming.once(1));

        this.tick(1);

        assertEquals(List.of(TaskState.RUNNING), statesWhileRunning);
        assertEquals(List.of(false), cancelResults);
        assertEquals(TaskState.FINISHED, task.state());
    }

    @Test
    void aTaskCanCancelAnotherTaskDueInTheSameTick() {
        List<ScheduledTask> victim = new ArrayList<>();
        this.scheduler.scheduleGlobal(handle -> victim.get(0).cancel(), TickTiming.once(1));
        victim.add(this.scheduler.scheduleGlobal(handle -> this.ran.add("victim"), TickTiming.once(1)));

        this.tick(1);

        assertEquals(List.of(), this.ran);
        assertEquals(TaskState.CANCELLED, victim.get(0).state());
    }

    @Test
    void aFailingTaskDoesNotStopTheTickOrItsOwnRepeats() {
        this.scheduler.scheduleGlobal(handle -> {
            this.ranAt.add(this.currentTick);
            throw new IllegalStateException("broken task");
        }, TickTiming.fixedRate(1, 1));
        this.scheduler.scheduleGlobal(handle -> this.ran.add("after"), TickTiming.once(1));

        this.tick(3);

        assertEquals(List.of(1, 2, 3), this.ranAt);
        assertEquals(List.of("after"), this.ran);
    }

    @Test
    void regionTasksOfAnUnloadedLevelAreCancelled() {
        ScheduledTask once = this.scheduler.scheduleRegion(FakeWorld.NETHER, handle -> this.ran.add("once"), TickTiming.once(2));
        ScheduledTask repeating = this.scheduler.scheduleRegion(FakeWorld.NETHER, handle -> this.ran.add("repeating"), TickTiming.fixedRate(1, 1));
        this.tick(1);

        this.world.unload(FakeWorld.NETHER);
        this.tick(3);

        assertEquals(List.of("repeating"), this.ran);
        assertEquals(TaskState.CANCELLED, once.state());
        assertEquals(TaskState.CANCELLED, repeating.state());
    }

    @Test
    void closingDropsPendingTasksWithoutCallbacks() {
        List<FakeEntity> retired = new ArrayList<>();
        ScheduledTask global = this.scheduler.scheduleGlobal(handle -> this.ran.add("global"), TickTiming.fixedRate(1, 1));
        ScheduledTask region = this.scheduler.scheduleRegion(FakeWorld.OVERWORLD, handle -> this.ran.add("region"), TickTiming.once(5));
        ScheduledTask entity = this.scheduler.scheduleEntity(this.zombie, (target, handle) -> this.ran.add("entity"), retired::add, TickTiming.once(5));

        this.scheduler.close();
        ScheduledTask late = this.scheduler.scheduleGlobal(handle -> this.ran.add("late"), TickTiming.once(1));
        this.tick(6);

        assertEquals(List.of(), this.ran);
        assertEquals(List.of(), retired);
        for (ScheduledTask task : List.of(global, region, entity, late)) {
            assertEquals(TaskState.CANCELLED, task.state());
        }
        assertEquals(0, this.scheduler.trackedEntities());
    }

    @Test
    void invalidTimingsAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> TickTiming.once(0));
        assertThrows(IllegalArgumentException.class, () -> TickTiming.fixedRate(0, 1));
        assertThrows(IllegalArgumentException.class, () -> TickTiming.fixedRate(1, 0));
        assertThrows(IllegalArgumentException.class, () -> new TickTiming(1, -1));
    }

    @Test
    void schedulingFromOtherThreadsWhileTickingRunsEveryTaskExactlyOnce() throws InterruptedException {
        int producers = 8;
        int tasksPerProducer = 500;
        int total = producers * tasksPerProducer;
        int[] runs = new int[total];
        Set<Integer> cancelled = ConcurrentHashMap.newKeySet();
        List<FakeEntity> entities = List.of(this.zombie, new FakeEntity("skeleton", FakeWorld.NETHER));
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(producers);
        ExecutorService pool = LinenExecutors.virtual("scheduler-test");

        for (int producer = 0; producer < producers; producer++) {
            int first = producer * tasksPerProducer;
            pool.execute(() -> {
                try {
                    start.await();
                    for (int id = first; id < first + tasksPerProducer; id++) {
                        ScheduledTask task = this.scheduleCounting(id, runs, entities);
                        if (id % 5 == 0 && task.cancel()) {
                            cancelled.add(id);
                        }
                    }
                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                } finally {
                    done.countDown();
                }
            });
        }

        start.countDown();
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(30);
        while (done.getCount() > 0) {
            assertTrue(System.nanoTime() < deadline, "producers did not finish");
            this.scheduler.tick();
        }
        this.tick(5);

        for (int id = 0; id < total; id++) {
            assertEquals(cancelled.contains(id) ? 0 : 1, runs[id], "task " + id);
        }
        assertEquals(0, this.scheduler.trackedEntities());
    }

    private ScheduledTask scheduleCounting(int id, int[] runs, List<FakeEntity> entities) {
        TickTiming timing = TickTiming.once(1 + id % 4);
        return switch (id % 3) {
            case 0 -> this.scheduler.scheduleGlobal(handle -> runs[id]++, timing);
            case 1 -> this.scheduler.scheduleRegion(id % 2 == 0 ? FakeWorld.OVERWORLD : FakeWorld.NETHER, handle -> runs[id]++, timing);
            default -> this.scheduler.scheduleEntity(entities.get(id % 2), (entity, handle) -> runs[id]++, null, timing);
        };
    }

    private void tick(int count) {
        for (int index = 0; index < count; index++) {
            this.currentTick++;
            this.scheduler.tick();
        }
    }
}
