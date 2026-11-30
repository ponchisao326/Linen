package com.victorgponce.linen.limits;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CollisionBudgetTest {

    private static final class FakeMob implements CollisionCounter {

        private int collisions;
        private int pushesStarted;

        @Override
        public int linen$collisions() {
            return this.collisions;
        }

        @Override
        public void linen$setCollisions(int collisions) {
            this.collisions = collisions;
        }
    }

    private static int tickPen(List<FakeMob> pen, int max) {
        int pushes = 0;
        for (FakeMob pusher : pen) {
            pusher.pushesStarted = 0;
            boolean started = false;
            for (FakeMob pushed : pen) {
                if (pushed == pusher) {
                    continue;
                }
                if (!started) {
                    started = true;
                    CollisionBudget.begin(pusher, max);
                }
                if (CollisionBudget.tryPush(pusher, pushed, max)) {
                    pusher.pushesStarted++;
                    pushes++;
                }
            }
        }
        return pushes;
    }

    @Test
    void capsPushesInACrowdedPen() {
        List<FakeMob> pen = new ArrayList<>();
        for (int i = 0; i < 24; i++) {
            pen.add(new FakeMob());
        }

        for (int tick = 0; tick < 20; tick++) {
            int pushes = tickPen(pen, 8);
            assertTrue(pushes <= 24 * 8, "pushes " + pushes);
            assertTrue(pushes > 0);
            for (FakeMob mob : pen) {
                assertTrue(mob.pushesStarted <= 8);
            }
        }
    }

    @Test
    void anEntityPushedPastItsBudgetWaitsForTheDebtToDecay() {
        FakeMob crowded = new FakeMob();
        FakeMob other = new FakeMob();
        crowded.linen$setCollisions(20);

        CollisionBudget.begin(crowded, 8);
        assertEquals(12, crowded.linen$collisions());
        assertFalse(CollisionBudget.tryPush(crowded, other, 8));

        CollisionBudget.begin(crowded, 8);
        assertEquals(4, crowded.linen$collisions());
        assertTrue(CollisionBudget.tryPush(crowded, other, 8));
        assertEquals(5, crowded.linen$collisions());
        assertEquals(1, other.linen$collisions());
    }

    @Test
    void zeroDisablesEntityPushingAndOnlyCountersAreCharged() {
        FakeMob pusher = new FakeMob();
        CollisionBudget.begin(pusher, 0);
        assertFalse(CollisionBudget.tryPush(pusher, new FakeMob(), 0));

        CollisionBudget.begin(pusher, 1);
        assertTrue(CollisionBudget.tryPush(pusher, new Object(), 1));
        assertEquals(1, pusher.linen$collisions());
        assertFalse(CollisionBudget.tryPush(pusher, new Object(), 1));
    }
}
