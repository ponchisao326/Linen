package com.victorgponce.linen.entities;

import com.google.gson.JsonElement;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.minecraft.world.entity.ai.gossip.GossipContainer;
import net.minecraft.world.entity.ai.gossip.GossipType;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GossipListsTest {

    private static final int TARGETS = 24;
    private static final GossipType[] TYPES = GossipType.values();

    @Test
    void entryFactoryReachesTheGossipEntryRecord() {
        assertTrue(GossipEntries.available());
        Object entry = GossipEntries.create(new UUID(1L, 2L), GossipType.TRADING, 7);
        assertTrue(entry.getClass().isRecord());
        assertEquals(GossipContainer.class, entry.getClass().getEnclosingClass());
    }

    @Test
    void unpackGivesTheVanillaFlatMapListInOrder() throws Exception {
        GossipContainer container = gossipsWithZeroAndNegativeValues();
        List<?> vanilla = vanillaUnpack(container);
        List<Object> loops = GossipLists.unpack(gossips(container), GossipListsTest::values, GossipEntries::create);
        assertEquals(vanilla, loops);
        assertTrue(vanilla.size() > TARGETS * 2);
    }

    @Test
    void theFixtureSeparatesIteratorOrderFromStreamOrder() throws Exception {
        GossipContainer container = gossipsWithZeroAndNegativeValues();
        List<Object> iteratorOrder = new ArrayList<>();
        for (Map.Entry<UUID, Object> target : gossips(container).entrySet()) {
            for (Object2IntMap.Entry<GossipType> value : values(target.getValue()).object2IntEntrySet()) {
                iteratorOrder.add(GossipEntries.create(target.getKey(), value.getKey(), value.getIntValue()));
            }
        }
        assertNotEquals(vanillaUnpack(container), iteratorOrder);
    }

    @Test
    void unpackOfAFakeGossipSetMatchesTheStreamLogic() {
        Map<UUID, Object2IntMap<GossipType>> fake = new HashMap<>();
        for (int target = 0; target < TARGETS; target++) {
            Object2IntMap<GossipType> values = new Object2IntOpenHashMap<>();
            for (int type = 0; type < TYPES.length; type++) {
                values.put(TYPES[(type + target) % TYPES.length], (target * 7 + type * 3) % 5 - 1);
            }
            fake.put(new UUID(target * 31L, target), values);
        }
        List<Object> streams = fake.entrySet().stream().flatMap(entry -> entry.getValue().object2IntEntrySet().stream().map(value -> GossipEntries.create(entry.getKey(), value.getKey(), value.getIntValue()))).toList();
        assertEquals(streams, GossipLists.unpack(fake, values -> values, GossipEntries::create));
    }

    @Test
    void unpackedListIsUnmodifiableLikeStreamToList() throws Exception {
        List<Object> loops = GossipLists.unpack(gossips(gossipsWithZeroAndNegativeValues()), GossipListsTest::values, GossipEntries::create);
        assertThrows(UnsupportedOperationException.class, () -> loops.add(loops.get(0)));
    }

    @Test
    void storeEncodesTheSameList() throws Exception {
        GossipContainer container = positiveGossips();
        JsonElement vanilla = container.store(JsonOps.INSTANCE);
        assertTrue(vanilla.getAsJsonArray().size() > TARGETS * 2);
        assertEquals(vanilla, encode(container));
    }

    @Test
    void storeKeepsTheVanillaOutcomeForZeroValues() throws Exception {
        GossipContainer container = gossipsWithZeroAndNegativeValues();
        assertEquals(container.store(JsonOps.INSTANCE), encode(container));
    }

    private static JsonElement encode(GossipContainer container) throws Exception {
        List<Object> loops = GossipLists.unpack(gossips(container), GossipListsTest::values, GossipEntries::create);
        return listCodec().encodeStart(JsonOps.INSTANCE, loops).resultOrPartial(error -> { }).orElseGet(JsonOps.INSTANCE::emptyList);
    }

    @Test
    void weightedValueMatchesTheStreamSumAndFilterOrder() throws Exception {
        GossipContainer container = gossipsWithZeroAndNegativeValues();
        List<Predicate<GossipType>> filters = List.of(type -> true, type -> false, type -> type == GossipType.TRADING, type -> type.weight < 0, type -> type.ordinal() % 2 == 0);
        for (Object gossip : gossips(container).values()) {
            for (Predicate<GossipType> filter : filters) {
                List<GossipType> vanillaTests = new ArrayList<>();
                List<GossipType> loopTests = new ArrayList<>();
                int vanilla = vanillaWeightedValue(gossip, recording(filter, vanillaTests));
                int loops = GossipLists.weightedValue(values(gossip), recording(filter, loopTests));
                assertEquals(vanilla, loops);
                assertEquals(vanillaTests, loopTests);
            }
        }
    }

    private static GossipContainer positiveGossips() {
        GossipContainer container = new GossipContainer();
        for (int target = 0; target < TARGETS; target++) {
            UUID uuid = new UUID(target * 0x9E3779B97F4A7C15L, target);
            for (int type = 0; type < TYPES.length; type++) {
                container.add(uuid, TYPES[(type + target) % TYPES.length], 2 + (target * 5 + type) % 17);
            }
        }
        return container;
    }

    private static GossipContainer gossipsWithZeroAndNegativeValues() throws Exception {
        GossipContainer container = positiveGossips();
        Map<UUID, Object> gossips = gossips(container);
        int index = 0;
        for (Object gossip : gossips.values()) {
            Object2IntMap<GossipType> values = values(gossip);
            values.put(TYPES[index % TYPES.length], 0);
            if (index % 3 == 0) {
                values.put(TYPES[(index + 1) % TYPES.length], -4);
            }
            index++;
        }
        return container;
    }

    private static Predicate<GossipType> recording(Predicate<GossipType> filter, List<GossipType> tests) {
        return type -> {
            tests.add(type);
            return filter.test(type);
        };
    }

    @SuppressWarnings("unchecked")
    private static Map<UUID, Object> gossips(GossipContainer container) throws Exception {
        Field field = GossipContainer.class.getDeclaredField("gossips");
        field.setAccessible(true);
        return (Map<UUID, Object>) field.get(container);
    }

    @SuppressWarnings("unchecked")
    private static Object2IntMap<GossipType> values(Object gossip) {
        try {
            Field field = gossip.getClass().getDeclaredField("entries");
            field.setAccessible(true);
            return (Object2IntMap<GossipType>) field.get(gossip);
        } catch (ReflectiveOperationException missing) {
            throw new IllegalStateException(missing);
        }
    }

    private static List<?> vanillaUnpack(GossipContainer container) throws Exception {
        Method unpack = GossipContainer.class.getDeclaredMethod("unpack");
        unpack.setAccessible(true);
        return ((Stream<?>) unpack.invoke(container)).toList();
    }

    private static int vanillaWeightedValue(Object gossip, Predicate<GossipType> filter) throws Exception {
        Method weightedValue = gossip.getClass().getDeclaredMethod("weightedValue", Predicate.class);
        weightedValue.setAccessible(true);
        return (int) weightedValue.invoke(gossip, filter);
    }

    @SuppressWarnings("unchecked")
    private static Codec<List<Object>> listCodec() throws Exception {
        Class<?> entry = GossipEntries.create(new UUID(0L, 0L), GossipType.TRADING, 2).getClass();
        Field field = entry.getDeclaredField("LIST_CODEC");
        field.setAccessible(true);
        return (Codec<List<Object>>) field.get(null);
    }
}
