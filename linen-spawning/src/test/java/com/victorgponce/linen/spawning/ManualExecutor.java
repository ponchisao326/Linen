package com.victorgponce.linen.spawning;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.Executor;

final class ManualExecutor implements Executor {

    private final Deque<Runnable> queued = new ArrayDeque<>();

    @Override
    public void execute(Runnable command) {
        this.queued.addLast(command);
    }

    int queued() {
        return this.queued.size();
    }

    void runNext() {
        this.queued.removeFirst().run();
    }

    void runAll() {
        while (!this.queued.isEmpty()) {
            this.runNext();
        }
    }
}
