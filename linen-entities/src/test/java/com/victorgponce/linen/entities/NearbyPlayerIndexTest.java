package com.victorgponce.linen.entities;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;
import java.util.function.Predicate;
import java.util.function.ToDoubleFunction;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NearbyPlayerIndexTest {

    private static final int FORCE_INDEX = Integer.MAX_VALUE;
    private static final double[] BORDER_COORDINATES = {-32.0, -16.001, -16.0, -15.999, -0.5, -0.0, 0.0, 15.999, 16.0, 31.5};
    private static final double[] HEIGHTS = {0.0, 0.0, 0.0, 1.0, -2.0, 64.0};
    private static final double[] MAX_DISTANCES = {-1.0, -0.0, 0.0, 0.5, 1.0, 2.0, 3.0, 5.0, 8.0, 16.0, 17.0, 40.0, 1.0E6, Double.POSITIVE_INFINITY, Double.NaN};
    private static final double[] RANGES = {-1.0, 0.0, 0.5, 1.5, 2.0, 3.0, 8.0, 16.0, 40.0};
    private static final double[] VISIBILITIES = {1.0, 0.8, 0.56, 0.35, 0.07};

    private static final class FakePlayer {

        private final int id;
        private double x;
        private double y;
        private double z;
        private boolean spectator;
        private boolean flagged = true;
        private double visibility = 1.0;

        private FakePlayer(int id, double x, double y, double z) {
            this.id = id;
            this.x = x;
            this.y = y;
            this.z = z;
        }

        private double distanceToSqr(double otherX, double otherY, double otherZ) {
            double dx = this.x - otherX;
            double dy = this.y - otherY;
            double dz = this.z - otherZ;
            return dx * dx + dy * dy + dz * dz;
        }

        private double distanceToSqr(FakePlayer other) {
            return this.distanceToSqr(other.x, other.y, other.z);
        }

        private boolean closerThan(FakePlayer other, double distance) {
            double dx = other.x - this.x;
            double dy = other.y - this.y;
            double dz = other.z - this.z;
            return dx * dx + dy * dy + dz * dz < distance * distance;
        }

        @Override
        public String toString() {
            return "player " + this.id;
        }
    }

    private static final class World {

        private final List<FakePlayer> players = new ArrayList<>();
        private final NearbyPlayerIndex<FakePlayer> index = new NearbyPlayerIndex<>(NearbyPlayerIndexTest::chunkOf);

        private void add(FakePlayer player) {
            this.players.add(player);
            this.index.added(player);
        }

        private void remove(FakePlayer player) {
            if (this.players.remove(player)) {
                this.index.removed(player, this.players);
            }
        }

        private void move(FakePlayer player, double x, double y, double z) {
            long before = chunkOf(player);
            player.x = x;
            player.y = y;
            player.z = z;
            long after = chunkOf(player);
            if (after != before) {
                this.index.moved(player, after);
            }
        }
    }

    private static final class Paths {

        private int indexed;
        private int linear;

        private void count(boolean usedIndex) {
            if (usedIndex) {
                this.indexed++;
            } else {
                this.linear++;
            }
        }
    }

    @Test
    void answersLikeTheVanillaScansWhilePlayersJoinLeaveAndMove() {
        Random random = new Random(20261130L);
        World world = new World();
        List<FakePlayer> everyone = new ArrayList<>();
        Paths nearestPaths = new Paths();
        Paths targetingPaths = new Paths();
        Paths sensingPaths = new Paths();
        for (int step = 0; step < 4000; step++) {
            mutate(world, everyone, random, step);
            assertTrue(world.index.mirrors(world.players));
            for (int query = 0; query < 6; query++) {
                checkNearestPlayer(world, random, nearestPaths);
                checkTargeting(world, random, targetingPaths);
                checkSensing(world, random, sensingPaths);
            }
        }
        assertTrue(nearestPaths.indexed > 2000 && nearestPaths.linear > 2000);
        assertTrue(targetingPaths.indexed > 2000 && targetingPaths.linear > 2000);
        assertTrue(sensingPaths.indexed > 2000 && sensingPaths.linear > 2000);
    }

    @Test
    void breaksDistanceTiesByListOrderEvenWhenTheEarlierPlayerIsScannedLater() {
        World world = new World();
        FakePlayer first = new FakePlayer(0, 0.0, 0.0, 10.0);
        FakePlayer second = new FakePlayer(1, 0.0, 0.0, -10.0);
        world.add(first);
        world.add(second);
        padFarAway(world, 40);
        FakePlayer origin = new FakePlayer(-1, 0.0, 0.0, 0.0);

        assertNotNull(world.index.near(0.0, 0.0, 11.0));
        assertSame(first, NearbyPlayerQueries.nearest(world.index, world.players, player -> player.distanceToSqr(0.0, 0.0, 0.0), 0.0, 0.0, 11.0, null));
        assertEquals(List.of(first, second), NearbyPlayerQueries.<FakePlayer, FakePlayer>targetable(world.index, 0.0, 0.0, 11.0));
        assertEquals(List.of(first, second), sensed(world, origin));

        world.move(first, 0.0, 0.0, -10.0);
        world.move(second, 0.0, 0.0, 10.0);

        assertSame(first, NearbyPlayerQueries.nearest(world.index, world.players, player -> player.distanceToSqr(0.0, 0.0, 0.0), 0.0, 0.0, 11.0, null));
        assertEquals(List.of(first, second), sensed(world, origin));
    }

    @Test
    void breaksTiesByListOrderForPlayersStackedInOneChunk() {
        World world = new World();
        FakePlayer first = new FakePlayer(0, 40.0, 0.0, 0.0);
        FakePlayer second = new FakePlayer(1, 3.0, 0.0, 4.0);
        world.add(first);
        world.add(second);
        padFarAway(world, 40);
        world.move(first, 3.0, 0.0, 4.0);

        assertSame(first, NearbyPlayerQueries.nearest(world.index, world.players, player -> player.distanceToSqr(0.0, 0.0, 0.0), 0.0, 0.0, 6.0, null));
        assertEquals(List.of(first, second), sensed(world, new FakePlayer(-1, 0.0, 0.0, 0.0)));
    }

    @Test
    void keepsTheVanillaAnswerForNonPositiveAndUndefinedMaxDistances() {
        World world = new World();
        FakePlayer near = new FakePlayer(0, 0.0, 0.0, 0.0);
        FakePlayer far = new FakePlayer(1, 900.0, 0.0, 900.0);
        world.add(far);
        world.add(near);
        padFarAway(world, 40);
        ToDoubleFunction<FakePlayer> distance = player -> player.distanceToSqr(0.0, 0.0, 0.0);

        assertNull(NearbyPlayerQueries.nearest(world.index, world.players, distance, 0.0, 0.0, 0.0, null));
        assertNull(NearbyPlayerQueries.nearest(world.index, world.players, distance, 0.0, 0.0, -0.0, null));
        assertNull(NearbyPlayerQueries.nearest(world.index, world.players, distance, 0.0, 0.0, Double.NaN, null));
        assertSame(near, NearbyPlayerQueries.nearest(world.index, world.players, distance, 0.0, 0.0, -1.0, null));
        assertSame(far, NearbyPlayerQueries.nearest(world.index, world.players, distance, 0.0, 0.0, -1.0, player -> player != near));
        assertNull(NearbyPlayerQueries.targetable(world.index, 0.0, 0.0, 0.0));
        assertNull(NearbyPlayerQueries.targetable(world.index, 0.0, 0.0, -1.0));
        assertNull(NearbyPlayerQueries.targetable(world.index, 0.0, 0.0, Double.NaN));
    }

    @Test
    void searchesTheMinimumTargetingRangeAcrossAChunkBorder() {
        World world = new World();
        FakePlayer acrossBorder = new FakePlayer(0, -0.05, 0.0, 8.0);
        world.add(acrossBorder);
        padFarAway(world, 40);
        FakePlayer entity = new FakePlayer(-1, 1.9, 0.0, 8.0);
        Predicate<FakePlayer> test = player -> targetingTest(entity, player, 0.5);
        ToDoubleFunction<FakePlayer> distance = player -> player.distanceToSqr(entity);

        assertSame(acrossBorder, vanillaNearestEntity(world.players, test, distance));
        List<FakePlayer> candidates = NearbyPlayerQueries.targetable(world.index, entity.x, entity.z, 0.5);
        assertNotNull(candidates);
        assertSame(acrossBorder, vanillaNearestEntity(candidates, test, distance));
    }

    @Test
    void followsAPlayerAcrossChunkBorders() {
        World world = new World();
        FakePlayer walker = new FakePlayer(0, 8.0, 0.0, 8.0);
        world.add(walker);
        padFarAway(world, 40);
        for (double x : BORDER_COORDINATES) {
            for (double z : BORDER_COORDINATES) {
                world.move(walker, x, 0.0, z);
                assertTrue(world.index.mirrors(world.players));
                assertTrue(contains(world.index.near(x, z, 0.0, FORCE_INDEX), walker));
                assertSame(walker, NearbyPlayerQueries.nearest(world.index, world.players, player -> player.distanceToSqr(x, 0.0, z), x, z, 0.001, null));
                assertFalse(contains(world.index.near(x + 40.0, z, 0.5, FORCE_INDEX), walker));
            }
        }
    }

    @Test
    void movesARejoiningPlayerToTheEndOfTheOrder() {
        World world = new World();
        FakePlayer first = new FakePlayer(0, 3.0, 0.0, 4.0);
        FakePlayer second = new FakePlayer(1, -4.0, 0.0, -3.0);
        world.add(first);
        world.add(second);
        padFarAway(world, 40);
        world.remove(first);
        world.move(first, 5.0, 0.0, 0.0);
        world.add(first);

        assertTrue(world.index.mirrors(world.players));
        assertSame(second, NearbyPlayerQueries.nearest(world.index, world.players, player -> player.distanceToSqr(0.0, 0.0, 0.0), 0.0, 0.0, 6.0, null));
        assertEquals(List.of(second, first), NearbyPlayerQueries.<FakePlayer, FakePlayer>targetable(world.index, 0.0, 0.0, 6.0));
        assertEquals(List.of(second, first), sensed(world, new FakePlayer(-1, 0.0, 0.0, 0.0)));
    }

    @Test
    void ignoresMovesOfPlayersThatLeft() {
        World world = new World();
        FakePlayer leaver = new FakePlayer(0, 0.0, 0.0, 0.0);
        world.add(leaver);
        padFarAway(world, 40);
        world.remove(leaver);
        world.move(leaver, 100.0, 0.0, 100.0);

        assertTrue(world.index.mirrors(world.players));
        assertFalse(world.index.contains(leaver));
        assertTrue(world.index.near(100.0, 100.0, 1.0).isEmpty());
    }

    @Test
    void fallsBackWhileTheListHoldsAPlayerTwice() {
        World world = new World();
        FakePlayer twice = new FakePlayer(0, 3.0, 0.0, 4.0);
        FakePlayer other = new FakePlayer(1, 4.0, 0.0, 3.0);
        world.add(twice);
        world.add(other);
        padFarAway(world, 40);
        world.add(twice);

        assertNull(world.index.near(0.0, 0.0, 6.0));
        assertFalse(world.index.mirrors(world.players));
        assertSame(twice, NearbyPlayerQueries.nearest(world.index, world.players, player -> player.distanceToSqr(0.0, 0.0, 0.0), 0.0, 0.0, 6.0, null));

        world.remove(twice);

        assertTrue(world.index.mirrors(world.players));
        assertEquals(List.of(other, twice), NearbyPlayerQueries.<FakePlayer, FakePlayer>targetable(world.index, 0.0, 0.0, 6.0));
        assertSame(other, NearbyPlayerQueries.nearest(world.index, world.players, player -> player.distanceToSqr(0.0, 0.0, 0.0), 0.0, 0.0, 6.0, null));
    }

    @Test
    void leavesWideOrUndefinedSearchesToTheLinearScan() {
        World world = new World();
        world.add(new FakePlayer(0, 0.0, 0.0, 0.0));
        world.add(new FakePlayer(1, 30.0, 0.0, 0.0));

        assertNull(world.index.near(0.0, 0.0, 100.0));
        assertNotNull(world.index.near(0.0, 0.0, 100.0, FORCE_INDEX));
        assertNull(world.index.near(Double.NaN, 0.0, 1.0, FORCE_INDEX));
        assertNull(world.index.near(0.0, Double.POSITIVE_INFINITY, 1.0, FORCE_INDEX));
        assertNull(world.index.near(0.0, 0.0, Double.NaN, FORCE_INDEX));
        assertNull(world.index.near(0.0, 0.0, Double.POSITIVE_INFINITY, FORCE_INDEX));
        assertNull(world.index.near(4.0E7, 0.0, 1.0, FORCE_INDEX));
    }

    private static void mutate(World world, List<FakePlayer> everyone, Random random, int step) {
        int target = (step / 400) % 2 == 0 ? 90 : 3;
        int roll = random.nextInt(10);
        if (world.players.size() < target && roll < 6) {
            FakePlayer returning = everyone.isEmpty() || random.nextInt(4) > 0 ? null : everyone.get(random.nextInt(everyone.size()));
            if (returning != null && !world.players.contains(returning)) {
                world.add(returning);
                return;
            }
            FakePlayer joining = new FakePlayer(everyone.size(), 0.0, 0.0, 0.0);
            place(joining, world, random);
            joining.spectator = random.nextInt(5) == 0;
            joining.flagged = random.nextInt(4) > 0;
            joining.visibility = VISIBILITIES[random.nextInt(VISIBILITIES.length)];
            everyone.add(joining);
            world.add(joining);
            return;
        }
        if (roll < 8 && !world.players.isEmpty()) {
            world.remove(world.players.get(random.nextInt(world.players.size())));
            return;
        }
        if (!everyone.isEmpty()) {
            FakePlayer mover = everyone.get(random.nextInt(everyone.size()));
            FakePlayer destination = new FakePlayer(-1, 0.0, 0.0, 0.0);
            place(destination, world, random);
            world.move(mover, destination.x, destination.y, destination.z);
        }
    }

    private static void place(FakePlayer player, World world, Random random) {
        if (!world.players.isEmpty() && random.nextInt(10) == 0) {
            FakePlayer stacked = world.players.get(random.nextInt(world.players.size()));
            player.x = stacked.x;
            player.y = stacked.y;
            player.z = stacked.z;
            return;
        }
        player.x = coordinate(random);
        player.y = HEIGHTS[random.nextInt(HEIGHTS.length)];
        player.z = coordinate(random);
    }

    private static double coordinate(Random random) {
        int roll = random.nextInt(10);
        if (roll < 3) {
            return BORDER_COORDINATES[random.nextInt(BORDER_COORDINATES.length)];
        }
        if (roll < 5) {
            return random.nextInt(81) - 40 + random.nextInt(8) / 8.0;
        }
        return random.nextInt(81) - 40;
    }

    private static void checkNearestPlayer(World world, Random random, Paths paths) {
        double x = coordinate(random);
        double y = HEIGHTS[random.nextInt(HEIGHTS.length)];
        double z = coordinate(random);
        double maxDistance = MAX_DISTANCES[random.nextInt(MAX_DISTANCES.length)];
        Predicate<FakePlayer> predicate = switch (random.nextInt(3)) {
            case 0 -> null;
            case 1 -> player -> player.flagged;
            default -> player -> !player.spectator;
        };
        ToDoubleFunction<FakePlayer> distance = player -> player.distanceToSqr(x, y, z);
        FakePlayer expected = vanillaNearestPlayer(world.players, x, y, z, maxDistance, predicate);

        assertSame(expected, NearbyPlayerQueries.nearest(world.index, world.players, distance, x, z, maxDistance, predicate));
        paths.count(maxDistance > 0.0 && world.index.near(x, z, maxDistance) != null);
        if (maxDistance > 0.0) {
            List<NearbyPlayerIndex.Entry<FakePlayer>> forced = world.index.near(x, z, maxDistance, FORCE_INDEX);
            if (forced != null) {
                assertSame(expected, NearbyPlayerQueries.nearestWithin(forced, distance, maxDistance * maxDistance, predicate));
            }
        }
    }

    private static void checkTargeting(World world, Random random, Paths paths) {
        FakePlayer entity = !world.players.isEmpty() && random.nextInt(3) == 0 ? world.players.get(random.nextInt(world.players.size())) : new FakePlayer(-1, coordinate(random), HEIGHTS[random.nextInt(HEIGHTS.length)], coordinate(random));
        double range = RANGES[random.nextInt(RANGES.length)];
        boolean fromEntity = random.nextBoolean();
        double x = fromEntity ? entity.x : coordinate(random) + random.nextInt(121) - 60;
        double y = fromEntity ? entity.y : HEIGHTS[random.nextInt(HEIGHTS.length)];
        double z = fromEntity ? entity.z : coordinate(random) + random.nextInt(121) - 60;
        Predicate<FakePlayer> test = player -> targetingTest(entity, player, range);
        ToDoubleFunction<FakePlayer> distance = player -> player.distanceToSqr(x, y, z);
        FakePlayer expected = vanillaNearestEntity(world.players, test, distance);

        List<FakePlayer> candidates = NearbyPlayerQueries.targetable(world.index, entity.x, entity.z, range);
        paths.count(candidates != null);
        List<FakePlayer> searched = candidates == null ? world.players : candidates;
        assertTrue(isOrderedSubsetOf(searched, world.players));
        assertSame(expected, vanillaNearestEntity(searched, test, distance));
        assertSame(expected, NearestCandidates.nearest(searched, distance, test));
        if (range > 0.0) {
            List<FakePlayer> forced = NearbyPlayerQueries.inListOrder(world.index.near(entity.x, entity.z, NearbyPlayerQueries.targetingRadius(range), FORCE_INDEX));
            if (forced != null) {
                assertTrue(isOrderedSubsetOf(forced, world.players));
                assertSame(expected, vanillaNearestEntity(forced, test, distance));
            }
        }
    }

    private static void checkSensing(World world, Random random, Paths paths) {
        FakePlayer entity = !world.players.isEmpty() && random.nextInt(3) == 0 ? world.players.get(random.nextInt(world.players.size())) : new FakePlayer(-1, coordinate(random), HEIGHTS[random.nextInt(HEIGHTS.length)], coordinate(random));
        List<FakePlayer> expected = vanillaSensed(world.players, entity);

        List<FakePlayer> sensed = sensed(world, entity);
        paths.count(sensed != null);
        if (sensed != null) {
            assertEquals(expected, sensed);
        }
        List<FakePlayer> forced = NearbyPlayerQueries.byDistance(world.index.near(entity.x, entity.z, NearbyPlayerQueries.SENSOR_RANGE, FORCE_INDEX), sensorKeeps(entity), entity::distanceToSqr);
        if (forced != null) {
            assertEquals(expected, forced);
        }
    }

    private static List<FakePlayer> sensed(World world, FakePlayer entity) {
        return NearbyPlayerQueries.sensed(world.index, entity.x, entity.z, sensorKeeps(entity), entity::distanceToSqr);
    }

    private static Predicate<FakePlayer> sensorKeeps(FakePlayer entity) {
        return player -> !player.spectator && entity.closerThan(player, NearbyPlayerQueries.SENSOR_RANGE);
    }

    private static FakePlayer vanillaNearestPlayer(List<FakePlayer> players, double x, double y, double z, double maxDistance, Predicate<FakePlayer> predicate) {
        double best = -1.0;
        FakePlayer nearest = null;
        for (FakePlayer player : players) {
            if (predicate != null && !predicate.test(player)) {
                continue;
            }
            double distance = player.distanceToSqr(x, y, z);
            if ((maxDistance < 0.0 || distance < maxDistance * maxDistance) && (best == -1.0 || distance < best)) {
                best = distance;
                nearest = player;
            }
        }
        return nearest;
    }

    private static FakePlayer vanillaNearestEntity(List<FakePlayer> candidates, Predicate<FakePlayer> test, ToDoubleFunction<FakePlayer> distance) {
        double best = -1.0;
        FakePlayer nearest = null;
        for (FakePlayer candidate : candidates) {
            if (!test.test(candidate)) {
                continue;
            }
            double candidateDistance = distance.applyAsDouble(candidate);
            if (best == -1.0 || candidateDistance < best) {
                best = candidateDistance;
                nearest = candidate;
            }
        }
        return nearest;
    }

    private static boolean targetingTest(FakePlayer entity, FakePlayer target, double range) {
        if (entity == target || !target.flagged) {
            return false;
        }
        if (range > 0.0) {
            double maxRange = Math.max(range * target.visibility, 2.0);
            return !(entity.distanceToSqr(target) > maxRange * maxRange);
        }
        return true;
    }

    private static List<FakePlayer> vanillaSensed(List<FakePlayer> players, FakePlayer entity) {
        return players.stream()
                .filter(player -> !player.spectator)
                .filter(player -> entity.closerThan(player, 16.0))
                .sorted(Comparator.comparingDouble(entity::distanceToSqr))
                .collect(Collectors.toList());
    }

    private static void padFarAway(World world, int count) {
        for (int i = 0; i < count; i++) {
            world.add(new FakePlayer(1000 + i, 5000.0 + i * 40.0, 0.0, 5000.0));
        }
    }

    private static boolean contains(List<NearbyPlayerIndex.Entry<FakePlayer>> entries, FakePlayer player) {
        for (NearbyPlayerIndex.Entry<FakePlayer> entry : entries) {
            if (entry.player() == player) {
                return true;
            }
        }
        return false;
    }

    private static boolean isOrderedSubsetOf(List<FakePlayer> subset, List<FakePlayer> players) {
        int cursor = 0;
        for (FakePlayer player : subset) {
            while (cursor < players.size() && players.get(cursor) != player) {
                cursor++;
            }
            if (cursor == players.size()) {
                return false;
            }
            cursor++;
        }
        return true;
    }

    private static long chunkOf(FakePlayer player) {
        return NearbyPlayerIndex.chunkKey(floor(player.x) >> 4, floor(player.z) >> 4);
    }

    private static int floor(double value) {
        int truncated = (int) value;
        return value < truncated ? truncated - 1 : truncated;
    }
}
