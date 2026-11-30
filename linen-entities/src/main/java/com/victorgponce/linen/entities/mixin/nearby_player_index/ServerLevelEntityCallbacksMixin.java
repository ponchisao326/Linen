package com.victorgponce.linen.entities.mixin.nearby_player_index;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.victorgponce.linen.entities.NearbyPlayerTracking;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

// Paper unapplied patch 1036 Optimise nearby player retrieval in ServerLevel entity callbacks
@Mixin(targets = "net.minecraft.server.level.ServerLevel$EntityCallbacks")
abstract class ServerLevelEntityCallbacksMixin {

    @Shadow
    @Final
    ServerLevel field_26936;

    @WrapOperation(method = "onTrackingStart(Lnet/minecraft/world/entity/Entity;)V", at = @At(value = "INVOKE", target = "Ljava/util/List;add(Ljava/lang/Object;)Z"))
    private boolean linen$indexNearbyPlayer(List<ServerPlayer> players, Object player, Operation<Boolean> original) {
        boolean added = original.call(players, player);
        if (added) {
            NearbyPlayerTracking.added(this.field_26936, (ServerPlayer) player);
        }
        return added;
    }

    @WrapOperation(method = "onTrackingEnd(Lnet/minecraft/world/entity/Entity;)V", at = @At(value = "INVOKE", target = "Ljava/util/List;remove(Ljava/lang/Object;)Z"))
    private boolean linen$unindexNearbyPlayer(List<ServerPlayer> players, Object player, Operation<Boolean> original) {
        boolean removed = original.call(players, player);
        if (removed) {
            NearbyPlayerTracking.removed(this.field_26936, (ServerPlayer) player, players);
        }
        return removed;
    }
}
