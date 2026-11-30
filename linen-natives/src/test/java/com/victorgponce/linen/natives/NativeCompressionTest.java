package com.victorgponce.linen.natives;

import com.velocitypowered.natives.compression.JavaVelocityCompressor;
import com.velocitypowered.natives.compression.VelocityCompressor;
import com.velocitypowered.natives.util.Natives;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.Unpooled;
import io.netty.channel.embedded.EmbeddedChannel;
import io.netty.handler.codec.DecoderException;
import net.minecraft.network.CompressionDecoder;
import net.minecraft.network.CompressionEncoder;
import net.minecraft.network.VarInt;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Random;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import java.util.zip.DataFormatException;
import java.util.zip.Deflater;
import java.util.zip.Inflater;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class NativeCompressionTest {

    private static final long SEED = 996L;
    private static final int THRESHOLD = 256;
    private static final int[] SIZES = {1, 64, 255, 256, 257, 1000, 8192, 65536, 2 * 1024 * 1024};
    private static final int CHUNK = 8192;
    private static final byte[] TEXT = "minecraft:stone minecraft:dirt minecraft:grass_block {Count:64b} ".getBytes(StandardCharsets.UTF_8);

    @BeforeAll
    static void requireNativeVariant() {
        assumeTrue(JavaVelocityCompressor.FACTORY != Natives.compress.get(), "no bundled native for this platform, loaded variant " + Natives.compress.getLoadedVariant());
        assumeTrue(NativeCompression.available());
    }

    static Stream<Arguments> payloads() {
        Random random = new Random(SEED);
        return IntStream.of(SIZES).boxed().flatMap(size -> Stream.of(
                Arguments.of("random " + size, randomBytes(random, size)),
                Arguments.of("compressible " + size, compressibleBytes(random, size))));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("payloads")
    void nativeDeflateInflatesWithJavaInflater(String name, byte[] payload) throws DataFormatException {
        VelocityCompressor compressor = NativeCompression.newCompressor();
        ByteBuf source = direct(payload);
        ByteBuf compressed = Unpooled.directBuffer(payload.length + 1);
        try {
            compressor.deflate(source, compressed);
            assertArrayEquals(payload, inflateWithJava(ByteBufUtil.getBytes(compressed), payload.length));
        } finally {
            source.release();
            compressed.release();
            compressor.close();
        }
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("payloads")
    void javaDeflateInflatesWithNativeInflater(String name, byte[] payload) throws DataFormatException {
        VelocityCompressor compressor = NativeCompression.newCompressor();
        ByteBuf compressed = direct(deflateWithJava(payload));
        ByteBuf restored = Unpooled.directBuffer(payload.length);
        try {
            compressor.inflate(compressed, restored, payload.length);
            assertArrayEquals(payload, ByteBufUtil.getBytes(restored));
        } finally {
            compressed.release();
            restored.release();
            compressor.close();
        }
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("payloads")
    void nativeEncoderFramesDecodeWithVanillaDecoder(String name, byte[] payload) {
        EmbeddedChannel encoding = new EmbeddedChannel(new NativeCompressionEncoder(NativeCompression.newCompressor(), THRESHOLD));
        EmbeddedChannel decoding = new EmbeddedChannel(new CompressionDecoder(THRESHOLD, true));
        try {
            assertTrue(encoding.writeOutbound(Unpooled.wrappedBuffer(payload)));
            ByteBuf frame = encoding.readOutbound();
            assertEquals(payload.length < THRESHOLD ? 0 : payload.length, VarInt.read(frame.duplicate()));
            assertTrue(decoding.writeInbound(frame));
            assertArrayEquals(payload, readInbound(decoding));
        } finally {
            encoding.finishAndReleaseAll();
            decoding.finishAndReleaseAll();
        }
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("payloads")
    void vanillaEncoderFramesDecodeWithNativeDecoder(String name, byte[] payload) {
        EmbeddedChannel encoding = new EmbeddedChannel(new CompressionEncoder(THRESHOLD));
        EmbeddedChannel decoding = new EmbeddedChannel(new NativeCompressionDecoder(NativeCompression.newCompressor(), THRESHOLD, true));
        try {
            assertTrue(encoding.writeOutbound(Unpooled.wrappedBuffer(payload)));
            assertTrue(decoding.writeInbound((ByteBuf) encoding.readOutbound()));
            assertArrayEquals(payload, readInbound(decoding));
            assertFalse(decoding.inboundMessages().iterator().hasNext());
        } finally {
            encoding.finishAndReleaseAll();
            decoding.finishAndReleaseAll();
        }
    }

    @Test
    void nativeDecoderRejectsAWrongDeclaredSize() {
        byte[] payload = compressibleBytes(new Random(SEED), 4096);
        ByteBuf frame = Unpooled.directBuffer();
        VarInt.write(frame, payload.length + 1);
        frame.writeBytes(deflateWithJava(payload));
        EmbeddedChannel decoding = new EmbeddedChannel(new NativeCompressionDecoder(NativeCompression.newCompressor(), THRESHOLD, true));
        try {
            DecoderException rejection = assertThrows(DecoderException.class, () -> decoding.writeInbound(frame));
            assertInstanceOf(DataFormatException.class, rejection.getCause());
        } finally {
            decoding.finishAndReleaseAll();
        }
    }

    @Test
    void nativeDecoderRejectsUndersizedPacketsLikeVanilla() {
        NativeCompressionDecoder nativeDecoder = new NativeCompressionDecoder(NativeCompression.newCompressor(), 0, false);
        nativeDecoder.setThreshold(THRESHOLD, true);
        CompressionDecoder vanillaDecoder = new CompressionDecoder(0, false);
        vanillaDecoder.setThreshold(THRESHOLD, true);
        String vanillaMessage = rejection(vanillaDecoder);
        assertEquals(vanillaMessage, rejection(nativeDecoder));
    }

    @Test
    void handlersReleaseTheirCompressorWhenRemoved() {
        VelocityCompressor encoderCompressor = NativeCompression.newCompressor();
        VelocityCompressor decoderCompressor = NativeCompression.newCompressor();
        EmbeddedChannel channel = new EmbeddedChannel(new NativeCompressionEncoder(encoderCompressor, THRESHOLD), new NativeCompressionDecoder(decoderCompressor, THRESHOLD, true));
        channel.finishAndReleaseAll();
        ByteBuf source = direct(TEXT);
        ByteBuf destination = Unpooled.directBuffer();
        try {
            assertThrows(IllegalStateException.class, () -> encoderCompressor.deflate(source, destination));
            assertThrows(IllegalStateException.class, () -> decoderCompressor.deflate(source, destination));
        } finally {
            source.release();
            destination.release();
        }
    }

    private static String rejection(CompressionDecoder decoder) {
        ByteBuf frame = Unpooled.directBuffer();
        VarInt.write(frame, THRESHOLD - 1);
        EmbeddedChannel decoding = new EmbeddedChannel(decoder);
        try {
            return assertThrows(DecoderException.class, () -> decoding.writeInbound(frame)).getMessage();
        } finally {
            decoding.finishAndReleaseAll();
        }
    }

    private static byte[] readInbound(EmbeddedChannel channel) {
        ByteBuf decoded = channel.readInbound();
        try {
            return ByteBufUtil.getBytes(decoded);
        } finally {
            decoded.release();
        }
    }

    private static ByteBuf direct(byte[] bytes) {
        ByteBuf buffer = Unpooled.directBuffer(bytes.length);
        buffer.writeBytes(bytes);
        return buffer;
    }

    private static byte[] randomBytes(Random random, int size) {
        byte[] bytes = new byte[size];
        random.nextBytes(bytes);
        return bytes;
    }

    private static byte[] compressibleBytes(Random random, int size) {
        byte[] bytes = new byte[size];
        for (int index = 0; index < size; index++) {
            bytes[index] = random.nextInt(16) == 0 ? (byte) random.nextInt(256) : TEXT[index % TEXT.length];
        }
        return bytes;
    }

    private static byte[] deflateWithJava(byte[] payload) {
        Deflater deflater = new Deflater();
        try {
            deflater.setInput(payload);
            deflater.finish();
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            byte[] chunk = new byte[CHUNK];
            while (!deflater.finished()) {
                output.write(chunk, 0, deflater.deflate(chunk));
            }
            return output.toByteArray();
        } finally {
            deflater.end();
        }
    }

    private static byte[] inflateWithJava(byte[] compressed, int size) throws DataFormatException {
        Inflater inflater = new Inflater();
        try {
            inflater.setInput(compressed);
            byte[] restored = new byte[size];
            int produced = 0;
            while (!inflater.finished()) {
                int step = inflater.inflate(restored, produced, size - produced);
                assertTrue(step > 0 || inflater.finished(), "inflater stalled");
                produced += step;
            }
            assertEquals(size, produced);
            assertEquals(0, inflater.getRemaining());
            return restored;
        } finally {
            inflater.end();
        }
    }
}
