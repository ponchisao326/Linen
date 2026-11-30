package com.victorgponce.linen.entities;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

// Paper patch 1011 Optimise general POI access
public final class PoiSearch<K, T> {

    private static final int SECTION_SHIFT = 4;
    private static final int SECTION_SIZE = 16;
    private static final int SECTION_LAST_BLOCK = 15;

    private final PoiColumns<K, T> columns;
    private final Predicate<? super K> type;
    private final Predicate<? super T> occupancy;
    private final int originX;
    private final int originY;
    private final int originZ;
    private final int radius;

    public PoiSearch(PoiColumns<K, T> columns, Predicate<? super K> type, Predicate<? super T> occupancy, int originX, int originY, int originZ, int radius) {
        this.columns = columns;
        this.type = type;
        this.occupancy = occupancy;
        this.originX = originX;
        this.originY = originY;
        this.originZ = originZ;
        this.radius = radius;
    }

    public T first(Predicate<? super T> accepts) {
        First first = new First(accepts);
        inVanillaOrder(first);
        return first.found;
    }

    public List<T> all(Predicate<? super T> accepts) {
        List<T> found = new ArrayList<>();
        inVanillaOrder((record, distance) -> {
            if (accepts.test(record)) {
                found.add(record);
            }
            return true;
        });
        return found;
    }

    public List<T> nearestFirst(Predicate<? super T> accepts) {
        List<T> found = all(accepts);
        found.sort(Comparator.comparingDouble(this::distance));
        return found;
    }

    public T closest(Predicate<? super T> accepts) {
        return closest(lowestSection(), highestSection(), rangeSquared(), false, accepts);
    }

    public T closestInSquare(Predicate<? super T> accepts) {
        return closest(this.columns.minSection(), this.columns.maxSection() - 1, Double.POSITIVE_INFINITY, true, accepts);
    }

    private void inVanillaOrder(Visitor<T> visitor) {
        int ring = vanillaRing();
        int centerX = this.originX >> SECTION_SHIFT;
        int centerZ = this.originZ >> SECTION_SHIFT;
        int minX = (this.originX - this.radius) >> SECTION_SHIFT;
        int maxX = (this.originX + this.radius) >> SECTION_SHIFT;
        int minZ = (this.originZ - this.radius) >> SECTION_SHIFT;
        int maxZ = (this.originZ + this.radius) >> SECTION_SHIFT;
        int minY = lowestSection();
        int maxY = highestSection();
        double limit = rangeSquared();
        for (int z = centerZ - ring; z <= centerZ + ring; z++) {
            for (int x = centerX - ring; x <= centerX + ring; x++) {
                this.columns.load(x, z);
                if (x < minX || x > maxX || z < minZ || z > maxZ) {
                    continue;
                }
                for (int y = minY; y <= maxY; y++) {
                    if (!scan(x, y, z, limit, visitor)) {
                        return;
                    }
                }
            }
        }
    }

    private T closest(int minY, int maxY, double limit, boolean lowerYFirst, Predicate<? super T> accepts) {
        loadVanillaColumns();
        int minX = (this.originX - this.radius) >> SECTION_SHIFT;
        int maxX = (this.originX + this.radius) >> SECTION_SHIFT;
        int minZ = (this.originZ - this.radius) >> SECTION_SHIFT;
        int maxZ = (this.originZ + this.radius) >> SECTION_SHIFT;
        if (minX > maxX || minY > maxY || minZ > maxZ) {
            return null;
        }
        int sizeX = maxX - minX + 1;
        int sizeY = maxY - minY + 1;
        int sizeZ = maxZ - minZ + 1;
        int[] queue = new int[sizeX * sizeY * sizeZ];
        BitSet seen = new BitSet(queue.length);
        int startY = Math.clamp(this.originY >> SECTION_SHIFT, minY, maxY);
        int start = ((startY - minY) * sizeZ + ((this.originZ >> SECTION_SHIFT) - minZ)) * sizeX + ((this.originX >> SECTION_SHIFT) - minX);
        seen.set(start);
        queue[0] = start;
        int head = 0;
        int tail = 1;
        Closest closest = new Closest(limit, lowerYFirst, accepts);
        while (head < tail) {
            int index = queue[head++];
            int offsetX = index % sizeX;
            int offsetZ = (index / sizeX) % sizeZ;
            int offsetY = index / (sizeX * sizeZ);
            int x = minX + offsetX;
            int y = minY + offsetY;
            int z = minZ + offsetZ;
            if (lowerBound(x, y, z) > closest.distance) {
                continue;
            }
            tail = enqueue(queue, seen, tail, offsetX > 0, index - 1);
            tail = enqueue(queue, seen, tail, offsetX < sizeX - 1, index + 1);
            tail = enqueue(queue, seen, tail, offsetZ > 0, index - sizeX);
            tail = enqueue(queue, seen, tail, offsetZ < sizeZ - 1, index + sizeX);
            tail = enqueue(queue, seen, tail, offsetY > 0, index - sizeX * sizeZ);
            tail = enqueue(queue, seen, tail, offsetY < sizeY - 1, index + sizeX * sizeZ);
            closest.enter(x, y, z);
            scan(x, y, z, limit, closest);
        }
        return closest.record;
    }

    private static int enqueue(int[] queue, BitSet seen, int tail, boolean inside, int index) {
        if (!inside || seen.get(index)) {
            return tail;
        }
        seen.set(index);
        queue[tail] = index;
        return tail + 1;
    }

    private void loadVanillaColumns() {
        int ring = vanillaRing();
        int centerX = this.originX >> SECTION_SHIFT;
        int centerZ = this.originZ >> SECTION_SHIFT;
        for (int z = centerZ - ring; z <= centerZ + ring; z++) {
            for (int x = centerX - ring; x <= centerX + ring; x++) {
                this.columns.load(x, z);
            }
        }
    }

    private boolean scan(int sectionX, int sectionY, int sectionZ, double limit, Visitor<T> visitor) {
        Map<K, ? extends Iterable<T>> byType = this.columns.section(sectionX, sectionY, sectionZ);
        if (byType == null) {
            return true;
        }
        for (Map.Entry<K, ? extends Iterable<T>> entry : byType.entrySet()) {
            if (!this.type.test(entry.getKey())) {
                continue;
            }
            for (T record : entry.getValue()) {
                if (!this.occupancy.test(record)) {
                    continue;
                }
                if (Math.abs(this.columns.x(record) - this.originX) > this.radius || Math.abs(this.columns.z(record) - this.originZ) > this.radius) {
                    continue;
                }
                double distance = distance(record);
                if (distance > limit) {
                    continue;
                }
                if (!visitor.visit(record, distance)) {
                    return false;
                }
            }
        }
        return true;
    }

    private double distance(T record) {
        double dx = this.columns.x(record) - (double) this.originX;
        double dy = this.columns.y(record) - (double) this.originY;
        double dz = this.columns.z(record) - (double) this.originZ;
        return dx * dx + dy * dy + dz * dz;
    }

    private double lowerBound(int sectionX, int sectionY, int sectionZ) {
        double gapX = gap(this.originX, sectionX);
        double gapY = gap(this.originY, sectionY);
        double gapZ = gap(this.originZ, sectionZ);
        return gapX * gapX + gapY * gapY + gapZ * gapZ;
    }

    private static int gap(int coordinate, int section) {
        int low = section << SECTION_SHIFT;
        int high = low + SECTION_LAST_BLOCK;
        if (coordinate < low) {
            return low - coordinate;
        }
        return coordinate > high ? coordinate - high : 0;
    }

    private int vanillaRing() {
        return Math.floorDiv(this.radius, SECTION_SIZE) + 1;
    }

    private int lowestSection() {
        return Math.max(this.columns.minSection(), (this.originY - this.radius) >> SECTION_SHIFT);
    }

    private int highestSection() {
        return Math.min(this.columns.maxSection() - 1, (this.originY + this.radius) >> SECTION_SHIFT);
    }

    private double rangeSquared() {
        return this.radius * this.radius;
    }

    @FunctionalInterface
    private interface Visitor<T> {

        boolean visit(T record, double distance);
    }

    private final class First implements Visitor<T> {

        private final Predicate<? super T> accepts;
        private T found;

        private First(Predicate<? super T> accepts) {
            this.accepts = accepts;
        }

        @Override
        public boolean visit(T record, double distance) {
            if (!this.accepts.test(record)) {
                return true;
            }
            this.found = record;
            return false;
        }
    }

    private final class Closest implements Visitor<T> {

        private final boolean lowerYFirst;
        private final Predicate<? super T> accepts;
        private T record;
        private double distance;
        private int recordY;
        private int recordSectionX;
        private int recordSectionY;
        private int recordSectionZ;
        private int sectionX;
        private int sectionY;
        private int sectionZ;

        private Closest(double limit, boolean lowerYFirst, Predicate<? super T> accepts) {
            this.distance = limit;
            this.lowerYFirst = lowerYFirst;
            this.accepts = accepts;
        }

        private void enter(int x, int y, int z) {
            this.sectionX = x;
            this.sectionY = y;
            this.sectionZ = z;
        }

        @Override
        public boolean visit(T candidate, double candidateDistance) {
            if (candidateDistance > this.distance) {
                return true;
            }
            if (this.record != null && !beats(candidate, candidateDistance)) {
                return true;
            }
            if (!this.accepts.test(candidate)) {
                return true;
            }
            this.record = candidate;
            this.distance = candidateDistance;
            this.recordY = PoiSearch.this.columns.y(candidate);
            this.recordSectionX = this.sectionX;
            this.recordSectionY = this.sectionY;
            this.recordSectionZ = this.sectionZ;
            return true;
        }

        private boolean beats(T candidate, double candidateDistance) {
            if (candidateDistance != this.distance) {
                return candidateDistance < this.distance;
            }
            if (this.lowerYFirst) {
                int y = PoiSearch.this.columns.y(candidate);
                if (y != this.recordY) {
                    return y < this.recordY;
                }
            }
            if (this.sectionZ != this.recordSectionZ) {
                return this.sectionZ < this.recordSectionZ;
            }
            if (this.sectionX != this.recordSectionX) {
                return this.sectionX < this.recordSectionX;
            }
            return this.sectionY < this.recordSectionY;
        }
    }
}
