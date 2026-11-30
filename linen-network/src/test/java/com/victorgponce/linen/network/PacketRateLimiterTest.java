package com.victorgponce.linen.network;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PacketRateLimiterTest {

    private static final long SECOND = 1_000_000_000L;
    private static final PacketLimit PAPER_ALL = new PacketLimit(7.0, 500.0, true);
    private static final PacketLimit PAPER_PLACE_RECIPE = new PacketLimit(4.0, 5.0, false);
    private static final PacketLimit DISABLED = new PacketLimit(0.0, 500.0, true);
    private static final String PLACE_RECIPE = "minecraft:place_recipe";
    private static final String MOVE = "minecraft:move_player_pos";

    @Test
    void kicksOnceTheGlobalRateIsReachedAndDropsEverythingAfter() {
        PacketRateLimiter limiter = new PacketRateLimiter();
        for (int i = 0; i < 3499; i++) {
            assertEquals(PacketRateLimiter.Verdict.PASS, limiter.accept(PAPER_ALL, MOVE, null, 0));
        }

        assertEquals(PacketRateLimiter.Verdict.KICK, limiter.accept(PAPER_ALL, MOVE, null, 0));
        assertEquals(PacketRateLimiter.Verdict.DROP, limiter.accept(PAPER_ALL, MOVE, null, 10 * SECOND));
    }

    @Test
    void forgetsPacketsOutsideTheGlobalWindow() {
        PacketRateLimiter limiter = new PacketRateLimiter();
        for (int i = 0; i < 3499; i++) {
            limiter.accept(PAPER_ALL, MOVE, null, 0);
        }

        assertEquals(PacketRateLimiter.Verdict.PASS, limiter.accept(PAPER_ALL, MOVE, null, 7 * SECOND + 1));
    }

    @Test
    void dropsOnlyTheLimitedTypeAndRecoversAfterItsWindow() {
        PacketRateLimiter limiter = new PacketRateLimiter();
        for (int i = 0; i < 19; i++) {
            assertEquals(PacketRateLimiter.Verdict.PASS, limiter.accept(PAPER_ALL, PLACE_RECIPE, PAPER_PLACE_RECIPE, 0));
        }

        assertEquals(PacketRateLimiter.Verdict.DROP, limiter.accept(PAPER_ALL, PLACE_RECIPE, PAPER_PLACE_RECIPE, 0));
        assertEquals(PacketRateLimiter.Verdict.PASS, limiter.accept(PAPER_ALL, MOVE, null, 0));
        assertEquals(PacketRateLimiter.Verdict.PASS, limiter.accept(PAPER_ALL, PLACE_RECIPE, PAPER_PLACE_RECIPE, 4 * SECOND + 1));
    }

    @Test
    void kicksWhenTheTypeLimitAsksForIt() {
        PacketRateLimiter limiter = new PacketRateLimiter();
        PacketLimit kicking = new PacketLimit(4.0, 5.0, true);
        for (int i = 0; i < 19; i++) {
            limiter.accept(PAPER_ALL, PLACE_RECIPE, kicking, 0);
        }

        assertEquals(PacketRateLimiter.Verdict.KICK, limiter.accept(PAPER_ALL, PLACE_RECIPE, kicking, 0));
        assertEquals(PacketRateLimiter.Verdict.DROP, limiter.accept(PAPER_ALL, MOVE, null, 0));
    }

    @Test
    void ignoresLimitsWithoutAPositiveIntervalAndRate() {
        PacketRateLimiter limiter = new PacketRateLimiter();
        PacketLimit noRate = new PacketLimit(4.0, 0.0, true);
        for (int i = 0; i < 10000; i++) {
            assertEquals(PacketRateLimiter.Verdict.PASS, limiter.accept(DISABLED, PLACE_RECIPE, noRate, 0));
        }
    }

    @Test
    void restartsTheWindowWhenTheIntervalIsReloaded() {
        PacketRateLimiter limiter = new PacketRateLimiter();
        for (int i = 0; i < 3499; i++) {
            limiter.accept(PAPER_ALL, MOVE, null, 0);
        }

        assertEquals(PacketRateLimiter.Verdict.PASS, limiter.accept(new PacketLimit(14.0, 500.0, true), MOVE, null, 0));
    }
}
