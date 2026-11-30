package com.victorgponce.linen.entities.mixin.streamless_gossips;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.victorgponce.linen.entities.GossipLists;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.world.entity.ai.gossip.GossipType;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import java.util.function.Predicate;

// Paper patch 1003 Remove streams from hot code in GossipContainer EntityGossips
@Mixin(targets = "net.minecraft.world.entity.ai.gossip.GossipContainer$EntityGossips")
abstract class EntityGossipsMixin {

    @Shadow
    @Final
    Object2IntMap<GossipType> entries;

    @WrapMethod(method = "weightedValue")
    private int linen$weightedValueWithoutStreams(Predicate<GossipType> filter, Operation<Integer> original) {
        return GossipLists.weightedValue(this.entries, filter);
    }
}
