package com.victorgponce.linen.entities.mixin.poi_search;

import net.minecraft.world.entity.ai.village.poi.PoiRecord;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(PoiRecord.class)
public interface PoiRecordAccessor {

    @Invoker("acquireTicket")
    boolean linen$acquireTicket();
}
