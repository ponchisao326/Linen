package com.victorgponce.linen.io;

import com.google.gson.stream.JsonWriter;

// Paper patch 1057 Disable pretty printing for advancement saving in PlayerAdvancements
public final class CompactJsonWriters {

    private static final String NO_INDENT = "";

    private CompactJsonWriters() {
    }

    public static JsonWriter compact(JsonWriter writer) {
        writer.setIndent(NO_INDENT);
        return writer;
    }
}
