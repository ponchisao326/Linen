package com.victorgponce.linen.limits;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ArrowDespawnRatesTest {

    private static final int VANILLA = 1200;
    private static final int UNSET = ArrowDespawnRates.UNSET;

    private static int threshold(boolean trident, boolean disallowed, boolean creativeOnly, int arrowRate, int tridentRate, int nonPlayerRate, int creativeRate) {
        int typeRate = arrowRate < 0 ? UNSET : ArrowDespawnRates.byType(trident, arrowRate, tridentRate);
        return ArrowDespawnRates.threshold(VANILLA, ArrowDespawnRates.byPickup(disallowed, creativeOnly, nonPlayerRate, creativeRate), typeRate);
    }

    @Test
    void pickupRatesWinOverTheStuckArrowRateAsInPaper() {
        assertEquals(20, threshold(false, false, true, 600, UNSET, 100, 20));
        assertEquals(100, threshold(false, true, false, 600, UNSET, 100, 20));
        assertEquals(100, threshold(true, true, false, 600, 2400, 100, 20));
        assertEquals(600, threshold(false, false, false, 600, UNSET, 100, 20));
    }

    @Test
    void tridentsFollowTheArrowRateUnlessTheirOwnIsSet() {
        assertEquals(600, threshold(true, false, false, 600, UNSET, UNSET, UNSET));
        assertEquals(2400, threshold(true, false, false, 600, 2400, UNSET, UNSET));
        assertEquals(600, threshold(false, false, false, 600, 2400, UNSET, UNSET));
    }

    @Test
    void unsetPickupRatesUseTheStuckArrowRateOrVanilla() {
        assertEquals(600, threshold(false, true, false, 600, UNSET, UNSET, UNSET));
        assertEquals(600, threshold(false, false, true, 600, UNSET, UNSET, UNSET));
        assertEquals(VANILLA, threshold(false, true, false, UNSET, UNSET, UNSET, UNSET));
        assertEquals(40, threshold(false, true, false, UNSET, UNSET, 40, UNSET));
    }

    @Test
    void chainingBothFeatureHandlersGivesTheSameAnswerInEitherOrder() {
        int[] rates = {UNSET, 0, 40, 1200, 32767};
        for (boolean trident : new boolean[] {false, true}) {
            for (int pickup = 0; pickup < 3; pickup++) {
                for (int typeRate : rates) {
                    for (int pickupRate : rates) {
                        int resolvedPickup = pickup == 0 ? UNSET : pickupRate;
                        int once = ArrowDespawnRates.threshold(VANILLA, resolvedPickup, typeRate);
                        int twice = ArrowDespawnRates.threshold(ArrowDespawnRates.threshold(VANILLA, resolvedPickup, typeRate), resolvedPickup, typeRate);
                        assertEquals(once, twice);
                    }
                }
            }
        }
    }
}
