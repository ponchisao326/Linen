package com.victorgponce.linen.entities;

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

class EntitiesMixinFeaturesTest {

    private static final String MIXIN_CONFIG = "/linen-entities.mixins.json";

    @Test
    void everyMixinBelongsToADeclaredFeature() throws Exception {
        Set<FeatureId> declared = new EntitiesFeatures().features().stream().map(Feature::id).collect(Collectors.toSet());
        try (InputStream stream = EntitiesMixinFeaturesTest.class.getResourceAsStream(MIXIN_CONFIG)) {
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
    void asyncPathfindingIsAnOptInBehaviourFeature() {
        assertEquals(FeatureKind.BEHAVIOR, EntitiesFeatures.ASYNC_PATHFINDING.kind());
        assertTrue(EntitiesFeatures.ASYNC_PATHFINDING.settings().containsAll(Set.of(AsyncPathfindingSettings.all())));
    }
}
