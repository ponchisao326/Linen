package com.victorgponce.linen.api.scheduler;

import net.minecraft.world.entity.Entity;

@FunctionalInterface
public interface EntityTask {

    void run(Entity entity, ScheduledTask task);
}
