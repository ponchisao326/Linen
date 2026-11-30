package com.victorgponce.linen.common;

import com.victorgponce.linen.common.feature.Feature;
import com.victorgponce.linen.common.feature.FeatureCatalog;
import com.victorgponce.linen.common.feature.Setting;

import java.util.List;

public final class CommonFeatures implements FeatureCatalog {

    public static final Setting<Integer> SERVERS_PER_HOST = Setting.integer("servers-per-host", 1, 1, 64);

    public static final Feature STARTUP_ADVISOR = Feature.parity("common.startup-advisor", "Linen startup advisor").withSettings(SERVERS_PER_HOST);

    @Override
    public List<Feature> features() {
        return List.of(STARTUP_ADVISOR);
    }
}
