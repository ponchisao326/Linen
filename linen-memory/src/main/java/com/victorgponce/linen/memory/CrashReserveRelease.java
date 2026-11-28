package com.victorgponce.linen.memory;

import com.victorgponce.linen.common.feature.Feature;
import com.victorgponce.linen.common.feature.RuntimeFeature;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.util.MemoryReserve;

// Paper patch 0940 Disable memory reserve allocating in CrashReport
public final class CrashReserveRelease implements RuntimeFeature {

    @Override
    public Feature feature() {
        return MemoryFeatures.RELEASE_CRASH_RESERVE;
    }

    @Override
    public void install() {
        ServerLifecycleEvents.SERVER_STARTING.register(server -> MemoryReserve.release());
    }
}
