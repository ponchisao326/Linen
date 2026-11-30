package com.victorgponce.linen.threading;

import com.victorgponce.linen.common.feature.RuntimeFeatures;
import net.fabricmc.api.ModInitializer;

import java.util.List;

public final class LinenThreading implements ModInitializer {

    @Override
    public void onInitialize() {
        RuntimeFeatures.installApplied(List.of(new ServerThreadWatch(), new TickWatchdogMonitor(), new TpsCommand()));
    }
}
