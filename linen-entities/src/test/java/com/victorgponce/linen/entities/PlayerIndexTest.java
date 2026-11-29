package com.victorgponce.linen.entities;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertSame;

class PlayerIndexTest {

    private record FakePlayer(UUID uuid, int serial) {
    }

    @Test
    void answersLikeTheVanillaLinearScanWhileTheListChanges() {
        Random random = new Random(20261129L);
        List<UUID> uuids = List.of(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID());
        List<FakePlayer> players = new ArrayList<>();
        PlayerIndex<FakePlayer> index = new PlayerIndex<>(FakePlayer::uuid);
        for (int step = 0; step < 20000; step++) {
            if (players.isEmpty() || random.nextBoolean()) {
                FakePlayer player = new FakePlayer(uuids.get(random.nextInt(uuids.size())), step);
                players.add(player);
                index.added(player);
            } else {
                FakePlayer player = players.remove(random.nextInt(players.size()));
                index.removed(player, players);
            }
            for (UUID uuid : uuids) {
                assertSame(vanillaLookup(players, uuid), index.find(uuid));
            }
        }
    }

    private static FakePlayer vanillaLookup(List<FakePlayer> players, UUID uuid) {
        for (FakePlayer player : players) {
            if (uuid.equals(player.uuid())) {
                return player;
            }
        }
        return null;
    }
}
