package com.victorgponce.linen.network.mixin.authenticator_pool;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.victorgponce.linen.network.Authenticators;
import net.minecraft.server.network.ServerLoginPacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// Paper patch 0110 Cache user authenticator threads in ServerLoginPacketListenerImpl
@Mixin(ServerLoginPacketListenerImpl.class)
abstract class ServerLoginPacketListenerImplMixin {

    @WrapOperation(method = "handleKey", at = @At(value = "INVOKE", target = "Ljava/lang/Thread;start()V"))
    private void linen$runOnSharedExecutor(Thread authenticator, Operation<Void> original) {
        Authenticators.run(authenticator);
    }
}
