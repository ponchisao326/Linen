package com.victorgponce.linen.network.mixin.map_decoration_dirty_check;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// Paper patch 0985 Improve Maps in item frames performance and bug fixes in MapItemSavedData
@Mixin(MapItemSavedData.class)
abstract class MapItemSavedDataMixin {

    @WrapWithCondition(method = "removeDecoration(Ljava/lang/String;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/saveddata/maps/MapItemSavedData;setDecorationsDirty()V"))
    private boolean linen$onlyWhenSomethingWasRemoved(MapItemSavedData data, @Local MapDecoration removed) {
        return removed != null;
    }
}
