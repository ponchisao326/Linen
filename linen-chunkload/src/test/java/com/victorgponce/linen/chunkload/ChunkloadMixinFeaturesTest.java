package com.victorgponce.linen.chunkload;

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
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ChunkloadMixinFeaturesTest {

    private static final String MIXIN_CONFIG = "/linen-chunkload.mixins.json";
    private static final Set<String> SHARED_MIXINS = Set.of("ChunkMapAccessor", "ServerChunkCacheAccessor");
    private static final Set<Feature> PARITY_FEATURES = Set.of(ChunkloadFeatures.SKIP_SPAWN_ADJUST_ON_LOGIN);

    @Test
    void everyFeatureMixinBelongsToADeclaredFeatureAndEveryFeatureHasOne() throws Exception {
        Set<FeatureId> declared = features().stream().map(Feature::id).collect(Collectors.toSet());
        Set<FeatureId> covered = new HashSet<>();
        Set<String> shared = new HashSet<>();
        JsonObject config = mixinConfig();
        String mixinPackage = config.get("package").getAsString();
        for (JsonElement mixin : config.getAsJsonArray("mixins")) {
            Optional<FeatureId> id = MixinFeatureResolver.resolve(mixinPackage + "." + mixin.getAsString());
            if (id.isEmpty()) {
                shared.add(mixin.getAsString());
                continue;
            }
            assertTrue(declared.contains(id.get()), id.get()::toString);
            covered.add(id.get());
        }
        assertEquals(declared, covered);
        assertEquals(SHARED_MIXINS, shared);
    }

    @Test
    void onlyFeaturesWithAVanillaResultAreParity() {
        Set<Feature> parity = features().stream().filter(feature -> feature.kind() == FeatureKind.PARITY).collect(Collectors.toSet());

        assertEquals(PARITY_FEATURES, parity);
    }

    @Test
    void everyFeatureNamesItsPaperPatch() {
        for (Feature feature : features()) {
            assertEquals("chunkload", feature.id().module());
            assertTrue(feature.origin().startsWith("Paper patch "), feature.origin());
        }
    }

    private static List<Feature> features() {
        return new ChunkloadFeatures().features();
    }

    private static JsonObject mixinConfig() throws Exception {
        try (InputStream stream = ChunkloadMixinFeaturesTest.class.getResourceAsStream(MIXIN_CONFIG)) {
            assertNotNull(stream);
            return JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();
        }
    }
}
