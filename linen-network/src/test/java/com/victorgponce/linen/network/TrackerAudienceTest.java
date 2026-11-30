package com.victorgponce.linen.network;

import org.junit.jupiter.api.Test;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TrackerAudienceTest {

    @Test
    void hidesFramesOnlyWhenTheTrackerIsKnownAndEmpty() {
        assertFalse(TrackerAudience.nobodyTracks(null));
        assertTrue(TrackerAudience.nobodyTracks(Set.of()));
        assertFalse(TrackerAudience.nobodyTracks(Set.of("alex")));
    }

    @Test
    void sendsMapsToTrackingPlayersOnly() {
        Set<String> seenBy = new LinkedHashSet<>(List.of("connection-alex", "connection-steve"));

        assertEquals(List.of("alex", "steve"), TrackerAudience.players(seenBy, connection -> connection.substring("connection-".length())));
        assertEquals(List.of(), TrackerAudience.players(Set.<String>of(), connection -> connection));
    }
}
