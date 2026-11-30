package com.victorgponce.linen.chunkload;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ChunkLookupRouteTest {

    @Test
    void vanillaServerThreadsAskTheChunkSource() {
        assertEquals(ChunkLookupRoute.CHUNK_SOURCE, ChunkLookupRoute.choose(true, false, true));
    }

    @Test
    void vanillaWorkerThreadsReadTheVisibleHolderBecauseGetChunkNowAnswersNull() {
        assertEquals(ChunkLookupRoute.VISIBLE_HOLDER, ChunkLookupRoute.choose(true, false, false));
    }

    @Test
    void moonriseAnswersGetChunkNowOnEveryThread() {
        assertEquals(ChunkLookupRoute.CHUNK_SOURCE, ChunkLookupRoute.choose(true, true, false));
        assertEquals(ChunkLookupRoute.CHUNK_SOURCE, ChunkLookupRoute.choose(true, true, true));
    }

    @Test
    void otherChunkSourcesAlwaysAnswerThemselves() {
        assertEquals(ChunkLookupRoute.CHUNK_SOURCE, ChunkLookupRoute.choose(false, false, false));
    }
}
