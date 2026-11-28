package com.victorgponce.linen.common.message;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LegacyTextTest {

    @Test
    void splitsTextAtEachColorCode() {
        assertEquals(List.of(new TextSegment("Linen ", List.of('6')), new TextSegment("3 of 5", List.of('7'))),
                LegacyText.parse("&6Linen &73 of 5"));
    }

    @Test
    void formatsStackUntilTheNextColorOrReset() {
        assertEquals(List.of(new TextSegment("Red ", List.of('c')), new TextSegment("bold", List.of('c', 'l')), new TextSegment(" plain", List.of())),
                LegacyText.parse("&cRed &lbold&r plain"));
    }

    @Test
    void textWithoutCodesIsOnePlainSegment() {
        assertEquals(List.of(new TextSegment("50 & more", List.of())), LegacyText.parse("50 & more"));
    }
}
