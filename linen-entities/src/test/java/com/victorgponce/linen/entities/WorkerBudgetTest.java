package com.victorgponce.linen.entities;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WorkerBudgetTest {

    @Test
    void budgetStopsAtTheLimitAndRecoversOnRelease() {
        WorkerBudget budget = new WorkerBudget();
        assertTrue(budget.tryAcquire(2));
        assertTrue(budget.tryAcquire(2));
        assertFalse(budget.hasRoom(2));
        assertFalse(budget.tryAcquire(2));
        assertEquals(2, budget.inFlight());
        budget.release();
        assertTrue(budget.hasRoom(2));
        assertTrue(budget.tryAcquire(2));
    }

    @Test
    void loweringTheLimitAtRuntimeOnlyBlocksNewWork() {
        WorkerBudget budget = new WorkerBudget();
        assertTrue(budget.tryAcquire(4));
        assertTrue(budget.tryAcquire(4));
        assertFalse(budget.tryAcquire(1));
        assertEquals(2, budget.inFlight());
    }
}
