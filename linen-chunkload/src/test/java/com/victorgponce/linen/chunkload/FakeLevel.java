package com.victorgponce.linen.chunkload;

import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

final class FakeLevel implements LevelHeightAccessor {

    static final ChunkProbe<FakeLevel> PROBE = FakeLevel::isLoaded;

    private static final int MIN_Y = -64;
    private static final int HEIGHT = 384;

    private final Set<Long> loaded = new HashSet<>();
    private final List<ChunkPos> probed = new ArrayList<>();

    FakeLevel load(int chunkX, int chunkZ) {
        this.loaded.add(ChunkPos.asLong(chunkX, chunkZ));
        return this;
    }

    FakeLevel unload(int chunkX, int chunkZ) {
        this.loaded.remove(ChunkPos.asLong(chunkX, chunkZ));
        return this;
    }

    List<ChunkPos> probed() {
        return this.probed;
    }

    boolean isLoaded(int chunkX, int chunkZ) {
        this.probed.add(new ChunkPos(chunkX, chunkZ));
        return this.loaded.contains(ChunkPos.asLong(chunkX, chunkZ));
    }

    @Override
    public int getHeight() {
        return HEIGHT;
    }

    @Override
    public int getMinBuildHeight() {
        return MIN_Y;
    }
}
