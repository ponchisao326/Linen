package com.victorgponce.linen.common.feature;

import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;

public final class MixinTargets {

    public static final MixinTargets LINEN = new MixinTargets();

    private final Set<String> targets = ConcurrentHashMap.newKeySet();

    void record(Set<String> configTargets) {
        this.targets.addAll(configTargets);
    }

    public List<String> sorted() {
        return List.copyOf(new TreeSet<>(this.targets));
    }
}
