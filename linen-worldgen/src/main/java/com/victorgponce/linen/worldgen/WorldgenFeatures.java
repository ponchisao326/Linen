package com.victorgponce.linen.worldgen;

import com.victorgponce.linen.common.feature.Feature;
import com.victorgponce.linen.common.feature.FeatureCatalog;

import java.util.List;

public final class WorldgenFeatures implements FeatureCatalog {

    public static final Feature END_ISLAND_NOISE_CACHE = Feature.parity("worldgen.end-island-noise-cache", "Paper patch 0436 Significantly improve performance of the end generation");

    @Override
    public List<Feature> features() {
        return List.of(END_ISLAND_NOISE_CACHE);
    }
}
