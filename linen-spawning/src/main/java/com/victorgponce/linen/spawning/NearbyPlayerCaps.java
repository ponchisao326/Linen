package com.victorgponce.linen.spawning;

import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;

public final class NearbyPlayerCaps {

    private static final int SEARCH_RADIUS_CHUNKS = SpawnRange.VANILLA_RANGE_CHUNKS;
    private static final double CLOSE_ENOUGH_SQUARED = SpawnRange.rangeSquared(SEARCH_RADIUS_CHUNKS);
    private static final int CHUNK_SHIFT = 4;
    private static final long COORDINATE_MASK = 0xFFFFFFFFL;
    private static final int Z_SHIFT = 32;

    private final double[] x;
    private final double[] z;
    private final int categories;
    private final int[] counts;
    private final boolean[] counted;
    private final ChunkSquareIndex index;
    private final Long2ObjectOpenHashMap<int[]> nearChunk = new Long2ObjectOpenHashMap<>();
    private final IntArrayList candidates = new IntArrayList();

    public NearbyPlayerCaps(double[] x, double[] z, boolean[] spectator, int count, int categories) {
        this.x = new double[count];
        this.z = new double[count];
        int[] chunkX = new int[count];
        int[] chunkZ = new int[count];
        int players = 0;
        for (int i = 0; i < count; i++) {
            if (spectator[i]) {
                continue;
            }
            this.x[players] = x[i];
            this.z[players] = z[i];
            chunkX[players] = blockToChunk(x[i]);
            chunkZ[players] = blockToChunk(z[i]);
            players++;
        }
        this.categories = categories;
        this.counts = new int[players * categories];
        this.counted = new boolean[players];
        this.index = new ChunkSquareIndex(chunkX, chunkZ, players, SEARCH_RADIUS_CHUNKS);
    }

    public void addMob(int chunkX, int chunkZ, int category) {
        for (int player : this.near(chunkX, chunkZ)) {
            this.counted[player] = true;
            this.counts[player * this.categories + category]++;
        }
    }

    public boolean canSpawn(int chunkX, int chunkZ, int category, int limit) {
        for (int player : this.near(chunkX, chunkZ)) {
            if (!this.counted[player] || this.counts[player * this.categories + category] < limit) {
                return true;
            }
        }
        return false;
    }

    private int[] near(int chunkX, int chunkZ) {
        long key = (chunkX & COORDINATE_MASK) | ((chunkZ & COORDINATE_MASK) << Z_SHIFT);
        int[] near = this.nearChunk.get(key);
        if (near == null) {
            near = this.collect(chunkX, chunkZ);
            this.nearChunk.put(key, near);
        }
        return near;
    }

    private int[] collect(int chunkX, int chunkZ) {
        this.index.collect(chunkX, chunkZ, this.candidates);
        IntArrayList close = new IntArrayList(this.candidates.size());
        for (int i = 0, size = this.candidates.size(); i < size; i++) {
            int player = this.candidates.getInt(i);
            if (SpawnRange.distanceSquared(chunkX, chunkZ, this.x[player], this.z[player]) < CLOSE_ENOUGH_SQUARED) {
                close.add(player);
            }
        }
        return close.toIntArray();
    }

    private static int blockToChunk(double coordinate) {
        return (int) Math.floor(coordinate) >> CHUNK_SHIFT;
    }
}
