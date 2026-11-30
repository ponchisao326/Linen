package com.victorgponce.linen.io;

import java.io.IOException;
import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.function.BiConsumer;

public final class SavedDataWriteQueue {

    private final Executor executor;
    private final BiConsumer<Path, Throwable> failures;
    private final Object lock = new Object();
    private int outstanding;

    public SavedDataWriteQueue(Executor executor, BiConsumer<Path, Throwable> failures) {
        this.executor = executor;
        this.failures = failures;
    }

    public void write(Path path, FileWrite write, boolean deferred) {
        CompletableFuture<Void> written = this.submit(path, write);
        if (!deferred) {
            written.join();
        }
    }

    public CompletableFuture<Void> submit(Path path, FileWrite write) {
        CompletableFuture<Void> written = new CompletableFuture<>();
        synchronized (this.lock) {
            this.outstanding++;
        }
        Runnable task = () -> this.run(path, write, written);
        try {
            this.executor.execute(task);
        } catch (RejectedExecutionException exception) {
            task.run();
        }
        return written;
    }

    public int outstanding() {
        synchronized (this.lock) {
            return this.outstanding;
        }
    }

    public boolean drain(long timeout, TimeUnit unit) throws InterruptedException {
        long deadline = System.nanoTime() + unit.toNanos(timeout);
        synchronized (this.lock) {
            while (this.outstanding > 0) {
                long remaining = deadline - System.nanoTime();
                if (remaining <= 0) {
                    return false;
                }
                TimeUnit.NANOSECONDS.timedWait(this.lock, remaining);
            }
            return true;
        }
    }

    private void run(Path path, FileWrite write, CompletableFuture<Void> written) {
        try {
            write.write();
        } catch (Throwable failure) {
            this.failures.accept(path, failure);
        } finally {
            synchronized (this.lock) {
                this.outstanding--;
                this.lock.notifyAll();
            }
            written.complete(null);
        }
    }

    @FunctionalInterface
    public interface FileWrite {

        void write() throws IOException;
    }
}
