package com.victorgponce.linen.io;

import com.victorgponce.linen.common.feature.Feature;
import com.victorgponce.linen.common.feature.FeatureCatalog;

import java.util.List;

public final class IoFeatures implements FeatureCatalog {

    public static final Feature COMPACT_ADVANCEMENTS = Feature.parity("io.compact-advancements", "Paper patch 1057 Disable pretty printing for advancement saving");
    public static final Feature ASYNC_USERCACHE_SAVE = Feature.parity("io.async-usercache-save", "Paper patch 0097 Async GameProfileCache saving");

    @Override
    public List<Feature> features() {
        return List.of(COMPACT_ADVANCEMENTS, ASYNC_USERCACHE_SAVE);
    }
}
