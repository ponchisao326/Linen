package com.victorgponce.linen.common.feature;

import java.util.Locale;
import java.util.Optional;

public enum ApplyMode {
    AUTO,
    ON,
    OFF;

    public static Optional<ApplyMode> parse(String value) {
        for (ApplyMode mode : values()) {
            if (mode.key().equals(value.strip().toLowerCase(Locale.ROOT))) {
                return Optional.of(mode);
            }
        }
        return Optional.empty();
    }

    public String key() {
        return name().toLowerCase(Locale.ROOT);
    }
}
