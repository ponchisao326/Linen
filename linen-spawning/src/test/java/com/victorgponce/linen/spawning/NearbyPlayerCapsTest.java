package com.victorgponce.linen.spawning;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NearbyPlayerCapsTest {

    private static final int CATEGORIES = 3;
    private static final int MONSTER = 0;
    private static final int CREATURE = 1;
    private static final int MONSTER_LIMIT = 70;
    private static final double CENTER = 8.0;
    private static final double RANGE = 128.0;
    private static final double RANGE_SQUARED = RANGE * RANGE;
    private static final double JUST_INSIDE = 0.001;
    private static final int BLOCKS_PER_CHUNK = 16;
    private static final long SEED = 90_210L;
    private static final int ROUNDS = 300;
    private static final int OPERATIONS = 400;
    private static final int MAX_PLAYERS = 8;
    private static final int AREA_CHUNKS = 14;
    private static final double PLAYER_AREA_BLOCKS = 240.0;
    private static final double SPECTATOR_CHANCE = 0.2;

    @Test
    void aPlayerExactly128BlocksFromTheChunkCenterIsNotNearby() {
        assertFalse(single(CENTER + RANGE, CENTER).canSpawn(0, 0, MONSTER, MONSTER_LIMIT));
        assertFalse(single(CENTER, CENTER - RANGE).canSpawn(0, 0, MONSTER, MONSTER_LIMIT));
        assertTrue(single(CENTER + RANGE - JUST_INSIDE, CENTER).canSpawn(0, 0, MONSTER, MONSTER_LIMIT));
        assertTrue(single(CENTER, CENTER - RANGE + JUST_INSIDE).canSpawn(0, 0, MONSTER, MONSTER_LIMIT));
    }

    @Test
    void theRangeIsEuclideanNotSquare() {
        double diagonal = RANGE / Math.sqrt(2);
        assertTrue(single(CENTER + diagonal - JUST_INSIDE, CENTER + diagonal - JUST_INSIDE).canSpawn(0, 0, MONSTER, MONSTER_LIMIT));
        assertFalse(single(CENTER + diagonal + JUST_INSIDE, CENTER + diagonal + JUST_INSIDE).canSpawn(0, 0, MONSTER, MONSTER_LIMIT));
    }

    @Test
    void spectatorsNeverAllowOrLimitSpawning() {
        NearbyPlayerCaps onlySpectator = new NearbyPlayerCaps(new double[] {CENTER}, new double[] {CENTER}, new boolean[] {true}, 1, CATEGORIES);
        assertFalse(onlySpectator.canSpawn(0, 0, MONSTER, MONSTER_LIMIT));

        NearbyPlayerCaps mixed = new NearbyPlayerCaps(new double[] {CENTER, CENTER}, new double[] {CENTER, CENTER}, new boolean[] {true, false}, 2, CATEGORIES);
        mixed.addMob(0, 0, CREATURE);
        assertFalse(mixed.canSpawn(0, 0, CREATURE, 1));
        assertTrue(mixed.canSpawn(0, 0, CREATURE, 2));
    }

    @Test
    void aChunkWithoutNearbyPlayersCannotSpawn() {
        assertFalse(new NearbyPlayerCaps(new double[0], new double[0], new boolean[0], 0, CATEGORIES).canSpawn(0, 0, MONSTER, MONSTER_LIMIT));
        assertFalse(single(CENTER, CENTER).canSpawn(9, 0, MONSTER, MONSTER_LIMIT));
    }

    @Test
    void aNearbyPlayerWithNoCountedMobAllowsSpawningWhateverTheLimit() {
        NearbyPlayerCaps caps = single(CENTER, CENTER);
        assertTrue(caps.canSpawn(0, 0, CREATURE, 0));
        assertTrue(caps.canSpawn(0, 0, CREATURE, -1));

        caps.addMob(0, 0, MONSTER);

        assertFalse(caps.canSpawn(0, 0, CREATURE, 0));
        assertTrue(caps.canSpawn(0, 0, CREATURE, 1));
    }

    @Test
    void aMobCountsForEveryNearbyPlayer() {
        double east = CENTER + 10 * BLOCKS_PER_CHUNK;
        NearbyPlayerCaps caps = new NearbyPlayerCaps(new double[] {CENTER, east}, new double[] {CENTER, CENTER}, new boolean[] {false, false}, 2, CATEGORIES);

        caps.addMob(5, 0, CREATURE);
        caps.addMob(5, 0, CREATURE);

        assertFalse(caps.canSpawn(-5, 0, CREATURE, 2));
        assertTrue(caps.canSpawn(-5, 0, CREATURE, 3));
        assertFalse(caps.canSpawn(15, 0, CREATURE, 2));
        assertTrue(caps.canSpawn(15, 0, CREATURE, 3));
        assertTrue(caps.canSpawn(-5, 0, MONSTER, 1));
    }

    @Test
    void anyNearbyPlayerWithRoomAllowsSpawning() {
        double east = CENTER + 10 * BLOCKS_PER_CHUNK;
        NearbyPlayerCaps caps = new NearbyPlayerCaps(new double[] {CENTER, east}, new double[] {CENTER, CENTER}, new boolean[] {false, false}, 2, CATEGORIES);

        caps.addMob(-3, 0, CREATURE);
        caps.addMob(-3, 0, CREATURE);

        assertTrue(caps.canSpawn(5, 0, CREATURE, 2));
        assertFalse(caps.canSpawn(-5, 0, CREATURE, 2));
    }

    @Test
    void matchesTheVanillaRulesOnRandomInput() {
        Random random = new Random(SEED);
        int spawnChecks = 0;
        int allowed = 0;
        for (int round = 0; round < ROUNDS; round++) {
            int players = random.nextInt(MAX_PLAYERS + 1);
            double[] x = new double[players];
            double[] z = new double[players];
            boolean[] spectator = new boolean[players];
            for (int i = 0; i < players; i++) {
                x[i] = random.nextDouble(-PLAYER_AREA_BLOCKS, PLAYER_AREA_BLOCKS);
                z[i] = random.nextDouble(-PLAYER_AREA_BLOCKS, PLAYER_AREA_BLOCKS);
                spectator[i] = random.nextDouble() < SPECTATOR_CHANCE;
            }
            NearbyPlayerCaps caps = new NearbyPlayerCaps(x, z, spectator, players, CATEGORIES);
            VanillaCaps vanilla = new VanillaCaps(x, z, spectator);
            for (int operation = 0; operation < OPERATIONS; operation++) {
                int chunkX = random.nextInt(-AREA_CHUNKS, AREA_CHUNKS + 1);
                int chunkZ = random.nextInt(-AREA_CHUNKS, AREA_CHUNKS + 1);
                int category = random.nextInt(CATEGORIES);
                if (random.nextBoolean()) {
                    caps.addMob(chunkX, chunkZ, category);
                    vanilla.addMob(chunkX, chunkZ, category);
                } else {
                    int limit = random.nextInt(-1, 5);
                    boolean expected = vanilla.canSpawn(chunkX, chunkZ, category, limit);
                    assertEquals(expected, caps.canSpawn(chunkX, chunkZ, category, limit));
                    spawnChecks++;
                    allowed += expected ? 1 : 0;
                }
            }
        }
        assertTrue(allowed > 0);
        assertTrue(allowed < spawnChecks);
    }

    private static NearbyPlayerCaps single(double x, double z) {
        return new NearbyPlayerCaps(new double[] {x}, new double[] {z}, new boolean[] {false}, 1, CATEGORIES);
    }

    private static final class VanillaCaps {

        private final double[] x;
        private final double[] z;
        private final boolean[] spectator;
        private final Map<Integer, int[]> counts = new HashMap<>();

        private VanillaCaps(double[] x, double[] z, boolean[] spectator) {
            this.x = x;
            this.z = z;
            this.spectator = spectator;
        }

        void addMob(int chunkX, int chunkZ, int category) {
            for (int player : this.near(chunkX, chunkZ)) {
                this.counts.computeIfAbsent(player, key -> new int[CATEGORIES])[category]++;
            }
        }

        boolean canSpawn(int chunkX, int chunkZ, int category, int limit) {
            for (int player : this.near(chunkX, chunkZ)) {
                int[] counted = this.counts.get(player);
                if (counted == null || counted[category] < limit) {
                    return true;
                }
            }
            return false;
        }

        private List<Integer> near(int chunkX, int chunkZ) {
            List<Integer> near = new ArrayList<>();
            for (int player = 0; player < this.x.length; player++) {
                double dx = chunkX * BLOCKS_PER_CHUNK + CENTER - this.x[player];
                double dz = chunkZ * BLOCKS_PER_CHUNK + CENTER - this.z[player];
                if (!this.spectator[player] && dx * dx + dz * dz < RANGE_SQUARED) {
                    near.add(player);
                }
            }
            return near;
        }
    }
}
