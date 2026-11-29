package com.victorgponce.linen.network;

import com.victorgponce.linen.common.concurrent.LinenExecutors;

// Paper patch 0110 Cache user authenticator threads in ServerLoginPacketListenerImpl
public final class Authenticators {

    private static final String OWNER = "authenticator";

    private Authenticators() {
    }

    public static void run(Thread authenticator) {
        LinenExecutors.virtual(OWNER).execute(authenticator);
    }
}
