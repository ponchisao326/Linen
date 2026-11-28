package com.victorgponce.linen.common.feature;

import java.util.Optional;

public final class MixinFeatureResolver {

    private static final String ROOT_PACKAGE = "com.victorgponce.linen.";
    private static final String MIXIN_SEGMENT = "mixin";
    private static final int MODULE_INDEX = 0;
    private static final int MIXIN_INDEX = 1;
    private static final int FEATURE_INDEX = 2;
    private static final int MINIMUM_SEGMENTS = 4;

    private MixinFeatureResolver() {
    }

    public static Optional<FeatureId> resolve(String mixinClassName) {
        if (!mixinClassName.startsWith(ROOT_PACKAGE)) {
            return Optional.empty();
        }
        String[] segments = mixinClassName.substring(ROOT_PACKAGE.length()).split("\\.");
        if (segments.length < MINIMUM_SEGMENTS || !segments[MIXIN_INDEX].equals(MIXIN_SEGMENT)) {
            return Optional.empty();
        }
        return Optional.of(new FeatureId(segments[MODULE_INDEX], segments[FEATURE_INDEX].replace('_', '-')));
    }
}
