package com.victorgponce.linen.entities.mixin.activation_range;

import net.minecraft.world.entity.npc.Villager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Villager.class)
public interface VillagerAccessor {

    @Invoker("customServerAiStep")
    void linen$customServerAiStep();

    @Invoker("maybeDecayGossip")
    void linen$maybeDecayGossip();
}
