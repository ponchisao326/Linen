package com.victorgponce.linen.ticks;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RingListTest {

    @Test
    void behavesLikeAnArrayListUnderTheTorchAccessPattern() {
        Random random = new Random(20261129L);
        List<Integer> expected = new ArrayList<>();
        RingList<Integer> actual = new RingList<>();
        for (int step = 0; step < 50000; step++) {
            int operation = random.nextInt(10);
            if (operation < 5) {
                expected.add(step);
                actual.add(step);
            } else if (operation < 8 && !expected.isEmpty()) {
                assertEquals(expected.remove(0), actual.remove(0));
            } else if (operation == 8 && !expected.isEmpty()) {
                int index = random.nextInt(expected.size());
                assertEquals(expected.remove(index), actual.remove(index));
            } else if (operation == 9 && random.nextInt(50) == 0) {
                expected.clear();
                actual.clear();
            }
            assertEquals(expected.size(), actual.size());
            if (!expected.isEmpty()) {
                assertEquals(expected.get(0), actual.get(0));
            }
        }
        assertEquals(expected, actual);
        assertEquals(expected, new ArrayList<>(actual));
    }
}
