package com.victorgponce.linen.spawning.mixin.async_mob_spawning;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.victorgponce.linen.spawning.AsyncMobSpawning;
import com.victorgponce.linen.spawning.AsyncSpawnSlot;
import com.victorgponce.linen.spawning.SpawnStateSnapshots;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LocalMobCapCalculator;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.function.Consumer;

// Pufferfish patch Optimize mob spawning in ServerChunkCache
@Mixin(ServerChunkCache.class)
abstract class ServerChunkCacheMixin implements SpawnStateSnapshots {

    @Shadow
    @Final
    ServerLevel level;

    @Shadow
    @Final
    public ChunkMap chunkMap;

    @Unique
    private final AsyncSpawnSlot<NaturalSpawner.SpawnState> linen$spawnStates = AsyncMobSpawning.newSlot((ServerChunkCache) (Object) this);

    @Shadow
    private void getFullChunk(long pos, Consumer<LevelChunk> chunkConsumer) {
        throw new AssertionError();
    }

    @Override
    public void linen$snapshotSpawnState() {
        AsyncMobSpawning.snapshot(this.linen$spawnStates, this.level, this.chunkMap, (pos, chunkConsumer) -> this.getFullChunk(pos, chunkConsumer));
    }

    @WrapOperation(method = "tickChunks", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;getAllEntities()Ljava/lang/Iterable;"))
    private Iterable<Entity> linen$skipEntitiesForSnapshotState(ServerLevel level, Operation<Iterable<Entity>> original) {
        return this.linen$spawnStates.entities(level.getServer().getTickCount(), () -> original.call(level));
    }

    @WrapOperation(method = "tickChunks", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/NaturalSpawner;createState(ILjava/lang/Iterable;Lnet/minecraft/world/level/NaturalSpawner$ChunkGetter;Lnet/minecraft/world/level/LocalMobCapCalculator;)Lnet/minecraft/world/level/NaturalSpawner$SpawnState;"))
    private NaturalSpawner.SpawnState linen$adoptSnapshotState(int spawnableChunks, Iterable<Entity> entities, NaturalSpawner.ChunkGetter chunks, LocalMobCapCalculator calculator, Operation<NaturalSpawner.SpawnState> original) {
        if (!AsyncMobSpawning.supports(calculator) && this.linen$spawnStates.latchUnsupported()) {
            AsyncMobSpawning.reportUnsupported(this.level, calculator);
        }
        return this.linen$spawnStates.state(entities, this.level::getAllEntities, source -> original.call(spawnableChunks, source, chunks, calculator), computed -> linen$withSpawnableChunks(computed, spawnableChunks));
    }

    @Unique
    private static NaturalSpawner.SpawnState linen$withSpawnableChunks(NaturalSpawner.SpawnState computed, int spawnableChunks) {
        SpawnStateAccessor snapshot = (SpawnStateAccessor) computed;
        return SpawnStateAccessor.linen$newSpawnState(spawnableChunks, snapshot.linen$snapshotMobCategoryCounts(), snapshot.linen$snapshotSpawnPotential(), snapshot.linen$snapshotMobCapCalculator());
    }
}
