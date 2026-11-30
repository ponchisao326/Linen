package com.victorgponce.linen.entities.mixin.activation_range;

import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ItemEntity.class)
public interface ItemEntityAccessor {

    @Accessor("pickupDelay")
    int linen$pickupDelay();

    @Accessor("age")
    void linen$setAge(int age);
}
