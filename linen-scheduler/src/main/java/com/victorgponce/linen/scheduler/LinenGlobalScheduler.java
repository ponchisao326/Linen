package com.victorgponce.linen.scheduler;

import com.victorgponce.linen.api.scheduler.GlobalScheduler;
import com.victorgponce.linen.api.scheduler.ScheduledTask;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

import java.util.function.Consumer;

final class LinenGlobalScheduler implements GlobalScheduler {

    private final ServerThreadScheduler<Level, Entity> ticks;

    LinenGlobalScheduler(ServerThreadScheduler<Level, Entity> ticks) {
        this.ticks = ticks;
    }

    @Override
    public ScheduledTask run(Consumer<ScheduledTask> task) {
        return this.runDelayed(task, 1);
    }

    @Override
    public ScheduledTask runDelayed(Consumer<ScheduledTask> task, long delayTicks) {
        return this.ticks.scheduleGlobal(task, TickTiming.once(delayTicks));
    }

    @Override
    public ScheduledTask runAtFixedRate(Consumer<ScheduledTask> task, long initialDelayTicks, long periodTicks) {
        return this.ticks.scheduleGlobal(task, TickTiming.fixedRate(initialDelayTicks, periodTicks));
    }
}
