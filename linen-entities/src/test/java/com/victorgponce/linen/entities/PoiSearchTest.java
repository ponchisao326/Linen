package com.victorgponce.linen.entities;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PoiSearchTest {

    private static final int MIN_SECTION = -4;
    private static final int MAX_SECTION = 20;
    private static final int MIN_Y = MIN_SECTION * 16;
    private static final int MAX_Y = MAX_SECTION * 16 - 1;
    private static final int TYPES = 4;
    private static final int ROUNDS = 3000;
    private static final int[] RADII = {0, 1, 5, 15, 16, 17, 31, 32, 47, 48};

    private record Poi(int id, int type, int x, int y, int z, boolean free) {

        BlockPos pos() {
            return new BlockPos(this.x, this.y, this.z);
        }
    }

    private record SectionKey(int x, int y, int z) {
    }

    private record ColumnKey(int x, int z) {
    }

    private record Query(BlockPos origin, int radius, Predicate<Integer> type, Predicate<Poi> occupancy, int salt, int rejectEvery) {
    }

    private static final class World {

        private final Map<SectionKey, Map<Integer, Set<Poi>>> sections = new HashMap<>();
        private int nextId;

        Poi add(int type, int x, int y, int z, boolean free) {
            Poi poi = new Poi(this.nextId++, type, x, y, z, free);
            this.sections.computeIfAbsent(new SectionKey(x >> 4, y >> 4, z >> 4), key -> new HashMap<>()).computeIfAbsent(type, key -> new HashSet<>()).add(poi);
            return poi;
        }

        void addEmptySection(int x, int y, int z, boolean withEmptyType) {
            Map<Integer, Set<Poi>> section = this.sections.computeIfAbsent(new SectionKey(x, y, z), key -> new HashMap<>());
            if (withEmptyType) {
                section.computeIfAbsent(TYPES, key -> new HashSet<>());
            }
        }

        Map<Integer, Set<Poi>> at(int x, int y, int z) {
            return this.sections.get(new SectionKey(x, y, z));
        }
    }

    private static final class Columns implements PoiColumns<Integer, Poi> {

        private final World world;
        private final boolean loadUnread;
        private final Set<ColumnKey> read = new HashSet<>();
        private final List<ColumnKey> readOrder = new ArrayList<>();

        Columns(World world, boolean loadUnread) {
            this.world = world;
            this.loadUnread = loadUnread;
        }

        @Override
        public int minSection() {
            return MIN_SECTION;
        }

        @Override
        public int maxSection() {
            return MAX_SECTION;
        }

        @Override
        public void load(int chunkX, int chunkZ) {
            if (this.loadUnread && this.read.add(new ColumnKey(chunkX, chunkZ))) {
                this.readOrder.add(new ColumnKey(chunkX, chunkZ));
            }
        }

        @Override
        public Map<Integer, Set<Poi>> section(int chunkX, int sectionY, int chunkZ) {
            return this.read.contains(new ColumnKey(chunkX, chunkZ)) ? this.world.at(chunkX, sectionY, chunkZ) : null;
        }

        @Override
        public int x(Poi record) {
            return record.x();
        }

        @Override
        public int y(Poi record) {
            return record.y();
        }

        @Override
        public int z(Poi record) {
            return record.z();
        }
    }

    private static final class Vanilla {

        private final World world;
        private final Set<ColumnKey> read = new HashSet<>();
        private final List<ColumnKey> readOrder = new ArrayList<>();

        Vanilla(World world) {
            this.world = world;
        }

        Optional<Map<Integer, Set<Poi>>> getOrLoad(int x, int y, int z) {
            if (this.read.add(new ColumnKey(x, z))) {
                this.readOrder.add(new ColumnKey(x, z));
            }
            return Optional.ofNullable(this.world.at(x, y, z));
        }

        Stream<Poi> getInChunk(Predicate<Integer> type, Predicate<Poi> occupancy, ChunkPos chunk) {
            return IntStream.range(MIN_SECTION, MAX_SECTION).boxed()
                    .map(y -> getOrLoad(chunk.x, y, chunk.z))
                    .filter(Optional::isPresent)
                    .flatMap(section -> section.get().entrySet().stream().filter(entry -> type.test(entry.getKey())).flatMap(entry -> entry.getValue().stream()).filter(occupancy));
        }

        Stream<Poi> getInSquare(Query query) {
            int ring = Math.floorDiv(query.radius(), 16) + 1;
            BlockPos origin = query.origin();
            return ChunkPos.rangeClosed(new ChunkPos(origin), ring)
                    .flatMap(chunk -> getInChunk(query.type(), query.occupancy(), chunk))
                    .filter(poi -> Math.abs(poi.x() - origin.getX()) <= query.radius() && Math.abs(poi.z() - origin.getZ()) <= query.radius());
        }

        Stream<Poi> getInRange(Query query) {
            int rangeSquared = query.radius() * query.radius();
            return getInSquare(query).filter(poi -> poi.pos().distSqr(query.origin()) <= (double) rangeSquared);
        }
    }

    private static final class Calls {

        private final List<Integer> tested = new ArrayList<>();
        private final Query query;

        Calls(Query query) {
            this.query = query;
        }

        boolean accepts(Poi poi) {
            this.tested.add(poi.id());
            return Math.floorMod(poi.id() * 31 + this.query.salt(), this.query.rejectEvery()) != 0;
        }
    }

    @Test
    void firstAcceptedMatchesVanillaFindFirst() {
        forRandomWorlds((world, query) -> {
            Vanilla vanilla = new Vanilla(world);
            Calls vanillaCalls = new Calls(query);
            Poi expected = vanilla.getInRange(query).filter(vanillaCalls::accepts).findFirst().orElse(null);

            Columns columns = new Columns(world, true);
            Calls calls = new Calls(query);
            Poi actual = search(columns, query).first(calls::accepts);

            assertSame(expected, actual);
            assertEquals(vanillaCalls.tested, calls.tested);
            assertEquals(vanilla.readOrder, columns.readOrder);
        });
    }

    @Test
    void allAcceptedMatchesVanillaCollectInStreamOrder() {
        forRandomWorlds((world, query) -> {
            Vanilla vanilla = new Vanilla(world);
            Calls vanillaCalls = new Calls(query);
            List<Poi> expected = vanilla.getInRange(query).filter(vanillaCalls::accepts).toList();

            Columns columns = new Columns(world, true);
            Calls calls = new Calls(query);
            List<Poi> actual = search(columns, query).all(calls::accepts);

            assertEquals(expected, actual);
            assertEquals(vanillaCalls.tested, calls.tested);
            assertEquals(vanilla.readOrder, columns.readOrder);
        });
    }

    @Test
    void nearestFirstMatchesVanillaSortedStream() {
        forRandomWorlds((world, query) -> {
            Vanilla vanilla = new Vanilla(world);
            Calls vanillaCalls = new Calls(query);
            List<Poi> expected = vanilla.getInRange(query).filter(vanillaCalls::accepts).sorted(Comparator.comparingDouble(poi -> poi.pos().distSqr(query.origin()))).limit(5L).toList();

            Columns columns = new Columns(world, true);
            Calls calls = new Calls(query);
            List<Poi> actual = search(columns, query).nearestFirst(calls::accepts).stream().limit(5L).toList();

            assertEquals(expected, actual);
            assertEquals(vanillaCalls.tested, calls.tested);
            assertEquals(vanilla.readOrder, columns.readOrder);
        });
    }

    @Test
    void closestMatchesVanillaMinIncludingTies() {
        forRandomWorlds((world, query) -> {
            Vanilla vanilla = new Vanilla(world);
            Calls vanillaCalls = new Calls(query);
            Poi expected = vanilla.getInRange(query).filter(vanillaCalls::accepts).min(Comparator.comparingDouble(poi -> poi.pos().distSqr(query.origin()))).orElse(null);

            Columns columns = new Columns(world, true);
            Calls calls = new Calls(query);
            Poi actual = search(columns, query).closest(calls::accepts);

            assertSame(expected, actual);
            assertTrue(new HashSet<>(vanillaCalls.tested).containsAll(calls.tested));
            assertEquals(vanilla.readOrder, columns.readOrder);
        });
    }

    @Test
    void closestInSquareMatchesVanillaPortalComparator() {
        forRandomWorlds((world, query) -> {
            Vanilla vanilla = new Vanilla(world);
            Calls vanillaCalls = new Calls(query);
            Comparator<Poi> portalOrder = Comparator.comparingDouble((Poi poi) -> poi.pos().distSqr(query.origin())).thenComparingInt(Poi::y);
            Poi expected = vanilla.getInSquare(query).filter(vanillaCalls::accepts).min(portalOrder).orElse(null);

            Columns columns = new Columns(world, true);
            Calls calls = new Calls(query);
            Poi actual = search(columns, query).closestInSquare(calls::accepts);

            assertSame(expected, actual);
            assertTrue(new HashSet<>(vanillaCalls.tested).containsAll(calls.tested));
            assertEquals(vanilla.readOrder, columns.readOrder);
        });
    }

    @Test
    void closestDoesNotPruneASectionThatOnlyLooksFartherFromBlockCenters() {
        World world = new World();
        Poi west = world.add(0, -22, 64, 1, true);
        Poi east = world.add(0, 16, 64, 0, true);
        Query query = new Query(new BlockPos(-3, 64, 0), 48, type -> true, poi -> true, 0, Integer.MAX_VALUE);

        Poi expected = new Vanilla(world).getInRange(query).min(Comparator.comparingDouble(poi -> poi.pos().distSqr(query.origin()))).orElse(null);
        Poi actual = search(new Columns(world, true), query).closest(poi -> true);

        assertSame(east, expected);
        assertSame(east, actual);
        assertTrue(west.pos().distSqr(query.origin()) > east.pos().distSqr(query.origin()));
    }

    @Test
    void closestKeepsRecordsExactlyOnTheRadiusAndBreaksTiesInVanillaOrder() {
        World world = new World();
        Poi rejected = world.add(0, 3, 64, 0, true);
        Poi eastOnRadius = world.add(0, 48, 64, 0, true);
        Poi aboveOnRadius = world.add(0, 0, 112, 0, true);
        Poi outside = world.add(0, 48, 65, 0, true);
        Query query = new Query(new BlockPos(0, 64, 0), 48, type -> true, poi -> true, 0, Integer.MAX_VALUE);

        Poi expected = new Vanilla(world).getInRange(query).filter(poi -> poi != rejected).min(Comparator.comparingDouble(poi -> poi.pos().distSqr(query.origin()))).orElse(null);
        Poi actual = search(new Columns(world, true), query).closest(poi -> poi != rejected);
        List<Poi> inRange = search(new Columns(world, true), query).all(poi -> true);

        assertSame(aboveOnRadius, expected);
        assertSame(aboveOnRadius, actual);
        assertTrue(inRange.containsAll(List.of(rejected, eastOnRadius, aboveOnRadius)));
        assertFalse(inRange.contains(outside));
    }

    @Test
    void closestFindsRecordsWhenTheOriginIsOutsideTheWorldHeight() {
        World world = new World();
        Poi top = world.add(0, 2, MAX_Y, 2, true);
        Query query = new Query(new BlockPos(0, MAX_Y + 20, 0), 32, type -> true, poi -> true, 0, Integer.MAX_VALUE);

        assertSame(top, search(new Columns(world, true), query).closest(poi -> true));
        assertSame(top, search(new Columns(world, true), query).closestInSquare(poi -> true));
    }

    @Test
    void skippingUnreadColumnsLoadsNothingAndSeesOnlyReadColumns() {
        World world = new World();
        Poi readColumn = world.add(0, 20, 64, 0, true);
        world.add(0, 1, 64, 1, true);
        Columns columns = new Columns(world, false);
        columns.read.add(new ColumnKey(1, 0));
        Query query = new Query(new BlockPos(0, 64, 0), 48, type -> true, poi -> true, 0, Integer.MAX_VALUE);

        PoiSearch<Integer, Poi> search = search(columns, query);

        assertSame(readColumn, search.closest(poi -> true));
        assertEquals(List.of(readColumn), search.all(poi -> true));
        assertTrue(columns.readOrder.isEmpty());
    }

    private static PoiSearch<Integer, Poi> search(Columns columns, Query query) {
        BlockPos origin = query.origin();
        return new PoiSearch<>(columns, query.type(), query.occupancy(), origin.getX(), origin.getY(), origin.getZ(), query.radius());
    }

    private interface Round {

        void check(World world, Query query);
    }

    private static void forRandomWorlds(Round round) {
        Random random = new Random(20261130L);
        for (int index = 0; index < ROUNDS; index++) {
            int radius = random.nextInt(4) == 0 ? random.nextInt(65) : RADII[random.nextInt(RADII.length)];
            BlockPos origin = new BlockPos(random.nextInt(49) - 24, originY(random), random.nextInt(49) - 24);
            World world = randomWorld(random, origin, radius);
            int typeMask = random.nextInt(1 << TYPES);
            Predicate<Integer> type = random.nextInt(4) == 0 ? value -> true : value -> (typeMask >> value & 1) == 1;
            Predicate<Poi> occupancy = switch (random.nextInt(3)) {
                case 0 -> Poi::free;
                case 1 -> poi -> !poi.free();
                default -> poi -> true;
            };
            int rejectEvery = random.nextInt(3) == 0 ? Integer.MAX_VALUE : 2 + random.nextInt(4);
            round.check(world, new Query(origin, radius, type, occupancy, random.nextInt(1000), rejectEvery));
        }
    }

    private static int originY(Random random) {
        return switch (random.nextInt(8)) {
            case 0 -> MAX_Y + 1 + random.nextInt(40);
            case 1 -> MIN_Y - 1 - random.nextInt(40);
            default -> MIN_Y + random.nextInt(MAX_Y - MIN_Y + 1);
        };
    }

    private static World randomWorld(Random random, BlockPos origin, int radius) {
        World world = new World();
        int spread = random.nextBoolean() ? radius + 20 : Math.max(2, radius / 4);
        int count = random.nextInt(160);
        Function<Integer, Integer> offset = center -> center + random.nextInt(2 * spread + 1) - spread;
        for (int index = 0; index < count; index++) {
            int x = offset.apply(origin.getX());
            int y = Math.clamp(offset.apply(origin.getY()), MIN_Y, MAX_Y);
            int z = offset.apply(origin.getZ());
            int type = random.nextInt(TYPES);
            boolean free = random.nextBoolean();
            world.add(type, x, y, z, free);
            if (random.nextInt(3) == 0) {
                world.add(type, 2 * origin.getX() - x, y, z, free);
            }
            if (random.nextInt(4) == 0) {
                world.add(random.nextInt(TYPES), x, y, 2 * origin.getZ() - z, random.nextBoolean());
            }
            if (random.nextInt(5) == 0) {
                world.add(type, z - origin.getZ() + origin.getX(), y, x - origin.getX() + origin.getZ(), free);
            }
        }
        for (int index = random.nextInt(4); index > 0; index--) {
            world.addEmptySection((origin.getX() >> 4) + random.nextInt(5) - 2, Math.clamp(origin.getY() >> 4, MIN_SECTION, MAX_SECTION - 1), (origin.getZ() >> 4) + random.nextInt(5) - 2, random.nextBoolean());
        }
        return world;
    }
}
