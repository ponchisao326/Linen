package com.victorgponce.linen.spawning;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.chunk.ChunkAccess;

// Paper patch 0991 Optional per player mob spawns in NaturalSpawner
public record SpawnBudget(NaturalSpawner.AfterSpawnCallback callback, int room) implements NaturalSpawner.AfterSpawnCallback {

    public static int limitCluster(int clusterSize, NaturalSpawner.AfterSpawnCallback callback) {
        return callback instanceof SpawnBudget budget ? Math.min(clusterSize, budget.room()) : clusterSize;
    }

    @Override
    public void run(Mob mob, ChunkAccess chunk) {
        this.callback.run(mob, chunk);
    }
}
