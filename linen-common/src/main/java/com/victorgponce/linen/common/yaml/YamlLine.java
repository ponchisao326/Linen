package com.victorgponce.linen.common.yaml;

import java.util.ArrayList;
import java.util.List;

record YamlLine(int number, int indent, String content) {

    static List<YamlLine> split(String source) {
        List<YamlLine> lines = new ArrayList<>();
        String[] rawLines = source.split("\n", -1);
        for (int index = 0; index < rawLines.length; index++) {
            String raw = rawLines[index].replace("\r", "");
            String trimmed = raw.strip();
            if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                continue;
            }
            lines.add(of(index + 1, raw));
        }
        return lines;
    }

    private static YamlLine of(int number, String raw) {
        int indent = 0;
        while (indent < raw.length() && Character.isWhitespace(raw.charAt(indent))) {
            if (raw.charAt(indent) != ' ') {
                throw new YamlParseException(number, "indentation must use spaces");
            }
            indent++;
        }
        return new YamlLine(number, indent, raw.substring(indent).stripTrailing());
    }

    boolean isListItem() {
        return this.content.equals("-") || this.content.startsWith("- ");
    }

    String listItemText() {
        return this.content.substring(1).strip();
    }
}
