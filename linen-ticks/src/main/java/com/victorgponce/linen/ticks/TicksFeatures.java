package com.victorgponce.linen.ticks;

import com.victorgponce.linen.common.feature.Feature;
import com.victorgponce.linen.common.feature.FeatureCatalog;

import java.util.List;

public final class TicksFeatures implements FeatureCatalog {

    public static final Feature PROFILE_LOOKUP_EXECUTOR = Feature.parity("ticks.profile-lookup-executor", "Paper patch 0135 Do not submit profile lookups to worldgen threads");
    public static final Feature BATCHED_BLOCK_ENTITY_REMOVAL = Feature.parity("ticks.batched-block-entity-removal", "Paper patch 0158 Fix MC-117075 Block entity unload lag spike");

    @Override
    public List<Feature> features() {
        return List.of(PROFILE_LOOKUP_EXECUTOR, BATCHED_BLOCK_ENTITY_REMOVAL);
    }
}
