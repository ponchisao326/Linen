package com.victorgponce.linen.entities.mixin.streamless_gossips;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.victorgponce.linen.entities.GossipEntries;
import com.victorgponce.linen.entities.GossipLists;
import net.minecraft.world.entity.ai.gossip.GossipContainer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Stream;

// Paper patch 1003 Remove streams from hot code in GossipContainer
@Mixin(GossipContainer.class)
abstract class GossipContainerMixin {

    @Shadow
    @Final
    private Map<UUID, Object> gossips;

    @WrapOperation(method = {"selectGossipsForTransfer", "store"}, at = @At(value = "INVOKE", target = "Ljava/util/stream/Stream;toList()Ljava/util/List;"))
    private List<?> linen$unpackWithoutStreams(Stream<?> unpacked, Operation<List<?>> original) {
        if (!GossipEntries.available()) {
            return original.call(unpacked);
        }
        return GossipLists.unpack(this.gossips, gossip -> ((EntityGossipsAccessor) gossip).linen$entries(), GossipEntries::create);
    }
}
