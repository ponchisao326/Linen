package com.victorgponce.linen.natives;

import com.velocitypowered.natives.compression.VelocityCompressor;
import com.velocitypowered.natives.util.MoreByteBufUtils;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.EncoderException;
import net.minecraft.network.CompressionDecoder;
import net.minecraft.network.CompressionEncoder;
import net.minecraft.network.VarInt;

import java.util.zip.DataFormatException;

// Paper patch 0996 Use Velocity compression and cipher natives in CompressionEncoder
public final class NativeCompressionEncoder extends CompressionEncoder {

    private final VelocityCompressor compressor;

    public NativeCompressionEncoder(VelocityCompressor compressor, int threshold) {
        super(threshold);
        this.compressor = compressor;
    }

    @Override
    protected void encode(ChannelHandlerContext context, ByteBuf input, ByteBuf output) {
        int size = input.readableBytes();
        if (size > CompressionDecoder.MAXIMUM_UNCOMPRESSED_LENGTH) {
            throw new IllegalArgumentException("Packet too big (is " + size + ", should be less than " + CompressionDecoder.MAXIMUM_UNCOMPRESSED_LENGTH + ")");
        }
        if (size < this.getThreshold()) {
            VarInt.write(output, 0);
            output.writeBytes(input);
            return;
        }
        VarInt.write(output, size);
        ByteBuf compatible = MoreByteBufUtils.ensureCompatible(context.alloc(), this.compressor, input);
        try {
            this.compressor.deflate(compatible, output);
        } catch (DataFormatException failure) {
            throw new EncoderException(failure);
        } finally {
            compatible.release();
        }
    }

    @Override
    protected ByteBuf allocateBuffer(ChannelHandlerContext context, ByteBuf input, boolean preferDirect) {
        return MoreByteBufUtils.preferredBuffer(context.alloc(), this.compressor, input.readableBytes() + 1);
    }

    @Override
    public void handlerRemoved(ChannelHandlerContext context) {
        this.compressor.close();
    }
}
