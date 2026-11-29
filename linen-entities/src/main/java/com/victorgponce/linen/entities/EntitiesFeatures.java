package com.victorgponce.linen.entities;

import com.victorgponce.linen.common.feature.Feature;
import com.victorgponce.linen.common.feature.FeatureCatalog;

import java.util.List;

public final class EntitiesFeatures implements FeatureCatalog {

    public static final Feature VILLAGER_BED_DISTANCE = Feature.parity("entities.villager-bed-distance", "Paper patch 0298 Prevent sync chunk loads when villagers try to find beds");

    public static final Feature PASSENGER_SHORTCUTS = Feature.parity("entities.passenger-shortcuts", "Paper patch 0575 Optimize indirect passenger iteration", "moonrise");
    public static final Feature INDEXED_PLAYER_LOOKUP = Feature.parity("entities.indexed-player-lookup", "Paper patch 0304 Optimise EntityGetter getPlayerByUUID");
    public static final Feature WANTED_ITEM_SENSOR = Feature.parity("entities.wanted-item-sensor", "Paper patch 1003 Remove streams from hot code");
    public static final Feature STREAMLESS_GATE_BEHAVIOR = Feature.parity("entities.streamless-gate-behavior", "Paper patch 1003 Remove streams from hot code", "lithium");

    @Override
    public List<Feature> features() {
        return List.of(VILLAGER_BED_DISTANCE, PASSENGER_SHORTCUTS, INDEXED_PLAYER_LOOKUP, STREAMLESS_GATE_BEHAVIOR, WANTED_ITEM_SENSOR);
    }
}
