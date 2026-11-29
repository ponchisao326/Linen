package com.victorgponce.linen.entities;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;

public final class PlayerIndex<P> {

    private final Function<P, UUID> uuidOf;
    private final Map<UUID, P> byUuid = new HashMap<>();
    private int duplicates;

    public PlayerIndex(Function<P, UUID> uuidOf) {
        this.uuidOf = uuidOf;
    }

    public P find(UUID uuid) {
        return this.byUuid.get(uuid);
    }

    public void added(P player) {
        if (this.byUuid.putIfAbsent(this.uuidOf.apply(player), player) != null) {
            this.duplicates++;
        }
    }

    public void removed(P player, List<? extends P> remaining) {
        UUID uuid = this.uuidOf.apply(player);
        P indexed = this.byUuid.get(uuid);
        if (indexed == null) {
            return;
        }
        if (indexed != player) {
            this.duplicates--;
            return;
        }
        this.byUuid.remove(uuid);
        if (this.duplicates > 0) {
            this.promoteFirstMatch(uuid, remaining);
        }
    }

    private void promoteFirstMatch(UUID uuid, List<? extends P> remaining) {
        for (P candidate : remaining) {
            if (uuid.equals(this.uuidOf.apply(candidate))) {
                this.byUuid.put(uuid, candidate);
                this.duplicates--;
                return;
            }
        }
    }
}
