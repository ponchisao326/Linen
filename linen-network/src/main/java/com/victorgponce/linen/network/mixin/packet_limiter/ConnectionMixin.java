package com.victorgponce.linen.network.mixin.packet_limiter;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.victorgponce.linen.network.PacketLimiter;
import com.victorgponce.linen.network.PacketRateLimiter;
import net.minecraft.network.Connection;
import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

// Paper patch 0612 Add packet limiter config in Connection
@Mixin(Connection.class)
abstract class ConnectionMixin {

    @Shadow
    @Final
    private PacketFlow receiving;

    @Unique
    private final PacketRateLimiter linen$packetLimiter = new PacketRateLimiter();

    @WrapOperation(method = "channelRead0(Lio/netty/channel/ChannelHandlerContext;Lnet/minecraft/network/protocol/Packet;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/network/PacketListener;shouldHandleMessage(Lnet/minecraft/network/protocol/Packet;)Z"))
    private boolean linen$limitIncomingPackets(PacketListener listener, Packet<?> packet, Operation<Boolean> original) {
        if (this.receiving == PacketFlow.SERVERBOUND && !PacketLimiter.admit(this.linen$packetLimiter, (Connection) (Object) this, listener, packet)) {
            return false;
        }
        return original.call(listener, packet);
    }
}
