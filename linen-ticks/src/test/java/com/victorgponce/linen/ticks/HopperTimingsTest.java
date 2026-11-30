package com.victorgponce.linen.ticks;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class HopperTimingsTest {

    @Test
    void keepsTheCooldownAfterAMoveOrAtTheVanillaCheckRate() {
        assertEquals(HopperTimings.KEEP_COOLDOWN, HopperTimings.checkCooldown(true, 1));
        assertEquals(HopperTimings.KEEP_COOLDOWN, HopperTimings.checkCooldown(true, 20));
        assertEquals(HopperTimings.KEEP_COOLDOWN, HopperTimings.checkCooldown(false, 1));
        assertEquals(20, HopperTimings.checkCooldown(false, 20));
        assertEquals(2, HopperTimings.checkCooldown(false, 2));
    }

    @Test
    void shiftsTheDestinationCooldownByTheConfiguredTransferTicks() {
        assertEquals(8, HopperTimings.destinationCooldown(8, 8));
        assertEquals(7, HopperTimings.destinationCooldown(7, 8));
        assertEquals(24, HopperTimings.destinationCooldown(8, 24));
        assertEquals(23, HopperTimings.destinationCooldown(7, 24));
        assertEquals(0, HopperTimings.destinationCooldown(7, 1));
    }

    @Test
    void retriesAnIdleHopperOncePerConfiguredCheckPeriod() {
        for (int ticksPerCheck = 1; ticksPerCheck <= 12; ticksPerCheck++) {
            int cooldown = 0;
            int checks = 0;
            for (int tick = 0; tick < 120; tick++) {
                cooldown--;
                if (cooldown > 0) {
                    continue;
                }
                cooldown = 0;
                checks++;
                assertEquals(0, tick % ticksPerCheck, "ticks per check " + ticksPerCheck);
                int next = HopperTimings.checkCooldown(false, ticksPerCheck);
                if (next != HopperTimings.KEEP_COOLDOWN) {
                    cooldown = next;
                }
            }
            assertEquals((120 + ticksPerCheck - 1) / ticksPerCheck, checks, "ticks per check " + ticksPerCheck);
        }
    }

    @Test
    void defaultsToSpigotValues() {
        assertEquals(1, TicksFeatures.HOPPER_TICKS_PER_CHECK.defaultValue());
        assertEquals(8, TicksFeatures.HOPPER_TICKS_PER_TRANSFER.defaultValue());
    }
}
