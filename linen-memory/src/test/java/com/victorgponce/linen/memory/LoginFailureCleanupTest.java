package com.victorgponce.linen.memory;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LoginFailureCleanupTest {

    private static final UUID FAILED_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final UUID OTHER_ID = UUID.fromString("00000000-0000-0000-0000-000000000002");

    @Test
    void releasesTheEntriesWhenNobodyIsOnline() {
        FakeServer server = new FakeServer();
        FakePlayer failed = server.join(FAILED_ID);

        assertTrue(server.cleanUp(failed, List.of()));

        assertFalse(server.advancements.containsKey(FAILED_ID));
        assertFalse(server.stats.containsKey(FAILED_ID));
        assertEquals(1, server.stoppedListening);
    }

    @Test
    void releasesTheEntriesWhenOnlyTheFailedPlayerWasListed() {
        FakeServer server = new FakeServer();
        FakePlayer failed = server.join(FAILED_ID);

        assertTrue(server.cleanUp(failed, List.of(failed)));

        assertFalse(server.advancements.containsKey(FAILED_ID));
        assertFalse(server.stats.containsKey(FAILED_ID));
    }

    @Test
    void keepsTheEntriesWhileAnotherPlayerWithThatUuidIsOnline() {
        FakeServer server = new FakeServer();
        FakePlayer failed = server.join(FAILED_ID);
        FakePlayer online = new FakePlayer(FAILED_ID);

        assertFalse(server.cleanUp(failed, List.of(online, failed)));

        assertTrue(server.advancements.containsKey(FAILED_ID));
        assertTrue(server.stats.containsKey(FAILED_ID));
        assertEquals(0, server.stoppedListening);
    }

    @Test
    void releasesTheEntriesWhenOnlyOtherUuidsAreOnline() {
        FakeServer server = new FakeServer();
        FakePlayer failed = server.join(FAILED_ID);
        FakePlayer other = server.join(OTHER_ID);

        assertTrue(server.cleanUp(failed, List.of(other)));

        assertFalse(server.advancements.containsKey(FAILED_ID));
        assertTrue(server.advancements.containsKey(OTHER_ID));
        assertTrue(server.stats.containsKey(OTHER_ID));
    }

    private record FakePlayer(UUID id) {
    }

    private static final class FakeServer {

        private final Map<UUID, Object> advancements = new HashMap<>();
        private final Map<UUID, Object> stats = new HashMap<>();
        private int stoppedListening;

        private FakePlayer join(UUID id) {
            this.advancements.put(id, new Object());
            this.stats.put(id, new Object());
            return new FakePlayer(id);
        }

        private boolean cleanUp(FakePlayer failed, List<FakePlayer> online) {
            return LoginFailureCleanup.releaseUnlessShared(failed, failed.id(), online, FakePlayer::id, () -> {
                this.stoppedListening++;
                this.advancements.remove(failed.id());
                this.stats.remove(failed.id());
            });
        }
    }
}
