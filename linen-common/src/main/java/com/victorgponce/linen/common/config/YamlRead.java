package com.victorgponce.linen.common.config;

import com.victorgponce.linen.common.yaml.YamlMap;

import java.util.Objects;

public record YamlRead(Status status, YamlMap content) {

    public YamlRead {
        Objects.requireNonNull(status, "status");
        Objects.requireNonNull(content, "content");
    }

    static YamlRead missing() {
        return new YamlRead(Status.MISSING, YamlMap.empty());
    }

    static YamlRead broken() {
        return new YamlRead(Status.BROKEN, YamlMap.empty());
    }

    static YamlRead parsed(YamlMap content) {
        return new YamlRead(Status.PARSED, content);
    }

    public boolean canBeRewritten() {
        return this.status != Status.BROKEN;
    }

    public enum Status {
        MISSING,
        PARSED,
        BROKEN
    }
}
