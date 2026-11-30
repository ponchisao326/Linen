package com.victorgponce.linen.worldgen;

import com.victorgponce.linen.common.feature.Feature;
import com.victorgponce.linen.common.feature.FeatureCatalog;

import java.util.List;

public final class WorldgenFeatures implements FeatureCatalog {

    public static final Feature END_ISLAND_NOISE_CACHE = Feature.parity("worldgen.end-island-noise-cache", "Paper patch 0436 Significantly improve performance of the end generation");
    public static final Feature BORDER_STRUCTURE_SEARCH = Feature.parity("worldgen.border-structure-search", "Paper patch 0871 Optimize nearest structure border iteration");
    public static final Feature FAR_WRITE_WARN_ONCE = Feature.parity("worldgen.far-write-warn-once", "Paper patch 0681 Buffer OOB setBlock calls");
    public static final Feature STRUCTURE_BLOCK_ENTITY_DEADLOCK = Feature.parity("worldgen.structure-block-entity-deadlock", "Paper patch 0688 Fix NBT pieces overriding a block entity during worldgen deadlock");
    public static final Feature SWAMP_HUT_CAT_DEADLOCK = Feature.parity("worldgen.swamp-hut-cat-deadlock", "Paper patch 0675 Fix swamp hut cat generation deadlock");
    public static final Feature TREASURE_MAP_SEED_BIOMES = Feature.behavior("worldgen.treasure-map-seed-biomes", "Paper patch 0363 Use seed based lookup for Treasure Maps");

    @Override
    public List<Feature> features() {
        return List.of(END_ISLAND_NOISE_CACHE, BORDER_STRUCTURE_SEARCH, FAR_WRITE_WARN_ONCE, STRUCTURE_BLOCK_ENTITY_DEADLOCK, SWAMP_HUT_CAT_DEADLOCK, TREASURE_MAP_SEED_BIOMES);
    }
}
