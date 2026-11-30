package com.victorgponce.linen.network.mixin.tracked_item_frame_maps;

import com.victorgponce.linen.network.SeenByHolder;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.network.ServerPlayerConnection;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Set;

// Paper patch 0827 Only tick item frames if players can see it in ChunkMap TrackedEntity
@Mixin(targets = "net.minecraft.server.level.ChunkMap$TrackedEntity")
abstract class TrackedEntityMixin {

    @Shadow
    @Final
    ServerEntity serverEntity;

    @Shadow
    @Final
    private Set<ServerPlayerConnection> seenBy;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void linen$shareSeenBy(CallbackInfo callback) {
        ((SeenByHolder) this.serverEntity).linen$setSeenBy(this.seenBy);
    }
}
