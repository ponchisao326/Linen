package com.victorgponce.linen.io;

import com.victorgponce.linen.common.feature.Feature;
import com.victorgponce.linen.common.feature.RuntimeFeature;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;

public final class UserCacheFlush implements RuntimeFeature {

    @Override
    public Feature feature() {
        return IoFeatures.ASYNC_USERCACHE_SAVE;
    }

    @Override
    public void install() {
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> UserCacheSaves.flush());
    }
}
