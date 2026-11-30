package com.victorgponce.linen.misc.mixin;

import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Paper patch 0033 Expose server build information in MinecraftServer
@Mixin(value = MinecraftServer.class, priority = Integer.MIN_VALUE)
abstract class MinecraftServerBrandMixin {

    @Unique
    private static final String LINEN_BRAND = "linen";

    @Inject(method = "getServerModName", at = @At("HEAD"), cancellable = true, remap = false, order = Integer.MIN_VALUE)
    private void linen$brand(CallbackInfoReturnable<String> cir) {
        cir.setReturnValue(LINEN_BRAND);
    }
}
