package com.victorgponce.linen.common.yaml;

import java.util.Map;

final class YamlWriter {

    private static final int INDENT_STEP = 2;

    private YamlWriter() {
    }

    static String write(YamlMap root) {
        StringBuilder out = new StringBuilder();
        writeMap(root, 0, out);
        return out.toString();
    }

    private static void writeMap(YamlMap map, int indent, StringBuilder out) {
        for (Map.Entry<String, YamlNode> entry : map.entries().entrySet()) {
            out.append(" ".repeat(indent)).append(YamlScalars.format(entry.getKey())).append(':');
            switch (entry.getValue()) {
                case YamlScalar scalar -> out.append(' ').append(YamlScalars.format(scalar.value())).append('\n');
                case YamlMap child -> {
                    out.append('\n');
                    writeMap(child, indent + INDENT_STEP, out);
                }
                case YamlList list -> {
                    out.append('\n');
                    writeList(list, indent + INDENT_STEP, out);
                }
            }
        }
    }

    private static void writeList(YamlList list, int indent, StringBuilder out) {
        for (YamlNode item : list.items()) {
            if (!(item instanceof YamlScalar scalar)) {
                throw new IllegalArgumentException("only scalar list items are supported");
            }
            out.append(" ".repeat(indent)).append("- ").append(YamlScalars.format(scalar.value())).append('\n');
        }
    }
}
