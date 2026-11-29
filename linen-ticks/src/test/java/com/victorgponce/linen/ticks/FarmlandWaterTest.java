package com.victorgponce.linen.ticks;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FarmlandWaterTest {

    @Test
    void probesTheSameBlocksAsTheVanillaBoxInTheRightChunks() {
        Set<String> probed = new HashSet<>();
        boolean found = FarmlandWater.scan(14, 64, -2, (chunkX, chunkZ) -> new int[] {chunkX, chunkZ}, (chunk, x, y, z) -> {
            assertEquals(x >> 4, chunk[0]);
            assertEquals(z >> 4, chunk[1]);
            probed.add(x + " " + y + " " + z);
            return false;
        });

        Set<String> vanillaBox = new HashSet<>();
        for (int x = 10; x <= 18; x++) {
            for (int y = 64; y <= 65; y++) {
                for (int z = -6; z <= 2; z++) {
                    vanillaBox.add(x + " " + y + " " + z);
                }
            }
        }
        assertFalse(found);
        assertEquals(vanillaBox, probed);
    }

    @Test
    void findsWaterOnTheUpperLayerAtTheFarCorner() {
        boolean found = FarmlandWater.scan(0, 70, 0, (chunkX, chunkZ) -> chunkX, (chunk, x, y, z) -> x == 4 && y == 71 && z == 4);

        assertTrue(found);
    }
}
