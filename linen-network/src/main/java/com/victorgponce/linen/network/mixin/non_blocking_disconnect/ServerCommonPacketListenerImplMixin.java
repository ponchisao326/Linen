package com.victorgponce.linen.network.mixin.non_blocking_disconnect;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerCommonPacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// Paper patch 1067 Add proper async player disconnections in ServerCommonPacketListenerImpl
@Mixin(ServerCommonPacketListenerImpl.class)
abstract class ServerCommonPacketListenerImplMixin {

    @WrapOperation(method = "disconnect(Lnet/minecraft/network/DisconnectionDetails;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/MinecraftServer;executeBlocking(Ljava/lang/Runnable;)V"))
    private void linen$disconnectWithoutBlockingNetty(MinecraftServer server, Runnable handleDisconnection, Operation<Void> original) {
        if (server.isSameThread()) {
            original.call(server, handleDisconnection);
            return;
        }
        server.execute(handleDisconnection);
    }
}
