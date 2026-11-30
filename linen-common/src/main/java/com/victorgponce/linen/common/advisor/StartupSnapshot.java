package com.victorgponce.linen.common.advisor;

import java.util.List;
import java.util.Map;
import java.util.Set;

public record StartupSnapshot(Map<String, String> systemProperties, Set<String> jvmOptions, int availableProcessors, int serversPerHost, List<String> garbageCollectors, boolean syncChunkWrites, boolean moonriseLoaded, String asyncLogConfig) {

    public StartupSnapshot {
        systemProperties = Map.copyOf(systemProperties);
        jvmOptions = Set.copyOf(jvmOptions);
        garbageCollectors = List.copyOf(garbageCollectors);
        serversPerHost = Math.max(1, serversPerHost);
    }

    public int coresPerServer() {
        return Math.max(1, this.availableProcessors / this.serversPerHost);
    }

    public boolean sharedHost() {
        return this.serversPerHost > 1;
    }
}
