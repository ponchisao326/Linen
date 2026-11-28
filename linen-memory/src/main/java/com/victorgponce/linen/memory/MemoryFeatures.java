package com.victorgponce.linen.memory;

import com.victorgponce.linen.common.feature.Feature;
import com.victorgponce.linen.common.feature.FeatureCatalog;

import java.util.List;

public final class MemoryFeatures implements FeatureCatalog {

    public static final Feature RELEASE_CRASH_RESERVE = Feature.parity("memory.release-crash-reserve", "Paper patch 0940 Disable memory reserve allocating");

    @Override
    public List<Feature> features() {
        return List.of(RELEASE_CRASH_RESERVE);
    }
}
