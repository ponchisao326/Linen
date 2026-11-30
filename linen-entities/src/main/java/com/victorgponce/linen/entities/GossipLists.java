package com.victorgponce.linen.entities;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.world.entity.ai.gossip.GossipType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Spliterator;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

// Paper patch 1003 Remove streams from hot code
public final class GossipLists {

    private GossipLists() {
    }

    public static <G> List<Object> unpack(Map<UUID, G> gossips, Function<G, Object2IntMap<GossipType>> values, EntryFactory factory) {
        List<Object> list = new ArrayList<>();
        Cursor<Map.Entry<UUID, G>> target = new Cursor<>();
        Cursor<Object2IntMap.Entry<GossipType>> value = new Cursor<>();
        Spliterator<Map.Entry<UUID, G>> targets = gossips.entrySet().spliterator();
        while (targets.tryAdvance(target)) {
            UUID uuid = target.current.getKey();
            Spliterator<Object2IntMap.Entry<GossipType>> entries = values.apply(target.current.getValue()).object2IntEntrySet().spliterator();
            while (entries.tryAdvance(value)) {
                list.add(factory.create(uuid, value.current.getKey(), value.current.getIntValue()));
            }
        }
        return Collections.unmodifiableList(list);
    }

    public static int weightedValue(Object2IntMap<GossipType> values, Predicate<GossipType> filter) {
        int weight = 0;
        Cursor<Object2IntMap.Entry<GossipType>> value = new Cursor<>();
        Spliterator<Object2IntMap.Entry<GossipType>> entries = values.object2IntEntrySet().spliterator();
        while (entries.tryAdvance(value)) {
            if (filter.test(value.current.getKey())) {
                weight += value.current.getIntValue() * value.current.getKey().weight;
            }
        }
        return weight;
    }

    public interface EntryFactory {

        Object create(UUID target, GossipType type, int value);
    }

    private static final class Cursor<T> implements Consumer<T> {

        private T current;

        @Override
        public void accept(T next) {
            this.current = next;
        }
    }
}
