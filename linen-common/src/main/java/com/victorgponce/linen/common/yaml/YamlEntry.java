package com.victorgponce.linen.common.yaml;

record YamlEntry(String key, String inlineValue) {

    static YamlEntry of(YamlLine line) {
        String content = line.content();
        int separator = findSeparator(content);
        if (separator < 0) {
            throw new YamlParseException(line.number(), "expected a key followed by a colon");
        }
        String key = YamlScalars.parse(content.substring(0, separator), line.number()).value();
        if (key.isEmpty()) {
            throw new YamlParseException(line.number(), "empty key");
        }
        String rest = content.substring(separator + 1);
        return new YamlEntry(key, YamlScalars.isBlankOrComment(rest) ? "" : rest.strip());
    }

    boolean hasInlineValue() {
        return !this.inlineValue.isEmpty();
    }

    private static int findSeparator(String content) {
        char quote = 0;
        for (int index = 0; index < content.length(); index++) {
            char current = content.charAt(index);
            if (quote != 0) {
                quote = current == quote ? 0 : quote;
                continue;
            }
            if (current == '"' || current == '\'') {
                quote = current;
                continue;
            }
            boolean endsKey = index + 1 == content.length() || content.charAt(index + 1) == ' ';
            if (current == ':' && endsKey) {
                return index;
            }
        }
        return -1;
    }
}
