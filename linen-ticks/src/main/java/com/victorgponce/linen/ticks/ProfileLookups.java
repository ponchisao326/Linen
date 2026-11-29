package com.victorgponce.linen.ticks;

import com.victorgponce.linen.common.concurrent.LinenExecutors;

import java.util.concurrent.ExecutorService;

// Paper patch 0135 Do not submit profile lookups to worldgen threads in Util
public final class ProfileLookups {

    private static final String OWNER = "profile-lookup";
    private static final int THREADS = 2;

    private ProfileLookups() {
    }

    public static ExecutorService executor() {
        return LinenExecutors.fixed(OWNER, THREADS);
    }
}
