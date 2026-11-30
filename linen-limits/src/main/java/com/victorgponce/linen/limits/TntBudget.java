package com.victorgponce.linen.limits;

// Spigot patch 0063 Limit TNT Detonations per tick
public final class TntBudget {

    private int ticked;

    public void reset() {
        this.ticked = 0;
    }

    public boolean tryTick(int max) {
        return max <= 0 || ++this.ticked <= max;
    }
}
