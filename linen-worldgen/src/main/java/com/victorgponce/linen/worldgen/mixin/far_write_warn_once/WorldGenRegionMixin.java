package com.victorgponce.linen.worldgen.mixin.far_write_warn_once;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.level.WorldGenRegion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

// Paper patch 0681 Buffer OOB setBlock calls in WorldGenRegion
@Mixin(WorldGenRegion.class)
abstract class WorldGenRegionMixin {

    @Unique
    private boolean linen$farWriteReported;

    @WrapOperation(method = "ensureCanWrite", at = @At(value = "INVOKE", target = "Lnet/minecraft/Util;logAndPauseIfInIde(Ljava/lang/String;)V"))
    private void linen$reportFarWriteOnce(String message, Operation<Void> original) {
        if (this.linen$farWriteReported) {
            return;
        }
        this.linen$farWriteReported = true;
        original.call(message);
    }
}
