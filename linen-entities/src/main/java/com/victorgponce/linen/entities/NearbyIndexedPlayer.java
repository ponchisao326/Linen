package com.victorgponce.linen.entities;

import net.minecraft.server.level.ServerPlayer;

public interface NearbyIndexedPlayer {

    NearbyPlayerIndex<ServerPlayer> linen$nearbyIndex();

    void linen$setNearbyIndex(NearbyPlayerIndex<ServerPlayer> index);
}
