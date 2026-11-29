package com.victorgponce.linen.moonrise;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.minecraft.server.level.FullChunkStatus;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunk;

public final class ChunkLevelEvents {

    private ChunkLevelEvents() {
    }

    public static void fire(ServerLevel level, ChunkAccess chunk, FullChunkStatus previous, FullChunkStatus current) {
        if (previous != current && chunk instanceof LevelChunk levelChunk) {
            ServerChunkEvents.CHUNK_LEVEL_TYPE_CHANGE.invoker().onChunkLevelTypeChange(level, levelChunk, previous, current);
        }
    }
}
