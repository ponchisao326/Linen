package com.victorgponce.linen.io.mixin.region_file_cache_size;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.victorgponce.linen.io.IoFeatures;
import net.minecraft.world.level.chunk.storage.RegionFileStorage;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// Paper patch 0081 Sanitise RegionFileCache and make configurable in RegionFileStorage
@Mixin(value = RegionFileStorage.class, priority = 1100)
abstract class RegionFileStorageMixin {

    @ModifyExpressionValue(method = "getRegionFile", at = {@At(value = "CONSTANT", args = "intValue=256"), @At(value = "FIELD", target = "Lnet/minecraft/world/level/chunk/storage/RegionFileStorage;MAX_CACHE_SIZE:I", opcode = Opcodes.GETSTATIC)})
    private int linen$maxOpenRegionFiles(int vanillaCap) {
        return IoFeatures.MAX_OPEN_REGION_FILES.get();
    }

    @ModifyExpressionValue(method = "moonrise$getRegionFileIfExists", remap = false, require = 0, at = @At(value = "FIELD", remap = true, target = "Lnet/minecraft/world/level/chunk/storage/RegionFileStorage;MAX_CACHE_SIZE:I", opcode = Opcodes.GETSTATIC))
    private int linen$maxOpenRegionFilesWhenPresent(int vanillaCap) {
        return IoFeatures.MAX_OPEN_REGION_FILES.get();
    }
}
