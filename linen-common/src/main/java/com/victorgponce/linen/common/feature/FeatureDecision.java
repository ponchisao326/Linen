package com.victorgponce.linen.common.feature;

import java.util.Objects;

public record FeatureDecision(Feature feature, boolean applied, DecisionReason reason, String detail) {

    public FeatureDecision {
        Objects.requireNonNull(feature, "feature");
        Objects.requireNonNull(reason, "reason");
        Objects.requireNonNull(detail, "detail");
    }

    static FeatureDecision of(Feature feature, boolean applied, DecisionReason reason) {
        return new FeatureDecision(feature, applied, reason, "");
    }
}
