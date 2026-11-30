package com.victorgponce.linen.entities.mixin.activation_range;

import net.minecraft.world.entity.projectile.AbstractArrow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(AbstractArrow.class)
public interface AbstractArrowAccessor {

    @Accessor("inGround")
    boolean linen$inGround();

    @Accessor("life")
    int linen$life();

    @Accessor("life")
    void linen$setLife(int life);
}
