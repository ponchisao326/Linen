package com.victorgponce.linen.ticks;

// Spigot patch 0014 Hopper Customisations
public final class HopperTimings {

    public static final int VANILLA_TRANSFER_TICKS = 8;
    public static final int VANILLA_CHECK_TICKS = 1;
    public static final int KEEP_COOLDOWN = 0;

    private HopperTimings() {
    }

    public static int checkCooldown(boolean moved, int ticksPerCheck) {
        return !moved && ticksPerCheck > VANILLA_CHECK_TICKS ? ticksPerCheck : KEEP_COOLDOWN;
    }

    public static int destinationCooldown(int vanillaCooldown, int ticksPerTransfer) {
        return vanillaCooldown - VANILLA_TRANSFER_TICKS + ticksPerTransfer;
    }
}
