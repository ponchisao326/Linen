package com.victorgponce.linen.spawning;

import it.unimi.dsi.fastutil.ints.IntArrayList;

// Paper patch 0991 Optional per player mob spawns in ChunkMap
public final class MobCapLedger {

    private final ChunkSquareIndex players;
    private final int categories;
    private final int[] counts;
    private final IntArrayList near = new IntArrayList();
    private boolean nearCached;
    private int nearX;
    private int nearZ;

    public MobCapLedger(ChunkSquareIndex players, int playerCount, int categories) {
        this.players = players;
        this.categories = categories;
        this.counts = new int[playerCount * categories];
    }

    public void addMob(int chunkX, int chunkZ, int category) {
        IntArrayList inRange = this.near(chunkX, chunkZ);
        for (int i = 0, size = inRange.size(); i < size; i++) {
            this.counts[inRange.getInt(i) * this.categories + category]++;
        }
    }

    public int room(int chunkX, int chunkZ, int category, int limit) {
        IntArrayList inRange = this.near(chunkX, chunkZ);
        if (inRange.isEmpty()) {
            return 0;
        }
        int room = Integer.MAX_VALUE;
        for (int i = 0, size = inRange.size(); i < size; i++) {
            room = Math.min(room, limit - this.counts[inRange.getInt(i) * this.categories + category]);
        }
        return room;
    }

    public int count(int player, int category) {
        return this.counts[player * this.categories + category];
    }

    private IntArrayList near(int chunkX, int chunkZ) {
        if (!this.nearCached || this.nearX != chunkX || this.nearZ != chunkZ) {
            this.players.collect(chunkX, chunkZ, this.near);
            this.nearCached = true;
            this.nearX = chunkX;
            this.nearZ = chunkZ;
        }
        return this.near;
    }
}
