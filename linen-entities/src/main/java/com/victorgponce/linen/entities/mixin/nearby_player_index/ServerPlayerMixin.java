package com.victorgponce.linen.entities.mixin.nearby_player_index;

import com.victorgponce.linen.entities.NearbyIndexedPlayer;
import com.victorgponce.linen.entities.NearbyPlayerIndex;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

// Paper unapplied patch 1036 Optimise nearby player retrieval in ServerPlayer
@Mixin(ServerPlayer.class)
abstract class ServerPlayerMixin implements NearbyIndexedPlayer {

    @Unique
    private NearbyPlayerIndex<ServerPlayer> linen$nearbyIndex;

    @Override
    public NearbyPlayerIndex<ServerPlayer> linen$nearbyIndex() {
        return this.linen$nearbyIndex;
    }

    @Override
    public void linen$setNearbyIndex(NearbyPlayerIndex<ServerPlayer> index) {
        this.linen$nearbyIndex = index;
    }
}
