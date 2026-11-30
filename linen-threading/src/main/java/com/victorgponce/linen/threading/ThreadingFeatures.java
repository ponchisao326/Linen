package com.victorgponce.linen.threading;

import com.victorgponce.linen.common.feature.Feature;
import com.victorgponce.linen.common.feature.FeatureCatalog;
import com.victorgponce.linen.common.feature.Setting;

import java.util.List;

public final class ThreadingFeatures implements FeatureCatalog {

    public static final Setting<Integer> REPORT_INTERVAL_SECONDS = Setting.integer("report-interval-seconds", 60, 1, 86400);
    public static final Setting<Integer> STACK_FRAMES = Setting.integer("stack-frames", 12, 1, 128);
    public static final Setting<Integer> EARLY_WARNING_DELAY = Setting.integer("early-warning-delay", 10000, 2000, 3600000);
    public static final Setting<Integer> EARLY_WARNING_EVERY = Setting.integer("early-warning-every", 5000, 1000, 3600000);

    public static final Feature THREAD_CHECKS = Feature.behavior("threading.thread-checks", "Folia patch 0003 Threaded Regions TickThread checks and Paper patch 0597 Improve and expand AsyncCatcher").withSettings(REPORT_INTERVAL_SECONDS, STACK_FRAMES);
    public static final Feature TICK_WATCHDOG = Feature.parity("threading.tick-watchdog", "Folia patch 0019 Add watchdog thread and Paper patch 0226 Add Early Warning Feature to WatchDog").withSettings(EARLY_WARNING_DELAY, EARLY_WARNING_EVERY);
    public static final Feature TICK_STATISTICS = Feature.parity("threading.tick-statistics", "Folia patch 0003 Threaded Regions TickData and TickTime");

    @Override
    public List<Feature> features() {
        return List.of(THREAD_CHECKS, TICK_WATCHDOG, TICK_STATISTICS);
    }
}
