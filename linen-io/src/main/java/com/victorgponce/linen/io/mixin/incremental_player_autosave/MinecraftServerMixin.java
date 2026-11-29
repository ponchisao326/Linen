package com.victorgponce.linen.io.mixin.incremental_player_autosave;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.players.PlayerList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// Paper patch 1030 Incremental chunk and player saving in MinecraftServer
@Mixin(MinecraftServer.class)
abstract class MinecraftServerMixin {

    @WrapOperation(method = "saveEverything", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/players/PlayerList;saveAll()V"))
    private void linen$leavePlayersToTheSchedule(PlayerList players, Operation<Void> original, @Local(argsOnly = true, ordinal = 2) boolean force) {
        if (force) {
            original.call(players);
        }
    }
}
