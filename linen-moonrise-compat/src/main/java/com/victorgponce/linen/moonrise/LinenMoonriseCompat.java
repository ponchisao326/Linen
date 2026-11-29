package com.victorgponce.linen.moonrise;

import net.fabricmc.api.ModInitializer;

public final class LinenMoonriseCompat implements ModInitializer {

    private static final String DEBUG_PROPERTY = "linen.debug";

    @Override
    public void onInitialize() {
        if (Boolean.getBoolean(DEBUG_PROPERTY)) {
            ChunkLevelEventCounter.register();
        }
    }
}
