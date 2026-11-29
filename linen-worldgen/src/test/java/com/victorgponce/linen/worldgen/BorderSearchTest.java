package com.victorgponce.linen.worldgen;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BorderSearchTest {

    @Test
    void visitsTheVanillaBorderCellsInTheVanillaOrder() {
        for (int radius = 0; radius <= 12; radius++) {
            List<String> visited = new ArrayList<>();
            BorderSearch.firstOnBorder(radius, (offsetX, offsetZ) -> {
                visited.add(offsetX + " " + offsetZ);
                return null;
            });
            assertEquals(vanillaOrder(radius), visited, "radius " + radius);
        }
    }

    @Test
    void stopsAtTheFirstCellThatFindsSomething() {
        List<String> visited = new ArrayList<>();
        String found = BorderSearch.firstOnBorder(3, (offsetX, offsetZ) -> {
            visited.add(offsetX + " " + offsetZ);
            return offsetX == -2 && offsetZ == 3 ? "structure" : null;
        });

        assertEquals("structure", found);
        assertEquals("-2 3", visited.get(visited.size() - 1));
    }

    private static List<String> vanillaOrder(int radius) {
        List<String> cells = new ArrayList<>();
        for (int offsetX = -radius; offsetX <= radius; offsetX++) {
            boolean onBorderAlongX = offsetX == -radius || offsetX == radius;
            for (int offsetZ = -radius; offsetZ <= radius; offsetZ++) {
                boolean onBorderAlongZ = offsetZ == -radius || offsetZ == radius;
                if (onBorderAlongX || onBorderAlongZ) {
                    cells.add(offsetX + " " + offsetZ);
                }
            }
        }
        return cells;
    }
}
