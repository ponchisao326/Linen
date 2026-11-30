package com.victorgponce.linen.api.scheduler;

import net.minecraft.world.entity.Entity;

import java.util.function.Consumer;

public interface EntityScheduler {

    ScheduledTask run(EntityTask task, Consumer<Entity> retired);

    ScheduledTask runDelayed(EntityTask task, Consumer<Entity> retired, long delayTicks);

    ScheduledTask runAtFixedRate(EntityTask task, Consumer<Entity> retired, long initialDelayTicks, long periodTicks);

    default ScheduledTask run(EntityTask task) {
        return this.run(task, null);
    }

    default ScheduledTask runDelayed(EntityTask task, long delayTicks) {
        return this.runDelayed(task, null, delayTicks);
    }

    default ScheduledTask runAtFixedRate(EntityTask task, long initialDelayTicks, long periodTicks) {
        return this.runAtFixedRate(task, null, initialDelayTicks, periodTicks);
    }
}
