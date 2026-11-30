package com.victorgponce.linen.memory.mixin.compact_compound_tag;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.victorgponce.linen.memory.CompactTagMaps;
import net.minecraft.nbt.Tag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.HashMap;
import java.util.Map;

// Paper patch 0337 Reduce memory footprint of CompoundTag
@Mixin(targets = "net.minecraft.nbt.CompoundTag$1")
abstract class CompoundTagTypeMixin {

    @WrapOperation(method = "loadCompound", at = @At(value = "INVOKE", target = "Lcom/google/common/collect/Maps;newHashMap()Ljava/util/HashMap;"))
    private static HashMap<String, Tag> linen$skipVanillaMap(Operation<HashMap<String, Tag>> original) {
        return null;
    }

    @ModifyVariable(method = "loadCompound", at = @At(value = "INVOKE_ASSIGN", target = "Lcom/google/common/collect/Maps;newHashMap()Ljava/util/HashMap;"))
    private static Map<String, Tag> linen$compactReadMap(Map<String, Tag> skipped) {
        return CompactTagMaps.empty();
    }
}
