package com.victorgponce.linen.memory.mixin.compact_compound_tag;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.victorgponce.linen.memory.CompactTagMaps;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.HashMap;
import java.util.Map;

// Paper patch 0337 Reduce memory footprint of CompoundTag
@Mixin(CompoundTag.class)
abstract class CompoundTagMixin {

    @Shadow
    @Final
    private Map<String, Tag> tags;

    @WrapOperation(method = "<init>()V", at = @At(value = "INVOKE", target = "Lcom/google/common/collect/Maps;newHashMap()Ljava/util/HashMap;"))
    private static HashMap<String, Tag> linen$skipVanillaMap(Operation<HashMap<String, Tag>> original) {
        return null;
    }

    @ModifyArg(method = "<init>()V", at = @At(value = "INVOKE", target = "Lnet/minecraft/nbt/CompoundTag;<init>(Ljava/util/Map;)V"))
    private static Map<String, Tag> linen$compactEmptyMap(Map<String, Tag> skipped) {
        return CompactTagMaps.empty();
    }

    @WrapMethod(method = "copy()Lnet/minecraft/nbt/CompoundTag;")
    private CompoundTag linen$compactCopy(Operation<CompoundTag> original) {
        return CompoundTagAccessor.linen$create(CompactTagMaps.deepCopy(this.tags));
    }

    @WrapMethod(method = "shallowCopy")
    private CompoundTag linen$compactShallowCopy(Operation<CompoundTag> original) {
        return CompoundTagAccessor.linen$create(CompactTagMaps.shallowCopy(this.tags));
    }
}
