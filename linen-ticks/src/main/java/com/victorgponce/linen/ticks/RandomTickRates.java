package com.victorgponce.linen.ticks;

// Paper patch 0084 Configurable random tick rates for blocks
public final class RandomTickRates {

    public static final int VANILLA_RATE = 1;

    private RandomTickRates() {
    }

    public static boolean skipsFarmland(int moisture, int tick, int positionHash) {
        return skips(rateForMoisture(moisture, TicksFeatures.WET_FARMLAND_RATE.get(), TicksFeatures.DRY_FARMLAND_RATE.get()), tick, positionHash);
    }

    public static boolean skipsGrassSpread(int tick, int positionHash) {
        return skips(TicksFeatures.GRASS_SPREAD_RATE.get(), tick, positionHash);
    }

    static int rateForMoisture(int moisture, int wetRate, int dryRate) {
        return moisture > 0 ? wetRate : dryRate;
    }

    static boolean skips(int rate, int tick, int positionHash) {
        return rate != VANILLA_RATE && (rate < VANILLA_RATE || (tick + positionHash) % rate != 0);
    }
}
