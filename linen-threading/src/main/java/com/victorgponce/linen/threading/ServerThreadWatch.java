package com.victorgponce.linen.threading;

import com.victorgponce.linen.common.feature.Feature;
import com.victorgponce.linen.common.feature.RuntimeFeature;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;

public final class ServerThreadWatch implements RuntimeFeature {

    @Override
    public Feature feature() {
        return ThreadingFeatures.THREAD_CHECKS;
    }

    @Override
    public void install() {
        ServerLifecycleEvents.SERVER_STARTING.register(server -> ThreadChecks.watch(server.getRunningThread()));
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> ThreadChecks.unwatch());
    }
}
