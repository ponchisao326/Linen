package com.victorgponce.linen.chunkload.mixin.prevent_moving_into_unloaded_chunks;

import com.llamalad7.mixinextras.sugar.Local;
import com.victorgponce.linen.chunkload.ChunkLoadHelper;
import com.victorgponce.linen.chunkload.UnloadedMoves;
import net.minecraft.network.protocol.game.ClientboundMoveVehiclePacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ServerboundMoveVehiclePacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Paper patch 0258 Add option to prevent players from moving into unloaded chunks in ServerGamePacketListenerImpl
@Mixin(ServerGamePacketListenerImpl.class)
abstract class ServerGamePacketListenerImplMixin {

    @Inject(method = "handleMovePlayer", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;isChangingDimension()Z", ordinal = 0), cancellable = true)
    private void linen$holdPlayerOutOfUnloadedChunks(ServerboundMovePlayerPacket packet, CallbackInfo ci, @Local(ordinal = 0) double toX, @Local(ordinal = 1) double toY, @Local(ordinal = 2) double toZ) {
        ServerGamePacketListenerImpl listener = (ServerGamePacketListenerImpl) (Object) this;
        ServerPlayer player = listener.player;
        if (UnloadedMoves.rejectsPlayerMove(player.serverLevel(), ChunkLoadHelper.loadedChunks(), player.getBoundingBox(), player.position(), toX, toY, toZ)) {
            listener.teleport(player.getX(), player.getY(), player.getZ(), player.getYRot(), player.getXRot());
            ci.cancel();
        }
    }

    @Inject(method = "handleMoveVehicle", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getDeltaMovement()Lnet/minecraft/world/phys/Vec3;", ordinal = 0), cancellable = true)
    private void linen$holdVehicleOutOfUnloadedChunks(ServerboundMoveVehiclePacket packet, CallbackInfo ci, @Local(ordinal = 0) Entity vehicle, @Local(ordinal = 3) double toX, @Local(ordinal = 4) double toY, @Local(ordinal = 5) double toZ) {
        ServerGamePacketListenerImpl listener = (ServerGamePacketListenerImpl) (Object) this;
        ServerPlayer player = listener.player;
        if (UnloadedMoves.rejectsVehicleMove(player.serverLevel(), ChunkLoadHelper.loadedChunks(), player.getBoundingBox(), player.position(), vehicle.getBoundingBox(), vehicle.position(), toX, toY, toZ)) {
            listener.send(new ClientboundMoveVehiclePacket(vehicle));
            ci.cancel();
        }
    }
}
