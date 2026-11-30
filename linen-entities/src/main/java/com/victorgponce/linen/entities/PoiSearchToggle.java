package com.victorgponce.linen.entities;

import com.victorgponce.linen.common.feature.Feature;
import com.victorgponce.linen.common.feature.RuntimeFeature;

public enum PoiSearchToggle implements RuntimeFeature {

    SKIP_UNREAD_COLUMNS(EntitiesFeatures.POI_SEARCH_SKIP_UNREAD_COLUMNS),
    PORTAL_NO_FULL_LOAD(EntitiesFeatures.POI_SEARCH_PORTAL_NO_FULL_LOAD);

    private final Feature feature;
    private boolean enabled;

    PoiSearchToggle(Feature feature) {
        this.feature = feature;
    }

    public boolean enabled() {
        return this.enabled;
    }

    @Override
    public Feature feature() {
        return this.feature;
    }

    @Override
    public void install() {
        this.enabled = true;
    }
}
