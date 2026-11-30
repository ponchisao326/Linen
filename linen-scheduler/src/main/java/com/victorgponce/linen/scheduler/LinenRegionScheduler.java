package com.victorgponce.linen.scheduler;

import com.victorgponce.linen.api.scheduler.RegionScheduler;
import com.victorgponce.linen.api.scheduler.ScheduledTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;

import java.util.Objects;
import java.util.function.Consumer;

final class LinenRegionScheduler implements RegionScheduler {

    private final ServerThreadScheduler<Level, Entity> ticks;

    LinenRegionScheduler(ServerThreadScheduler<Level, Entity> ticks) {
        this.ticks = ticks;
    }

    @Override
    public ScheduledTask run(ServerLevel level, ChunkPos chunk, Consumer<ScheduledTask> task) {
        return this.runDelayed(level, chunk, task, 1);
    }

    @Override
    public ScheduledTask runDelayed(ServerLevel level, ChunkPos chunk, Consumer<ScheduledTask> task, long delayTicks) {
        return this.schedule(level, chunk, task, TickTiming.once(delayTicks));
    }

    @Override
    public ScheduledTask runAtFixedRate(ServerLevel level, ChunkPos chunk, Consumer<ScheduledTask> task, long initialDelayTicks, long periodTicks) {
        return this.schedule(level, chunk, task, TickTiming.fixedRate(initialDelayTicks, periodTicks));
    }

    private ScheduledTask schedule(ServerLevel level, ChunkPos chunk, Consumer<ScheduledTask> task, TickTiming timing) {
        Objects.requireNonNull(chunk, "chunk");
        return this.ticks.scheduleRegion(level, task, timing);
    }
}
