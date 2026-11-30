package com.victorgponce.linen.entities;

import java.util.concurrent.atomic.AtomicInteger;

public final class WorkerBudget {

    private final AtomicInteger inFlight = new AtomicInteger();

    public boolean tryAcquire(int limit) {
        if (this.inFlight.incrementAndGet() <= limit) {
            return true;
        }
        this.inFlight.decrementAndGet();
        return false;
    }

    public boolean hasRoom(int limit) {
        return this.inFlight.get() < limit;
    }

    public void release() {
        this.inFlight.decrementAndGet();
    }

    public int inFlight() {
        return this.inFlight.get();
    }
}
