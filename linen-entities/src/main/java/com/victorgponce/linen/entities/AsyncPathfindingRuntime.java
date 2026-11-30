package com.victorgponce.linen.entities;

import com.victorgponce.linen.common.feature.Feature;
import com.victorgponce.linen.common.feature.RuntimeFeature;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;

public final class AsyncPathfindingRuntime implements RuntimeFeature {

    @Override
    public Feature feature() {
        return EntitiesFeatures.ASYNC_PATHFINDING;
    }

    @Override
    public void install() {
        ServerLifecycleEvents.SERVER_STARTED.register(server -> AsyncPathfinding.start());
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> AsyncPathfinding.stop());
    }
}
