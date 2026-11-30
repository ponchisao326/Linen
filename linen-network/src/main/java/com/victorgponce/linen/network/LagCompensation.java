package com.victorgponce.linen.network;

// Paper patch 1026 Lag compensation ticks in ServerPlayerGameMode and LivingEntity
public final class LagCompensation {

    public static final long NOT_SEEN = -1L;
    public static final int NOT_TIMED = -1;

    private static final int LAST_USE_TICK = 1;

    private LagCompensation() {
    }

    public static int missedGameTicks(long lastSeenLagTick, long lagTick) {
        if (lastSeenLagTick == NOT_SEEN || lagTick - lastSeenLagTick <= 1) {
            return 0;
        }
        return (int) Math.min(lagTick - lastSeenLagTick - 1, Integer.MAX_VALUE);
    }

    public static int remainingUseTicks(int remaining, long startNanos, int totalTicks, long nowNanos, long nanosPerTick) {
        boolean overdue = totalTicks != NOT_TIMED && nowNanos - startNanos > (1L + totalTicks) * nanosPerTick;
        return overdue ? LAST_USE_TICK : remaining;
    }
}
