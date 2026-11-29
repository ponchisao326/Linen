package com.victorgponce.linen.common.advisor;

import java.util.List;
import java.util.Map;

public record StartupSnapshot(Map<String, String> systemProperties, int availableProcessors, List<String> garbageCollectors, boolean syncChunkWrites) {

    public StartupSnapshot {
        systemProperties = Map.copyOf(systemProperties);
        garbageCollectors = List.copyOf(garbageCollectors);
    }
}
