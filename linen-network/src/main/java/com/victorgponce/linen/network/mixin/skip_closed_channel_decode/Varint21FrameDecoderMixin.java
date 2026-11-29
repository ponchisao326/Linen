package com.victorgponce.linen.network.mixin.skip_closed_channel_decode;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import net.minecraft.network.Varint21FrameDecoder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

// Paper patch 0389 Optimize NetworkManager Exception Handling in Varint21FrameDecoder
@Mixin(Varint21FrameDecoder.class)
abstract class Varint21FrameDecoderMixin {

    @Inject(method = "decode", at = @At("HEAD"), cancellable = true)
    private void linen$dropBytesOfClosedChannels(ChannelHandlerContext context, ByteBuf input, List<Object> output, CallbackInfo callback) {
        if (!context.channel().isActive()) {
            input.skipBytes(input.readableBytes());
            callback.cancel();
        }
    }
}
