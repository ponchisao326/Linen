package com.victorgponce.linen.memory;

import com.victorgponce.linen.common.feature.RuntimeFeatures;
import net.fabricmc.api.ModInitializer;

import java.util.List;

public final class LinenMemory implements ModInitializer {

    @Override
    public void onInitialize() {
        RuntimeFeatures.installApplied(List.of(new CrashReserveRelease(), new MapHolderCleanup()));
    }
}
