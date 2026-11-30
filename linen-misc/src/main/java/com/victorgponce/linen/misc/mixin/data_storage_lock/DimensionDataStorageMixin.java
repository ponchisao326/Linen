package com.victorgponce.linen.misc.mixin.data_storage_lock;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.victorgponce.linen.misc.SavedDataCache;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.storage.DimensionDataStorage;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Map;
import java.util.function.BiConsumer;

// Folia patch 0003 Threaded Regions in DimensionDataStorage
@Mixin(DimensionDataStorage.class)
abstract class DimensionDataStorageMixin {

    @Shadow
    @Final
    private Map<String, SavedData> cache;

    @WrapMethod(method = "computeIfAbsent(Lnet/minecraft/world/level/saveddata/SavedData$Factory;Ljava/lang/String;)Lnet/minecraft/world/level/saveddata/SavedData;")
    private SavedData linen$computeIfAbsentLocked(SavedData.Factory<?> factory, String id, Operation<SavedData> original) {
        synchronized (this.cache) {
            return original.call(factory, id);
        }
    }

    @WrapMethod(method = "get(Lnet/minecraft/world/level/saveddata/SavedData$Factory;Ljava/lang/String;)Lnet/minecraft/world/level/saveddata/SavedData;")
    private SavedData linen$getLocked(SavedData.Factory<?> factory, String id, Operation<SavedData> original) {
        synchronized (this.cache) {
            return original.call(factory, id);
        }
    }

    @WrapMethod(method = "set(Ljava/lang/String;Lnet/minecraft/world/level/saveddata/SavedData;)V")
    private void linen$setLocked(String id, SavedData data, Operation<Void> original) {
        synchronized (this.cache) {
            original.call(id, data);
        }
    }

    @WrapOperation(method = "save()V", at = @At(value = "INVOKE", target = "Ljava/util/Map;forEach(Ljava/util/function/BiConsumer;)V"))
    private void linen$saveSnapshot(Map<String, SavedData> cache, BiConsumer<String, SavedData> action, Operation<Void> original) {
        original.call(SavedDataCache.snapshot(cache), action);
    }
}
