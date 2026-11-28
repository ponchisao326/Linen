package com.victorgponce.linen.common.yaml;

import java.util.Objects;

public record YamlScalar(String value) implements YamlNode {

    public YamlScalar {
        Objects.requireNonNull(value, "value");
    }
}
