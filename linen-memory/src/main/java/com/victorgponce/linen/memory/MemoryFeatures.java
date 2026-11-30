package com.victorgponce.linen.memory;

import com.victorgponce.linen.common.feature.Feature;
import com.victorgponce.linen.common.feature.FeatureCatalog;

import java.util.List;

public final class MemoryFeatures implements FeatureCatalog {

    public static final Feature RELEASE_CRASH_RESERVE = Feature.parity("memory.release-crash-reserve", "Paper patch 0940 Disable memory reserve allocating");
    public static final Feature MAP_HOLDER_CLEANUP = Feature.parity("memory.map-holder-cleanup", "Spigot patch 0060 Plug WorldMap Memory Leak");
    public static final Feature BELL_ENTITY_RELEASE = Feature.parity("memory.bell-entity-release", "Paper patch 0422 Fix bell block entity memory leak");
    public static final Feature COMPACT_COMPOUND_TAG = Feature.parity("memory.compact-compound-tag", "Paper patch 0337 Reduce memory footprint of CompoundTag", "lithium", "modernfix");
    public static final Feature ADVANCEMENT_LISTENER_STORAGE = Feature.parity("memory.advancement-listener-storage", "Paper patch 0388 Fix AdvancementDataPlayer leak due from quitting early");
    public static final Feature LOGIN_FAILURE_CLEANUP = Feature.parity("memory.login-failure-cleanup", "Linen vanilla login cleanup for Paper patch 0388 Fix AdvancementDataPlayer leak");

    @Override
    public List<Feature> features() {
        return List.of(RELEASE_CRASH_RESERVE, MAP_HOLDER_CLEANUP, BELL_ENTITY_RELEASE, COMPACT_COMPOUND_TAG, ADVANCEMENT_LISTENER_STORAGE, LOGIN_FAILURE_CLEANUP);
    }
}
