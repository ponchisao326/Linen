package com.victorgponce.linen.limits;

// Spigot patch 0022 Arrow Despawn Rate and Paper patch 0071 Configurable Non Player Arrow Despawn Rate
public final class ArrowDespawnRates {

    public static final int UNSET = -1;
    public static final int MAX_RATE = Short.MAX_VALUE;

    private ArrowDespawnRates() {
    }

    public static int byType(boolean trident, int arrowRate, int tridentRate) {
        return trident && tridentRate >= 0 ? tridentRate : arrowRate;
    }

    public static int byPickup(boolean disallowed, boolean creativeOnly, int nonPlayerRate, int creativeRate) {
        if (creativeOnly) {
            return creativeRate;
        }
        return disallowed ? nonPlayerRate : UNSET;
    }

    public static int threshold(int vanilla, int pickupRate, int typeRate) {
        if (pickupRate >= 0) {
            return pickupRate;
        }
        return typeRate >= 0 ? typeRate : vanilla;
    }
}
