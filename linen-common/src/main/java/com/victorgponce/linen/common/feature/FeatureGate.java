package com.victorgponce.linen.common.feature;

import java.util.Optional;
import java.util.function.Predicate;

public final class FeatureGate {

    private FeatureGate() {
    }

    public static FeatureDecision decide(Feature feature, ApplyMode mode, boolean safeMode, Predicate<String> isModLoaded) {
        if (safeMode) {
            return FeatureDecision.of(feature, false, DecisionReason.SAFE_MODE);
        }
        Optional<String> missing = feature.requiredMods().stream().filter(isModLoaded.negate()).sorted().findFirst();
        if (missing.isPresent()) {
            return new FeatureDecision(feature, false, DecisionReason.MISSING_DEPENDENCY, missing.get());
        }
        return switch (mode) {
            case ON -> FeatureDecision.of(feature, true, DecisionReason.FORCED_ON);
            case OFF -> FeatureDecision.of(feature, false, DecisionReason.FORCED_OFF);
            case AUTO -> decideAutomatically(feature, isModLoaded);
        };
    }

    private static FeatureDecision decideAutomatically(Feature feature, Predicate<String> isModLoaded) {
        Optional<String> conflict = feature.conflictingMods().stream().filter(isModLoaded).sorted().findFirst();
        if (conflict.isPresent()) {
            return new FeatureDecision(feature, false, DecisionReason.CONFLICT, conflict.get());
        }
        return feature.kind() == FeatureKind.PARITY
                ? FeatureDecision.of(feature, true, DecisionReason.DEFAULT_PARITY)
                : FeatureDecision.of(feature, false, DecisionReason.DEFAULT_BEHAVIOR);
    }
}
