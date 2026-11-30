package com.victorgponce.linen.io.mixin.async_saved_data;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.victorgponce.linen.io.AsyncSavedData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.saveddata.SavedData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.nio.file.Path;

// Paper patch 1028 Write SavedData IO async in SavedData
@Mixin(SavedData.class)
abstract class SavedDataMixin {

    @WrapOperation(method = "save(Ljava/io/File;Lnet/minecraft/core/HolderLookup$Provider;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/nbt/NbtIo;writeCompressed(Lnet/minecraft/nbt/CompoundTag;Ljava/nio/file/Path;)V"))
    private void linen$writeThroughQueue(CompoundTag tag, Path path, Operation<Void> original) {
        AsyncSavedData.write(tag, path, (payload, target) -> original.call(payload, target));
    }
}
