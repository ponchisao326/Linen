package com.victorgponce.linen.chunkload;

import com.victorgponce.linen.common.feature.Feature;
import com.victorgponce.linen.common.feature.FeatureCatalog;

import java.util.List;

public final class ChunkloadFeatures implements FeatureCatalog {

    public static final Feature STRICT_HAS_CHUNK = Feature.behavior("chunkload.strict-has-chunk", "Paper patch 0559 Use getChunkIfLoadedImmediately in places");
    public static final Feature DYNAMIC_LISTENER_NO_SYNC_LOAD = Feature.behavior("chunkload.dynamic-listener-no-sync-load", "Paper patch 0717 Do not sync load chunk for dynamic game event listener registration");

    @Override
    public List<Feature> features() {
        return List.of(STRICT_HAS_CHUNK, DYNAMIC_LISTENER_NO_SYNC_LOAD);
    }
}
