package com.victorgponce.linen.io;

public final class ChunkAutosave {

    private static boolean deferred;

    private ChunkAutosave() {
    }

    public static boolean deferred() {
        return deferred;
    }

    public static void setDeferred(boolean value) {
        deferred = value;
    }
}
