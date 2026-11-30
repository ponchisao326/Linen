package com.victorgponce.linen.io;

import com.victorgponce.linen.common.feature.Feature;
import com.victorgponce.linen.common.feature.RuntimeFeature;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;

// Spigot patch 0049 Configurable save on stop only for UserCache in MinecraftServer
public final class UserCacheStopSave implements RuntimeFeature {

    @Override
    public Feature feature() {
        return IoFeatures.USERCACHE_SAVE_ON_STOP;
    }

    @Override
    public void install() {
        UserCacheSaves.holdUntilStop();
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> UserCacheSaves.saveHeld(server.getProfileCache()));
    }
}
