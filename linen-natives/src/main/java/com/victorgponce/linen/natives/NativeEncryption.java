package com.victorgponce.linen.natives;

import com.velocitypowered.natives.encryption.JavaVelocityCipher;
import com.velocitypowered.natives.encryption.VelocityCipher;
import com.velocitypowered.natives.encryption.VelocityCipherFactory;
import com.velocitypowered.natives.util.Natives;
import com.victorgponce.linen.common.Linen;
import com.victorgponce.linen.natives.mixin.velocity_cipher.ConnectionAccessor;
import io.netty.channel.ChannelPipeline;
import net.minecraft.network.Connection;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.security.GeneralSecurityException;
import java.util.function.Supplier;

// Paper patch 0996 Use Velocity compression and cipher natives in Connection
public final class NativeEncryption {

    private static final String SPLITTER = "splitter";
    private static final String PREPENDER = "prepender";
    private static final String DECRYPT = "decrypt";
    private static final String ENCRYPT = "encrypt";
    private static final String KEY_ALGORITHM = "AES";
    private static final int KEY_LENGTH = 16;

    private NativeEncryption() {
    }

    public static boolean available() {
        return Probe.AVAILABLE;
    }

    public static boolean install(Connection connection, SecretKey key) {
        ConnectionAccessor accessor = (ConnectionAccessor) connection;
        if (!install(accessor.linen$channel().pipeline(), key)) {
            return false;
        }
        accessor.linen$setEncrypted(true);
        return true;
    }

    static boolean install(ChannelPipeline pipeline, SecretKey key) {
        if (!available()) {
            return false;
        }
        VelocityCipherFactory factory = Natives.cipher.get();
        VelocityCipher decryption = null;
        try {
            decryption = factory.forDecryption(key);
            VelocityCipher encryption = factory.forEncryption(key);
            pipeline.addBefore(SPLITTER, DECRYPT, new NativeCipherDecoder(decryption));
            pipeline.addBefore(PREPENDER, ENCRYPT, new NativeCipherEncoder(encryption));
            return true;
        } catch (GeneralSecurityException failure) {
            if (decryption != null) {
                decryption.close();
            }
            Linen.LOGGER.warn("Linen uses the vanilla cipher for this connection because the Velocity cipher native rejected the key", failure);
            return false;
        }
    }

    public static void report() {
        if (available()) {
            Linen.LOGGER.info("Linen uses {} cipher from Velocity", Natives.cipher.getLoadedVariant());
        } else {
            Linen.LOGGER.info("Linen keeps the vanilla cipher because no Velocity cipher native runs on this platform");
        }
    }

    static boolean usable(Supplier<VelocityCipherFactory> loader) {
        try {
            VelocityCipherFactory factory = loader.get();
            if (factory == JavaVelocityCipher.FACTORY) {
                return false;
            }
            factory.forEncryption(new SecretKeySpec(new byte[KEY_LENGTH], KEY_ALGORITHM)).close();
            return true;
        } catch (Exception | LinkageError failure) {
            Linen.LOGGER.warn("Linen keeps the vanilla cipher because the Velocity cipher native failed", failure);
            return false;
        }
    }

    private static final class Probe {

        private static final boolean AVAILABLE = usable(() -> Natives.cipher.get());
    }
}
