package com.victorgponce.linen.common.advisor;

// Paper patch 0014 Use AsyncAppender to keep logging IO off main thread
public final class AsyncLogConfig {

    public static final String RESOURCE = "/linen-log4j2.xml";
    public static final String FILE = "linen-log4j2.xml";

    private AsyncLogConfig() {
    }
}
