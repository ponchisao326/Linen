package com.victorgponce.linen.common.advisor;

import com.victorgponce.linen.common.Linen;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.dedicated.DedicatedServer;

import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class StartupAdvisorHook {

    private static final List<String> WATCHED_PROPERTIES = List.of("jdk.nio.maxCachedBufferSize", "max.bg.threads", "io.netty.eventLoopThreads");

    private StartupAdvisorHook() {
    }

    public static void report(MinecraftServer server) {
        List<Advice> advice = StartupAdvisor.advise(snapshot(server));
        for (Advice entry : advice) {
            Linen.LOGGER.info("Linen advisor recommends {}. {}", entry.recommendation(), entry.reason());
        }
    }

    private static StartupSnapshot snapshot(MinecraftServer server) {
        Map<String, String> properties = new HashMap<>();
        for (String name : WATCHED_PROPERTIES) {
            String value = System.getProperty(name);
            if (value != null) {
                properties.put(name, value);
            }
        }
        List<String> collectors = ManagementFactory.getGarbageCollectorMXBeans().stream().map(GarbageCollectorMXBean::getName).toList();
        boolean syncChunkWrites = server instanceof DedicatedServer dedicated && dedicated.getProperties().syncChunkWrites;
        return new StartupSnapshot(properties, Runtime.getRuntime().availableProcessors(), collectors, syncChunkWrites);
    }
}
