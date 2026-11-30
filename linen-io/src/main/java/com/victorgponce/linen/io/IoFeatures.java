package com.victorgponce.linen.io;

import com.victorgponce.linen.common.feature.Feature;
import com.victorgponce.linen.common.feature.FeatureCatalog;
import com.victorgponce.linen.common.feature.Setting;

import java.util.List;

public final class IoFeatures implements FeatureCatalog {

    public static final Feature COMPACT_ADVANCEMENTS = Feature.parity("io.compact-advancements", "Paper patch 1057 Disable pretty printing for advancement saving");
    public static final Feature INCREMENTAL_PLAYER_AUTOSAVE = Feature.behavior("io.incremental-player-autosave", "Paper patch 1030 Incremental chunk and player saving");
    public static final Feature INCREMENTAL_CHUNK_AUTOSAVE = Feature.behavior("io.incremental-chunk-autosave", "Paper patch 1030 Incremental chunk and player saving").requiring("moonrise");
    public static final Feature ASYNC_USERCACHE_SAVE = Feature.parity("io.async-usercache-save", "Paper patch 0097 Async GameProfileCache saving");

    public static final Setting<Integer> USERCACHE_ENTRIES = Setting.integer("entries", 1000, 1, Integer.MAX_VALUE);
    public static final Setting<Boolean> DISABLE_RECIPE_ADVANCEMENTS = Setting.flag("recipes", false);
    public static final Setting<Boolean> DISABLE_VANILLA_ADVANCEMENTS = Setting.flag("vanilla", false);
    public static final Setting<Boolean> DISABLE_ALL_ADVANCEMENTS = Setting.flag("all", false);

    public static final Feature DISABLE_STATS_SAVING = Feature.behavior("io.disable-stats-saving", "Spigot patch 0029 Allow statistics to be disabled or forced");
    public static final Feature USERCACHE_SIZE = Feature.behavior("io.usercache-size", "Spigot patch 0047 Configurable UserCache cap").withSettings(USERCACHE_ENTRIES);
    public static final Feature USERCACHE_SAVE_ON_STOP = Feature.behavior("io.usercache-save-on-stop", "Spigot patch 0049 Configurable save on stop only for UserCache");
    public static final Feature DISABLE_ADVANCEMENT_SAVING = Feature.behavior("io.disable-advancement-saving", "Spigot patch 0069 Configurable Advancement Disabling");
    public static final Feature DISABLE_ADVANCEMENTS = Feature.behavior("io.disable-advancements", "Spigot patch 0069 Configurable Advancement Disabling")
            .withSettings(DISABLE_RECIPE_ADVANCEMENTS, DISABLE_VANILLA_ADVANCEMENTS, DISABLE_ALL_ADVANCEMENTS);
    public static final Feature DISABLE_PLAYER_SAVING = Feature.behavior("io.disable-player-saving", "Spigot patch 0073 Allow Disabling Player Data Saving");
    public static final Feature ASYNC_SAVED_DATA = Feature.behavior("io.async-saved-data", "Paper patch 1028 Write SavedData IO async");

    public static final Setting<Integer> MAX_OPEN_REGION_FILES = Setting.integer("max-open-region-files", 256, 16, 4096);

    public static final Feature REGION_FILE_CACHE_SIZE = Feature.parity("io.region-file-cache-size", "Paper patch 0081 Sanitise RegionFileCache and make configurable").withSettings(MAX_OPEN_REGION_FILES);

    @Override
    public List<Feature> features() {
        return List.of(COMPACT_ADVANCEMENTS, ASYNC_USERCACHE_SAVE, INCREMENTAL_PLAYER_AUTOSAVE, INCREMENTAL_CHUNK_AUTOSAVE, DISABLE_STATS_SAVING, USERCACHE_SIZE, USERCACHE_SAVE_ON_STOP, DISABLE_ADVANCEMENT_SAVING, DISABLE_ADVANCEMENTS, DISABLE_PLAYER_SAVING, ASYNC_SAVED_DATA, REGION_FILE_CACHE_SIZE);
    }
}
