package com.victorgponce.linen.common.yaml;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

final class YamlParser {

    private final List<YamlLine> lines;
    private int position;

    YamlParser(String source) {
        this.lines = YamlLine.split(source);
    }

    YamlMap parseDocument() {
        if (this.lines.isEmpty()) {
            return YamlMap.empty();
        }
        YamlMap root = parseMap(0);
        if (this.position < this.lines.size()) {
            throw new YamlParseException(current().number(), "unexpected indentation");
        }
        return root;
    }

    private YamlMap parseMap(int indent) {
        Map<String, YamlNode> entries = new LinkedHashMap<>();
        while (hasLineAt(indent) && !current().isListItem()) {
            YamlLine line = next();
            YamlEntry entry = YamlEntry.of(line);
            if (entries.containsKey(entry.key())) {
                throw new YamlParseException(line.number(), "duplicate key " + entry.key());
            }
            entries.put(entry.key(), entry.hasInlineValue() ? YamlScalars.parse(entry.inlineValue(), line.number()) : parseChild(indent));
        }
        return new YamlMap(entries);
    }

    private YamlNode parseChild(int parentIndent) {
        if (this.position >= this.lines.size() || current().indent() <= parentIndent) {
            return YamlMap.empty();
        }
        int childIndent = current().indent();
        return current().isListItem() ? parseList(childIndent) : parseMap(childIndent);
    }

    private YamlList parseList(int indent) {
        List<YamlNode> items = new ArrayList<>();
        while (hasLineAt(indent) && current().isListItem()) {
            YamlLine line = next();
            items.add(YamlScalars.parse(line.listItemText(), line.number()));
        }
        return new YamlList(items);
    }

    private boolean hasLineAt(int indent) {
        return this.position < this.lines.size() && current().indent() == indent;
    }

    private YamlLine current() {
        return this.lines.get(this.position);
    }

    private YamlLine next() {
        return this.lines.get(this.position++);
    }
}
