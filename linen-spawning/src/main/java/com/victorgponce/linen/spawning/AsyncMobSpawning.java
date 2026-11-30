package com.victorgponce.linen.spawning;

import com.google.common.collect.Iterables;
import com.victorgponce.linen.common.Linen;
import com.victorgponce.linen.common.concurrent.LinenExecutors;
import com.victorgponce.linen.common.feature.FeatureBootstrap;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LocalMobCapCalculator;
import net.minecraft.world.level.NaturalSpawner;

import java.util.concurrent.Executor;

// Pufferfish patch Optimize mob spawning in ServerChunkCache
public final class AsyncMobSpawning {

    private static final String OWNER = "mob-spawning";
    private static final int THREADS = 1;
    private static final int SPAWNABLE_CHUNKS_SET_ON_ADOPTION = 0;
    private static final boolean PER_PLAYER_MOB_CAPS = FeatureBootstrap.activeRegistry().isApplied(SpawningFeatures.PER_PLAYER_MOB_CAPS.id());
    private static final Class<? extends LocalMobCapCalculator> EXPECTED_CALCULATOR = PER_PLAYER_MOB_CAPS ? PerPlayerMobCaps.class : LocalMobCapCalculator.class;
    private static final Executor WORKER = command -> LinenExecutors.fixed(OWNER, THREADS).execute(command);

    private AsyncMobSpawning() {
    }

    public static AsyncSpawnSlot<NaturalSpawner.SpawnState> newSlot(ServerChunkCache chunks) {
        return new AsyncSpawnSlot<>(WORKER, failure -> Linen.LOGGER.warn("Linen async mob spawning failed in {} and counts mobs on the server thread until a later snapshot succeeds, further failures there are not logged", chunks.getLevel().dimension().location(), failure));
    }

    public static void snapshot(AsyncSpawnSlot<NaturalSpawner.SpawnState> slot, ServerLevel level, ChunkMap chunkMap, NaturalSpawner.ChunkGetter chunks) {
        if (!slot.canSubmit()) {
            return;
        }
        Entity[] entities = Iterables.toArray(level.getAllEntities(), Entity.class);
        LocalMobCapCalculator calculator = PER_PLAYER_MOB_CAPS ? PerPlayerMobCaps.create(chunkMap, level) : SnapshotMobCapCalculator.create(chunkMap, level);
        slot.submit(level.getServer().getTickCount(), superseded -> NaturalSpawner.createState(SPAWNABLE_CHUNKS_SET_ON_ADOPTION, new SnapshotIterable<>(entities, superseded), chunks, calculator));
    }

    public static boolean supports(LocalMobCapCalculator calculator) {
        return calculator.getClass() == EXPECTED_CALCULATOR;
    }

    public static void reportUnsupported(ServerLevel level, LocalMobCapCalculator calculator) {
        Linen.LOGGER.warn("Linen async mob spawning stays on the server thread in {} because {} replaces the mob cap calculator", level.dimension().location(), calculator.getClass().getName());
    }
}
