package com.victorgponce.linen.entities.mixin.resting_minecart_collisions;

import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Entity.class)
public interface EntityAccessor {

    @Accessor("onGroundNoBlocks")
    boolean linen$onGroundNoBlocks();

    @Accessor("onGroundNoBlocks")
    void linen$setOnGroundNoBlocks(boolean onGroundNoBlocks);
}
