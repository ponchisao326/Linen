package com.victorgponce.linen.natives.mixin.velocity_cipher;

import io.netty.channel.Channel;
import net.minecraft.network.Connection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Connection.class)
public interface ConnectionAccessor {

    @Accessor("channel")
    Channel linen$channel();

    @Accessor("encrypted")
    void linen$setEncrypted(boolean encrypted);
}
