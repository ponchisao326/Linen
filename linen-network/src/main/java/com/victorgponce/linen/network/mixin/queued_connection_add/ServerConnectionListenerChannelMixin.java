package com.victorgponce.linen.network.mixin.queued_connection_add;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.victorgponce.linen.network.PendingConnections;
import net.minecraft.network.Connection;
import net.minecraft.server.network.ServerConnectionListener;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

// Paper patch 0102 Avoid blocking on Network Manager creation in ServerConnectionListener channel initializer
@Mixin(targets = "net.minecraft.server.network.ServerConnectionListener$1")
abstract class ServerConnectionListenerChannelMixin {

    @Shadow
    @Final
    ServerConnectionListener field_14112;

    @WrapOperation(method = "initChannel", at = @At(value = "INVOKE", target = "Ljava/util/List;add(Ljava/lang/Object;)Z"))
    private boolean linen$queueInsteadOfLocking(List<Object> connections, Object connection, Operation<Boolean> original) {
        ((PendingConnections) this.field_14112).linen$enqueue((Connection) connection);
        return true;
    }
}
