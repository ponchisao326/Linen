package com.victorgponce.linen.spawning;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MobCapLedgerTest {

    private static final int CATEGORIES = 3;
    private static final int MONSTER = 0;
    private static final int CREATURE = 1;
    private static final int MONSTER_LIMIT = 70;
    private static final int CREATURE_LIMIT = 10;
    private static final int RADIUS = 4;

    @Test
    void countsAMobForEveryPlayerWhoseSquareContainsItsChunk() {
        MobCapLedger ledger = ledger(new int[] {0, 6, 40}, new int[] {0, 0, 40});

        ledger.addMob(3, 0, MONSTER);
        ledger.addMob(5, 1, MONSTER);
        ledger.addMob(40, 44, CREATURE);

        assertEquals(1, ledger.count(0, MONSTER));
        assertEquals(2, ledger.count(1, MONSTER));
        assertEquals(0, ledger.count(2, MONSTER));
        assertEquals(1, ledger.count(2, CREATURE));
        assertEquals(0, ledger.count(0, CREATURE));
    }

    @Test
    void roomIsTheSmallestRoomAmongPlayersInRange() {
        MobCapLedger ledger = ledger(new int[] {0, 6}, new int[] {0, 0});
        for (int i = 0; i < 4; i++) {
            ledger.addMob(8, 0, CREATURE);
        }
        ledger.addMob(0, 0, CREATURE);

        assertEquals(CREATURE_LIMIT - 1, ledger.room(-2, 0, CREATURE, CREATURE_LIMIT));
        assertEquals(CREATURE_LIMIT - 4, ledger.room(3, 0, CREATURE, CREATURE_LIMIT));
        assertEquals(CREATURE_LIMIT - 4, ledger.room(10, 0, CREATURE, CREATURE_LIMIT));
        assertEquals(MONSTER_LIMIT, ledger.room(3, 0, MONSTER, MONSTER_LIMIT));
    }

    @Test
    void aChunkWithoutPlayersInRangeHasNoRoom() {
        MobCapLedger ledger = ledger(new int[] {0}, new int[] {0});

        assertEquals(0, ledger.room(RADIUS + 1, 0, MONSTER, MONSTER_LIMIT));
        assertEquals(0, ledger(new int[0], new int[0]).room(0, 0, MONSTER, MONSTER_LIMIT));
    }

    @Test
    void aFullPlayerBlocksSpawningEvenIfAnotherHasRoom() {
        MobCapLedger ledger = ledger(new int[] {0, 4}, new int[] {0, 0});
        for (int i = 0; i < CREATURE_LIMIT; i++) {
            ledger.addMob(-3, 0, CREATURE);
        }

        assertEquals(0, ledger.room(2, 0, CREATURE, CREATURE_LIMIT));
        assertEquals(CREATURE_LIMIT, ledger.room(8, 0, CREATURE, CREATURE_LIMIT));
    }

    @Test
    void spawnsCountedAfterARoomQueryShrinkTheNextQuery() {
        MobCapLedger ledger = ledger(new int[] {0, 30}, new int[] {0, 30});

        assertEquals(CREATURE_LIMIT, ledger.room(1, 1, CREATURE, CREATURE_LIMIT));
        assertEquals(CREATURE_LIMIT, ledger.room(30, 30, CREATURE, CREATURE_LIMIT));
        ledger.addMob(1, 1, CREATURE);
        ledger.addMob(1, 1, CREATURE);
        assertEquals(CREATURE_LIMIT - 2, ledger.room(1, 1, CREATURE, CREATURE_LIMIT));
        assertEquals(CREATURE_LIMIT, ledger.room(30, 30, CREATURE, CREATURE_LIMIT));
        assertEquals(CREATURE_LIMIT - 2, ledger.room(1, 1, CREATURE, CREATURE_LIMIT));
    }

    @Test
    void roomCanBeNegativeWhenAPlayerIsOverTheLimit() {
        MobCapLedger ledger = ledger(new int[] {0}, new int[] {0});
        for (int i = 0; i < CREATURE_LIMIT + 3; i++) {
            ledger.addMob(0, 0, CREATURE);
        }

        assertEquals(-3, ledger.room(0, 0, CREATURE, CREATURE_LIMIT));
    }

    private static MobCapLedger ledger(int[] chunkX, int[] chunkZ) {
        return new MobCapLedger(new ChunkSquareIndex(chunkX, chunkZ, chunkX.length, RADIUS), chunkX.length, CATEGORIES);
    }
}
