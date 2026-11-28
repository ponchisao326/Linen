package com.victorgponce.linen.common.feature;

import java.util.Objects;
import java.util.Set;

public record Feature(FeatureId id, String origin, FeatureKind kind, Set<String> conflictingMods) {

    public Feature {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(origin, "origin");
        Objects.requireNonNull(kind, "kind");
        conflictingMods = Set.copyOf(conflictingMods);
    }

    public static Feature parity(String id, String origin, String... conflictingMods) {
        return new Feature(FeatureId.parse(id), origin, FeatureKind.PARITY, Set.of(conflictingMods));
    }

    public static Feature behavior(String id, String origin, String... conflictingMods) {
        return new Feature(FeatureId.parse(id), origin, FeatureKind.BEHAVIOR, Set.of(conflictingMods));
    }
}
