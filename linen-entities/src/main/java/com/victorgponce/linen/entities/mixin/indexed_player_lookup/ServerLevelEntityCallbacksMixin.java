package com.victorgponce.linen.entities.mixin.indexed_player_lookup;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.victorgponce.linen.entities.IndexedPlayers;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

// Paper patch 0304 Optimise EntityGetter getPlayerByUUID in ServerLevel entity callbacks
@Mixin(targets = "net.minecraft.server.level.ServerLevel$EntityCallbacks")
abstract class ServerLevelEntityCallbacksMixin {

    @Shadow
    @Final
    ServerLevel field_26936;

    @WrapOperation(method = "onTrackingStart(Lnet/minecraft/world/entity/Entity;)V", at = @At(value = "INVOKE", target = "Ljava/util/List;add(Ljava/lang/Object;)Z"))
    private boolean linen$indexAddedPlayer(List<ServerPlayer> players, Object player, Operation<Boolean> original) {
        boolean added = original.call(players, player);
        if (added) {
            ((IndexedPlayers) this.field_26936).linen$playerIndex().added((ServerPlayer) player);
        }
        return added;
    }

    @WrapOperation(method = "onTrackingEnd(Lnet/minecraft/world/entity/Entity;)V", at = @At(value = "INVOKE", target = "Ljava/util/List;remove(Ljava/lang/Object;)Z"))
    private boolean linen$unindexRemovedPlayer(List<ServerPlayer> players, Object player, Operation<Boolean> original) {
        boolean removed = original.call(players, player);
        if (removed) {
            ((IndexedPlayers) this.field_26936).linen$playerIndex().removed((ServerPlayer) player, players);
        }
        return removed;
    }
}
