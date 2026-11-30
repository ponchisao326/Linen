package com.victorgponce.linen.natives;

import com.velocitypowered.natives.compression.JavaVelocityCompressor;
import com.velocitypowered.natives.compression.VelocityCompressor;
import com.velocitypowered.natives.compression.VelocityCompressorFactory;
import com.velocitypowered.natives.util.Natives;
import com.victorgponce.linen.common.Linen;
import com.victorgponce.linen.natives.mixin.velocity_compression.CompressionDecoderAccessor;
import com.victorgponce.linen.natives.mixin.velocity_compression.CompressionEncoderAccessor;
import net.minecraft.network.CompressionDecoder;
import net.minecraft.network.CompressionEncoder;

import java.util.function.Supplier;

// Paper patch 0996 Use Velocity compression and cipher natives in Connection
public final class NativeCompression {

    private static final int DEFAULT_LEVEL = -1;

    private NativeCompression() {
    }

    public static boolean available() {
        return Probe.AVAILABLE;
    }

    public static VelocityCompressor newCompressor() {
        return Natives.compress.get().create(DEFAULT_LEVEL);
    }

    public static CompressionDecoder decoder(int threshold, boolean validateDecompressed) {
        CompressionDecoder decoder = new NativeCompressionDecoder(newCompressor(), threshold, validateDecompressed);
        ((CompressionDecoderAccessor) decoder).linen$inflater().end();
        return decoder;
    }

    public static CompressionEncoder encoder(int threshold) {
        CompressionEncoder encoder = new NativeCompressionEncoder(newCompressor(), threshold);
        ((CompressionEncoderAccessor) encoder).linen$deflater().end();
        return encoder;
    }

    public static void report() {
        if (available()) {
            Linen.LOGGER.info("Linen uses {} compression from Velocity", Natives.compress.getLoadedVariant());
        } else {
            Linen.LOGGER.info("Linen keeps vanilla compression because no Velocity compression native runs on this platform");
        }
    }

    static boolean usable(Supplier<VelocityCompressorFactory> loader) {
        try {
            VelocityCompressorFactory factory = loader.get();
            if (factory == JavaVelocityCompressor.FACTORY) {
                return false;
            }
            factory.create(DEFAULT_LEVEL).close();
            return true;
        } catch (Exception | LinkageError failure) {
            Linen.LOGGER.warn("Linen keeps vanilla compression because the Velocity compression native failed", failure);
            return false;
        }
    }

    private static final class Probe {

        private static final boolean AVAILABLE = usable(() -> Natives.compress.get());
    }
}
