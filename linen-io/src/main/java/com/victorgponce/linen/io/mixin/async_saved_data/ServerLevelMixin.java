package com.victorgponce.linen.io.mixin.async_saved_data;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.victorgponce.linen.io.AsyncSavedData;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// Paper patch 1028 Write SavedData IO async in ServerLevel
@Mixin(ServerLevel.class)
abstract class ServerLevelMixin {

    @WrapOperation(method = "save(Lnet/minecraft/util/ProgressListener;ZZ)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;saveLevelData()V"))
    private void linen$deferUnlessFlushing(ServerLevel level, Operation<Void> original, @Local(argsOnly = true, ordinal = 0) boolean flush) {
        AsyncSavedData.saveLevelData(flush, () -> original.call(level));
    }
}
