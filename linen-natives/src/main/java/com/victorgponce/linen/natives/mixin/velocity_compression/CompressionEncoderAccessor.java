package com.victorgponce.linen.natives.mixin.velocity_compression;

import net.minecraft.network.CompressionEncoder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.zip.Deflater;

@Mixin(CompressionEncoder.class)
public interface CompressionEncoderAccessor {

    @Accessor("deflater")
    Deflater linen$deflater();
}
