package com.victorgponce.linen.common;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Linen {

    public static final String MOD_ID = "linen";
    public static final Logger LOGGER = LoggerFactory.getLogger("Linen");
    public static final boolean DEBUG = Boolean.getBoolean("linen.debug");

    private Linen() {
    }
}
