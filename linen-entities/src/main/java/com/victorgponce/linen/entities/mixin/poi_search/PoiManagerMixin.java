package com.victorgponce.linen.entities.mixin.poi_search;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.victorgponce.linen.entities.PoiQueries;
import com.victorgponce.linen.entities.PoiSectionSource;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiSection;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.chunk.storage.ChunkIOErrorReporter;
import net.minecraft.world.level.chunk.storage.SectionStorage;
import net.minecraft.world.level.chunk.storage.SimpleRegionStorage;
import org.spongepowered.asm.mixin.Mixin;

import java.util.Optional;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Stream;

// Paper patch 1011 Optimise general POI access in PoiManager
@Mixin(PoiManager.class)
abstract class PoiManagerMixin extends SectionStorage<PoiSection> implements PoiSectionSource {

    PoiManagerMixin(SimpleRegionStorage storage, Function<Runnable, Codec<PoiSection>> codec, Function<Runnable, PoiSection> factory, RegistryAccess registries, ChunkIOErrorReporter errorReporter, LevelHeightAccessor heightAccessor) {
        super(storage, codec, factory, registries, errorReporter, heightAccessor);
    }

    @Override
    public Optional<PoiSection> linen$section(long sectionKey) {
        return this.get(sectionKey);
    }

    @Override
    public Optional<PoiSection> linen$loadSection(long sectionKey) {
        return this.getOrLoad(sectionKey);
    }

    @Override
    public LevelHeightAccessor linen$heightAccessor() {
        return this.levelHeightAccessor;
    }

    @WrapMethod(method = "find")
    private Optional<BlockPos> linen$findInVanillaOrder(Predicate<Holder<PoiType>> type, Predicate<BlockPos> position, BlockPos origin, int radius, PoiManager.Occupancy occupancy, Operation<Optional<BlockPos>> original) {
        return PoiQueries.find((PoiManager) (Object) this, type, position, origin, radius, occupancy);
    }

    @WrapMethod(method = "findClosest(Ljava/util/function/Predicate;Lnet/minecraft/core/BlockPos;ILnet/minecraft/world/entity/ai/village/poi/PoiManager$Occupancy;)Ljava/util/Optional;")
    private Optional<BlockPos> linen$findClosestOutwards(Predicate<Holder<PoiType>> type, BlockPos origin, int radius, PoiManager.Occupancy occupancy, Operation<Optional<BlockPos>> original) {
        return PoiQueries.closest((PoiManager) (Object) this, type, origin, radius, occupancy);
    }

    @WrapMethod(method = "findClosest(Ljava/util/function/Predicate;Ljava/util/function/Predicate;Lnet/minecraft/core/BlockPos;ILnet/minecraft/world/entity/ai/village/poi/PoiManager$Occupancy;)Ljava/util/Optional;")
    private Optional<BlockPos> linen$findClosestMatchingOutwards(Predicate<Holder<PoiType>> type, Predicate<BlockPos> position, BlockPos origin, int radius, PoiManager.Occupancy occupancy, Operation<Optional<BlockPos>> original) {
        return PoiQueries.closest((PoiManager) (Object) this, type, position, origin, radius, occupancy);
    }

    @WrapMethod(method = "findClosestWithType")
    private Optional<Pair<Holder<PoiType>, BlockPos>> linen$findClosestWithTypeOutwards(Predicate<Holder<PoiType>> type, BlockPos origin, int radius, PoiManager.Occupancy occupancy, Operation<Optional<Pair<Holder<PoiType>, BlockPos>>> original) {
        return PoiQueries.closestWithType((PoiManager) (Object) this, type, origin, radius, occupancy);
    }

    @WrapMethod(method = "take")
    private Optional<BlockPos> linen$takeInVanillaOrder(Predicate<Holder<PoiType>> type, BiPredicate<Holder<PoiType>, BlockPos> accepts, BlockPos origin, int radius, Operation<Optional<BlockPos>> original) {
        return PoiQueries.take((PoiManager) (Object) this, type, accepts, origin, radius);
    }

    @WrapMethod(method = "getRandom")
    private Optional<BlockPos> linen$shuffleWithoutStreams(Predicate<Holder<PoiType>> type, Predicate<BlockPos> position, PoiManager.Occupancy occupancy, BlockPos origin, int radius, RandomSource random, Operation<Optional<BlockPos>> original) {
        return PoiQueries.random((PoiManager) (Object) this, type, position, occupancy, origin, radius, random);
    }

    @WrapMethod(method = "findAllClosestFirstWithType")
    private Stream<Pair<Holder<PoiType>, BlockPos>> linen$sortWithoutStreams(Predicate<Holder<PoiType>> type, Predicate<BlockPos> position, BlockPos origin, int radius, PoiManager.Occupancy occupancy, Operation<Stream<Pair<Holder<PoiType>, BlockPos>>> original) {
        return PoiQueries.closestFirstWithType((PoiManager) (Object) this, type, position, origin, radius, occupancy);
    }
}
