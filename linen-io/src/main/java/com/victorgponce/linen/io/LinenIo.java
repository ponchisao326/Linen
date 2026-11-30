package com.victorgponce.linen.io;

import com.victorgponce.linen.common.feature.RuntimeFeatures;
import net.fabricmc.api.ModInitializer;

import java.util.List;

public final class LinenIo implements ModInitializer {

    @Override
    public void onInitialize() {
        RuntimeFeatures.installApplied(List.of(new UserCacheFlush(), new IncrementalPlayerSaves(), new UserCacheStopSave(), new PlayerSavingWarning()));
    }
}
