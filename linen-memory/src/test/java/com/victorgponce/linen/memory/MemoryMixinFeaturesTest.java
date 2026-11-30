package com.victorgponce.linen.memory;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.victorgponce.linen.common.feature.Feature;
import com.victorgponce.linen.common.feature.FeatureId;
import com.victorgponce.linen.common.feature.FeatureKind;
import com.victorgponce.linen.common.feature.MixinFeatureResolver;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MemoryMixinFeaturesTest {

    private static final String MIXIN_CONFIG = "/linen-memory.mixins.json";

    @Test
    void everyMixinBelongsToADeclaredFeature() throws Exception {
        Set<FeatureId> declared = new MemoryFeatures().features().stream().map(Feature::id).collect(Collectors.toSet());
        try (InputStream stream = MemoryMixinFeaturesTest.class.getResourceAsStream(MIXIN_CONFIG)) {
            assertNotNull(stream);
            JsonObject config = JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();
            String mixinPackage = config.get("package").getAsString();
            for (JsonElement mixin : config.getAsJsonArray("mixins")) {
                FeatureId id = MixinFeatureResolver.resolve(mixinPackage + "." + mixin.getAsString()).orElseThrow();
                assertTrue(declared.contains(id), id::toString);
            }
        }
    }

    @Test
    void compactCompoundTagStepsAsideForModsWithTheirOwnNbtMaps() {
        assertEquals(FeatureKind.PARITY, MemoryFeatures.COMPACT_COMPOUND_TAG.kind());
        assertEquals(Set.of("lithium", "modernfix"), MemoryFeatures.COMPACT_COMPOUND_TAG.conflictingMods());
    }
}
