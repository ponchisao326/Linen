package com.victorgponce.linen.natives;

import com.victorgponce.linen.common.feature.Feature;
import com.victorgponce.linen.common.feature.FeatureCatalog;

import java.util.List;

public final class NativesFeatures implements FeatureCatalog {

    public static final Feature VELOCITY_COMPRESSION = Feature.parity("natives.velocity-compression", "Paper patch 0996 Use Velocity compression and cipher natives", "krypton");
    public static final Feature VELOCITY_CIPHER = Feature.parity("natives.velocity-cipher", "Paper patch 0996 Use Velocity compression and cipher natives", "krypton");

    @Override
    public List<Feature> features() {
        return List.of(VELOCITY_COMPRESSION, VELOCITY_CIPHER);
    }
}
