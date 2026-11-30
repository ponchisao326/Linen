package com.victorgponce.linen.ticks;

// Paper patch 0938 Configurable max block and fluid ticks
public final class ScheduledTickBudgets {

    public static final int VANILLA_LIMIT = 65536;

    private ScheduledTickBudgets() {
    }

    public static int blockTicks() {
        return TicksFeatures.MAX_BLOCK_TICKS.get();
    }

    public static int fluidTicks() {
        return TicksFeatures.MAX_FLUID_TICKS.get();
    }
}
