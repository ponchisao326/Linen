package com.victorgponce.linen.common.feature;

import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FeatureGateTest {

    private static final Predicate<String> NO_MODS = modId -> false;

    private static final Feature PARITY = Feature.parity("memory.release-crash-reserve", "Paper patch 0940", "modernfix");
    private static final Feature BEHAVIOR = Feature.behavior("entities.activation-range", "Spigot patch 0011");

    @Test
    void autoAppliesParityFeatures() {
        FeatureDecision decision = FeatureGate.decide(PARITY, ApplyMode.AUTO, false, NO_MODS);

        assertTrue(decision.applied());
        assertEquals(DecisionReason.DEFAULT_PARITY, decision.reason());
    }

    @Test
    void autoKeepsBehaviorFeaturesOff() {
        FeatureDecision decision = FeatureGate.decide(BEHAVIOR, ApplyMode.AUTO, false, NO_MODS);

        assertFalse(decision.applied());
        assertEquals(DecisionReason.DEFAULT_BEHAVIOR, decision.reason());
    }

    @Test
    void autoBacksOffWhenAConflictingModIsLoaded() {
        FeatureDecision decision = FeatureGate.decide(PARITY, ApplyMode.AUTO, false, Set.of("modernfix")::contains);

        assertFalse(decision.applied());
        assertEquals(DecisionReason.CONFLICT, decision.reason());
        assertEquals("modernfix", decision.detail());
    }

    @Test
    void explicitModesWinOverDefaultsAndConflicts() {
        assertTrue(FeatureGate.decide(BEHAVIOR, ApplyMode.ON, false, NO_MODS).applied());
        assertTrue(FeatureGate.decide(PARITY, ApplyMode.ON, false, Set.of("modernfix")::contains).applied());
        assertFalse(FeatureGate.decide(PARITY, ApplyMode.OFF, false, NO_MODS).applied());
    }

    @Test
    void featuresWithAMissingRequiredModNeverApply() {
        Feature bridge = Feature.parity("moonrise.chunk-level-events", "Linen bridge").requiring("moonrise");

        FeatureDecision automatic = FeatureGate.decide(bridge, ApplyMode.AUTO, false, NO_MODS);
        FeatureDecision forced = FeatureGate.decide(bridge, ApplyMode.ON, false, NO_MODS);

        assertFalse(automatic.applied());
        assertFalse(forced.applied());
        assertEquals(DecisionReason.MISSING_DEPENDENCY, forced.reason());
        assertEquals("moonrise", forced.detail());
        assertTrue(FeatureGate.decide(bridge, ApplyMode.AUTO, false, Set.of("moonrise")::contains).applied());
    }

    @Test
    void safeModeDisablesEverything() {
        FeatureDecision decision = FeatureGate.decide(BEHAVIOR, ApplyMode.ON, true, NO_MODS);

        assertFalse(decision.applied());
        assertEquals(DecisionReason.SAFE_MODE, decision.reason());
    }
}
