package com.victorgponce.linen.chunkload;

@FunctionalInterface
public interface ChunkProbe<L> {

    boolean isLoaded(L level, int chunkX, int chunkZ);
}
