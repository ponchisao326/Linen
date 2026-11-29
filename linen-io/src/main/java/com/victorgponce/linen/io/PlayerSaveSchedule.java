package com.victorgponce.linen.io;

import java.util.ArrayList;
import java.util.List;
import java.util.function.ToLongFunction;

// Paper patch 1030 Incremental chunk and player saving
public final class PlayerSaveSchedule {

    public static final long INTERVAL_TICKS = 6000;
    private static final int TICKS_TO_CATCH_UP = 300;

    private PlayerSaveSchedule() {
    }

    public static <P> List<P> due(List<P> players, ToLongFunction<P> lastSaveTick, long now) {
        int budget = Math.max(1, (players.size() + TICKS_TO_CATCH_UP - 1) / TICKS_TO_CATCH_UP);
        List<P> due = new ArrayList<>(budget);
        for (P player : players) {
            if (now - lastSaveTick.applyAsLong(player) >= INTERVAL_TICKS) {
                due.add(player);
                if (due.size() == budget) {
                    break;
                }
            }
        }
        return due;
    }
}
