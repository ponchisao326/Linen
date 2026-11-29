package com.victorgponce.linen.entities;

import com.victorgponce.linen.common.feature.Feature;
import com.victorgponce.linen.common.feature.FeatureCatalog;

import java.util.List;

public final class EntitiesFeatures implements FeatureCatalog {

    public static final Feature VILLAGER_BED_DISTANCE = Feature.parity("entities.villager-bed-distance", "Paper patch 0298 Prevent sync chunk loads when villagers try to find beds");

    @Override
    public List<Feature> features() {
        return List.of(VILLAGER_BED_DISTANCE);
    }
}
