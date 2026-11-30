package com.victorgponce.linen.entities.mixin.streamless_gossips;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.world.entity.ai.gossip.GossipType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(targets = "net.minecraft.world.entity.ai.gossip.GossipContainer$EntityGossips")
public interface EntityGossipsAccessor {

    @Accessor("entries")
    Object2IntMap<GossipType> linen$entries();
}
