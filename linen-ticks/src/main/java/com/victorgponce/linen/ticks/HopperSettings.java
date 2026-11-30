package com.victorgponce.linen.ticks;

import com.victorgponce.linen.common.feature.Feature;
import com.victorgponce.linen.common.feature.FeatureBootstrap;

public final class HopperSettings {

    private static final boolean CUSTOMISED = applied(TicksFeatures.HOPPER_CUSTOMISATIONS);

    private HopperSettings() {
    }

    public static int ticksPerCheck() {
        return CUSTOMISED ? TicksFeatures.HOPPER_TICKS_PER_CHECK.get() : HopperTimings.VANILLA_CHECK_TICKS;
    }

    public static int ticksPerTransfer() {
        return CUSTOMISED ? TicksFeatures.HOPPER_TICKS_PER_TRANSFER.get() : HopperTimings.VANILLA_TRANSFER_TICKS;
    }

    private static boolean applied(Feature feature) {
        return FeatureBootstrap.activeRegistry().isApplied(feature.id());
    }
}
