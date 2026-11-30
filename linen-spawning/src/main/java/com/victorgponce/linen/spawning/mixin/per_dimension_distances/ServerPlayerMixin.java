package com.victorgponce.linen.spawning.mixin.per_dimension_distances;

import com.victorgponce.linen.spawning.DimensionDistances;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.portal.DimensionTransition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Spigot patch 0007 View Distance in ServerPlayer
@Mixin(ServerPlayer.class)
abstract class ServerPlayerMixin {

    @Inject(method = "changeDimension", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/network/ServerGamePacketListenerImpl;send(Lnet/minecraft/network/protocol/Packet;)V", ordinal = 0, shift = At.Shift.AFTER), slice = @Slice(from = @At(value = "NEW", target = "(Lnet/minecraft/network/protocol/game/CommonPlayerSpawnInfo;B)Lnet/minecraft/network/protocol/game/ClientboundRespawnPacket;")))
    private void linen$sendDimensionDistances(DimensionTransition transition, CallbackInfoReturnable<Entity> cir) {
        DimensionDistances.sendDistances(((ServerPlayer) (Object) this).connection, transition.newLevel());
    }
}
