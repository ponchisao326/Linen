package com.victorgponce.linen.memory;

import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CriterionListenerStoreTest {

    private static final int LISTENER_COUNT = 50;
    private static final int REMOVED_EVERY = 3;

    @Test
    void addedListenersAreFoundUnderTheirTrigger() {
        CriterionListenerStore<FakeTrigger, FakeListener> store = new CriterionListenerStore<>();
        FakeTrigger trigger = new FakeTrigger("inventory_changed");
        FakeListener first = new FakeListener("story/root", "crafting_table");
        FakeListener second = new FakeListener("story/mine_stone", "get_stone");

        store.add(trigger, first);
        store.add(trigger, second);
        store.add(trigger, first);

        assertEquals(Set.of(first, second), store.get(trigger));
        assertNull(store.get(new FakeTrigger("inventory_changed")));
    }

    @Test
    void removingTheLastListenerDropsTheTrigger() {
        CriterionListenerStore<FakeTrigger, FakeListener> store = new CriterionListenerStore<>();
        FakeTrigger trigger = new FakeTrigger("location");
        FakeListener first = new FakeListener("adventure/root", "killed_something");
        FakeListener second = new FakeListener("adventure/sleep_in_bed", "slept_in_bed");
        store.add(trigger, first);
        store.add(trigger, second);

        store.remove(trigger, first);
        assertEquals(Set.of(second), store.get(trigger));
        store.remove(trigger, second);
        assertNull(store.get(trigger));
    }

    @Test
    void removingUnknownListenersOrTriggersChangesNothing() {
        CriterionListenerStore<FakeTrigger, FakeListener> store = new CriterionListenerStore<>();
        FakeTrigger trigger = new FakeTrigger("tick");
        FakeListener listener = new FakeListener("nether/root", "entered_nether");
        store.add(trigger, listener);

        store.remove(trigger, new FakeListener("nether/root", "other"));
        store.remove(new FakeTrigger("tick"), listener);
        store.removeAll(new FakeTrigger("tick"));

        assertEquals(Set.of(listener), store.get(trigger));
    }

    @Test
    void removeAllClearsOnlyThatTrigger() {
        CriterionListenerStore<FakeTrigger, FakeListener> store = new CriterionListenerStore<>();
        FakeTrigger cleared = new FakeTrigger("player_killed_entity");
        FakeTrigger kept = new FakeTrigger("enchanted_item");
        FakeListener listener = new FakeListener("story/enchant_item", "enchanted_item");
        store.add(cleared, new FakeListener("adventure/kill_a_mob", "zombie"));
        store.add(cleared, new FakeListener("adventure/kill_a_mob", "skeleton"));
        store.add(kept, listener);

        store.removeAll(cleared);

        assertNull(store.get(cleared));
        assertEquals(Set.of(listener), store.get(kept));
    }

    @Test
    void listenerSetsMatchTheVanillaTriggerStorage() {
        CriterionListenerStore<FakeTrigger, FakeListener> store = new CriterionListenerStore<>();
        FakeTrigger trigger = new FakeTrigger("recipe_unlocked");
        Object player = new Object();
        VanillaTrigger vanilla = new VanillaTrigger();
        List<FakeListener> listeners = new ArrayList<>();
        for (int index = 0; index < LISTENER_COUNT; index++) {
            FakeListener listener = new FakeListener("recipes/" + index, "has_the_recipe");
            listeners.add(listener);
            store.add(trigger, listener);
            vanilla.addPlayerListener(player, listener);
        }
        for (int index = 0; index < listeners.size(); index += REMOVED_EVERY) {
            store.remove(trigger, listeners.get(index));
            vanilla.removePlayerListener(player, listeners.get(index));
        }

        Set<FakeListener> stored = store.get(trigger);
        Set<FakeListener> expected = vanilla.listeners(player);
        assertSame(HashSet.class, stored.getClass());
        assertSame(expected.getClass(), stored.getClass());
        assertEquals(List.copyOf(expected), List.copyOf(stored));

        store.removeAll(trigger);
        vanilla.removePlayerListeners(player);
        assertNull(store.get(trigger));
        assertNull(vanilla.listeners(player));
    }

    @Test
    void storesForDifferentPlayersStayApart() {
        CriterionListenerStore<FakeTrigger, FakeListener> leaving = new CriterionListenerStore<>();
        CriterionListenerStore<FakeTrigger, FakeListener> staying = new CriterionListenerStore<>();
        FakeTrigger trigger = new FakeTrigger("used_item");
        FakeListener listener = new FakeListener("husbandry/root", "consumed_item");
        leaving.add(trigger, listener);
        staying.add(trigger, listener);

        leaving.removeAll(trigger);

        assertNull(leaving.get(trigger));
        assertTrue(staying.get(trigger).contains(listener));
    }

    private static final class FakeTrigger {

        private final String name;

        private FakeTrigger(String name) {
            this.name = name;
        }

        @Override
        public boolean equals(Object other) {
            return other instanceof FakeTrigger trigger && trigger.name.equals(this.name);
        }

        @Override
        public int hashCode() {
            return this.name.hashCode();
        }
    }

    private record FakeListener(String advancement, String criterion) {
    }

    private static final class VanillaTrigger {

        private final Map<Object, Set<FakeListener>> players = Maps.newIdentityHashMap();

        private void addPlayerListener(Object player, FakeListener listener) {
            this.players.computeIfAbsent(player, key -> Sets.newHashSet()).add(listener);
        }

        private void removePlayerListener(Object player, FakeListener listener) {
            Set<FakeListener> listeners = this.players.get(player);
            if (listeners != null) {
                listeners.remove(listener);
                if (listeners.isEmpty()) {
                    this.players.remove(player);
                }
            }
        }

        private void removePlayerListeners(Object player) {
            this.players.remove(player);
        }

        private Set<FakeListener> listeners(Object player) {
            return this.players.get(player);
        }
    }
}
