package com.victorgponce.linen.scheduler;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

final class VirtualThreadTimer implements AsyncTimer {

    private final ExecutorService executor;

    VirtualThreadTimer(ExecutorService executor) {
        this.executor = executor;
    }

    @Override
    public Future<?> schedule(Runnable action, long delayNanos) {
        return this.executor.submit(() -> {
            try {
                TimeUnit.NANOSECONDS.sleep(delayNanos);
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
                return;
            }
            action.run();
        });
    }
}
