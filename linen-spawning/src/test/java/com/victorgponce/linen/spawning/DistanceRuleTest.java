package com.victorgponce.linen.spawning;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DistanceRuleTest {

    @Test
    void unsetDimensionsKeepTheServerPropertiesValue() {
        assertEquals(10, DistanceRule.viewDistance(DistanceRule.USE_SERVER_PROPERTIES, 10));
        assertEquals(2, DistanceRule.viewDistance(DistanceRule.USE_SERVER_PROPERTIES, 2));
        assertEquals(12, DistanceRule.simulationDistance(DistanceRule.USE_SERVER_PROPERTIES, 12));
    }

    @Test
    void configuredViewDistanceIsClampedLikeSpigot() {
        assertEquals(3, DistanceRule.viewDistance(1, 10));
        assertEquals(3, DistanceRule.viewDistance(2, 10));
        assertEquals(6, DistanceRule.viewDistance(6, 10));
        assertEquals(32, DistanceRule.viewDistance(32, 10));
    }

    @Test
    void configuredSimulationDistanceIsUsedAsIs() {
        assertEquals(1, DistanceRule.simulationDistance(1, 10));
        assertEquals(4, DistanceRule.simulationDistance(4, 10));
        assertEquals(20, DistanceRule.simulationDistance(20, 10));
    }
}
