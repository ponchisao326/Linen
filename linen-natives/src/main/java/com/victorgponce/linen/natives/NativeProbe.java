package com.victorgponce.linen.natives;

import com.victorgponce.linen.common.feature.Feature;
import com.victorgponce.linen.common.feature.RuntimeFeature;

public record NativeProbe(Feature feature, Runnable report) implements RuntimeFeature {

    @Override
    public void install() {
        this.report.run();
    }
}
