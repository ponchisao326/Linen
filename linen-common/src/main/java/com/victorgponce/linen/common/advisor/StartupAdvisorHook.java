package com.victorgponce.linen.common.advisor;

import com.victorgponce.linen.common.CommonFeatures;
import com.victorgponce.linen.common.Linen;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.dedicated.DedicatedServer;

import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public final class StartupAdvisorHook {

    private static final List<String> WATCHED_PROPERTIES = List.of("jdk.nio.maxCachedBufferSize", "max.bg.threads", "io.netty.eventLoopThreads", "Moonrise.WorkerThreadCount");
    private static final String JVM_OPTION_PREFIX = "-XX:";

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
        Set<String> jvmOptions = ManagementFactory.getRuntimeMXBean().getInputArguments().stream()
                .filter(argument -> argument.startsWith(JVM_OPTION_PREFIX))
                .map(argument -> argument.split("=", 2)[0])
                .collect(Collectors.toSet());
        boolean moonrise = FabricLoader.getInstance().isModLoaded("moonrise");
        return new StartupSnapshot(properties, jvmOptions, Runtime.getRuntime().availableProcessors(), CommonFeatures.SERVERS_PER_HOST.get(), collectors, syncChunkWrites, moonrise);
    }
}
