package com.victorgponce.linen.common.yaml;

public final class Yaml {

    private Yaml() {
    }

    public static YamlMap parse(String source) {
        return new YamlParser(source).parseDocument();
    }

    public static String write(YamlMap root) {
        return YamlWriter.write(root);
    }
}
