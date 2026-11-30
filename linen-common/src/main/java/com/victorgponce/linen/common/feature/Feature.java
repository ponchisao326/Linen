package com.victorgponce.linen.common.feature;

import java.util.List;
import java.util.Objects;
import java.util.Set;

public record Feature(FeatureId id, String origin, FeatureKind kind, Set<String> conflictingMods, Set<String> requiredMods, List<Setting<?>> settings) {

    public Feature {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(origin, "origin");
        Objects.requireNonNull(kind, "kind");
        conflictingMods = Set.copyOf(conflictingMods);
        requiredMods = Set.copyOf(requiredMods);
        settings = List.copyOf(settings);
    }

    public static Feature parity(String id, String origin, String... conflictingMods) {
        return new Feature(FeatureId.parse(id), origin, FeatureKind.PARITY, Set.of(conflictingMods), Set.of(), List.of());
    }

    public static Feature behavior(String id, String origin, String... conflictingMods) {
        return new Feature(FeatureId.parse(id), origin, FeatureKind.BEHAVIOR, Set.of(conflictingMods), Set.of(), List.of());
    }

    public Feature requiring(String... modIds) {
        return new Feature(this.id, this.origin, this.kind, this.conflictingMods, Set.of(modIds), this.settings);
    }

    public Feature withSettings(Setting<?>... featureSettings) {
        return new Feature(this.id, this.origin, this.kind, this.conflictingMods, this.requiredMods, List.of(featureSettings));
    }
}
