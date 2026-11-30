package com.victorgponce.linen.chunkload;

import com.victorgponce.linen.common.feature.Feature;
import com.victorgponce.linen.common.feature.FeatureCatalog;

import java.util.List;

public final class ChunkloadFeatures implements FeatureCatalog {

    public static final Feature STRICT_HAS_CHUNK = Feature.behavior("chunkload.strict-has-chunk", "Paper patch 0559 Use getChunkIfLoadedImmediately in places");

    @Override
    public List<Feature> features() {
        return List.of(STRICT_HAS_CHUNK);
    }
}
