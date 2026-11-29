package com.victorgponce.linen.network.mixin.clear_pending_actions;

import net.minecraft.network.Connection;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Queue;
import java.util.function.Consumer;

// Spigot patch 0068 Clear Packet Queue on Disconnect in Connection
@Mixin(Connection.class)
abstract class ConnectionMixin {

    @Shadow
    @Final
    private Queue<Consumer<Connection>> pendingActions;

    @Inject(method = "handleDisconnection", at = @At(value = "INVOKE", target = "Lnet/minecraft/network/PacketListener;onDisconnect(Lnet/minecraft/network/DisconnectionDetails;)V", shift = At.Shift.AFTER))
    private void linen$clearPendingActions(CallbackInfo callback) {
        this.pendingActions.clear();
    }
}
