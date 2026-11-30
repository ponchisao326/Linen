package com.victorgponce.linen.worldgen;

import com.victorgponce.linen.worldgen.mixin.swamp_hut_cat_deadlock.WorldGenRegionAccessor;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkDependencies;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.structure.StructureStart;

import java.util.function.Supplier;

// Paper patch 0675 Fix swamp hut cat generation deadlock
public final class CatStructureLookup {

    private static final RegionScope<WorldGenRegion, ChunkStatus, ChunkAccess> REFERENCES = new RegionScope<>(new GenerationRegions());

    private CatStructureLookup() {
    }

    public static StructureStart find(ServerLevelAccessor level, StructureManager structures, Supplier<StructureStart> lookup) {
        if (level instanceof WorldGenRegion region) {
            return REFERENCES.during(region, structures, lookup);
        }
        return lookup.get();
    }

    public static ChunkAccess referencesChunk(StructureManager structures, int chunkX, int chunkZ, ChunkStatus status) {
        return REFERENCES.chunk(structures, chunkX, chunkZ, status);
    }

    private static final class GenerationRegions implements RegionScope.Regions<WorldGenRegion, ChunkStatus, ChunkAccess> {

        @Override
        public int distance(WorldGenRegion region, int chunkX, int chunkZ) {
            return region.getCenter().getChessboardDistance(chunkX, chunkZ);
        }

        @Override
        public int dependencyCount(WorldGenRegion region) {
            return dependencies(region).size();
        }

        @Override
        public boolean allows(WorldGenRegion region, int distance, ChunkStatus status) {
            return status.isOrBefore(dependencies(region).get(distance));
        }

        @Override
        public ChunkAccess chunk(WorldGenRegion region, int chunkX, int chunkZ, ChunkStatus status) {
            return region.getChunk(chunkX, chunkZ, status);
        }

        private static ChunkDependencies dependencies(WorldGenRegion region) {
            return ((WorldGenRegionAccessor) region).linen$generatingStep().directDependencies();
        }
    }
}
