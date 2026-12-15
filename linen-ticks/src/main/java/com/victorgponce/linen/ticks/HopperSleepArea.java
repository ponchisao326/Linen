package com.victorgponce.linen.ticks;

public final class HopperSleepArea {

    static final double MARGIN = 0.01;
    static final double BOTTOM = 11.0 / 16.0;
    static final double TOP = 2.0;

    private HopperSleepArea() {
    }

    public static long columnKey(int x, int z) {
        return (long) x & 0xFFFFFFFFL | ((long) z & 0xFFFFFFFFL) << 32;
    }

    public static int firstColumn(double min) {
        return (int) Math.ceil(min - MARGIN) - 1;
    }

    public static int lastColumn(double max) {
        return (int) Math.floor(max + MARGIN);
    }

    public static boolean reachesHeight(int hopperY, double minY, double maxY) {
        return hopperY + BOTTOM - MARGIN <= maxY && hopperY + TOP + MARGIN >= minY;
    }
}
