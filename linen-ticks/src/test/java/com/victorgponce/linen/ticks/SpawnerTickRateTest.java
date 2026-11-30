package com.victorgponce.linen.ticks;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SpawnerTickRateTest {

    private static final int TICKS = 6000;

    @Test
    void evaluatesEveryTickAndCountsDownByOneAtTheVanillaRate() {
        for (int countdown = -3; countdown < 4; countdown++) {
            for (int spawnDelay = -1; spawnDelay < 30; spawnDelay++) {
                assertEquals(SpawnerTickRate.EVALUATE, SpawnerTickRate.countdown(countdown, spawnDelay, 1));
            }
        }
        for (int spawnDelay = 1; spawnDelay < 900; spawnDelay++) {
            assertEquals(spawnDelay - 1, SpawnerTickRate.decrement(spawnDelay, 1));
        }
        assertEquals(1, TicksFeatures.MOB_SPAWNER_RATE.defaultValue());
    }

    @Test
    void disablesSpawnersAtMinusOneAndZero() {
        assertTrue(SpawnerTickRate.disabled(-1));
        assertTrue(SpawnerTickRate.disabled(0));
        assertFalse(SpawnerTickRate.disabled(1));
        assertFalse(SpawnerTickRate.disabled(4));
    }

    @Test
    void spawnsOnTheSameTicksAsThePaperCountdown() {
        Random random = new Random(47L);
        for (int rate = 1; rate <= 12; rate++) {
            long seed = random.nextLong();
            assertEquals(paperSpawnTicks(rate, seed), linenSpawnTicks(rate, seed), "rate " + rate);
        }
    }

    @Test
    void neverCountsBelowZeroSoAnNbtDelayOfMinusOneKeepsItsVanillaMeaning() {
        for (int rate = 1; rate <= 50; rate++) {
            for (int spawnDelay = 1; spawnDelay < 100; spawnDelay++) {
                assertTrue(SpawnerTickRate.decrement(spawnDelay, rate) >= 0);
            }
        }
    }

    @Test
    void picksUpALowerRateAfterAReloadWithinOneTick() {
        int countdown = 400;
        countdown = SpawnerTickRate.countdown(countdown, 20, 2);
        assertEquals(1, countdown);
        assertEquals(SpawnerTickRate.EVALUATE, SpawnerTickRate.countdown(countdown, 20, 2));
    }

    @Test
    void alwaysEvaluatesOnceTheSpawnDelayRunsOut() {
        assertEquals(SpawnerTickRate.EVALUATE, SpawnerTickRate.countdown(7, 0, 8));
        assertEquals(SpawnerTickRate.EVALUATE, SpawnerTickRate.countdown(7, -1, 8));
        assertEquals(6, SpawnerTickRate.countdown(7, 1, 8));
    }

    private static List<Integer> paperSpawnTicks(int rate, long seed) {
        Random random = new Random(seed);
        List<Integer> spawns = new ArrayList<>();
        int spawnDelay = 20;
        int tickDelay = 0;
        for (int tick = 0; tick < TICKS; tick++) {
            boolean nearPlayer = random.nextInt(10) != 0;
            int nextDelay = 200 + random.nextInt(601);
            if (spawnDelay > 0 && --tickDelay > 0) {
                continue;
            }
            tickDelay = rate;
            if (!nearPlayer) {
                continue;
            }
            if (spawnDelay < -tickDelay) {
                spawnDelay = nextDelay;
            }
            if (spawnDelay > 0) {
                spawnDelay -= tickDelay;
            } else {
                spawns.add(tick);
                spawnDelay = nextDelay;
            }
        }
        return spawns;
    }

    private static List<Integer> linenSpawnTicks(int rate, long seed) {
        Random random = new Random(seed);
        List<Integer> spawns = new ArrayList<>();
        int spawnDelay = 20;
        int countdown = 0;
        for (int tick = 0; tick < TICKS; tick++) {
            boolean nearPlayer = random.nextInt(10) != 0;
            int nextDelay = 200 + random.nextInt(601);
            int next = SpawnerTickRate.countdown(countdown, spawnDelay, rate);
            if (next != SpawnerTickRate.EVALUATE) {
                countdown = next;
                continue;
            }
            countdown = rate;
            if (!nearPlayer) {
                continue;
            }
            if (spawnDelay == -1) {
                spawnDelay = nextDelay;
            }
            if (spawnDelay > 0) {
                spawnDelay = SpawnerTickRate.decrement(spawnDelay, countdown);
            } else {
                spawns.add(tick);
                spawnDelay = nextDelay;
            }
        }
        return spawns;
    }
}
