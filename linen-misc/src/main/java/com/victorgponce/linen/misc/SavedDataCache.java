package com.victorgponce.linen.misc;

import java.util.LinkedHashMap;
import java.util.Map;

// Folia patch 0003 Threaded Regions in DimensionDataStorage
public final class SavedDataCache {

    private SavedDataCache() {
    }

    public static <K, V> Map<K, V> snapshot(Map<K, V> cache) {
        synchronized (cache) {
            return new LinkedHashMap<>(cache);
        }
    }
}
