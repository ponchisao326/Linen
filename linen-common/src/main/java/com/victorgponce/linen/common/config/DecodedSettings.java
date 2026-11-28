package com.victorgponce.linen.common.config;

import java.util.List;

public record DecodedSettings(LinenSettings settings, List<String> warnings) {

    public DecodedSettings {
        warnings = List.copyOf(warnings);
    }
}
