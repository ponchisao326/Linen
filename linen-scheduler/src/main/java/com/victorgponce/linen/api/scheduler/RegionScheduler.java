package com.victorgponce.linen.api.scheduler;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;

import java.util.function.Consumer;

public interface RegionScheduler {

    ScheduledTask run(ServerLevel level, ChunkPos chunk, Consumer<ScheduledTask> task);

    ScheduledTask runDelayed(ServerLevel level, ChunkPos chunk, Consumer<ScheduledTask> task, long delayTicks);

    ScheduledTask runAtFixedRate(ServerLevel level, ChunkPos chunk, Consumer<ScheduledTask> task, long initialDelayTicks, long periodTicks);

    default ScheduledTask run(ServerLevel level, BlockPos block, Consumer<ScheduledTask> task) {
        return this.run(level, new ChunkPos(block), task);
    }

    default ScheduledTask runDelayed(ServerLevel level, BlockPos block, Consumer<ScheduledTask> task, long delayTicks) {
        return this.runDelayed(level, new ChunkPos(block), task, delayTicks);
    }

    default ScheduledTask runAtFixedRate(ServerLevel level, BlockPos block, Consumer<ScheduledTask> task, long initialDelayTicks, long periodTicks) {
        return this.runAtFixedRate(level, new ChunkPos(block), task, initialDelayTicks, periodTicks);
    }
}
