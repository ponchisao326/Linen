package com.victorgponce.linen.network;

import net.minecraft.network.Connection;

public interface PendingConnections {

    void linen$enqueue(Connection connection);
}
