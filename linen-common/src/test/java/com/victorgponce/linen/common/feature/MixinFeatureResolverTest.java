package com.victorgponce.linen.common.feature;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MixinFeatureResolverTest {

    @Test
    void resolvesTheFeatureFromTheMixinPackage() {
        Optional<FeatureId> id = MixinFeatureResolver.resolve("com.victorgponce.linen.memory.mixin.compact_compound_tag.CompoundTagMixin");

        assertEquals(Optional.of(new FeatureId("memory", "compact-compound-tag")), id);
    }

    @Test
    void mixinsOutsideAFeaturePackageAreNotGated() {
        assertEquals(Optional.empty(), MixinFeatureResolver.resolve("com.victorgponce.linen.common.mixin.MinecraftServerMixin"));
        assertEquals(Optional.empty(), MixinFeatureResolver.resolve("com.example.mixin.feature.SomeMixin"));
    }
}
