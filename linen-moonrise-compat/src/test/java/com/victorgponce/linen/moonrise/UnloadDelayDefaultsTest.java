package com.victorgponce.linen.moonrise;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class UnloadDelayDefaultsTest {

    @Test
    void replacesOnlyTheForkDefault() {
        assertEquals("0t", UnloadDelayDefaults.vanillaFor("10s"));
        assertEquals("30s", UnloadDelayDefaults.vanillaFor("30s"));
    }
}
