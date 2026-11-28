package com.victorgponce.linen.common.message;

import java.util.ArrayList;
import java.util.List;

public final class LegacyText {

    private static final char CODE_PREFIX = '&';
    private static final char RESET = 'r';
    private static final String COLOR_CODES = "0123456789abcdef";
    private static final String STYLE_CODES = "klmno";

    private LegacyText() {
    }

    public static List<TextSegment> parse(String input) {
        List<TextSegment> segments = new ArrayList<>();
        List<Character> activeCodes = new ArrayList<>();
        StringBuilder pending = new StringBuilder();
        int index = 0;
        while (index < input.length()) {
            char current = input.charAt(index);
            char code = index + 1 < input.length() ? Character.toLowerCase(input.charAt(index + 1)) : 0;
            if (current == CODE_PREFIX && isCode(code)) {
                flush(pending, activeCodes, segments);
                applyCode(code, activeCodes);
                index += 2;
                continue;
            }
            pending.append(current);
            index++;
        }
        flush(pending, activeCodes, segments);
        return segments;
    }

    private static boolean isCode(char code) {
        return code == RESET || COLOR_CODES.indexOf(code) >= 0 || STYLE_CODES.indexOf(code) >= 0;
    }

    private static void applyCode(char code, List<Character> activeCodes) {
        if (code == RESET || COLOR_CODES.indexOf(code) >= 0) {
            activeCodes.clear();
        }
        if (code != RESET) {
            activeCodes.add(code);
        }
    }

    private static void flush(StringBuilder pending, List<Character> activeCodes, List<TextSegment> segments) {
        if (!pending.isEmpty()) {
            segments.add(new TextSegment(pending.toString(), activeCodes));
            pending.setLength(0);
        }
    }
}
