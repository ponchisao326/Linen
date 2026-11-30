package com.victorgponce.linen.chunkload;

import java.util.function.Supplier;

// Paper patch 0334 Don't move existing players to world spawn
public final class SpawnAdjustSkip {

    private static final ThreadLocal<Boolean> SKIPPING = ThreadLocal.withInitial(() -> Boolean.FALSE);

    private SpawnAdjustSkip() {
    }

    public static boolean active() {
        return SKIPPING.get();
    }

    public static <T> T during(Supplier<T> construction) {
        Boolean previous = SKIPPING.get();
        SKIPPING.set(Boolean.TRUE);
        try {
            return construction.get();
        } finally {
            SKIPPING.set(previous);
        }
    }
}
