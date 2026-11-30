package com.victorgponce.linen.memory;

import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;

// Paper patch 0388 Fix AdvancementDataPlayer leak due from quitting early in PlayerAdvancements
public final class CriterionListenerStore<K, L> {

    private final Map<K, Set<L>> listeners = new IdentityHashMap<>();

    public void add(K trigger, L listener) {
        this.listeners.computeIfAbsent(trigger, key -> new HashSet<>()).add(listener);
    }

    public void remove(K trigger, L listener) {
        Set<L> triggerListeners = this.listeners.get(trigger);
        if (triggerListeners != null) {
            triggerListeners.remove(listener);
            if (triggerListeners.isEmpty()) {
                this.listeners.remove(trigger);
            }
        }
    }

    public void removeAll(K trigger) {
        this.listeners.remove(trigger);
    }

    public Set<L> get(K trigger) {
        return this.listeners.get(trigger);
    }
}
