package com.victorgponce.linen.common.feature;

import com.victorgponce.linen.common.config.LinenSettings;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Predicate;

public final class FeatureRegistry {

    private final Map<FeatureId, FeatureDecision> decisions;

    private FeatureRegistry(Map<FeatureId, FeatureDecision> decisions) {
        this.decisions = Collections.unmodifiableMap(decisions);
    }

    public static FeatureRegistry create(Collection<Feature> features, LinenSettings settings, Predicate<String> isModLoaded) {
        Map<FeatureId, FeatureDecision> decisions = new TreeMap<>();
        for (Feature feature : features) {
            FeatureDecision decision = FeatureGate.decide(feature, settings.applyMode(feature.id()), settings.safeMode(), isModLoaded);
            if (decisions.putIfAbsent(feature.id(), decision) != null) {
                throw new IllegalStateException("feature declared twice " + feature.id());
            }
        }
        return new FeatureRegistry(decisions);
    }

    public boolean isApplied(FeatureId id) {
        return decision(id).applied();
    }

    public FeatureDecision decision(FeatureId id) {
        FeatureDecision decision = this.decisions.get(id);
        if (decision == null) {
            throw new IllegalArgumentException("unknown feature " + id);
        }
        return decision;
    }

    public Collection<FeatureDecision> decisions() {
        return this.decisions.values();
    }

    public long countApplyChanges(FeatureRegistry reloaded) {
        return this.decisions.values().stream()
                .filter(decision -> reloaded.decisions.containsKey(decision.feature().id()))
                .filter(decision -> reloaded.decisions.get(decision.feature().id()).applied() != decision.applied())
                .count();
    }

    public Collection<Feature> features() {
        return this.decisions.values().stream().map(FeatureDecision::feature).toList();
    }
}
