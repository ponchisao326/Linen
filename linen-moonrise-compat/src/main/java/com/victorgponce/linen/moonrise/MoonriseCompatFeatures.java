package com.victorgponce.linen.moonrise;

import com.victorgponce.linen.common.feature.Feature;
import com.victorgponce.linen.common.feature.FeatureCatalog;

import java.util.List;

public final class MoonriseCompatFeatures implements FeatureCatalog {

    private static final String MOONRISE = "moonrise";

    public static final Feature CHUNK_LEVEL_EVENTS = Feature.parity("moonrise.chunk-level-events", "fabric-api ServerChunkEvents CHUNK_LEVEL_TYPE_CHANGE under the Moonrise chunk system").requiring(MOONRISE);
    public static final Feature ATTACHMENT_INITIAL_SYNC = Feature.parity("moonrise.attachment-initial-sync", "fabric-api chunk attachment initial sync under the Moonrise player chunk loader").requiring(MOONRISE);
    public static final Feature VANILLA_UNLOAD_DELAY = Feature.parity("moonrise.vanilla-unload-delay", "Vanilla player chunk unload delay instead of the fork default").requiring(MOONRISE);

    @Override
    public List<Feature> features() {
        return List.of(CHUNK_LEVEL_EVENTS, ATTACHMENT_INITIAL_SYNC, VANILLA_UNLOAD_DELAY);
    }
}
