package com.victorgponce.linen.entities;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;
import java.util.function.ToDoubleFunction;

// Paper unapplied patch 1036 Optimise nearby player retrieval
public final class NearbyPlayerQueries {

    public static final double SENSOR_RANGE = 16.0;

    private static final double MIN_TARGETING_RANGE = 2.0;
    private static final double NONE = -1.0;
    private static final Comparator<Ranked<?>> BY_DISTANCE_THEN_SEQ = Comparator.<Ranked<?>>comparingDouble(Ranked::distance).thenComparingLong(Ranked::seq);
    private static final Comparator<NearbyPlayerIndex.Entry<?>> BY_SEQ = Comparator.comparingLong(NearbyPlayerIndex.Entry::seq);

    private NearbyPlayerQueries() {
    }

    public static <P> P nearest(NearbyPlayerIndex<P> index, List<? extends P> players, ToDoubleFunction<? super P> squaredDistance, double x, double z, double maxDistance, Predicate<? super P> accepts) {
        List<NearbyPlayerIndex.Entry<P>> candidates = maxDistance > 0.0 ? index.near(x, z, maxDistance) : null;
        if (candidates == null) {
            return linearNearest(players, squaredDistance, maxDistance, accepts);
        }
        return nearestWithin(candidates, squaredDistance, maxDistance * maxDistance, accepts);
    }

    public static <P> P nearestWithin(List<NearbyPlayerIndex.Entry<P>> candidates, ToDoubleFunction<? super P> squaredDistance, double limitSquared, Predicate<? super P> accepts) {
        P nearest = null;
        double best = limitSquared;
        long bestSeq = Long.MAX_VALUE;
        for (NearbyPlayerIndex.Entry<P> candidate : candidates) {
            P player = candidate.player();
            double distance = squaredDistance.applyAsDouble(player);
            boolean closer = distance < best || nearest != null && distance == best && candidate.seq() < bestSeq;
            if (closer && (accepts == null || accepts.test(player))) {
                nearest = player;
                best = distance;
                bestSeq = candidate.seq();
            }
        }
        return nearest;
    }

    public static <P> P linearNearest(List<? extends P> players, ToDoubleFunction<? super P> squaredDistance, double maxDistance, Predicate<? super P> accepts) {
        double best = NONE;
        P nearest = null;
        for (P player : players) {
            if (accepts != null && !accepts.test(player)) {
                continue;
            }
            double distance = squaredDistance.applyAsDouble(player);
            if ((maxDistance < 0.0 || distance < maxDistance * maxDistance) && (best == NONE || distance < best)) {
                best = distance;
                nearest = player;
            }
        }
        return nearest;
    }

    public static double targetingRadius(double range) {
        return Math.max(range, MIN_TARGETING_RANGE);
    }

    public static <R, P extends R> List<R> targetable(NearbyPlayerIndex<P> index, double entityX, double entityZ, double range) {
        if (!(range > 0.0)) {
            return null;
        }
        return inListOrder(index.near(entityX, entityZ, targetingRadius(range)));
    }

    public static <R, P extends R> List<R> inListOrder(List<NearbyPlayerIndex.Entry<P>> candidates) {
        if (candidates == null) {
            return null;
        }
        if (candidates.isEmpty()) {
            return List.of();
        }
        if (candidates.size() > 1) {
            candidates.sort(BY_SEQ);
        }
        List<R> ordered = new ArrayList<>(candidates.size());
        for (NearbyPlayerIndex.Entry<P> candidate : candidates) {
            ordered.add(candidate.player());
        }
        return ordered;
    }

    public static <R, P extends R> List<R> sensed(NearbyPlayerIndex<P> index, double entityX, double entityZ, Predicate<? super P> keeps, ToDoubleFunction<? super P> squaredDistance) {
        return byDistance(index.near(entityX, entityZ, SENSOR_RANGE), keeps, squaredDistance);
    }

    public static <R, P extends R> List<R> byDistance(List<NearbyPlayerIndex.Entry<P>> candidates, Predicate<? super P> keeps, ToDoubleFunction<? super P> squaredDistance) {
        if (candidates == null) {
            return null;
        }
        if (candidates.isEmpty()) {
            return new ArrayList<>();
        }
        List<Ranked<P>> ranked = new ArrayList<>(candidates.size());
        for (NearbyPlayerIndex.Entry<P> candidate : candidates) {
            P player = candidate.player();
            if (keeps.test(player)) {
                ranked.add(new Ranked<>(player, squaredDistance.applyAsDouble(player), candidate.seq()));
            }
        }
        if (ranked.size() > 1) {
            ranked.sort(BY_DISTANCE_THEN_SEQ);
        }
        List<R> sorted = new ArrayList<>(ranked.size());
        for (Ranked<P> entry : ranked) {
            sorted.add(entry.player());
        }
        return sorted;
    }

    private record Ranked<P>(P player, double distance, long seq) {
    }
}
