package com.victorgponce.linen.natives;

import com.victorgponce.linen.common.feature.RuntimeFeatures;
import net.fabricmc.api.ModInitializer;

import java.util.List;

public final class LinenNatives implements ModInitializer {

    @Override
    public void onInitialize() {
        RuntimeFeatures.installApplied(List.of(
                new NativeProbe(NativesFeatures.VELOCITY_COMPRESSION, NativeCompression::report),
                new NativeProbe(NativesFeatures.VELOCITY_CIPHER, NativeEncryption::report)));
    }
}
