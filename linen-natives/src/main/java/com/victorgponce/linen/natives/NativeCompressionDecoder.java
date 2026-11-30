package com.victorgponce.linen.natives;

import com.velocitypowered.natives.compression.VelocityCompressor;
import com.velocitypowered.natives.util.MoreByteBufUtils;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.DecoderException;
import net.minecraft.network.CompressionDecoder;
import net.minecraft.network.VarInt;

import java.util.List;

// Paper patch 0996 Use Velocity compression and cipher natives in CompressionDecoder
public final class NativeCompressionDecoder extends CompressionDecoder {

    private final VelocityCompressor compressor;
    private int threshold;
    private boolean validateDecompressed;

    public NativeCompressionDecoder(VelocityCompressor compressor, int threshold, boolean validateDecompressed) {
        super(threshold, validateDecompressed);
        this.compressor = compressor;
        this.threshold = threshold;
        this.validateDecompressed = validateDecompressed;
    }

    @Override
    protected void decode(ChannelHandlerContext context, ByteBuf input, List<Object> output) throws Exception {
        if (input.readableBytes() == 0) {
            return;
        }
        int claimedSize = VarInt.read(input);
        if (claimedSize == 0) {
            output.add(input.readBytes(input.readableBytes()));
            return;
        }
        if (this.validateDecompressed) {
            if (claimedSize < this.threshold) {
                throw new DecoderException("Badly compressed packet - size of " + claimedSize + " is below server threshold of " + this.threshold);
            }
            if (claimedSize > MAXIMUM_UNCOMPRESSED_LENGTH) {
                throw new DecoderException("Badly compressed packet - size of " + claimedSize + " is larger than protocol maximum of " + MAXIMUM_UNCOMPRESSED_LENGTH);
            }
        }
        ByteBuf compatible = MoreByteBufUtils.ensureCompatible(context.alloc(), this.compressor, input);
        ByteBuf uncompressed = MoreByteBufUtils.preferredBuffer(context.alloc(), this.compressor, claimedSize);
        try {
            this.compressor.inflate(compatible, uncompressed, claimedSize);
            output.add(uncompressed);
        } catch (Exception failure) {
            uncompressed.release();
            throw failure;
        } finally {
            input.skipBytes(input.readableBytes());
            compatible.release();
        }
    }

    @Override
    public void setThreshold(int threshold, boolean validateDecompressed) {
        super.setThreshold(threshold, validateDecompressed);
        this.threshold = threshold;
        this.validateDecompressed = validateDecompressed;
    }

    @Override
    protected void handlerRemoved0(ChannelHandlerContext context) {
        this.compressor.close();
    }
}
