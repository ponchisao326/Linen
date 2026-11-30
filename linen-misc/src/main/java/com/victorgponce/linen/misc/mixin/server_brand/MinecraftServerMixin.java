package com.victorgponce.linen.misc.mixin.server_brand;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.victorgponce.linen.misc.ServerBrand;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// Paper patch 0033 Expose server build information in MinecraftServer
@Mixin(MinecraftServer.class)
abstract class MinecraftServerMixin {

    @ModifyReturnValue(method = "getServerModName", at = @At("RETURN"), remap = false)
    private String linen$rebrand(String brand) {
        return ServerBrand.rebrand(brand);
    }
}
