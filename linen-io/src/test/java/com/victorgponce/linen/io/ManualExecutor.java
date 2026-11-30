package com.victorgponce.linen.io;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.Executor;

final class ManualExecutor implements Executor {

    private final Deque<Runnable> queued = new ArrayDeque<>();

    @Override
    public synchronized void execute(Runnable command) {
        this.queued.addLast(command);
    }

    synchronized int queued() {
        return this.queued.size();
    }

    void runAll() {
        Runnable next;
        while ((next = this.poll()) != null) {
            next.run();
        }
    }

    private synchronized Runnable poll() {
        return this.queued.pollFirst();
    }
}
