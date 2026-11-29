package com.victorgponce.linen.network.mixin.map_decoration_dirty_check;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import java.util.Map;

// Paper patch 0985 Improve Maps in item frames performance and bug fixes in MapItemSavedData
@Mixin(MapItemSavedData.class)
abstract class MapItemSavedDataMixin {

    @Shadow
    @Final
    Map<String, MapDecoration> decorations;

    @WrapMethod(method = "removeDecoration(Ljava/lang/String;)V")
    private void linen$onlyWhenSomethingIsRemoved(String id, Operation<Void> original) {
        if (this.decorations.containsKey(id)) {
            original.call(id);
        }
    }
}
