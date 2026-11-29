package com.victorgponce.linen.network.mixin.fast_varints;

import com.victorgponce.linen.network.VarInts;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.VarInt;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

// Paper patch 0896 Optimize VarInts in VarInt
@Mixin(VarInt.class)
abstract class VarIntMixin {

    @Overwrite
    public static int getByteSize(int value) {
        return VarInts.byteSize(value);
    }

    @Overwrite
    public static ByteBuf write(ByteBuf buffer, int value) {
        return VarInts.write(buffer, value);
    }
}
