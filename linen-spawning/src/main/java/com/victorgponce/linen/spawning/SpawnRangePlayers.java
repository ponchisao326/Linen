package com.victorgponce.linen.spawning;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;

import java.util.List;

// Spigot patch 0009 Fix Mob Spawning Relative to View Distance in ServerChunkCache
public final class SpawnRangePlayers {

    private boolean prepared;
    private int preparedTick;
    private SpawnRange range;

    public boolean allowsSpawning(ServerLevel level, ChunkPos chunk) {
        int tick = level.getServer().getTickCount();
        if (!this.prepared || this.preparedTick != tick) {
            this.range = prepare(level);
            this.preparedTick = tick;
            this.prepared = true;
        }
        return this.range == null || this.range.anyPlayerWithin(chunk.x, chunk.z);
    }

    private static SpawnRange prepare(ServerLevel level) {
        int rangeChunks = SpawnRange.effectiveRange(SpawningFeatures.MOB_SPAWN_RANGE_CHUNKS.get(), DimensionDistances.viewDistance(level));
        if (!SpawnRange.reduces(rangeChunks)) {
            return null;
        }
        List<ServerPlayer> players = level.players();
        int[] chunkX = new int[players.size()];
        int[] chunkZ = new int[players.size()];
        double[] x = new double[players.size()];
        double[] z = new double[players.size()];
        int count = 0;
        for (ServerPlayer player : players) {
            if (player.isSpectator()) {
                continue;
            }
            ChunkPos pos = player.chunkPosition();
            chunkX[count] = pos.x;
            chunkZ[count] = pos.z;
            x[count] = player.getX();
            z[count] = player.getZ();
            count++;
        }
        return new SpawnRange(chunkX, chunkZ, x, z, count, rangeChunks);
    }
}
