package com.victorgponce.linen.moonrise;

import com.victorgponce.linen.common.Linen;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;

import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.LongAdder;

public final class ChunkLevelEventCounter {

    private static final Map<String, LongAdder> TRANSITIONS = new ConcurrentHashMap<>();

    private ChunkLevelEventCounter() {
    }

    public static void register() {
        ServerChunkEvents.CHUNK_LEVEL_TYPE_CHANGE.register((level, chunk, previous, current) ->
                TRANSITIONS.computeIfAbsent(previous + " to " + current, key -> new LongAdder()).increment());
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> report());
    }

    private static void report() {
        Map<String, Long> snapshot = new TreeMap<>();
        TRANSITIONS.forEach((transition, count) -> snapshot.put(transition, count.sum()));
        Linen.LOGGER.info("Linen debug chunk level type changes {}", snapshot);
    }
}
