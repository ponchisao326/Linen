package com.victorgponce.linen.limits;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TntBudgetTest {

    private static int tickedOf(TntBudget budget, int primed, int max) {
        int ticked = 0;
        for (int i = 0; i < primed; i++) {
            if (budget.tryTick(max)) {
                ticked++;
            }
        }
        return ticked;
    }

    @Test
    void ticksAtMostTheBudgetAndRefillsEachLevelTick() {
        TntBudget budget = new TntBudget();

        assertEquals(100, tickedOf(budget, 250, 100));
        assertEquals(0, tickedOf(budget, 10, 100));
        budget.reset();
        assertEquals(40, tickedOf(budget, 40, 100));
        assertEquals(60, tickedOf(budget, 200, 100));
    }

    @Test
    void zeroMeansNoLimitAsInSpigot() {
        TntBudget budget = new TntBudget();

        assertEquals(5000, tickedOf(budget, 5000, 0));
        budget.reset();
        assertTrue(budget.tryTick(1));
        assertEquals(0, tickedOf(budget, 3, 1));
    }

    @Test
    void separateLevelsKeepSeparateBudgets() {
        TntBudget overworld = new TntBudget();
        TntBudget nether = new TntBudget();

        assertEquals(10, tickedOf(overworld, 30, 10));
        assertEquals(10, tickedOf(nether, 30, 10));
    }
}
