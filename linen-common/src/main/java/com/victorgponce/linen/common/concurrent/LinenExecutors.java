package com.victorgponce.linen.common.concurrent;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicInteger;

public final class LinenExecutors {

    private static final Map<String, ExecutorService> VIRTUAL_EXECUTORS = new ConcurrentHashMap<>();
    private static final Map<String, ExecutorService> FIXED_EXECUTORS = new ConcurrentHashMap<>();

    private LinenExecutors() {
    }

    public static ExecutorService virtual(String owner) {
        return VIRTUAL_EXECUTORS.computeIfAbsent(owner, LinenExecutors::newVirtualExecutor);
    }

    public static ExecutorService fixed(String owner, int threads) {
        return FIXED_EXECUTORS.computeIfAbsent(owner, key -> Executors.newFixedThreadPool(threads, daemonThreads(key)));
    }

    public static void shutdownAll() {
        VIRTUAL_EXECUTORS.values().forEach(ExecutorService::shutdown);
        VIRTUAL_EXECUTORS.clear();
        FIXED_EXECUTORS.values().forEach(ExecutorService::shutdown);
        FIXED_EXECUTORS.clear();
    }

    private static ThreadFactory daemonThreads(String owner) {
        AtomicInteger counter = new AtomicInteger();
        return task -> {
            Thread thread = new Thread(task, "linen-" + owner + "-" + counter.getAndIncrement());
            thread.setDaemon(true);
            return thread;
        };
    }

    private static ExecutorService newVirtualExecutor(String owner) {
        return Executors.newThreadPerTaskExecutor(Thread.ofVirtual().name("linen-" + owner + "-", 0).factory());
    }
}
