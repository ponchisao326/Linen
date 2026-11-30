package com.victorgponce.linen.natives;

import com.velocitypowered.natives.encryption.VelocityCipher;
import com.velocitypowered.natives.util.MoreByteBufUtils;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToMessageEncoder;

import java.util.List;

// Paper patch 0996 Use Velocity compression and cipher natives in CipherEncoder
public final class NativeCipherEncoder extends MessageToMessageEncoder<ByteBuf> {

    private final VelocityCipher cipher;

    public NativeCipherEncoder(VelocityCipher cipher) {
        this.cipher = cipher;
    }

    @Override
    protected void encode(ChannelHandlerContext context, ByteBuf input, List<Object> output) {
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
