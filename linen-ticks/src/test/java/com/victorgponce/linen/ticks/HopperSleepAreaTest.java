package com.victorgponce.linen.ticks;

import net.minecraft.world.phys.AABB;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HopperSleepAreaTest {

    private static final int TRIALS = 200_000;
    private static final double ITEM_HALF_WIDTH = 0.125;
    private static final double MINECART_HALF_WIDTH = 0.49;

    @Test
    void everyHopperWhoseIntakeTouchesTheBoxIsCovered() {
        Random random = new Random(19L);
        for (int trial = 0; trial < TRIALS; trial++) {
            double halfWidth = random.nextBoolean() ? ITEM_HALF_WIDTH : MINECART_HALF_WIDTH;
            double x = random.nextDouble() * 8.0 - 4.0;
            double y = random.nextDouble() * 8.0 - 4.0;
            double z = random.nextDouble() * 8.0 - 4.0;
            AABB box = new AABB(x - halfWidth, y, z - halfWidth, x + halfWidth, y + halfWidth * 2.0, z + halfWidth);
            assertCovered(box);
        }
    }

    @Test
    void boxesOnColumnEdgesReachBothColumns() {
        assertCovered(new AABB(1.0, 1.0, 0.25, 1.25, 1.25, 0.5));
        assertCovered(new AABB(0.75, 1.0, 0.25, 1.0, 1.25, 0.5));
        assertCovered(new AABB(-1.0, 1.0, -1.0, -0.75, 1.25, -0.75));
    }

    @Test
    void heightCoversTheIntakeFromTheBowlToTheTopOfTheBlockAbove() {
        assertTrue(HopperSleepArea.reachesHeight(0, 11.0 / 16.0, 0.9));
        assertTrue(HopperSleepArea.reachesHeight(0, 2.0, 2.25));
        assertTrue(HopperSleepArea.reachesHeight(0, 0.4, 11.0 / 16.0));
        assertEquals(false, HopperSleepArea.reachesHeight(0, 2.1, 2.35));
        assertEquals(false, HopperSleepArea.reachesHeight(0, 0.2, 0.45));
    }

    @Test
    void columnKeysKeepNegativeCoordinatesApart() {
        assertNotEquals(HopperSleepArea.columnKey(-1, 0), HopperSleepArea.columnKey(0, -1));
        assertNotEquals(HopperSleepArea.columnKey(-1, -1), HopperSleepArea.columnKey(1, 1));
        assertEquals(HopperSleepArea.columnKey(-5, 9), HopperSleepArea.columnKey(-5, 9));
    }

    private static void assertCovered(AABB box) {
        for (int hopperX = -6; hopperX <= 6; hopperX++) {
            for (int hopperY = -7; hopperY <= 6; hopperY++) {
                for (int hopperZ = -6; hopperZ <= 6; hopperZ++) {
                    AABB intake = new AABB(hopperX, hopperY + 11.0 / 16.0, hopperZ, hopperX + 1.0, hopperY + 2.0, hopperZ + 1.0);
                    if (touches(intake, box)) {
                        assertTrue(covered(hopperX, hopperY, hopperZ, box), "hopper at " + hopperX + " " + hopperY + " " + hopperZ + " missed for " + box);
                    }
                }
            }
        }
    }

    private static boolean touches(AABB intake, AABB box) {
        return intake.minX <= box.maxX && intake.maxX >= box.minX && intake.minY <= box.maxY && intake.maxY >= box.minY && intake.minZ <= box.maxZ && intake.maxZ >= box.minZ;
    }

    private static boolean covered(int hopperX, int hopperY, int hopperZ, AABB box) {
        boolean columnX = hopperX >= HopperSleepArea.firstColumn(box.minX) && hopperX <= HopperSleepArea.lastColumn(box.maxX);
        boolean columnZ = hopperZ >= HopperSleepArea.firstColumn(box.minZ) && hopperZ <= HopperSleepArea.lastColumn(box.maxZ);
        return columnX && columnZ && HopperSleepArea.reachesHeight(hopperY, box.minY, box.maxY);
    }
}
