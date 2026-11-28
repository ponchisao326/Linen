package com.victorgponce.linen.common.feature;

import java.util.Collection;

public final class RuntimeFeatures {

    private RuntimeFeatures() {
    }

    public static void installApplied(Collection<RuntimeFeature> runtimeFeatures) {
        FeatureRegistry registry = FeatureBootstrap.activeRegistry();
        for (RuntimeFeature runtimeFeature : runtimeFeatures) {
            if (registry.isApplied(runtimeFeature.feature().id())) {
                runtimeFeature.install();
            }
        }
    }
}
