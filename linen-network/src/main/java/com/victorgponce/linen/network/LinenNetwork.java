package com.victorgponce.linen.network;

import com.victorgponce.linen.common.feature.RuntimeFeatures;
import net.fabricmc.api.ModInitializer;

import java.util.List;

public final class LinenNetwork implements ModInitializer {

    @Override
    public void onInitialize() {
        RuntimeFeatures.installApplied(List.of(new LagCompensationTicks()));
    }
}
