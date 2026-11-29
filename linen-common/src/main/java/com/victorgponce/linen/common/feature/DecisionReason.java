package com.victorgponce.linen.common.feature;

import java.util.Locale;

public enum DecisionReason {
    DEFAULT_PARITY,
    DEFAULT_BEHAVIOR,
    FORCED_ON,
    FORCED_OFF,
    CONFLICT,
    MISSING_DEPENDENCY,
    SAFE_MODE;

    public String key() {
        return name().toLowerCase(Locale.ROOT).replace('_', '-');
    }
}
