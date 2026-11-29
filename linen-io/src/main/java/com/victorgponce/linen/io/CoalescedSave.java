package com.victorgponce.linen.io;

import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicBoolean;

public final class CoalescedSave {

    private final Executor executor;
    private final AtomicBoolean pending = new AtomicBoolean();

    public CoalescedSave(Executor executor) {
        this.executor = executor;
    }

    public void request(Runnable save) {
        if (!this.pending.compareAndSet(false, true)) {
            return;
        }
        this.executor.execute(() -> {
            this.pending.set(false);
            save.run();
        });
    }
}
