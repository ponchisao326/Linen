package com.victorgponce.linen.chunkload;

import org.junit.jupiter.api.Test;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SpawnAdjustSkipTest {

    @Test
    void constructorsOutsideLoginAndRespawnKeepTheVanillaSearch() {
        assertFalse(SpawnAdjustSkip.active());
    }

    @Test
    void skipsOnlyWhileTheLoginPlayerIsBeingCreated() {
        String created = SpawnAdjustSkip.during(() -> SpawnAdjustSkip.active() ? "skipped" : "searched");

        assertEquals("skipped", created);
        assertFalse(SpawnAdjustSkip.active());
    }

    @Test
    void restoresTheSearchWhenConstructionFails() {
        assertThrows(IllegalStateException.class, () -> SpawnAdjustSkip.during(() -> {
            throw new IllegalStateException("constructor failed");
        }));

        assertFalse(SpawnAdjustSkip.active());
    }

    @Test
    void nestedCreationKeepsTheOuterSkipUntilItEnds() {
        boolean outerAfterInner = SpawnAdjustSkip.during(() -> {
            SpawnAdjustSkip.during(SpawnAdjustSkip::active);
            return SpawnAdjustSkip.active();
        });

        assertTrue(outerAfterInner);
        assertFalse(SpawnAdjustSkip.active());
    }

    @Test
    void playersCreatedByOtherThreadsAreNotAffected() throws Exception {
        boolean otherThread = SpawnAdjustSkip.during(() -> CompletableFuture.supplyAsync(SpawnAdjustSkip::active).join());

        assertFalse(otherThread);
        assertFalse(CompletableFuture.supplyAsync(SpawnAdjustSkip::active).get(5, TimeUnit.SECONDS));
    }
}
