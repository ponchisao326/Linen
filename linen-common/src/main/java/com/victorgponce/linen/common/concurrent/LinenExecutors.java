package com.victorgponce.linen.common.concurrent;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class LinenExecutors {

    private static final Map<String, ExecutorService> VIRTUAL_EXECUTORS = new ConcurrentHashMap<>();

    private LinenExecutors() {
    }

    public static ExecutorService virtual(String owner) {
        return VIRTUAL_EXECUTORS.computeIfAbsent(owner, LinenExecutors::newVirtualExecutor);
    }

    public static void shutdownAll() {
        VIRTUAL_EXECUTORS.values().forEach(ExecutorService::shutdown);
        VIRTUAL_EXECUTORS.clear();
    }

    private static ExecutorService newVirtualExecutor(String owner) {
        return Executors.newThreadPerTaskExecutor(Thread.ofVirtual().name("linen-" + owner + "-", 0).factory());
    }
}
