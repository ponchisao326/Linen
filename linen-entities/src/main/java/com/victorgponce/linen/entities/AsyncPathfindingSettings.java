package com.victorgponce.linen.entities;

import com.victorgponce.linen.common.feature.Setting;

public final class AsyncPathfindingSettings {

    public static final Setting<Integer> THREADS = Setting.integer("threads", 0, 0, 16);
    public static final Setting<Integer> MAX_QUEUED = Setting.integer("max-queued", 1024, 16, 65536);
    public static final Setting<Integer> MAX_WAIT_MILLIS = Setting.integer("max-wait-millis", 50, 1, 1000);
    public static final Setting<Integer> MIN_GAP_TICKS = Setting.integer("min-gap-ticks", 3, 1, 200);
    public static final Setting<Boolean> ALLOW_DYNAMIC_NODE_PROVIDERS = Setting.flag("allow-dynamic-node-providers", false);

    private AsyncPathfindingSettings() {
    }

    public static Setting<?>[] all() {
        return new Setting<?>[] {THREADS, MAX_QUEUED, MAX_WAIT_MILLIS, MIN_GAP_TICKS, ALLOW_DYNAMIC_NODE_PROVIDERS};
    }

    public static int workerThreads() {
        int configured = THREADS.get();
        return configured > 0 ? configured : Math.max(1, Runtime.getRuntime().availableProcessors() / 4);
    }
}
