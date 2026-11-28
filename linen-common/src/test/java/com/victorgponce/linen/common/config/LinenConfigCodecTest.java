package com.victorgponce.linen.common.config;

import com.victorgponce.linen.common.feature.ApplyMode;
import com.victorgponce.linen.common.feature.Feature;
import com.victorgponce.linen.common.feature.FeatureId;
import com.victorgponce.linen.common.yaml.Yaml;
import com.victorgponce.linen.common.yaml.YamlMap;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LinenConfigCodecTest {

    private static final Feature RESERVE = Feature.parity("memory.release-crash-reserve", "Paper patch 0940");
    private static final Feature RANGE = Feature.behavior("entities.activation-range", "Spigot patch 0011");

    @Test
    void decodesSafeModeAndApplyModes() {
        YamlMap source = Yaml.parse("""
                safe-mode: true
                features:
                  entities:
                    activation-range:
                      apply: on
                """);

        DecodedSettings decoded = LinenConfigCodec.decode(source);

        assertTrue(decoded.settings().safeMode());
        assertEquals(ApplyMode.ON, decoded.settings().applyMode(RANGE.id()));
        assertEquals(ApplyMode.AUTO, decoded.settings().applyMode(RESERVE.id()));
        assertTrue(decoded.warnings().isEmpty());
    }

    @Test
    void invalidValuesFallBackToDefaultsWithAWarning() {
        YamlMap source = Yaml.parse("""
                safe-mode: maybe
                features:
                  entities:
                    activation-range:
                      apply: sometimes
                """);

        DecodedSettings decoded = LinenConfigCodec.decode(source);

        assertFalse(decoded.settings().safeMode());
        assertEquals(ApplyMode.AUTO, decoded.settings().applyMode(new FeatureId("entities", "activation-range")));
        assertEquals(2, decoded.warnings().size());
    }

    @Test
    void addingDefaultsKeepsUserValuesAndIsIdempotent() {
        YamlMap source = Yaml.parse("""
                features:
                  entities:
                    activation-range:
                      apply: on
                """);

        YamlMap once = LinenConfigCodec.withDefaults(source, List.of(RESERVE, RANGE));
        YamlMap twice = LinenConfigCodec.withDefaults(once, List.of(RESERVE, RANGE));

        assertEquals(once, twice);
        assertEquals(ApplyMode.ON, LinenConfigCodec.decode(once).settings().applyMode(RANGE.id()));
        assertEquals("auto", once.map("features").orElseThrow().map("memory").orElseThrow()
                .map("release-crash-reserve").orElseThrow().scalar("apply").orElseThrow());
        assertEquals("false", once.scalar("safe-mode").orElseThrow());
    }
}
