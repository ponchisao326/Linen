package com.victorgponce.linen.common.advisor;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StartupAdvisorTest {

    @Test
    void recommendsEveryMissingSetting() {
        StartupSnapshot snapshot = new StartupSnapshot(Map.of(), 16, List.of("Serial"), true);

        List<String> settings = StartupAdvisor.advise(snapshot).stream().map(Advice::setting).toList();

        assertEquals(List.of("-Djdk.nio.maxCachedBufferSize", "-Dmax.bg.threads", "-Dio.netty.eventLoopThreads", "garbage collector", "sync-chunk-writes"), settings);
    }

    @Test
    void staysQuietWhenTheServerIsAlreadyTuned() {
        Map<String, String> properties = Map.of("jdk.nio.maxCachedBufferSize", "262144", "max.bg.threads", "5", "io.netty.eventLoopThreads", "4");
        StartupSnapshot snapshot = new StartupSnapshot(properties, 16, List.of("G1 Young Generation", "G1 Old Generation"), false);

        assertTrue(StartupAdvisor.advise(snapshot).isEmpty());
    }

    @Test
    void workerThreadsFollowThePaperFormula() {
        assertEquals(1, StartupAdvisor.recommendedWorkerThreads(4));
        assertEquals(2, StartupAdvisor.recommendedWorkerThreads(8));
        assertEquals(4, StartupAdvisor.recommendedWorkerThreads(12));
        assertEquals(6, StartupAdvisor.recommendedWorkerThreads(16));
        assertEquals(8, StartupAdvisor.recommendedWorkerThreads(64));
    }
}
