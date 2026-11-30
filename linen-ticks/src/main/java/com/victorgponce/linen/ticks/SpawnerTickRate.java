package com.victorgponce.linen.ticks;

// Paper patch 0047 Configurable mob spawner tick rate
public final class SpawnerTickRate {

    public static final int VANILLA_RATE = 1;
    public static final int DISABLED_RATE = -1;
    public static final int EVALUATE = 0;

    private SpawnerTickRate() {
    }

    public static int rate() {
        return TicksFeatures.MOB_SPAWNER_RATE.get();
    }

    public static boolean disabled(int rate) {
        return rate < VANILLA_RATE;
    }

    public static int countdown(int countdown, int spawnDelay, int rate) {
        int remaining = Math.min(countdown, rate) - 1;
        return spawnDelay > 0 && remaining > 0 ? remaining : EVALUATE;
    }

    public static int decrement(int spawnDelay, int rate) {
        return Math.max(0, spawnDelay - rate);
    }
}
