package com.victorgponce.linen.natives.mixin.velocity_compression;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.victorgponce.linen.natives.NativeCompression;
import net.minecraft.network.CompressionDecoder;
import net.minecraft.network.CompressionEncoder;
import net.minecraft.network.Connection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// Paper patch 0996 Use Velocity compression and cipher natives in Connection
@Mixin(Connection.class)
abstract class ConnectionMixin {

    @WrapOperation(method = "setupCompression", at = @At(value = "NEW", target = "(IZ)Lnet/minecraft/network/CompressionDecoder;"))
    private CompressionDecoder linen$nativeDecoder(int threshold, boolean validateDecompressed, Operation<CompressionDecoder> original) {
        return NativeCompression.available() ? NativeCompression.decoder(threshold, validateDecompressed) : original.call(threshold, validateDecompressed);
    }

    @WrapOperation(method = "setupCompression", at = @At(value = "NEW", target = "(I)Lnet/minecraft/network/CompressionEncoder;"))
    private CompressionEncoder linen$nativeEncoder(int threshold, Operation<CompressionEncoder> original) {
        return NativeCompression.available() ? NativeCompression.encoder(threshold) : original.call(threshold);
    }
}
