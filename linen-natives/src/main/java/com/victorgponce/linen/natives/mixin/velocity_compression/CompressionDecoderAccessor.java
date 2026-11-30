package com.victorgponce.linen.natives.mixin.velocity_compression;

import net.minecraft.network.CompressionDecoder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.zip.Inflater;

@Mixin(CompressionDecoder.class)
public interface CompressionDecoderAccessor {

    @Accessor("inflater")
    Inflater linen$inflater();
}
