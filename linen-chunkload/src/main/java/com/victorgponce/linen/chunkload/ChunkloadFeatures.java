package com.victorgponce.linen.chunkload;

import com.victorgponce.linen.common.feature.Feature;
import com.victorgponce.linen.common.feature.FeatureCatalog;

import java.util.List;

public final class ChunkloadFeatures implements FeatureCatalog {

    public static final Feature STRICT_HAS_CHUNK = Feature.behavior("chunkload.strict-has-chunk", "Paper patch 0559 Use getChunkIfLoadedImmediately in places");
    public static final Feature DYNAMIC_LISTENER_NO_SYNC_LOAD = Feature.behavior("chunkload.dynamic-listener-no-sync-load", "Paper patch 0717 Do not sync load chunk for dynamic game event listener registration");
    public static final Feature REMOVE_BLOCK_GOAL_NO_LOAD = Feature.behavior("chunkload.remove-block-goal-no-load", "Paper patch 0245 Prevent various interactions from causing chunk loads");
    public static final Feature ENDERMAN_NO_LOAD = Feature.behavior("chunkload.enderman-no-load", "Paper patch 0245 Prevent various interactions from causing chunk loads");
    public static final Feature LODESTONE_ASSUME_LOADED = Feature.behavior("chunkload.lodestone-assume-loaded", "Paper patch 0245 Prevent various interactions from causing chunk loads");
    public static final Feature CLIP_MISS_UNLOADED = Feature.behavior("chunkload.clip-miss-unloaded", "Paper patch 0245 Prevent various interactions from causing chunk loads");
    public static final Feature SPAWN_REQUIRE_LOADED_IN_BORDER = Feature.behavior("chunkload.spawn-require-loaded-in-border", "Paper patch 0246 Prevent mob spawning from loading/generating chunks");
    public static final Feature FLUID_NO_LOAD = Feature.behavior("chunkload.fluid-no-load", "Paper patch 0250 Prevent chunk loading from Fluid Flowing");
    public static final Feature PREVENT_MOVING_INTO_UNLOADED_CHUNKS = Feature.behavior("chunkload.prevent-moving-into-unloaded-chunks", "Paper patch 0258 Add option to prevent players from moving into unloaded chunks");
    public static final Feature NO_DIG_UNLOADED = Feature.behavior("chunkload.no-dig-unloaded", "Paper patch 0265 Don't allow digging into unloaded chunks");
    public static final Feature DOUBLE_CHEST_NO_LOAD = Feature.behavior("chunkload.double-chest-no-load", "Paper patch 0303 Don't load Chunks from Hoppers and other things");
    public static final Feature BEE_HIVE_NO_LOAD = Feature.behavior("chunkload.bee-hive-no-load", "Paper patch 0330 Do not allow bees to load chunks for beehives");
    public static final Feature VEX_NO_LOAD = Feature.behavior("chunkload.vex-no-load", "Paper patch 0330 Do not allow bees to load chunks for beehives");
    public static final Feature SKIP_SPAWN_ADJUST_ON_LOGIN = Feature.parity("chunkload.skip-spawn-adjust-on-login", "Paper patch 0334 Don't move existing players to world spawn");
    public static final Feature MAPS_NO_LOAD = Feature.behavior("chunkload.maps-no-load", "Paper patch 0362 Maps shouldn't load chunks");
    public static final Feature DROP_GAME_EVENTS_FROM_UNLOADED = Feature.behavior("chunkload.drop-game-events-from-unloaded", "Paper patch 0807 Prevent GameEvents being fired from unloaded chunks");
    public static final Feature SUPPORTING_BLOCK_NO_LOAD = Feature.behavior("chunkload.supporting-block-no-load", "Paper patch 0831 Don't load chunks for supporting block checks");

    @Override
    public List<Feature> features() {
        return List.of(STRICT_HAS_CHUNK, DYNAMIC_LISTENER_NO_SYNC_LOAD, REMOVE_BLOCK_GOAL_NO_LOAD, ENDERMAN_NO_LOAD, LODESTONE_ASSUME_LOADED, CLIP_MISS_UNLOADED, SPAWN_REQUIRE_LOADED_IN_BORDER, FLUID_NO_LOAD, PREVENT_MOVING_INTO_UNLOADED_CHUNKS, NO_DIG_UNLOADED, DOUBLE_CHEST_NO_LOAD, BEE_HIVE_NO_LOAD, VEX_NO_LOAD, SKIP_SPAWN_ADJUST_ON_LOGIN, MAPS_NO_LOAD, DROP_GAME_EVENTS_FROM_UNLOADED, SUPPORTING_BLOCK_NO_LOAD);
    }
}
