package com.victorgponce.linen.natives.mixin.velocity_cipher;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.victorgponce.linen.natives.NativeEncryption;
import net.minecraft.network.Connection;
import net.minecraft.server.network.ServerLoginPacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;

// Paper patch 0996 Use Velocity compression and cipher natives in ServerLoginPacketListenerImpl
@Mixin(ServerLoginPacketListenerImpl.class)
abstract class ServerLoginPacketListenerImplMixin {

    @WrapOperation(method = "handleKey", at = @At(value = "INVOKE", target = "Lnet/minecraft/network/Connection;setEncryptionKey(Ljavax/crypto/Cipher;Ljavax/crypto/Cipher;)V"))
    private void linen$useNativeCipher(Connection connection, Cipher decryption, Cipher encryption, Operation<Void> original, @Local SecretKey key) {
        if (!NativeEncryption.install(connection, key)) {
            original.call(connection, decryption, encryption);
        }
    }
}
