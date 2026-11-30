package com.victorgponce.linen.natives;

import com.velocitypowered.natives.encryption.JavaVelocityCipher;
import com.velocitypowered.natives.encryption.VelocityCipher;
import com.velocitypowered.natives.util.Natives;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.channel.ChannelOutboundHandlerAdapter;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.network.CipherDecoder;
import net.minecraft.network.CipherEncoder;
import net.minecraft.util.Crypt;
import net.minecraft.util.CryptException;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.io.ByteArrayOutputStream;
import java.security.GeneralSecurityException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class NativeEncryptionTest {

    private static final long SEED = 996L;
    private static final int ROUNDS = 32;
    private static final int MAXIMUM_PAYLOAD = 65536;
    private static final int MAXIMUM_CHUNKS = 8;

    @BeforeAll
    static void requireNativeVariant() {
        assumeTrue(JavaVelocityCipher.FACTORY != Natives.cipher.get(), "no bundled native for this platform, loaded variant " + Natives.cipher.getLoadedVariant());
        assumeTrue(NativeEncryption.available());
    }

    @Test
    void nativeCipherMatchesJavaCipherAcrossChunks() throws GeneralSecurityException, CryptException {
        Random random = new Random(SEED);
        for (int round = 0; round < ROUNDS; round++) {
            SecretKey key = randomKey(random);
            byte[] plaintext = randomBytes(random, 1 + random.nextInt(MAXIMUM_PAYLOAD));
            List<byte[]> chunks = split(random, plaintext);
            byte[] expected = Crypt.getCipher(Cipher.ENCRYPT_MODE, key).update(plaintext);
            assertArrayEquals(expected, processInChunks(Natives.cipher.get().forEncryption(key), chunks));
            assertArrayEquals(plaintext, processInChunks(Natives.cipher.get().forDecryption(key), split(random, expected)));
        }
    }

    @Test
    void vanillaEncoderOutputDecryptsWithNativeDecoder() throws GeneralSecurityException, CryptException {
        Random random = new Random(SEED + 1);
        SecretKey key = randomKey(random);
        byte[] plaintext = randomBytes(random, MAXIMUM_PAYLOAD);
        EmbeddedChannel encrypting = new EmbeddedChannel(new CipherEncoder(Crypt.getCipher(Cipher.ENCRYPT_MODE, key)));
        EmbeddedChannel decrypting = new EmbeddedChannel(new NativeCipherDecoder(Natives.cipher.get().forDecryption(key)));
        try {
            for (byte[] chunk : split(random, plaintext)) {
                assertTrue(encrypting.writeOutbound(Unpooled.wrappedBuffer(chunk)));
                assertTrue(decrypting.writeInbound((ByteBuf) encrypting.readOutbound()));
            }
            assertArrayEquals(plaintext, drain(decrypting));
        } finally {
            encrypting.finishAndReleaseAll();
            decrypting.finishAndReleaseAll();
        }
    }

    @Test
    void nativeEncoderOutputDecryptsWithVanillaDecoder() throws GeneralSecurityException, CryptException {
        Random random = new Random(SEED + 2);
        SecretKey key = randomKey(random);
        byte[] plaintext = randomBytes(random, MAXIMUM_PAYLOAD);
        EmbeddedChannel encrypting = new EmbeddedChannel(new NativeCipherEncoder(Natives.cipher.get().forEncryption(key)));
        EmbeddedChannel decrypting = new EmbeddedChannel(new CipherDecoder(Crypt.getCipher(Cipher.DECRYPT_MODE, key)));
        try {
            List<byte[]> chunks = split(random, plaintext);
            for (int index = 0; index < chunks.size(); index++) {
                assertTrue(encrypting.writeOutbound(alternating(chunks.get(index), index)));
                assertTrue(decrypting.writeInbound((ByteBuf) encrypting.readOutbound()));
            }
            assertArrayEquals(plaintext, drain(decrypting));
        } finally {
            encrypting.finishAndReleaseAll();
            decrypting.finishAndReleaseAll();
        }
    }

    @Test
    void installPlacesNativeHandlersAroundTheFrameCodec() {
        EmbeddedChannel channel = new EmbeddedChannel();
        ChannelPipeline pipeline = channel.pipeline();
        pipeline.addLast("splitter", new ChannelInboundHandlerAdapter());
        pipeline.addLast("prepender", new ChannelOutboundHandlerAdapter());
        try {
            assertTrue(NativeEncryption.install(pipeline, randomKey(new Random(SEED + 3))));
            assertInstanceOf(NativeCipherDecoder.class, pipeline.get("decrypt"));
            assertInstanceOf(NativeCipherEncoder.class, pipeline.get("encrypt"));
            List<String> names = pipeline.names();
            assertEquals(names.indexOf("decrypt") + 1, names.indexOf("splitter"));
            assertEquals(names.indexOf("encrypt") + 1, names.indexOf("prepender"));
        } finally {
            channel.finishAndReleaseAll();
        }
    }

    @Test
    void handlersReleaseTheirCiphersWhenRemoved() throws GeneralSecurityException {
        SecretKey key = randomKey(new Random(SEED + 4));
        VelocityCipher encryption = Natives.cipher.get().forEncryption(key);
        VelocityCipher decryption = Natives.cipher.get().forDecryption(key);
        EmbeddedChannel channel = new EmbeddedChannel(new NativeCipherEncoder(encryption), new NativeCipherDecoder(decryption));
        channel.finishAndReleaseAll();
        ByteBuf buffer = Unpooled.directBuffer();
        buffer.writeLong(SEED);
        try {
            assertThrows(IllegalStateException.class, () -> encryption.process(buffer));
            assertThrows(IllegalStateException.class, () -> decryption.process(buffer));
        } finally {
            buffer.release();
        }
    }

    private static byte[] processInChunks(VelocityCipher cipher, List<byte[]> chunks) {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try {
            for (byte[] chunk : chunks) {
                ByteBuf buffer = Unpooled.directBuffer(chunk.length);
                buffer.writeBytes(chunk);
                cipher.process(buffer);
                output.writeBytes(ByteBufUtil.getBytes(buffer));
                buffer.release();
            }
        } finally {
            cipher.close();
        }
        return output.toByteArray();
    }

    private static byte[] drain(EmbeddedChannel channel) {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        for (ByteBuf buffer = channel.readInbound(); buffer != null; buffer = channel.readInbound()) {
            output.writeBytes(ByteBufUtil.getBytes(buffer));
            buffer.release();
        }
        return output.toByteArray();
    }

    private static ByteBuf alternating(byte[] chunk, int index) {
        if (index % 2 == 0) {
            return Unpooled.wrappedBuffer(chunk.clone());
        }
        ByteBuf buffer = Unpooled.directBuffer(chunk.length);
        buffer.writeBytes(chunk);
        return buffer;
    }

    private static List<byte[]> split(Random random, byte[] bytes) {
        int chunks = 1 + random.nextInt(MAXIMUM_CHUNKS);
        int[] cuts = random.ints(chunks - 1L, 0, bytes.length + 1).sorted().toArray();
        List<byte[]> parts = new ArrayList<>();
        int start = 0;
        for (int cut : cuts) {
            parts.add(Arrays.copyOfRange(bytes, start, cut));
            start = cut;
        }
        parts.add(Arrays.copyOfRange(bytes, start, bytes.length));
        return parts;
    }

    private static SecretKey randomKey(Random random) {
        return new SecretKeySpec(randomBytes(random, 16), "AES");
    }

    private static byte[] randomBytes(Random random, int size) {
        byte[] bytes = new byte[size];
        random.nextBytes(bytes);
        return bytes;
    }
}
