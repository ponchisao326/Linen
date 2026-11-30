package com.victorgponce.linen.common.advisor;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StartupAdvisorTest {

    private static final List<String> G1 = List.of("G1 Young Generation", "G1 Old Generation");

    @Test
    void recommendsEveryMissingSetting() {
        StartupSnapshot snapshot = new StartupSnapshot(Map.of(), Set.of(), 16, 1, List.of("Serial"), true, false);

        List<String> settings = StartupAdvisor.advise(snapshot).stream().map(Advice::setting).toList();

        assertEquals(List.of("-Djdk.nio.maxCachedBufferSize", "-Dmax.bg.threads", "-Dio.netty.eventLoopThreads", "garbage collector", "sync-chunk-writes"), settings);
    }

    @Test
    void staysQuietWhenTheServerIsAlreadyTuned() {
        Map<String, String> properties = Map.of("jdk.nio.maxCachedBufferSize", "262144", "max.bg.threads", "5", "io.netty.eventLoopThreads", "4");
        StartupSnapshot snapshot = new StartupSnapshot(properties, Set.of(), 16, 1, G1, false, true);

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

    @Test
    void splitsTheCoresBetweenServersSharingTheHost() {
        StartupSnapshot snapshot = new StartupSnapshot(Map.of(), Set.of(), 16, 4, G1, false, true);

        Map<String, String> recommended = StartupAdvisor.advise(snapshot).stream().collect(Collectors.toMap(Advice::setting, Advice::recommendation, (first, second) -> first));

        assertEquals("-Dmax.bg.threads=1", recommended.get("-Dmax.bg.threads"));
        assertEquals("-Dio.netty.eventLoopThreads=2", recommended.get("-Dio.netty.eventLoopThreads"));
        assertEquals("-XX:ParallelGCThreads=4", recommended.get("-XX:ParallelGCThreads"));
        assertEquals("-XX:ConcGCThreads=1", recommended.get("-XX:ConcGCThreads"));
        assertEquals("-DMoonrise.WorkerThreadCount=2", recommended.get("-DMoonrise.WorkerThreadCount"));
    }

    @Test
    void sharedHostAdviceStopsOnceTheFlagsAreSet() {
        Map<String, String> properties = Map.of("jdk.nio.maxCachedBufferSize", "262144", "max.bg.threads", "1", "io.netty.eventLoopThreads", "2", "Moonrise.WorkerThreadCount", "2");
        StartupSnapshot snapshot = new StartupSnapshot(properties, Set.of("-XX:ParallelGCThreads", "-XX:ConcGCThreads"), 16, 4, G1, false, true);

        assertTrue(StartupAdvisor.advise(snapshot).isEmpty());
    }

    @Test
    void aSingleServerGetsNoSharedHostAdviceAndNettyStaysAtFour() {
        StartupSnapshot single = new StartupSnapshot(Map.of(), Set.of(), 16, 1, G1, false, true);
        StartupSnapshot crowded = new StartupSnapshot(Map.of(), Set.of(), 4, 8, G1, false, false);

        Set<String> settings = StartupAdvisor.advise(single).stream().map(Advice::setting).collect(Collectors.toSet());

        assertTrue(settings.stream().noneMatch(setting -> setting.startsWith("-XX:") || setting.contains("Moonrise")));
        assertEquals(4, StartupAdvisor.recommendedNettyThreads(single));
        assertEquals(2, StartupAdvisor.recommendedNettyThreads(crowded));
        assertEquals(1, crowded.coresPerServer());
        assertEquals(1, StartupAdvisor.recommendedWorkerThreads(crowded.coresPerServer()));
    }
}
