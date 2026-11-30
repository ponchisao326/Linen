package com.victorgponce.linen.io;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class SavedDataWriteQueueTest {

    private static final long WAIT_SECONDS = 5;

    @TempDir
    Path folder;

    @Test
    void aSynchronousSaveAfterAQueuedAsyncSaveEndsWithTheNewerContent() throws Exception {
        ManualExecutor executor = new ManualExecutor();
        SavedDataWriteQueue writes = new SavedDataWriteQueue(executor, (path, failure) -> fail(failure));
        Path file = this.folder.resolve("raids.dat");

        writes.write(file, () -> Files.writeString(file, "v1"), true);
        CompletableFuture<Void> flush = CompletableFuture.runAsync(() -> writes.write(file, () -> Files.writeString(file, "v2"), false));
        awaitQueued(executor, 2);
        assertFalse(Files.exists(file));
        assertFalse(flush.isDone());

        executor.runAll();
        flush.get(WAIT_SECONDS, TimeUnit.SECONDS);
        assertEquals("v2", Files.readString(file));
    }

    @Test
    void asyncSavesOfOneFileLandInSubmissionOrder() throws Exception {
        ManualExecutor executor = new ManualExecutor();
        SavedDataWriteQueue writes = new SavedDataWriteQueue(executor, (path, failure) -> fail(failure));
        Path file = this.folder.resolve("scoreboard.dat");

        writes.write(file, () -> Files.writeString(file, "v1"), true);
        writes.write(file, () -> Files.writeString(file, "v2"), true);
        executor.runAll();

        assertEquals("v2", Files.readString(file));
    }

    @Test
    void drainWaitsForQueuedWrites() throws Exception {
        ManualExecutor executor = new ManualExecutor();
        SavedDataWriteQueue writes = new SavedDataWriteQueue(executor, (path, failure) -> fail(failure));
        Path raids = this.folder.resolve("raids.dat");
        Path maps = this.folder.resolve("idcounts.dat");

        writes.write(raids, () -> Files.writeString(raids, "raids"), true);
        writes.write(maps, () -> Files.writeString(maps, "maps"), true);
        assertFalse(writes.drain(50, TimeUnit.MILLISECONDS));
        assertEquals(2, writes.outstanding());

        CompletableFuture<Void> worker = CompletableFuture.runAsync(executor::runAll);
        assertTrue(writes.drain(WAIT_SECONDS, TimeUnit.SECONDS));
        assertEquals(0, writes.outstanding());
        assertEquals("raids", Files.readString(raids));
        assertEquals("maps", Files.readString(maps));
        worker.get(WAIT_SECONDS, TimeUnit.SECONDS);
    }

    @Test
    void drainReturnsAtOnceWhenNothingIsQueued() throws Exception {
        SavedDataWriteQueue writes = new SavedDataWriteQueue(new ManualExecutor(), (path, failure) -> fail(failure));

        assertTrue(writes.drain(0, TimeUnit.MILLISECONDS));
    }

    @Test
    void aFailingWriteIsReportedAndLaterWritesStillLand() throws Exception {
        ManualExecutor executor = new ManualExecutor();
        List<Path> failedPaths = new CopyOnWriteArrayList<>();
        List<Throwable> failures = new CopyOnWriteArrayList<>();
        SavedDataWriteQueue writes = new SavedDataWriteQueue(executor, (path, failure) -> {
            failedPaths.add(path);
            failures.add(failure);
        });
        Path broken = this.folder.resolve("broken.dat");
        Path crashing = this.folder.resolve("crashing.dat");
        Path healthy = this.folder.resolve("healthy.dat");

        writes.write(broken, () -> {
            throw new IOException("disk full");
        }, true);
        writes.write(crashing, () -> {
            throw new UncheckedIOException(new IOException("closed"));
        }, true);
        writes.write(healthy, () -> Files.writeString(healthy, "ok"), true);
        executor.runAll();

        assertEquals(List.of(broken, crashing), failedPaths);
        assertInstanceOf(IOException.class, failures.get(0));
        assertInstanceOf(UncheckedIOException.class, failures.get(1));
        assertEquals("ok", Files.readString(healthy));
        assertTrue(writes.drain(0, TimeUnit.MILLISECONDS));
    }

    @Test
    void aFailingSynchronousWriteReturnsInsteadOfThrowing() throws Exception {
        List<Path> failedPaths = new CopyOnWriteArrayList<>();
        SavedDataWriteQueue writes = new SavedDataWriteQueue(Runnable::run, (path, failure) -> failedPaths.add(path));
        Path broken = this.folder.resolve("broken.dat");
        Path healthy = this.folder.resolve("healthy.dat");

        writes.write(broken, () -> {
            throw new IOException("disk full");
        }, false);
        writes.write(healthy, () -> Files.writeString(healthy, "ok"), false);

        assertEquals(List.of(broken), failedPaths);
        assertEquals("ok", Files.readString(healthy));
    }

    @Test
    void aRejectingExecutorWritesOnTheCallingThread() throws Exception {
        SavedDataWriteQueue writes = new SavedDataWriteQueue(command -> {
            throw new RejectedExecutionException("shut down");
        }, (path, failure) -> fail(failure));
        Path file = this.folder.resolve("raids.dat");

        writes.write(file, () -> Files.writeString(file, "v1"), true);

        assertEquals("v1", Files.readString(file));
        assertEquals(0, writes.outstanding());
    }

    private static void awaitQueued(ManualExecutor executor, int count) throws InterruptedException {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(WAIT_SECONDS);
        while (executor.queued() < count) {
            if (System.nanoTime() > deadline) {
                fail("expected " + count + " queued writes but saw " + executor.queued());
            }
            Thread.sleep(1);
        }
    }
}
