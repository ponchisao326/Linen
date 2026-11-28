package com.victorgponce.linen.common.config;

import com.victorgponce.linen.common.feature.ApplyMode;
import com.victorgponce.linen.common.feature.FeatureId;

import java.util.Map;

public record LinenSettings(boolean safeMode, Map<FeatureId, ApplyMode> applyModes) {

    private static final LinenSettings DEFAULTS = new LinenSettings(false, Map.of());

    public LinenSettings {
        applyModes = Map.copyOf(applyModes);
    }

    public static LinenSettings defaults() {
        return DEFAULTS;
    }

    public ApplyMode applyMode(FeatureId id) {
        return this.applyModes.getOrDefault(id, ApplyMode.AUTO);
    }
}
