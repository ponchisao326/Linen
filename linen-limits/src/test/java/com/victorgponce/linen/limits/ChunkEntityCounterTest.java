package com.victorgponce.linen.limits;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ChunkEntityCounterTest {

    private record FakeEntity(String type, int order) {
    }

    @Test
    void keepsTheFirstEntitiesOfEachLimitedTypeInChunkOrder() {
        List<FakeEntity> chunk = List.of(new FakeEntity("arrow", 0), new FakeEntity("zombie", 1), new FakeEntity("arrow", 2), new FakeEntity("experience_orb", 3), new FakeEntity("arrow", 4), new FakeEntity("arrow", 5), new FakeEntity("experience_orb", 6), new FakeEntity("zombie", 7));
        ChunkEntityCounter<String> counter = new ChunkEntityCounter<>(Map.of("arrow", 2, "experience_orb", 1));

        List<FakeEntity> kept = counter.keep(chunk, FakeEntity::type);

        assertEquals(List.of(0, 1, 2, 3, 7), kept.stream().map(FakeEntity::order).toList());
        assertEquals(3, counter.dropped());
    }

    @Test
    void returnsTheSameListWhenNothingIsOverTheLimit() {
        List<FakeEntity> chunk = List.of(new FakeEntity("arrow", 0), new FakeEntity("snowball", 1));
        ChunkEntityCounter<String> counter = new ChunkEntityCounter<>(Map.of("arrow", 1, "snowball", 5));

        assertSame(chunk, counter.keep(chunk, FakeEntity::type));
        assertEquals(0, counter.dropped());
    }

    @Test
    void zeroDropsEveryEntityOfThatTypeAndNegativeOrUnknownTypesPass() {
        Map<String, Integer> limits = new HashMap<>();
        limits.put("ender_pearl", 0);
        limits.put("fireball", -1);
        ChunkEntityCounter<String> counter = new ChunkEntityCounter<>(limits);

        assertFalse(counter.admit("ender_pearl"));
        assertFalse(counter.admit("ender_pearl"));
        for (int i = 0; i < 1000; i++) {
            assertTrue(counter.admit("fireball"));
            assertTrue(counter.admit("pig"));
            assertTrue(counter.admit(null));
        }
        assertEquals(2, counter.dropped());
    }

    @Test
    void eachChunkGetsItsOwnCount() {
        Map<String, Integer> limits = Map.of("snowball", 3);
        List<FakeEntity> chunk = List.of(new FakeEntity("snowball", 0), new FakeEntity("snowball", 1), new FakeEntity("snowball", 2), new FakeEntity("snowball", 3), new FakeEntity("snowball", 4));

        List<FakeEntity> first = new ChunkEntityCounter<>(limits).keep(chunk, FakeEntity::type);
        List<FakeEntity> second = new ChunkEntityCounter<>(limits).keep(chunk, FakeEntity::type);

        assertEquals(3, first.size());
        assertEquals(first, second);
    }
}
