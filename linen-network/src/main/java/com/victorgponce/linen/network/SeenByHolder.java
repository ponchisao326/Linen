package com.victorgponce.linen.network;

import net.minecraft.server.network.ServerPlayerConnection;

import java.util.Set;

public interface SeenByHolder {

    void linen$setSeenBy(Set<ServerPlayerConnection> seenBy);
}
