package com.victorgponce.linen.entities;

public final class LevelActivation {

    private final WakeUpBudget wakeUps = new WakeUpBudget();
    private long now;
    private ActivationSettings settings;

    public void begin(long tick, ActivationSettings tickSettings) {
        this.now = tick;
        this.settings = tickSettings;
        this.wakeUps.refill(tickSettings);
    }

    public boolean started() {
        return this.settings != null;
    }

    public long now() {
        return this.now;
    }

    public ActivationSettings settings() {
        return this.settings;
    }

    public WakeUpBudget wakeUps() {
        return this.wakeUps;
    }
}
