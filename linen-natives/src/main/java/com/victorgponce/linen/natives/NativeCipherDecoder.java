package com.victorgponce.linen.natives;

import com.velocitypowered.natives.encryption.VelocityCipher;
import com.velocitypowered.natives.util.MoreByteBufUtils;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToMessageDecoder;

import java.util.List;

// Paper patch 0996 Use Velocity compression and cipher natives in CipherDecoder
public final class NativeCipherDecoder extends MessageToMessageDecoder<ByteBuf> {

    private final VelocityCipher cipher;

    public NativeCipherDecoder(VelocityCipher cipher) {
        this.cipher = cipher;
    }

    @Override
    protected void decode(ChannelHandlerContext context, ByteBuf input, List<Object> output) {
        ByteBuf compatible = MoreByteBufUtils.ensureCompatible(context.alloc(), this.cipher, input);
        try {
            this.cipher.process(compatible);
            output.add(compatible);
        } catch (RuntimeException failure) {
            compatible.release();
            throw failure;
        }
    }

    @Override
    public void handlerRemoved(ChannelHandlerContext context) {
        this.cipher.close();
    }
}
