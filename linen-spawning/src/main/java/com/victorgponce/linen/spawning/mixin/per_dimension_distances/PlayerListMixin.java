package com.victorgponce.linen.spawning.mixin.per_dimension_distances;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.victorgponce.linen.spawning.DimensionDistances;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.portal.DimensionTransition;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Spigot patch 0007 View Distance in PlayerList
@Mixin(PlayerList.class)
abstract class PlayerListMixin {

    @WrapOperation(method = "setViewDistance", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerChunkCache;setViewDistance(I)V"))
    private void linen$applyDimensionViewDistance(ServerChunkCache chunks, int viewDistance, Operation<Void> original) {
        original.call(chunks, DimensionDistances.viewDistance(chunks.getLevel().dimension(), viewDistance));
    }

    @WrapOperation(method = "setSimulationDistance", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerChunkCache;setSimulationDistance(I)V"))
    private void linen$applyDimensionSimulationDistance(ServerChunkCache chunks, int simulationDistance, Operation<Void> original) {
        original.call(chunks, DimensionDistances.simulationDistance(chunks.getLevel().dimension(), simulationDistance));
    }

    @Inject(method = {"setViewDistance", "setSimulationDistance"}, at = @At("TAIL"))
    private void linen$correctGlobalBroadcast(int distance, CallbackInfo ci) {
        DimensionDistances.correctBroadcast((PlayerList) (Object) this);
    }

    @ModifyExpressionValue(method = "placeNewPlayer", at = @At(value = "FIELD", target = "Lnet/minecraft/server/players/PlayerList;viewDistance:I", opcode = Opcodes.GETFIELD))
    private int linen$loginViewDistance(int viewDistance, @Local(argsOnly = true) ServerPlayer player) {
        return DimensionDistances.viewDistance(player.serverLevel().dimension(), viewDistance);
    }

    @ModifyExpressionValue(method = "placeNewPlayer", at = @At(value = "FIELD", target = "Lnet/minecraft/server/players/PlayerList;simulationDistance:I", opcode = Opcodes.GETFIELD))
    private int linen$loginSimulationDistance(int simulationDistance, @Local(argsOnly = true) ServerPlayer player) {
        return DimensionDistances.simulationDistance(player.serverLevel().dimension(), simulationDistance);
    }

    @Inject(method = "respawn", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/network/ServerGamePacketListenerImpl;send(Lnet/minecraft/network/protocol/Packet;)V", ordinal = 0, shift = At.Shift.AFTER), slice = @Slice(from = @At(value = "NEW", target = "(Lnet/minecraft/network/protocol/game/CommonPlayerSpawnInfo;B)Lnet/minecraft/network/protocol/game/ClientboundRespawnPacket;")))
    private void linen$sendRespawnDistances(ServerPlayer player, boolean keepInventory, Entity.RemovalReason reason, CallbackInfoReturnable<ServerPlayer> cir, @Local DimensionTransition transition) {
        DimensionDistances.sendDistances(player.connection, transition.newLevel());
    }
}
