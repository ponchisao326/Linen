package com.victorgponce.linen.spawning.mixin.mob_spawn_range;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.victorgponce.linen.spawning.SpawnRangePlayers;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

// Spigot patch 0009 Fix Mob Spawning Relative to View Distance in ServerChunkCache
@Mixin(ServerChunkCache.class)
abstract class ServerChunkCacheMixin {

    @Unique
    private final SpawnRangePlayers linen$spawnRangePlayers = new SpawnRangePlayers();

    @WrapOperation(method = "tickChunks", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/NaturalSpawner;spawnForChunk(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/level/chunk/LevelChunk;Lnet/minecraft/world/level/NaturalSpawner$SpawnState;ZZZ)V"))
    private void linen$spawnWithinRange(ServerLevel level, LevelChunk chunk, NaturalSpawner.SpawnState state, boolean spawnFriendlies, boolean spawnMonsters, boolean spawnPersistent, Operation<Void> original) {
        if (this.linen$spawnRangePlayers.allowsSpawning(level, chunk.getPos())) {
            original.call(level, chunk, state, spawnFriendlies, spawnMonsters, spawnPersistent);
        }
    }
}
