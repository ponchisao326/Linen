package com.victorgponce.linen.spawning.mixin.per_player_mob_caps;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.victorgponce.linen.spawning.PerPlayerMobCaps;
import com.victorgponce.linen.spawning.SpawnBudget;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// Paper patch 0991 Optional per player mob spawns in NaturalSpawner
@Mixin(NaturalSpawner.class)
abstract class NaturalSpawnerMixin {

    @WrapOperation(method = "spawnForChunk", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/NaturalSpawner$SpawnState;canSpawnForCategory(Lnet/minecraft/world/entity/MobCategory;Lnet/minecraft/world/level/ChunkPos;)Z"))
    private static boolean linen$checkPlayerCaps(NaturalSpawner.SpawnState state, MobCategory category, ChunkPos pos, Operation<Boolean> original) {
        if (((SpawnStateAccessor) state).linen$localMobCapCalculator() instanceof PerPlayerMobCaps caps) {
            return caps.room(category, pos) > 0;
        }
        return original.call(state, category, pos);
    }

    @WrapOperation(method = "spawnForChunk", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/NaturalSpawner;spawnCategoryForChunk(Lnet/minecraft/world/entity/MobCategory;Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/level/chunk/LevelChunk;Lnet/minecraft/world/level/NaturalSpawner$SpawnPredicate;Lnet/minecraft/world/level/NaturalSpawner$AfterSpawnCallback;)V"))
    private static void linen$budgetSpawns(MobCategory category, ServerLevel level, LevelChunk chunk, NaturalSpawner.SpawnPredicate predicate, NaturalSpawner.AfterSpawnCallback callback, Operation<Void> original, @Local(argsOnly = true) NaturalSpawner.SpawnState state) {
        if (((SpawnStateAccessor) state).linen$localMobCapCalculator() instanceof PerPlayerMobCaps caps) {
            original.call(category, level, chunk, predicate, new SpawnBudget(callback, caps.room(category, chunk.getPos())));
            return;
        }
        original.call(category, level, chunk, predicate, callback);
    }

    @ModifyExpressionValue(method = "spawnCategoryForPosition(Lnet/minecraft/world/entity/MobCategory;Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/level/chunk/ChunkAccess;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/NaturalSpawner$SpawnPredicate;Lnet/minecraft/world/level/NaturalSpawner$AfterSpawnCallback;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Mob;getMaxSpawnClusterSize()I"))
    private static int linen$limitClusterToRoom(int clusterSize, @Local(argsOnly = true) NaturalSpawner.AfterSpawnCallback callback) {
        return SpawnBudget.limitCluster(clusterSize, callback);
    }
}
