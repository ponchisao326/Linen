package com.victorgponce.linen.ticks;

import com.victorgponce.linen.common.feature.Feature;
import com.victorgponce.linen.common.feature.FeatureCatalog;

import java.util.List;

public final class TicksFeatures implements FeatureCatalog {

    public static final Feature PROFILE_LOOKUP_EXECUTOR = Feature.parity("ticks.profile-lookup-executor", "Paper patch 0135 Do not submit profile lookups to worldgen threads");
    public static final Feature BATCHED_BLOCK_ENTITY_REMOVAL = Feature.parity("ticks.batched-block-entity-removal", "Paper patch 0158 Fix MC-117075 Block entity unload lag spike");
    public static final Feature FARMLAND_WATER_LOOKUP = Feature.parity("ticks.farmland-water-lookup", "Paper patch 0608 Optimise BlockSoil nearby water lookup");
    public static final Feature REDSTONE_TORCH_RING_LIST = Feature.parity("ticks.redstone-torch-ring-list", "Paper patch 0099 Faster redstone torch rapid clock removal");
    public static final Feature HOPPER_TRANSFER_PREDICTION = Feature.parity("ticks.hopper-transfer-prediction", "Paper patch 0999 Optimize Hoppers", "lithium");

    @Override
    public List<Feature> features() {
        return List.of(PROFILE_LOOKUP_EXECUTOR, BATCHED_BLOCK_ENTITY_REMOVAL, FARMLAND_WATER_LOOKUP, REDSTONE_TORCH_RING_LIST, HOPPER_TRANSFER_PREDICTION);
    }
}
