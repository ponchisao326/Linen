package com.victorgponce.linen.common.yaml;

public final class YamlParseException extends RuntimeException {

    private final int line;

    public YamlParseException(int line, String reason) {
        super("line " + line + " " + reason);
        this.line = line;
    }

    public int line() {
        return this.line;
    }
}
