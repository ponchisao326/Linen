package com.victorgponce.linen.entities;

import com.victorgponce.linen.common.feature.RuntimeFeatures;
import net.fabricmc.api.ModInitializer;

import java.util.List;

public final class LinenEntities implements ModInitializer {

    @Override
    public void onInitialize() {
        RuntimeFeatures.installApplied(List.of(new PlayerIndexAudit(), new ExposureCacheReset(), new NearbyPlayerIndexAudit(), PoiSearchToggle.SKIP_UNREAD_COLUMNS, PoiSearchToggle.PORTAL_NO_FULL_LOAD, new AsyncPathfindingRuntime()));
    }
}
