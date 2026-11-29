package com.victorgponce.linen.moonrise;

import com.victorgponce.linen.common.Linen;
import net.fabricmc.api.ModInitializer;

public final class LinenMoonriseCompat implements ModInitializer {

    @Override
    public void onInitialize() {
        if (Linen.DEBUG) {
            ChunkLevelEventCounter.register();
        }
    }
}
