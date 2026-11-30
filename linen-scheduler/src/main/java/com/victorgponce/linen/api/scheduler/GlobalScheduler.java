package com.victorgponce.linen.api.scheduler;

import java.util.function.Consumer;

public interface GlobalScheduler {

    ScheduledTask run(Consumer<ScheduledTask> task);

    ScheduledTask runDelayed(Consumer<ScheduledTask> task, long delayTicks);

    ScheduledTask runAtFixedRate(Consumer<ScheduledTask> task, long initialDelayTicks, long periodTicks);
}
