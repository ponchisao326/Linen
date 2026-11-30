package com.victorgponce.linen.scheduler;

import com.victorgponce.linen.api.scheduler.ScheduledTask;
import com.victorgponce.linen.api.scheduler.TaskState;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EntityTaskTest {

    private final FakeWorld world = new FakeWorld();
    private final ServerThreadScheduler<String, FakeEntity> scheduler = new ServerThreadScheduler<>(this.world);
    private final FakeEntity zombie = new FakeEntity("zombie", FakeWorld.OVERWORLD);
    private final List<String> ran = new ArrayList<>();
    private final List<String> retired = new ArrayList<>();
    private final List<Integer> ranAt = new ArrayList<>();
    private int currentTick;

    @Test
    void tasksReceiveTheirEntityAndRepeatOnTheirPeriod() {
        this.scheduler.scheduleEntity(this.zombie, (entity, handle) -> {
            this.ran.add(entity.toString());
            this.ranAt.add(this.currentTick);
        }, null, TickTiming.fixedRate(1, 2));

        this.tick(6);

        assertEquals(List.of(1, 3, 5), this.ranAt);
        assertEquals(List.of("zombie", "zombie", "zombie"), this.ran);
    }

    @Test
    void removingTheEntityRetiresPendingTasksInDeadlineOrder() {
        ScheduledTask later = this.schedule("later", 5);
        ScheduledTask sooner = this.schedule("sooner", 3);
        this.tick(1);

        this.scheduler.entityUnloaded(this.zombie);
        this.zombie.removed = true;
        this.tick(1);

        assertEquals(List.of(), this.ran);
        assertEquals(List.of("sooner by zombie", "later by zombie"), this.retired);
        assertEquals(TaskState.RETIRED, sooner.state());
        assertEquals(TaskState.RETIRED, later.state());
        assertEquals(0, this.scheduler.trackedEntities());
    }

    @Test
    void anUnloadedEntityThatSurvivesKeepsItsTasksAndOnlyCountsLoadedTicks() {
        ScheduledTask task = this.schedule("waiting", 2);
        this.tick(1);

        this.scheduler.entityUnloaded(this.zombie);
        this.tick(5);
        assertEquals(List.of(), this.ran);
        assertEquals(List.of(), this.retired);
        assertEquals(TaskState.SCHEDULED, task.state());

        this.scheduler.entityLoaded(this.zombie);
        this.tick(1);
        assertEquals(List.of("waiting on zombie"), this.ran);
        assertEquals(TaskState.FINISHED, task.state());
    }

    @Test
    void aPlayerChangingDimensionKeepsItsTasks() {
        this.scheduler.scheduleEntity(this.zombie, (entity, handle) -> this.ran.add(entity.level), null, TickTiming.fixedRate(1, 1));
        this.tick(1);

        this.scheduler.entityUnloaded(this.zombie);
        this.zombie.removed = true;
        this.zombie.removed = false;
        this.zombie.level = FakeWorld.NETHER;
        this.scheduler.entityLoaded(this.zombie);
        this.tick(1);

        assertEquals(List.of(FakeWorld.OVERWORLD, FakeWorld.NETHER), this.ran);
        assertEquals(List.of(), this.retired);
    }

    @Test
    void tasksFollowAnEntityThatIsReplacedOnDimensionChangeOrRespawn() {
        FakeEntity copy = new FakeEntity("zombie copy", FakeWorld.NETHER);
        this.scheduler.scheduleEntity(this.zombie, (entity, handle) -> this.ran.add(entity.toString()), entity -> this.retired.add(entity.toString()), TickTiming.fixedRate(1, 1));
        this.tick(1);

        this.scheduler.entityUnloaded(this.zombie);
        this.zombie.removed = true;
        this.scheduler.entityLoaded(copy);
        this.scheduler.entityReplaced(this.zombie, copy);
        this.tick(1);

        copy.removed = true;
        this.tick(1);

        assertEquals(List.of("zombie", "zombie copy"), this.ran);
        assertEquals(List.of("zombie copy"), this.retired);
    }

    @Test
    void aReplacementThatAlreadyHasTasksKeepsBothSchedules() {
        FakeEntity copy = new FakeEntity("zombie copy", FakeWorld.NETHER);
        this.scheduler.scheduleEntity(this.zombie, (entity, handle) -> this.ranAt.add(this.currentTick), null, TickTiming.once(3));
        this.tick(1);
        this.scheduler.scheduleEntity(copy, (entity, handle) -> this.ran.add("copy task on " + entity), null, TickTiming.once(1));

        this.zombie.removed = true;
        this.scheduler.entityReplaced(this.zombie, copy);
        this.tick(3);

        assertEquals(List.of("copy task on zombie copy"), this.ran);
        assertEquals(List.of(3), this.ranAt);
        assertEquals(0, this.scheduler.trackedEntities());
    }

    @Test
    void aTaskThatMovesItsEntityKeepsEveryTaskOnTheReplacement() {
        FakeEntity copy = new FakeEntity("zombie copy", FakeWorld.NETHER);
        this.scheduler.scheduleEntity(this.zombie, (entity, handle) -> {
            this.ran.add("mover on " + entity);
            if (entity == this.zombie) {
                this.scheduler.entityUnloaded(this.zombie);
                this.zombie.removed = true;
                this.scheduler.entityReplaced(this.zombie, copy);
            }
        }, entity -> this.retired.add("mover"), TickTiming.fixedRate(1, 1));
        this.schedule("same tick", 1);

        this.tick(2);

        assertEquals(List.of("mover on zombie", "same tick on zombie copy", "mover on zombie copy"), this.ran);
        assertEquals(List.of(), this.retired);
        assertEquals(1, this.scheduler.trackedEntities());
    }

    @Test
    void aTaskThatMovesItsEntityOntoOneWithTasksMergesBothSchedules() {
        FakeEntity copy = new FakeEntity("zombie copy", FakeWorld.NETHER);
        this.scheduler.scheduleEntity(copy, (entity, handle) -> this.ran.add("copy task on " + entity), null, TickTiming.once(2));
        this.scheduler.scheduleEntity(this.zombie, (entity, handle) -> {
            this.ran.add("mover on " + entity);
            if (entity == this.zombie) {
                this.zombie.removed = true;
                this.scheduler.entityReplaced(this.zombie, copy);
            }
        }, entity -> this.retired.add("mover"), TickTiming.fixedRate(1, 1));
        this.schedule("same tick", 1);

        this.tick(2);

        assertEquals(List.of("mover on zombie", "same tick on zombie copy", "copy task on zombie copy", "mover on zombie copy"), this.ran);
        assertEquals(List.of(), this.retired);
        assertEquals(1, this.scheduler.trackedEntities());
    }

    @Test
    void aTaskThatRemovesItsEntityRetiresTheRest() {
        this.scheduler.scheduleEntity(this.zombie, (entity, handle) -> {
            this.ran.add("killer");
            entity.removed = true;
        }, null, TickTiming.once(1));
        ScheduledTask sameTick = this.schedule("same tick", 1);
        ScheduledTask later = this.schedule("later", 4);

        this.tick(1);

        assertEquals(List.of("killer"), this.ran);
        assertEquals(List.of("same tick by zombie", "later by zombie"), this.retired);
        assertEquals(TaskState.RETIRED, sameTick.state());
        assertEquals(TaskState.RETIRED, later.state());
    }

    @Test
    void aRepeatingTaskThatRemovesItsEntityIsRetiredAfterItsRun() {
        ScheduledTask task = this.scheduler.scheduleEntity(this.zombie, (entity, handle) -> {
            this.ran.add("run");
            entity.removed = true;
        }, entity -> this.retired.add("retired"), TickTiming.fixedRate(1, 1));

        this.tick(3);

        assertEquals(List.of("run"), this.ran);
        assertEquals(List.of("retired"), this.retired);
        assertEquals(TaskState.RETIRED, task.state());
    }

    @Test
    void entitiesInAnUnloadedLevelAreRetired() {
        FakeEntity ghast = new FakeEntity("ghast", FakeWorld.NETHER);
        this.scheduler.scheduleEntity(ghast, (entity, handle) -> this.ran.add("run"), entity -> this.retired.add(entity.toString()), TickTiming.once(2));
        this.tick(1);

        this.scheduler.entityUnloaded(ghast);
        this.world.unload(FakeWorld.NETHER);
        this.tick(1);

        assertEquals(List.of(), this.ran);
        assertEquals(List.of("ghast"), this.retired);
    }

    @Test
    void schedulingOnARemovedEntityRetiresOnTheNextTick() {
        this.zombie.removed = true;
        ScheduledTask task = this.schedule("too late", 1);

        assertEquals(TaskState.SCHEDULED, task.state());
        this.tick(1);

        assertEquals(List.of(), this.ran);
        assertEquals(List.of("too late by zombie"), this.retired);
        assertEquals(TaskState.RETIRED, task.state());
    }

    @Test
    void cancelledEntityTasksAreNotRetired() {
        ScheduledTask task = this.schedule("cancelled", 3);
        task.cancel();

        this.zombie.removed = true;
        this.tick(1);

        assertEquals(List.of(), this.retired);
        assertEquals(TaskState.CANCELLED, task.state());
    }

    @Test
    void entitiesWithoutTasksAreForgotten() {
        this.schedule("once", 1);
        assertEquals(1, this.scheduler.trackedEntities());

        this.tick(1);

        assertEquals(0, this.scheduler.trackedEntities());
    }

    private ScheduledTask schedule(String name, long delay) {
        return this.scheduler.scheduleEntity(this.zombie, (entity, handle) -> this.ran.add(name + " on " + entity), entity -> this.retired.add(name + " by " + entity), TickTiming.once(delay));
    }

    private void tick(int count) {
        for (int index = 0; index < count; index++) {
            this.currentTick++;
            this.scheduler.tick();
        }
    }
}
