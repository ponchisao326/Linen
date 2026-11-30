package com.victorgponce.linen.common.advisor;

import com.victorgponce.linen.common.CommonFeatures;
import com.victorgponce.linen.common.feature.Feature;
import com.victorgponce.linen.common.feature.RuntimeFeature;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;

public final class StartupAdvice implements RuntimeFeature {

    @Override
    public Feature feature() {
        return CommonFeatures.STARTUP_ADVISOR;
    }

    @Override
    public void install() {
        ServerLifecycleEvents.SERVER_STARTED.register(StartupAdvisorHook::report);
    }
}
