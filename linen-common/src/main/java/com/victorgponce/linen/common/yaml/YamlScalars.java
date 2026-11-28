package com.victorgponce.linen.common.yaml;

final class YamlScalars {

    private static final String RESERVED_FIRST_CHARACTERS = "\"'#-&*!|>%@{}[],?`";

    private YamlScalars() {
    }

    static boolean isBlankOrComment(String text) {
        String trimmed = text.strip();
        return trimmed.isEmpty() || trimmed.startsWith("#");
    }

    static YamlScalar parse(String text, int line) {
        String trimmed = text.strip();
        if (trimmed.startsWith("\"")) {
            return new YamlScalar(parseDoubleQuoted(trimmed, line));
        }
        if (trimmed.startsWith("'")) {
            return new YamlScalar(parseSingleQuoted(trimmed, line));
        }
        return new YamlScalar(stripComment(trimmed));
    }

    static String format(String value) {
        if (!needsQuotes(value)) {
            return value;
        }
        String escaped = value.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\t", "\\t");
        return "\"" + escaped + "\"";
    }

    private static boolean needsQuotes(String value) {
        return value.isEmpty()
                || !value.equals(value.strip())
                || value.contains(": ")
                || value.contains(" #")
                || value.endsWith(":")
                || value.contains("\n")
                || value.contains("\t")
                || RESERVED_FIRST_CHARACTERS.indexOf(value.charAt(0)) >= 0;
    }

    private static String stripComment(String text) {
        int commentStart = text.indexOf(" #");
        return commentStart < 0 ? text : text.substring(0, commentStart).strip();
    }

    private static String parseDoubleQuoted(String text, int line) {
        StringBuilder value = new StringBuilder();
        int index = 1;
        while (index < text.length()) {
            char current = text.charAt(index);
            if (current == '"') {
                requireNothingAfter(text, index + 1, line);
                return value.toString();
            }
            if (current == '\\' && index + 1 < text.length()) {
                value.append(unescape(text.charAt(index + 1)));
                index += 2;
                continue;
            }
            value.append(current);
            index++;
        }
        throw new YamlParseException(line, "unterminated double quoted value");
    }

    private static String parseSingleQuoted(String text, int line) {
        StringBuilder value = new StringBuilder();
        int index = 1;
        while (index < text.length()) {
            char current = text.charAt(index);
            boolean escapedQuote = current == '\'' && index + 1 < text.length() && text.charAt(index + 1) == '\'';
            if (escapedQuote) {
                value.append('\'');
                index += 2;
                continue;
            }
            if (current == '\'') {
                requireNothingAfter(text, index + 1, line);
                return value.toString();
            }
            value.append(current);
            index++;
        }
        throw new YamlParseException(line, "unterminated single quoted value");
    }

    private static char unescape(char escaped) {
        return switch (escaped) {
            case 'n' -> '\n';
            case 't' -> '\t';
            default -> escaped;
        };
    }

    private static void requireNothingAfter(String text, int from, int line) {
        if (!isBlankOrComment(text.substring(from))) {
            throw new YamlParseException(line, "unexpected text after quoted value");
        }
    }
}
