package com.victorgponce.linen.chunkload.mixin.skip_spawn_adjust_on_login;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.victorgponce.linen.chunkload.SpawnAdjustSkip;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// Paper patch 0334 Don't move existing players to world spawn in ServerPlayer
@Mixin(ServerPlayer.class)
abstract class ServerPlayerMixin {

    @WrapOperation(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;adjustSpawnLocation(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/core/BlockPos;"))
    private BlockPos linen$keepSharedSpawnUntilPlaced(ServerPlayer player, ServerLevel level, BlockPos spawn, Operation<BlockPos> original) {
        return SpawnAdjustSkip.active() ? spawn : original.call(player, level, spawn);
    }
}
