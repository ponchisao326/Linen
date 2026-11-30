package com.victorgponce.linen.spawning;

import com.victorgponce.linen.common.feature.Feature;
import com.victorgponce.linen.common.feature.FeatureCatalog;
import com.victorgponce.linen.common.feature.Setting;

import java.util.List;

public final class SpawningFeatures implements FeatureCatalog {

    public static final Setting<Integer> OVERWORLD_VIEW_DISTANCE = distance("overworld-view-distance");
    public static final Setting<Integer> OVERWORLD_SIMULATION_DISTANCE = distance("overworld-simulation-distance");
    public static final Setting<Integer> NETHER_VIEW_DISTANCE = distance("nether-view-distance");
    public static final Setting<Integer> NETHER_SIMULATION_DISTANCE = distance("nether-simulation-distance");
    public static final Setting<Integer> END_VIEW_DISTANCE = distance("end-view-distance");
    public static final Setting<Integer> END_SIMULATION_DISTANCE = distance("end-simulation-distance");
    public static final Setting<Integer> MOB_SPAWN_RANGE_CHUNKS = Setting.integer("chunks", SpawnRange.VANILLA_RANGE_CHUNKS, 1, SpawnRange.VANILLA_RANGE_CHUNKS);

    public static final Feature PER_DIMENSION_DISTANCES = Feature.behavior("spawning.per-dimension-distances", "Spigot patch 0007 View Distance")
            .withSettings(OVERWORLD_VIEW_DISTANCE, OVERWORLD_SIMULATION_DISTANCE, NETHER_VIEW_DISTANCE, NETHER_SIMULATION_DISTANCE, END_VIEW_DISTANCE, END_SIMULATION_DISTANCE);
    public static final Feature MOB_SPAWN_RANGE = Feature.behavior("spawning.mob-spawn-range", "Spigot patch 0009 Fix Mob Spawning Relative to View Distance").withSettings(MOB_SPAWN_RANGE_CHUNKS);
    public static final Feature PER_PLAYER_MOB_CAPS = Feature.behavior("spawning.per-player-mob-caps", "Paper patch 0991 Optional per player mob spawns");
    public static final Feature ASYNC_MOB_SPAWNING = Feature.behavior("spawning.async-mob-spawning", "Pufferfish patch Optimize mob spawning from Leaf patch 0007", "c2me");

    @Override
    public List<Feature> features() {
        return List.of(PER_DIMENSION_DISTANCES, MOB_SPAWN_RANGE, PER_PLAYER_MOB_CAPS, ASYNC_MOB_SPAWNING);
    }

    private static Setting<Integer> distance(String key) {
        return Setting.integer(key, DistanceRule.USE_SERVER_PROPERTIES, DistanceRule.USE_SERVER_PROPERTIES, DistanceRule.MAX_DISTANCE);
    }
}
