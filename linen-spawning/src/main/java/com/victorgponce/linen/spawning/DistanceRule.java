package com.victorgponce.linen.spawning;

// Spigot patch 0007 View Distance in SpigotWorldConfig
public final class DistanceRule {

    public static final int USE_SERVER_PROPERTIES = 0;
    public static final int MAX_DISTANCE = 32;
    private static final int MIN_VIEW_DISTANCE = 3;

    private DistanceRule() {
    }

    public static int viewDistance(int configured, int global) {
        if (configured <= USE_SERVER_PROPERTIES) {
            return global;
        }
        return Math.max(Math.min(configured, MAX_DISTANCE), MIN_VIEW_DISTANCE);
    }

    public static int simulationDistance(int configured, int global) {
        return configured <= USE_SERVER_PROPERTIES ? global : configured;
    }
}
