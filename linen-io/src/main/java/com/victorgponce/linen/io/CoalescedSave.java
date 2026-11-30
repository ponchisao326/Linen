package com.victorgponce.linen.io;

import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicBoolean;

public final class CoalescedSave {

    private final Executor executor;
    private final AtomicBoolean pending = new AtomicBoolean();
    private final AtomicBoolean held = new AtomicBoolean();
    private volatile boolean holding;

    public CoalescedSave(Executor executor) {
        this.executor = executor;
    }

    public void request(Runnable save) {
        if (this.holding) {
            this.defer();
            return;
        }
        if (!this.pending.compareAndSet(false, true)) {
            return;
        }
        this.executor.execute(() -> {
            this.pending.set(false);
            save.run();
        });
    }

    public void holdUntilReleased() {
        this.holding = true;
    }

    public void defer() {
        this.held.set(true);
    }

    public boolean releaseHeld(Runnable save) {
        if (!this.held.getAndSet(false)) {
            return false;
        }
        this.executor.execute(save);
        return true;
    }
}
