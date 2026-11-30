package com.victorgponce.linen.api.scheduler;

public interface ScheduledTask {

    boolean cancel();

    TaskState state();
}
