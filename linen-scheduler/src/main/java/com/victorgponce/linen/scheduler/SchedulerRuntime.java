package com.victorgponce.linen.scheduler;

import com.victorgponce.linen.api.scheduler.AsyncScheduler;
import com.victorgponce.linen.api.scheduler.EntityScheduler;
import com.victorgponce.linen.api.scheduler.GlobalScheduler;
import com.victorgponce.linen.api.scheduler.RegionScheduler;
import com.victorgponce.linen.common.concurrent.LinenExecutors;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

public final class SchedulerRuntime {

    private static final String ASYNC_EXECUTOR = "scheduler";

    private static final ServerThreadScheduler<Level, Entity> TICKS = new ServerThreadScheduler<>(new VanillaEntityLifecycle());
    private static final AsyncTaskScheduler ASYNC = new AsyncTaskScheduler(new VirtualThreadTimer(LinenExecutors.virtual(ASYNC_EXECUTOR)), System::nanoTime);
    private static final GlobalScheduler GLOBAL = new LinenGlobalScheduler(TICKS);
    private static final RegionScheduler REGION = new LinenRegionScheduler(TICKS);

    private SchedulerRuntime() {
    }

    public static GlobalScheduler global() {
        return GLOBAL;
    }

    public static RegionScheduler region() {
        return REGION;
    }

    public static EntityScheduler entity(Entity entity) {
        return new LinenEntityScheduler(TICKS, entity);
    }

    public static AsyncScheduler async() {
        return ASYNC;
    }

    static ServerThreadScheduler<Level, Entity> ticks() {
        return TICKS;
    }

    static void close() {
        TICKS.close();
        ASYNC.close();
    }
}
