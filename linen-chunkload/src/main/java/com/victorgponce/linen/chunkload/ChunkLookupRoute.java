package com.victorgponce.linen.chunkload;

public enum ChunkLookupRoute {
    CHUNK_SOURCE,
    VISIBLE_HOLDER;

    public static ChunkLookupRoute choose(boolean serverChunkCache, boolean chunkNowOnAnyThread, boolean ownerThread) {
        if (!serverChunkCache || chunkNowOnAnyThread || ownerThread) {
            return CHUNK_SOURCE;
        }
        return VISIBLE_HOLDER;
    }
}
