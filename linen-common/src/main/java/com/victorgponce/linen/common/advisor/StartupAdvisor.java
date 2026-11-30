package com.victorgponce.linen.common.advisor;

import java.util.ArrayList;
import java.util.List;

public final class StartupAdvisor {

    private static final String NIO_BUFFER_CACHE = "jdk.nio.maxCachedBufferSize";
    private static final String WORKER_THREADS = "max.bg.threads";
    private static final String NETTY_THREADS = "io.netty.eventLoopThreads";
    private static final String MOONRISE_WORKER_THREADS = "Moonrise.WorkerThreadCount";
    private static final String LOG_CONFIG = "log4j.configurationFile";
    private static final String LOG2_CONFIG = "log4j2.configurationFile";
    public static final String ASYNC_LOG_SETTING = "-D" + LOG_CONFIG;
    private static final String PARALLEL_GC_THREADS = "-XX:ParallelGCThreads";
    private static final String CONCURRENT_GC_THREADS = "-XX:ConcGCThreads";
    private static final int MINIMUM_SHARED_NETTY_THREADS = 2;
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
            advice.add(new Advice("-D" + WORKER_THREADS, "-D" + WORKER_THREADS + "=" + recommendedWorkerThreads(snapshot.coresPerServer()),
                    "Sizes the worldgen and background worker pool like Paper (Paper patch 0261)"));
        }
        if (!snapshot.systemProperties().containsKey(NETTY_THREADS)) {
            advice.add(new Advice("-D" + NETTY_THREADS, "-D" + NETTY_THREADS + "=" + recommendedNettyThreads(snapshot),
                    "Netty uses twice the core count by default (Spigot patch 0026)"));
        }
        if (!snapshot.systemProperties().containsKey(LOG_CONFIG) && !snapshot.systemProperties().containsKey(LOG2_CONFIG)) {
            advice.add(new Advice(ASYNC_LOG_SETTING, ASYNC_LOG_SETTING + "=" + snapshot.asyncLogConfig(),
                    "Writes the log on a background thread so a slow console or disk never stalls the tick (Paper patch 0014)"));
        }
        if (snapshot.sharedHost()) {
            adviseSharedHost(snapshot, advice);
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

    public static int recommendedNettyThreads(StartupSnapshot snapshot) {
        if (!snapshot.sharedHost()) {
            return RECOMMENDED_NETTY_THREADS;
        }
        return Math.max(MINIMUM_SHARED_NETTY_THREADS, Math.min(RECOMMENDED_NETTY_THREADS, snapshot.coresPerServer() / 2));
    }

    private static void adviseSharedHost(StartupSnapshot snapshot, List<Advice> advice) {
        int cores = snapshot.coresPerServer();
        String share = snapshot.serversPerHost() + " servers share " + snapshot.availableProcessors() + " cores, so each JVM should size its pools for " + cores;
        if (!snapshot.jvmOptions().contains(PARALLEL_GC_THREADS)) {
            advice.add(new Advice(PARALLEL_GC_THREADS, PARALLEL_GC_THREADS + "=" + cores, share));
        }
        if (!snapshot.jvmOptions().contains(CONCURRENT_GC_THREADS)) {
            advice.add(new Advice(CONCURRENT_GC_THREADS, CONCURRENT_GC_THREADS + "=" + Math.max(1, cores / 4), share));
        }
        if (snapshot.moonriseLoaded() && !snapshot.systemProperties().containsKey(MOONRISE_WORKER_THREADS)) {
            advice.add(new Advice("-D" + MOONRISE_WORKER_THREADS, "-D" + MOONRISE_WORKER_THREADS + "=" + Math.max(1, cores / 2), share));
        }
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
