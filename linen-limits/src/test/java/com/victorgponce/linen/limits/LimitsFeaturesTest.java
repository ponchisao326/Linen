package com.victorgponce.linen.limits;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.victorgponce.linen.common.config.LinenConfigCodec;
import com.victorgponce.linen.common.feature.ApplyMode;
import com.victorgponce.linen.common.feature.Feature;
import com.victorgponce.linen.common.feature.FeatureGate;
import com.victorgponce.linen.common.feature.FeatureId;
import com.victorgponce.linen.common.feature.FeatureKind;
import com.victorgponce.linen.common.feature.MixinFeatureResolver;
import com.victorgponce.linen.common.feature.Setting;
import com.victorgponce.linen.common.yaml.YamlMap;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LimitsFeaturesTest {

    private static final List<Feature> FEATURES = new LimitsFeatures().features();

    @Test
    void everyMixinMapsToADeclaredFeature() throws IOException {
        Set<FeatureId> declared = FEATURES.stream().map(Feature::id).collect(Collectors.toSet());
        Set<FeatureId> used = new HashSet<>();
        try (InputStream stream = LimitsFeaturesTest.class.getResourceAsStream("/linen-limits.mixins.json")) {
            assertNotNull(stream);
            try (Reader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
                JsonObject config = JsonParser.parseReader(reader).getAsJsonObject();
                String mixinPackage = config.get("package").getAsString();
                for (JsonElement mixin : config.getAsJsonArray("mixins")) {
                    Optional<FeatureId> feature = MixinFeatureResolver.resolve(mixinPackage + "." + mixin.getAsString());
                    assertTrue(feature.isPresent(), mixin.getAsString());
                    assertTrue(declared.contains(feature.get()), mixin.getAsString());
                    used.add(feature.get());
                }
            }
        }
        assertEquals(declared, used);
    }

    @Test
    void everyFeatureIsAnOptInBehaviourChange() {
        for (Feature feature : FEATURES) {
            assertEquals(FeatureKind.BEHAVIOR, feature.kind(), feature.id().toString());
            assertFalse(FeatureGate.decide(feature, ApplyMode.AUTO, false, mod -> false).applied(), feature.id().toString());
            Set<String> keys = feature.settings().stream().map(Setting::key).collect(Collectors.toSet());
            assertEquals(feature.settings().size(), keys.size(), feature.id().toString());
        }
    }

    @Test
    void writesPaperAndSpigotDefaultsToTheConfig() {
        YamlMap defaults = LinenConfigCodec.withDefaults(YamlMap.empty(), FEATURES);

        assertEquals("-1", value(defaults, "chunk-entity-limit", "ender-pearl"));
        assertEquals("-1", value(defaults, "chunk-entity-limit", "small-fireball"));
        assertEquals("8", value(defaults, "entity-collision-cap", "max-entity-collisions"));
        assertEquals("100", value(defaults, "tnt-tick-limit", "max-tnt-per-tick"));
        assertEquals("6000", value(defaults, "item-despawn", "item-despawn-rate"));
        assertEquals("false", value(defaults, "item-despawn", "per-item-rates"));
        assertEquals("300", value(defaults, "item-despawn", "cobblestone"));
        assertEquals("1200", value(defaults, "arrow-despawn", "arrow-despawn-rate"));
        assertEquals("-1", value(defaults, "arrow-despawn", "trident-despawn-rate"));
        assertEquals("-1", value(defaults, "pickup-arrow-despawn", "non-player-arrow-despawn-rate"));
        assertEquals("-1", value(defaults, "pickup-arrow-despawn", "creative-arrow-despawn-rate"));
    }

    private static String value(YamlMap root, String feature, String key) {
        return root.map("features").flatMap(features -> features.map("limits")).flatMap(module -> module.map(feature)).flatMap(entry -> entry.scalar(key)).orElseThrow();
    }
}
