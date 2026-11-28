package com.victorgponce.linen.common.feature;

import com.victorgponce.linen.common.config.LinenSettings;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FeatureRegistryDifferenceTest {

    private static final Feature RESERVE = Feature.parity("memory.release-crash-reserve", "Paper patch 0940");
    private static final Feature RANGE = Feature.behavior("entities.activation-range", "Spigot patch 0011");

    @Test
    void countsFeaturesWhoseApplyStateChanged() {
        FeatureRegistry active = FeatureRegistry.create(List.of(RESERVE, RANGE), LinenSettings.defaults(), modId -> false);
        LinenSettings edited = new LinenSettings(false, Map.of(RANGE.id(), ApplyMode.ON, RESERVE.id(), ApplyMode.ON));

        FeatureRegistry reloaded = FeatureRegistry.create(List.of(RESERVE, RANGE), edited, modId -> false);

        assertEquals(1L, active.countApplyChanges(reloaded));
        assertEquals(0L, active.countApplyChanges(active));
    }
}
