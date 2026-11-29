package com.victorgponce.linen.entities;

import com.victorgponce.linen.common.feature.Feature;
import com.victorgponce.linen.common.feature.RuntimeFeature;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

public final class ExposureCacheReset implements RuntimeFeature {

    @Override
    public Feature feature() {
        return EntitiesFeatures.EXPLOSION_EXPOSURE_CACHE;
    }

    @Override
    public void install() {
        ServerTickEvents.END_SERVER_TICK.register(server -> ExplosionExposure.endTick());
    }
}
