package com.victorgponce.linen.api.scheduler;

import com.victorgponce.linen.scheduler.SchedulerRuntime;
import net.minecraft.world.entity.Entity;

public final class LinenSchedulers {

    public static final String MOD_ID = "linen-scheduler";

    private LinenSchedulers() {
    }

    public static GlobalScheduler global() {
        return SchedulerRuntime.global();
    }

    public static RegionScheduler region() {
        return SchedulerRuntime.region();
    }

    public static EntityScheduler entity(Entity entity) {
        return SchedulerRuntime.entity(entity);
    }

    public static AsyncScheduler async() {
        return SchedulerRuntime.async();
    }
}
