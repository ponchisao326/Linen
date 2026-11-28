package com.victorgponce.linen.common.feature;

import com.victorgponce.linen.common.config.LinenSettings;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FeatureRegistryTest {

    private static final Feature RESERVE = Feature.parity("memory.release-crash-reserve", "Paper patch 0940");
    private static final Feature RANGE = Feature.behavior("entities.activation-range", "Spigot patch 0011");

    @Test
    void decidesEveryFeatureWithItsConfiguredMode() {
        LinenSettings settings = new LinenSettings(false, Map.of(RANGE.id(), ApplyMode.ON));

        FeatureRegistry registry = FeatureRegistry.create(List.of(RESERVE, RANGE), settings, modId -> false);

        assertTrue(registry.isApplied(RESERVE.id()));
        assertTrue(registry.isApplied(RANGE.id()));
        assertEquals(List.of(RANGE.id(), RESERVE.id()), registry.decisions().stream().map(decision -> decision.feature().id()).toList());
    }

    @Test
    void unknownFeaturesAreAProgrammingError() {
        FeatureRegistry registry = FeatureRegistry.create(List.of(RESERVE), LinenSettings.defaults(), modId -> false);

        assertThrows(IllegalArgumentException.class, () -> registry.isApplied(RANGE.id()));
    }

    @Test
    void duplicateFeatureIdsAreRejected() {
        assertThrows(IllegalStateException.class, () -> FeatureRegistry.create(List.of(RESERVE, RESERVE), LinenSettings.defaults(), modId -> false));
    }

    @Test
    void emptyRegistryAppliesNothing() {
        FeatureRegistry registry = FeatureRegistry.create(List.of(), LinenSettings.defaults(), modId -> false);

        assertFalse(registry.decisions().iterator().hasNext());
    }
}
