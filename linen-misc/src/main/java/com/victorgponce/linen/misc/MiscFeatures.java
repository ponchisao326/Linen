package com.victorgponce.linen.misc;

import com.victorgponce.linen.common.feature.Feature;
import com.victorgponce.linen.common.feature.FeatureCatalog;

import java.util.List;

public final class MiscFeatures implements FeatureCatalog {

    public static final Feature LAZY_CRITERION_CONTEXT = Feature.parity("misc.lazy-criterion-context", "Paper patch 0906 Lazily create LootContext for criterions");

    @Override
    public List<Feature> features() {
        return List.of(LAZY_CRITERION_CONTEXT);
    }
}
