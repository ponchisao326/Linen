package com.victorgponce.linen.common.feature;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FeatureIdTest {

    @Test
    void parsesModuleAndName() {
        FeatureId id = FeatureId.parse("memory.release-crash-reserve");

        assertEquals("memory", id.module());
        assertEquals("release-crash-reserve", id.name());
        assertEquals("memory.release-crash-reserve", id.toString());
    }

    @Test
    void rejectsNamesThatAreNotKebabCase() {
        assertThrows(IllegalArgumentException.class, () -> new FeatureId("memory", "Release_Crash"));
        assertThrows(IllegalArgumentException.class, () -> new FeatureId("", "release"));
        assertThrows(IllegalArgumentException.class, () -> FeatureId.parse("memory"));
    }
}
