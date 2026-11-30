package com.victorgponce.linen.common.config;

import com.victorgponce.linen.common.feature.Feature;
import com.victorgponce.linen.common.feature.Setting;
import com.victorgponce.linen.common.yaml.Yaml;
import com.victorgponce.linen.common.yaml.YamlMap;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LinenSettingValuesTest {

    @Test
    void readsValidValuesAndFallsBackWithAWarningOtherwise() {
        Setting<Integer> animals = Setting.integer("animals", 32, 0, 128);
        Setting<Double> scale = Setting.decimal("scale", 1.0, 0.1, 4.0);
        Setting<Boolean> villagers = Setting.flag("villagers", true);
        Feature range = Feature.behavior("entities.activation-range", "Spigot patch 0011").withSettings(animals, scale, villagers);
        YamlMap source = Yaml.parse("""
                features:
                  entities:
                    activation-range:
                      apply: on
                      animals: 16
                      scale: 9.5
                """);

        DecodedSettingValues values = LinenConfigCodec.decodeSettingValues(source, List.of(range));
        int changed = values.applyAll();

        assertEquals(16, animals.get());
        assertEquals(1.0, scale.get());
        assertEquals(true, villagers.get());
        assertEquals(1, changed);
        assertEquals(1, values.warnings().size());
        assertTrue(values.warnings().get(0).contains("scale"));
        assertEquals(0, LinenConfigCodec.decodeSettingValues(source, List.of(range)).applyAll());
    }

    @Test
    void writesSettingDefaultsOnceAndKeepsUserValues() {
        Setting<Integer> limit = Setting.integer("per-chunk", 8, 1, 1024);
        Feature cap = Feature.behavior("entities.entity-cap", "Paper patch 1000").withSettings(limit);
        YamlMap user = Yaml.parse("""
                features:
                  entities:
                    entity-cap:
                      per-chunk: 50
                """);

        YamlMap once = LinenConfigCodec.withDefaults(YamlMap.empty(), List.of(cap));
        YamlMap kept = LinenConfigCodec.withDefaults(user, List.of(cap));

        assertEquals(once, LinenConfigCodec.withDefaults(once, List.of(cap)));
        assertEquals("8", once.map("features").flatMap(f -> f.map("entities")).flatMap(m -> m.map("entity-cap")).flatMap(e -> e.scalar("per-chunk")).orElseThrow());
        assertEquals("50", kept.map("features").flatMap(f -> f.map("entities")).flatMap(m -> m.map("entity-cap")).flatMap(e -> e.scalar("per-chunk")).orElseThrow());
        assertEquals("auto", kept.map("features").flatMap(f -> f.map("entities")).flatMap(m -> m.map("entity-cap")).flatMap(e -> e.scalar("apply")).orElseThrow());
    }

    @Test
    void rejectsReservedKeysAndDefaultsOutsideTheirRange() {
        assertThrows(IllegalArgumentException.class, () -> Setting.flag("apply", true));
        assertThrows(IllegalArgumentException.class, () -> Setting.integer("Bad_Key", 1, 0, 2));
        assertThrows(IllegalArgumentException.class, () -> Setting.integer("limit", 5, 0, 2));
    }
}
