package com.victorgponce.linen.misc;

import com.victorgponce.linen.common.feature.Feature;
import com.victorgponce.linen.common.feature.FeatureCatalog;

import java.util.List;

public final class MiscFeatures implements FeatureCatalog {

    public static final Feature LAZY_CRITERION_CONTEXT = Feature.parity("misc.lazy-criterion-context", "Paper patch 0906 Lazily create LootContext for criterions");
    public static final Feature DATA_STORAGE_LOCK = Feature.parity("misc.data-storage-lock", "Folia patch 0003 Threaded Regions");
    public static final Feature SERVER_BRAND = Feature.behavior("misc.server-brand", "Paper patch 0033 Expose server build information");

    @Override
    public List<Feature> features() {
        return List.of(LAZY_CRITERION_CONTEXT, DATA_STORAGE_LOCK, SERVER_BRAND);
    }
}
