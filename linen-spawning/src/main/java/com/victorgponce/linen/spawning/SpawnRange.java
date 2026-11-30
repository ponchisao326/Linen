package com.victorgponce.linen.spawning;

import it.unimi.dsi.fastutil.ints.IntArrayList;

// Spigot patch 0009 Fix Mob Spawning Relative to View Distance in ChunkMap
public final class SpawnRange {

    public static final int VANILLA_RANGE_CHUNKS = 8;
    private static final int CHUNK_SHIFT = 4;
    private static final double CHUNK_CENTER = 8.0;

    private final double[] x;
    private final double[] z;
    private final double rangeSquared;
    private final ChunkSquareIndex index;
    private final IntArrayList near = new IntArrayList();

    public SpawnRange(int[] chunkX, int[] chunkZ, double[] x, double[] z, int count, int rangeChunks) {
        this.x = x;
        this.z = z;
        this.rangeSquared = rangeSquared(rangeChunks);
        this.index = new ChunkSquareIndex(chunkX, chunkZ, count, rangeChunks);
    }

    public static int effectiveRange(int configured, int viewDistance) {
        return Math.min(Math.min(configured, viewDistance), VANILLA_RANGE_CHUNKS);
    }

    public static boolean reduces(int rangeChunks) {
        return rangeChunks < VANILLA_RANGE_CHUNKS;
    }

    public static double rangeSquared(int rangeChunks) {
        double blocks = rangeChunks << CHUNK_SHIFT;
        return blocks * blocks;
    }

    public static double distanceSquared(int chunkX, int chunkZ, double x, double z) {
        double dx = (chunkX << CHUNK_SHIFT) + CHUNK_CENTER - x;
        double dz = (chunkZ << CHUNK_SHIFT) + CHUNK_CENTER - z;
        return dx * dx + dz * dz;
    }

    public boolean anyPlayerWithin(int chunkX, int chunkZ) {
        this.index.collect(chunkX, chunkZ, this.near);
        for (int i = 0, size = this.near.size(); i < size; i++) {
            int player = this.near.getInt(i);
            if (distanceSquared(chunkX, chunkZ, this.x[player], this.z[player]) < this.rangeSquared) {
                return true;
            }
        }
        return false;
    }
}
