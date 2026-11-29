package com.victorgponce.linen.entities;

import java.util.List;
import java.util.function.Predicate;
import java.util.function.ToDoubleFunction;

// Paper unapplied patch 1036 Optimise nearby player retrieval
public final class NearestCandidates {

    private static final double NONE = -1.0;

    private NearestCandidates() {
    }

    public static <T> T nearest(List<? extends T> candidates, ToDoubleFunction<? super T> squaredDistance, Predicate<? super T> accepts) {
        double best = NONE;
        T nearest = null;
        for (T candidate : candidates) {
            if (best == NONE) {
                if (accepts.test(candidate)) {
                    best = squaredDistance.applyAsDouble(candidate);
                    nearest = candidate;
                }
                continue;
            }
            double distance = squaredDistance.applyAsDouble(candidate);
            if (distance < best && accepts.test(candidate)) {
                best = distance;
                nearest = candidate;
            }
        }
        return nearest;
    }
}
