package com.victorgponce.linen.limits;

// Paper patch 0126 Cap Entity Collisions
public final class CollisionBudget {

    private CollisionBudget() {
    }

    public static void begin(CollisionCounter pusher, int max) {
        pusher.linen$setCollisions(Math.max(0, pusher.linen$collisions() - max));
    }

    public static boolean tryPush(CollisionCounter pusher, Object pushed, int max) {
        if (pusher.linen$collisions() >= max) {
            return false;
        }
        if (pushed instanceof CollisionCounter other) {
            other.linen$setCollisions(other.linen$collisions() + 1);
        }
        pusher.linen$setCollisions(pusher.linen$collisions() + 1);
        return true;
    }
}
