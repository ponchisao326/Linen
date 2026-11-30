package com.victorgponce.linen.natives;

import com.velocitypowered.natives.compression.JavaVelocityCompressor;
import com.velocitypowered.natives.encryption.JavaVelocityCipher;
import com.velocitypowered.natives.encryption.VelocityCipher;
import com.velocitypowered.natives.encryption.VelocityCipherFactory;
import com.velocitypowered.natives.util.Natives;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.channel.ChannelOutboundHandlerAdapter;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.embedded.EmbeddedChannel;
import org.junit.jupiter.api.Test;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.security.GeneralSecurityException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NativesFallbackTest {

    private static final String JAVA_VARIANT = "Java";
    private static final SecretKey KEY = new SecretKeySpec(new byte[16], "AES");

    @Test
    void velocityLoadsItsJavaVariantsWhenNativesAreDisabled() {
        assertTrue(Boolean.getBoolean("velocity.natives-disabled"));
        assertEquals(JAVA_VARIANT, Natives.compress.getLoadedVariant());
        assertEquals(JAVA_VARIANT, Natives.cipher.getLoadedVariant());
    }

    @Test
    void linenKeepsVanillaWhenOnlyTheJavaVariantsLoad() {
        assertFalse(NativeCompression.available());
        assertFalse(NativeEncryption.available());
        assertFalse(NativeCompression.usable(() -> JavaVelocityCompressor.FACTORY));
        assertFalse(NativeEncryption.usable(() -> JavaVelocityCipher.FACTORY));
    }

    @Test
    void cipherInstallLeavesThePipelineToVanilla() {
        EmbeddedChannel channel = new EmbeddedChannel();
        ChannelPipeline pipeline = channel.pipeline();
        pipeline.addLast("splitter", new ChannelInboundHandlerAdapter());
        pipeline.addLast("prepender", new ChannelOutboundHandlerAdapter());
        List<String> before = pipeline.names();
        try {
            assertFalse(NativeEncryption.install(pipeline, KEY));
            assertEquals(before, pipeline.names());
        } finally {
            channel.finishAndReleaseAll();
        }
    }

    @Test
    void nativesThatFailToStartFallBack() {
        assertFalse(NativeCompression.usable(() -> {
            throw new ExceptionInInitializerError("natives");
        }));
        assertFalse(NativeCompression.usable(() -> level -> {
            throw new UnsatisfiedLinkError("deflate");
        }));
        assertFalse(NativeEncryption.usable(() -> {
            throw new UnsatisfiedLinkError("cipher");
        }));
        assertFalse(NativeEncryption.usable(() -> new RejectingCipherFactory()));
    }

    private static final class RejectingCipherFactory implements VelocityCipherFactory {

        @Override
        public VelocityCipher forEncryption(SecretKey key) throws GeneralSecurityException {
            throw new GeneralSecurityException("encryption");
        }

        @Override
        public VelocityCipher forDecryption(SecretKey key) throws GeneralSecurityException {
            throw new GeneralSecurityException("decryption");
        }
    }
}
