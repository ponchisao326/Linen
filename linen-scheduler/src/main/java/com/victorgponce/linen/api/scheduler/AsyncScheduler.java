package com.victorgponce.linen.api.scheduler;

import java.time.Duration;
import java.util.function.Consumer;

public interface AsyncScheduler {

    ScheduledTask runNow(Consumer<ScheduledTask> task);

    ScheduledTask runDelayed(Consumer<ScheduledTask> task, Duration delay);

    ScheduledTask runAtFixedRate(Consumer<ScheduledTask> task, Duration initialDelay, Duration period);
}
