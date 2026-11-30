package com.victorgponce.linen.scheduler;

import java.util.HashSet;
import java.util.Set;

final class FakeWorld implements EntityLifecycle<String, FakeEntity> {

    static final String OVERWORLD = "overworld";
    static final String NETHER = "nether";

    private final Set<String> loadedLevels = new HashSet<>(Set.of(OVERWORLD, NETHER));

    void unload(String level) {
        this.loadedLevels.remove(level);
    }

    @Override
    public boolean isRemoved(FakeEntity entity) {
        return entity.removed;
    }

    @Override
    public String levelOf(FakeEntity entity) {
        return entity.level;
    }

    @Override
    public boolean isLoaded(String level) {
        return this.loadedLevels.contains(level);
    }
}
