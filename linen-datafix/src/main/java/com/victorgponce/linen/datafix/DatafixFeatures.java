package com.victorgponce.linen.datafix;

import com.victorgponce.linen.common.feature.Feature;
import com.victorgponce.linen.common.feature.FeatureCatalog;

import java.util.List;

public final class DatafixFeatures implements FeatureCatalog {

    public static final Feature DATA_CONVERTER = Feature.behavior("datafix.data-converter", "Paper patch 0982 Rewrite dataconverter system");

    @Override
    public List<Feature> features() {
        return List.of(DATA_CONVERTER);
    }
}
