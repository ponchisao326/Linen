package com.victorgponce.linen.entities;

import com.mojang.datafixers.util.Pair;
import com.victorgponce.linen.entities.mixin.poi_search.PoiRecordAccessor;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiRecord;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.BelowZeroRetrogen;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Spliterator;
import java.util.function.BiPredicate;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

// Paper patch 1011 Optimise general POI access
public final class PoiQueries {

    private static final Predicate<PoiRecord> ANY = record -> true;
    private static final int LIST_CHARACTERISTICS = Spliterator.ORDERED | Spliterator.SIZED | Spliterator.SUBSIZED;

    private PoiQueries() {
    }

    public static Optional<BlockPos> find(PoiManager manager, Predicate<Holder<PoiType>> type, Predicate<BlockPos> position, BlockPos origin, int radius, PoiManager.Occupancy occupancy) {
        return positionOf(search(manager, type, occupancy, origin, radius).first(record -> position.test(record.getPos())));
    }

    public static Optional<BlockPos> closest(PoiManager manager, Predicate<Holder<PoiType>> type, BlockPos origin, int radius, PoiManager.Occupancy occupancy) {
        return positionOf(search(manager, type, occupancy, origin, radius).closest(ANY));
    }

    public static Optional<BlockPos> closest(PoiManager manager, Predicate<Holder<PoiType>> type, Predicate<BlockPos> position, BlockPos origin, int radius, PoiManager.Occupancy occupancy) {
        return positionOf(search(manager, type, occupancy, origin, radius).closest(record -> position.test(record.getPos())));
    }

    public static Optional<Pair<Holder<PoiType>, BlockPos>> closestWithType(PoiManager manager, Predicate<Holder<PoiType>> type, BlockPos origin, int radius, PoiManager.Occupancy occupancy) {
        PoiRecord record = search(manager, type, occupancy, origin, radius).closest(ANY);
        return record == null ? Optional.empty() : Optional.of(Pair.of(record.getPoiType(), record.getPos()));
    }

    public static Optional<BlockPos> take(PoiManager manager, Predicate<Holder<PoiType>> type, BiPredicate<Holder<PoiType>, BlockPos> accepts, BlockPos origin, int radius) {
        PoiRecord record = search(manager, type, PoiManager.Occupancy.HAS_SPACE, origin, radius).first(candidate -> accepts.test(candidate.getPoiType(), candidate.getPos()));
        if (record == null) {
            return Optional.empty();
        }
        ((PoiRecordAccessor) record).linen$acquireTicket();
        return Optional.of(record.getPos());
    }

    public static Optional<BlockPos> random(PoiManager manager, Predicate<Holder<PoiType>> type, Predicate<BlockPos> position, PoiManager.Occupancy occupancy, BlockPos origin, int radius, RandomSource random) {
        List<PoiRecord> records = search(manager, type, occupancy, origin, radius).all(ANY);
        Util.shuffle(records, random);
        for (PoiRecord record : records) {
            if (position.test(record.getPos())) {
                return Optional.of(record.getPos());
            }
        }
        return Optional.empty();
    }

    public static Stream<Pair<Holder<PoiType>, BlockPos>> closestFirstWithType(PoiManager manager, Predicate<Holder<PoiType>> type, Predicate<BlockPos> position, BlockPos origin, int radius, PoiManager.Occupancy occupancy) {
        return deferred(() -> withTypes(search(manager, type, occupancy, origin, radius).nearestFirst(record -> position.test(record.getPos()))));
    }

    public static Stream<Pair<Holder<PoiType>, BlockPos>> allWithType(PoiManager manager, Predicate<Holder<PoiType>> type, Predicate<BlockPos> position, BlockPos origin, int radius, PoiManager.Occupancy occupancy) {
        return deferred(() -> withTypes(search(manager, type, occupancy, origin, radius).all(record -> position.test(record.getPos()))));
    }

    public static Optional<BlockPos> closestPortal(PoiManager manager, ServerLevel level, BlockPos origin, int radius, WorldBorder border) {
        PoiRecord record = search(manager, holder -> holder.is(PoiTypes.NETHER_PORTAL), PoiManager.Occupancy.ANY, origin, radius, true)
                .closestInSquare(candidate -> border.isWithinBounds(candidate.getPos()) && isPortal(level, candidate.getPos()));
        return positionOf(record);
    }

    private static boolean isPortal(ServerLevel level, BlockPos pos) {
        if (!PoiSearchToggle.PORTAL_NO_FULL_LOAD.enabled()) {
            return level.getBlockState(pos).hasProperty(BlockStateProperties.HORIZONTAL_AXIS);
        }
        ChunkAccess chunk = level.getChunk(SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ()), ChunkStatus.EMPTY);
        BelowZeroRetrogen retrogen = chunk.getBelowZeroRetrogen();
        if (!chunk.getPersistedStatus().isOrAfter(ChunkStatus.FULL) && (retrogen == null || !retrogen.targetStatus().isOrAfter(ChunkStatus.SPAWN))) {
            return false;
        }
        return chunk.getBlockState(pos).hasProperty(BlockStateProperties.HORIZONTAL_AXIS);
    }

    private static PoiSearch<Holder<PoiType>, PoiRecord> search(PoiManager manager, Predicate<Holder<PoiType>> type, PoiManager.Occupancy occupancy, BlockPos origin, int radius) {
        return search(manager, type, occupancy, origin, radius, !PoiSearchToggle.SKIP_UNREAD_COLUMNS.enabled());
    }

    private static PoiSearch<Holder<PoiType>, PoiRecord> search(PoiManager manager, Predicate<Holder<PoiType>> type, PoiManager.Occupancy occupancy, BlockPos origin, int radius, boolean loadColumns) {
        PoiManagerColumns columns = new PoiManagerColumns((PoiSectionSource) manager, loadColumns);
        return new PoiSearch<>(columns, type, occupancy.getTest(), origin.getX(), origin.getY(), origin.getZ(), radius);
    }

    private static Optional<BlockPos> positionOf(PoiRecord record) {
        return record == null ? Optional.empty() : Optional.of(record.getPos());
    }

    private static List<Pair<Holder<PoiType>, BlockPos>> withTypes(List<PoiRecord> records) {
        List<Pair<Holder<PoiType>, BlockPos>> pairs = new ArrayList<>(records.size());
        for (PoiRecord record : records) {
            pairs.add(Pair.of(record.getPoiType(), record.getPos()));
        }
        return pairs;
    }

    private static <E> Stream<E> deferred(Supplier<List<E>> elements) {
        return StreamSupport.stream(() -> elements.get().spliterator(), LIST_CHARACTERISTICS, false);
    }
}
