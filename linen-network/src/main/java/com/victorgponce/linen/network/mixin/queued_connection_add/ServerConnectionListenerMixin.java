package com.victorgponce.linen.network.mixin.queued_connection_add;

import com.victorgponce.linen.network.PendingConnections;
import net.minecraft.network.Connection;
import net.minecraft.server.network.ServerConnectionListener;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

// Paper patch 0102 Avoid blocking on Network Manager creation in ServerConnectionListener
@Mixin(ServerConnectionListener.class)
abstract class ServerConnectionListenerMixin implements PendingConnections {

    @Shadow
    @Final
    List<Connection> connections;

    @Unique
    private final Queue<Connection> linen$pending = new ConcurrentLinkedQueue<>();

    @Override
    public void linen$enqueue(Connection connection) {
        this.linen$pending.add(connection);
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void linen$addPendingConnections(CallbackInfo ci) {
        Connection connection;
        while ((connection = this.linen$pending.poll()) != null) {
            this.connections.add(connection);
        }
    }
}
