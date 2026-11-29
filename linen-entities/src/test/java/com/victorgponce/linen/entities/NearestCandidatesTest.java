package com.victorgponce.linen.entities;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NearestCandidatesTest {

    private record Candidate(int id, double distance, boolean accepted) {
    }

    @Test
    void picksTheSameCandidateAsTheVanillaLoopIncludingTies() {
        Random random = new Random(20261129L);
        for (int round = 0; round < 5000; round++) {
            List<Candidate> candidates = new ArrayList<>();
            int size = random.nextInt(12);
            for (int id = 0; id < size; id++) {
                candidates.add(new Candidate(id, random.nextInt(6), random.nextInt(3) > 0));
            }
            assertSame(vanillaNearest(candidates), NearestCandidates.nearest(candidates, Candidate::distance, Candidate::accepted));
        }
    }

    @Test
    void skipsTheAcceptanceTestForCandidatesThatCannotWin() {
        List<Candidate> candidates = List.of(new Candidate(0, 1.0, true), new Candidate(1, 4.0, true), new Candidate(2, 1.0, true), new Candidate(3, 0.5, true));
        Set<Integer> tested = new HashSet<>();

        Candidate nearest = NearestCandidates.nearest(candidates, Candidate::distance, candidate -> tested.add(candidate.id()) && candidate.accepted());

        assertSame(candidates.get(3), nearest);
        assertTrue(tested.containsAll(Set.of(0, 3)) && tested.size() == 2);
    }

    @Test
    void measuresNoDistanceWhileNobodyHasBeenAccepted() {
        List<Candidate> candidates = List.of(new Candidate(0, 1.0, false), new Candidate(1, 2.0, false), new Candidate(2, 3.0, false));
        Set<Integer> measured = new HashSet<>();

        Candidate nearest = NearestCandidates.nearest(candidates, candidate -> measured.add(candidate.id()) ? candidate.distance() : candidate.distance(), Candidate::accepted);

        assertSame(null, nearest);
        assertTrue(measured.isEmpty());
    }

    private static Candidate vanillaNearest(List<Candidate> candidates) {
        double best = -1.0;
        Candidate nearest = null;
        for (Candidate candidate : candidates) {
            if (!candidate.accepted()) {
                continue;
            }
            double distance = candidate.distance();
            if (best == -1.0 || distance < best) {
                best = distance;
                nearest = candidate;
            }
        }
        return nearest;
    }
}
