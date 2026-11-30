package com.victorgponce.linen.misc;

public final class ServerBrand {

    private static final String FABRIC = "fabric";
    private static final String LINEN = "linen";

    private ServerBrand() {
    }

    public static String rebrand(String brand) {
        return FABRIC.equals(brand) ? LINEN : brand;
    }
}
