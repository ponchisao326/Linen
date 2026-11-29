package com.victorgponce.linen.common.advisor;

import java.util.ArrayList;
import java.util.List;

public final class StartupAdvisor {

    private static final String NIO_BUFFER_CACHE = "jdk.nio.maxCachedBufferSize";
    private static final String WORKER_THREADS = "max.bg.threads";
    private static final String NETTY_THREADS = "io.netty.eventLoopThreads";
    private static final String RECOMMENDED_NIO_BUFFER_CACHE = "262144";
    private static final int RECOMMENDED_NETTY_THREADS = 4;
    private static final int MAXIMUM_WORKER_THREADS = 8;

    private StartupAdvisor() {
    }

    public static List<Advice> advise(StartupSnapshot snapshot) {
        List<Advice> advice = new ArrayList<>();
        if (!snapshot.systemProperties().containsKey(NIO_BUFFER_CACHE)) {
            advice.add(new Advice("-D" + NIO_BUFFER_CACHE, "-D" + NIO_BUFFER_CACHE + "=" + RECOMMENDED_NIO_BUFFER_CACHE,
                    "Caps the per thread native buffer cache (Paper patch 0350)"));
        }
        if (!snapshot.systemProperties().containsKey(WORKER_THREADS)) {
            advice.add(new Advice("-D" + WORKER_THREADS, "-D" + WORKER_THREADS + "=" + recommendedWorkerThreads(snapshot.availableProcessors()),
                    "Sizes the worldgen and background worker pool like Paper (Paper patch 0261)"));
        }
        if (!snapshot.systemProperties().containsKey(NETTY_THREADS)) {
            advice.add(new Advice("-D" + NETTY_THREADS, "-D" + NETTY_THREADS + "=" + RECOMMENDED_NETTY_THREADS,
                    "Netty uses twice the core count by default (Spigot patch 0026)"));
        }
        if (snapshot.garbageCollectors().stream().noneMatch(StartupAdvisor::isLowPauseCollector)) {
            advice.add(new Advice("garbage collector", "-XX:+UseG1GC or -XX:+UseZGC",
                    "The active collector " + String.join(" ", snapshot.garbageCollectors()) + " has long pauses"));
        }
        if (snapshot.syncChunkWrites()) {
            advice.add(new Advice("sync-chunk-writes", "sync-chunk-writes=false in server.properties",
                    "Skips an fsync per region write at the cost of durability on power loss (Paper patch 0370)"));
        }
        return advice;
    }

    public static int recommendedWorkerThreads(int availableProcessors) {
        int cpus = availableProcessors / 2;
        int threads;
        if (cpus <= 4) {
            threads = cpus <= 2 ? 1 : 2;
        } else if (cpus <= 8) {
            threads = Math.max(3, cpus - 2);
        } else {
            threads = cpus * 2 / 3;
        }
        return Math.min(MAXIMUM_WORKER_THREADS, threads);
    }

    private static boolean isLowPauseCollector(String collectorName) {
        return collectorName.startsWith("G1") || collectorName.startsWith("ZGC") || collectorName.startsWith("Shenandoah");
    }
}
