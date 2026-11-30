package com.victorgponce.linen.scheduler;

import java.util.concurrent.Future;

@FunctionalInterface
interface AsyncTimer {

    Future<?> schedule(Runnable action, long delayNanos);
}
