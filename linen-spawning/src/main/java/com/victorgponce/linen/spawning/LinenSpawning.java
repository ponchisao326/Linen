package com.victorgponce.linen.spawning;

import com.victorgponce.linen.common.feature.RuntimeFeatures;
import net.fabricmc.api.ModInitializer;

import java.util.List;

public final class LinenSpawning implements ModInitializer {

    @Override
    public void onInitialize() {
        RuntimeFeatures.installApplied(List.of(new DimensionDistanceSync()));
    }
}
