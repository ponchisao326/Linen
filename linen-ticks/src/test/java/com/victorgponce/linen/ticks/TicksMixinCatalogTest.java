package com.victorgponce.linen.ticks;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.victorgponce.linen.common.feature.Feature;
import com.victorgponce.linen.common.feature.FeatureId;
import com.victorgponce.linen.common.feature.MixinFeatureResolver;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TicksMixinCatalogTest {

    @Test
    void gatesEveryMixinBehindADeclaredFeature() throws IOException {
        Set<FeatureId> declared = new TicksFeatures().features().stream().map(Feature::id).collect(Collectors.toSet());
        JsonObject config;
        try (InputStream stream = TicksMixinCatalogTest.class.getClassLoader().getResourceAsStream("linen-ticks.mixins.json")) {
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
}
