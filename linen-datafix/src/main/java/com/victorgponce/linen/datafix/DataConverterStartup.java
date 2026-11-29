package com.victorgponce.linen.datafix;

import com.victorgponce.linen.common.concurrent.LinenExecutors;
import com.victorgponce.linen.common.feature.Feature;
import com.victorgponce.linen.common.feature.RuntimeFeature;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;

public final class DataConverterStartup implements RuntimeFeature {

    @Override
    public Feature feature() {
        return DatafixFeatures.DATA_CONVERTER;
    }

    @Override
    public void install() {
        ServerLifecycleEvents.SERVER_STARTING.register(server -> {
            DataConverterGuard.evaluate();
            if (DataConverterGuard.allowed()) {
                LinenExecutors.virtual("dataconverter").execute(DataConverterBridge::preload);
            }
        });
    }
}
