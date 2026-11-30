package com.victorgponce.linen.threading;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.victorgponce.linen.common.feature.Feature;
import com.victorgponce.linen.common.feature.FeatureId;
import com.victorgponce.linen.common.feature.FeatureKind;
import com.victorgponce.linen.common.feature.MixinFeatureResolver;
import com.victorgponce.linen.common.message.MessageCatalog;
import com.victorgponce.linen.common.yaml.Yaml;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ThreadingCatalogTest {

    private static final List<String> TPS_MESSAGE_KEYS = List.of(
            "perf.tps.header", "perf.tps.window", "perf.tps.load", "perf.tps.load-without-cpu", "perf.tps.empty", "perf.tps.failed",
            "perf.tps.windows.five-seconds", "perf.tps.windows.fifteen-seconds", "perf.tps.windows.one-minute", "perf.tps.windows.five-minutes", "perf.tps.windows.fifteen-minutes",
            "perf.tps.colour.good", "perf.tps.colour.warning", "perf.tps.colour.bad");

    @Test
    void gatesEveryMixinBehindADeclaredFeature() throws IOException {
        Set<FeatureId> declared = new ThreadingFeatures().features().stream().map(Feature::id).collect(Collectors.toSet());
        JsonObject config;
        try (InputStream stream = ThreadingCatalogTest.class.getClassLoader().getResourceAsStream("linen-threading.mixins.json")) {
            assertNotNull(stream);
            try (Reader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
                config = JsonParser.parseReader(reader).getAsJsonObject();
            }
        }
        String mixinPackage = config.get("package").getAsString();
        for (JsonElement mixin : config.getAsJsonArray("mixins")) {
            Optional<FeatureId> feature = MixinFeatureResolver.resolve(mixinPackage + "." + mixin.getAsString());
            assertTrue(feature.isPresent() && declared.contains(feature.get()), mixin.getAsString() + " resolves to " + feature);
        }
    }

    @Test
    void keepsThreadChecksOptInAndTheDiagnosticsOnByDefault() {
        assertEquals(FeatureKind.BEHAVIOR, ThreadingFeatures.THREAD_CHECKS.kind());
        assertEquals(FeatureKind.PARITY, ThreadingFeatures.TICK_WATCHDOG.kind());
        assertEquals(FeatureKind.PARITY, ThreadingFeatures.TICK_STATISTICS.kind());
        assertEquals(10000, ThreadingFeatures.EARLY_WARNING_DELAY.defaultValue());
        assertEquals(5000, ThreadingFeatures.EARLY_WARNING_EVERY.defaultValue());
    }

    @Test
    void shipsEveryTpsMessage() throws IOException {
        MessageCatalog catalog;
        try (InputStream stream = ThreadingCatalogTest.class.getResourceAsStream("/linen-default-messages.yml")) {
            assertNotNull(stream);
            catalog = MessageCatalog.fromYaml(Yaml.parse(new String(stream.readAllBytes(), StandardCharsets.UTF_8)));
        }
        for (String key : TPS_MESSAGE_KEYS) {
            assertNotEquals(key, catalog.format(key, Map.of()), key);
        }
    }
}
