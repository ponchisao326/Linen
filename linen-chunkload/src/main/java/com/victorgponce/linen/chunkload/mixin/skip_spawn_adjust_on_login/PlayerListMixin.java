package com.victorgponce.linen.chunkload.mixin.skip_spawn_adjust_on_login;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.authlib.GameProfile;
import com.victorgponce.linen.chunkload.DeferredSpawnAdjust;
import com.victorgponce.linen.chunkload.SpawnAdjustSkip;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;

// Paper patch 0334 Don't move existing players to world spawn in PlayerList
@Mixin(PlayerList.class)
abstract class PlayerListMixin {

    @WrapOperation(method = {"getPlayerForLogin", "respawn"}, at = @At(value = "NEW", target = "(Lnet/minecraft/server/MinecraftServer;Lnet/minecraft/server/level/ServerLevel;Lcom/mojang/authlib/GameProfile;Lnet/minecraft/server/level/ClientInformation;)Lnet/minecraft/server/level/ServerPlayer;"))
    private ServerPlayer linen$createWithoutSpawnSearch(MinecraftServer server, ServerLevel level, GameProfile profile, ClientInformation information, Operation<ServerPlayer> original) {
        return SpawnAdjustSkip.during(() -> original.call(server, level, profile, information));
    }

    @WrapOperation(method = "placeNewPlayer", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;setServerLevel(Lnet/minecraft/server/level/ServerLevel;)V"))
    private void linen$adjustOnlyNewPlayers(ServerPlayer player, ServerLevel level, Operation<Void> original, @Local(ordinal = 0) Optional<CompoundTag> savedData) {
        if (savedData.isEmpty() && ((DeferredSpawnAdjust) player).linen$spawnAdjustDeferred()) {
            player.moveTo(player.adjustSpawnLocation(level, level.getSharedSpawnPos()).getBottomCenter(), 0.0F, 0.0F);
        }
        original.call(player, level);
    }
}
