package com.victorgponce.linen.network;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Function;

// Paper patch 0827 Only tick item frames if players can see it in ServerEntity
public final class TrackerAudience {

    private TrackerAudience() {
    }

    public static boolean nobodyTracks(Collection<?> seenBy) {
        return seenBy != null && seenBy.isEmpty();
    }

    public static <C, P> List<P> players(Collection<C> seenBy, Function<C, P> player) {
        List<P> players = new ArrayList<>(seenBy.size());
        for (C connection : seenBy) {
            players.add(player.apply(connection));
        }
        return players;
    }
}
