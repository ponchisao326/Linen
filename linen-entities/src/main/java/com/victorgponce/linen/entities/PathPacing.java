package com.victorgponce.linen.entities;

public final class PathPacing {

    public static final long NEVER = Long.MIN_VALUE;

    private PathPacing() {
    }

    public static boolean defers(long now, long previousRequest, boolean pendingPath, int minGapTicks) {
        return !pendingPath && (previousRequest == NEVER || now - previousRequest >= minGapTicks);
    }
}
