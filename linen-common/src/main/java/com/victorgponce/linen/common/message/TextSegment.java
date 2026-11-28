package com.victorgponce.linen.common.message;

import java.util.List;
import java.util.Objects;

public record TextSegment(String text, List<Character> formatCodes) {

    public TextSegment {
        Objects.requireNonNull(text, "text");
        formatCodes = List.copyOf(formatCodes);
    }
}
