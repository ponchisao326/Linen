package com.victorgponce.linen.scheduler;

import com.victorgponce.linen.api.scheduler.EntityScheduler;
import com.victorgponce.linen.api.scheduler.EntityTask;
import com.victorgponce.linen.api.scheduler.ScheduledTask;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

import java.util.Objects;
import java.util.function.Consumer;

final class LinenEntityScheduler implements EntityScheduler {

    private final ServerThreadScheduler<Level, Entity> ticks;
    private final Entity entity;

    LinenEntityScheduler(ServerThreadScheduler<Level, Entity> ticks, Entity entity) {
        this.ticks = ticks;
        this.entity = Objects.requireNonNull(entity, "entity");
    }

    @Override
    public ScheduledTask run(EntityTask task, Consumer<Entity> retired) {
        return this.runDelayed(task, retired, 1);
    }

    @Override
    public ScheduledTask runDelayed(EntityTask task, Consumer<Entity> retired, long delayTicks) {
        return this.schedule(task, retired, TickTiming.once(delayTicks));
    }

    @Override
    public ScheduledTask runAtFixedRate(EntityTask task, Consumer<Entity> retired, long initialDelayTicks, long periodTicks) {
        return this.schedule(task, retired, TickTiming.fixedRate(initialDelayTicks, periodTicks));
    }

    private ScheduledTask schedule(EntityTask task, Consumer<Entity> retired, TickTiming timing) {
        Objects.requireNonNull(task, "task");
        return this.ticks.scheduleEntity(this.entity, task::run, retired, timing);
    }
}
