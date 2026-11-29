package com.victorgponce.linen.ticks.mixin.redstone_torch_ring_list;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.victorgponce.linen.ticks.RingList;
import net.minecraft.world.level.block.RedstoneTorchBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Map;
import java.util.function.Function;

// Paper patch 0099 Faster redstone torch rapid clock removal in RedstoneTorchBlock
@Mixin(RedstoneTorchBlock.class)
abstract class RedstoneTorchBlockMixin {

    @WrapOperation(method = "isToggledTooFrequently", at = @At(value = "INVOKE", target = "Ljava/util/Map;computeIfAbsent(Ljava/lang/Object;Ljava/util/function/Function;)Ljava/lang/Object;"))
    private static Object linen$createRingList(Map<Object, Object> recentToggles, Object level, Function<Object, Object> factory, Operation<Object> original) {
        return original.call(recentToggles, level, (Function<Object, Object>) key -> new RingList<RedstoneTorchBlock.Toggle>());
    }
}
