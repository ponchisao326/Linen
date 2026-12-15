package com.victorgponce.linen.entities;

import com.victorgponce.linen.common.feature.Feature;
import com.victorgponce.linen.common.feature.FeatureCatalog;

import java.util.List;

public final class EntitiesFeatures implements FeatureCatalog {

    public static final Feature VILLAGER_BED_DISTANCE = Feature.parity("entities.villager-bed-distance", "Paper patch 0298 Prevent sync chunk loads when villagers try to find beds");

    public static final Feature PASSENGER_SHORTCUTS = Feature.parity("entities.passenger-shortcuts", "Paper patch 0575 Optimize indirect passenger iteration", "moonrise");
    public static final Feature INDEXED_PLAYER_LOOKUP = Feature.parity("entities.indexed-player-lookup", "Paper patch 0304 Optimise EntityGetter getPlayerByUUID");
    public static final Feature WANTED_ITEM_SENSOR = Feature.parity("entities.wanted-item-sensor", "Paper patch 1003 Remove streams from hot code");
    public static final Feature DIRECT_LINE_OF_SIGHT = Feature.parity("entities.direct-line-of-sight", "Paper patch 0986 Strip raytracing for EntityLiving hasLineOfSight", "moonrise");
    public static final Feature NEAREST_ENTITY_DISTANCE_FIRST = Feature.parity("entities.nearest-entity-distance-first", "Paper unapplied patch 1036 Optimise nearby player retrieval");
    public static final Feature EXPLOSION_EXPOSURE_ONCE = Feature.parity("entities.explosion-exposure-once", "Paper patch 0981 Moonrise optimisation patches", "moonrise");
    public static final Feature EXPLOSION_EXPOSURE_CACHE = Feature.behavior("entities.explosion-exposure-cache", "Paper patch 0043 Optimize explosions", "moonrise");
    public static final Feature STREAMLESS_GATE_BEHAVIOR = Feature.parity("entities.streamless-gate-behavior", "Paper patch 1003 Remove streams from hot code", "lithium");
    public static final Feature NEARBY_PLAYER_INDEX = Feature.parity("entities.nearby-player-index", "Paper unapplied patch 1036 Optimise nearby player retrieval");
    public static final Feature POI_SEARCH = Feature.parity("entities.poi-search", "Paper patch 1011 Optimise general POI access", "moonrise", "lithium");
    public static final Feature POI_SEARCH_SKIP_UNREAD_COLUMNS = Feature.behavior("entities.poi-search-skip-unread-columns", "Paper patch 1011 Optimise general POI access", "moonrise", "lithium");
    public static final Feature POI_SEARCH_PORTAL_NO_FULL_LOAD = Feature.behavior("entities.poi-search-portal-no-full-load", "Paper patch 1011 Optimise general POI access", "moonrise", "lithium");
    public static final Feature ACTIVATION_RANGE = Feature.behavior("entities.activation-range", "Spigot patch 0011 Entity Activation Range", "servercore").withSettings(ActivationRangeSettings.all());
    public static final Feature ASYNC_PATHFINDING = Feature.behavior("entities.async-pathfinding", "Leaf patch 0040 Petal Async Pathfinding").withSettings(AsyncPathfindingSettings.all());
    public static final Feature GOAL_FLAG_MASK = Feature.parity("entities.goal-flag-mask", "Paper patch 0998 Optimize GoalSelector Goal Flag Set operations");
    public static final Feature STREAMLESS_GOSSIPS = Feature.parity("entities.streamless-gossips", "Paper patch 1003 Remove streams from hot code");
    public static final Feature RESTING_MINECART_COLLISIONS = Feature.behavior("entities.resting-minecart-collisions", "Linen resting minecart collisions", "lithium");

    @Override
    public List<Feature> features() {
        return List.of(VILLAGER_BED_DISTANCE, PASSENGER_SHORTCUTS, INDEXED_PLAYER_LOOKUP, STREAMLESS_GATE_BEHAVIOR, WANTED_ITEM_SENSOR, DIRECT_LINE_OF_SIGHT, NEAREST_ENTITY_DISTANCE_FIRST, EXPLOSION_EXPOSURE_ONCE, EXPLOSION_EXPOSURE_CACHE, NEARBY_PLAYER_INDEX, POI_SEARCH, POI_SEARCH_SKIP_UNREAD_COLUMNS, POI_SEARCH_PORTAL_NO_FULL_LOAD, ACTIVATION_RANGE, ASYNC_PATHFINDING, GOAL_FLAG_MASK, STREAMLESS_GOSSIPS, RESTING_MINECART_COLLISIONS);
    }
}
